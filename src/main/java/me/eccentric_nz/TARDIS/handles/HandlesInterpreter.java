/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.TARDIS.handles;

import me.eccentric_nz.TARDIS.handles.HandlesScript.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs a compiled program. Programs run on the main server thread, so both the total work and the number of effects on
 * the world are limited. An interpreter instance is single use.
 */
public class HandlesInterpreter {

    static final int MAX_STEPS = 1000;
    static final int MAX_ACTIONS = 20;

    private final HandlesHost host;
    private final java.util.Random random;
    private final Map<Integer, Integer> variables = new HashMap<>();
    private int steps = 0;
    private int actions = 0;
    private boolean travelled = false;

    public HandlesInterpreter(HandlesHost host, java.util.Random random) {
        this.host = host;
        this.random = random;
    }

    public void run(HandlesScript script) {
        execute(script.body());
    }

    /**
     * @return true if a BREAK was executed
     */
    private boolean execute(List<Statement> statements) {
        for (Statement statement : statements) {
            step();
            switch (statement) {
                case Break ignored -> {
                    return true;
                }
                case If i -> {
                    if (execute(evaluate(i.condition()) != 0 ? i.then() : i.otherwise())) {
                        return true;
                    }
                }
                case For f -> loop(f);
                case Assign a -> variables.put(a.variable(), evaluate(a.value()));
                case Action a -> {
                    effect();
                    host.action(a.selector(), a.action());
                }
                case Command c -> {
                    effect();
                    host.command(c.command());
                }
                case Say s -> {
                    effect();
                    List<String> words = new java.util.ArrayList<>();
                    for (Part part : s.parts()) {
                        words.add(switch (part) {
                            case Words w -> w.text();
                            case VisitorName ignored -> host.visitorName();
                            case Value v -> String.valueOf(evaluate(v.value()));
                        });
                    }
                    host.say(s.target(), String.join(" ", words));
                }
                case Travel t -> {
                    if (travelled) {
                        throw new HandlesProgramException("The TARDIS can only travel once per program!");
                    }
                    travelled = true;
                    effect();
                    host.travel(t.kind(), t.disk(), optional(t.x()), optional(t.y()), optional(t.z()));
                }
            }
        }
        return false;
    }

    /**
     * Counts from the first value to the second, inclusive. A loop counts down if the second value is smaller.
     */
    private void loop(For f) {
        int from = evaluate(f.from());
        int to = evaluate(f.to());
        int direction = from <= to ? 1 : -1;
        for (long i = from; direction > 0 ? i <= to : i >= to; i += direction) {
            step();
            variables.put(f.variable(), (int) i);
            if (execute(f.body())) {
                break;
            }
        }
    }

    private int evaluate(Expression expression) {
        step();
        return switch (expression) {
            case Literal l -> l.value();
            case Variable v -> variables.getOrDefault(v.index(), 0);
            case Sensor s -> s.block() == HandlesBlock.COIN ? random.nextInt(2) : host.read(s.block());
            case Random r -> {
                int bound = evaluate(r.bound());
                if (bound < 0 || bound == Integer.MAX_VALUE) {
                    throw new HandlesProgramException("I can't pick a random number up to " + bound + "!");
                }
                yield random.nextInt(bound + 1);
            }
            case Negate n -> -evaluate(n.value());
            case Binary b -> binary(b);
        };
    }

    private int binary(Binary b) {
        int l = evaluate(b.left());
        // short circuit
        if (b.operator() == HandlesBlock.AND) {
            return l != 0 && evaluate(b.right()) != 0 ? 1 : 0;
        }
        if (b.operator() == HandlesBlock.OR) {
            return l != 0 || evaluate(b.right()) != 0 ? 1 : 0;
        }
        int r = evaluate(b.right());
        return switch (b.operator()) {
            case ADDITION -> l + r;
            case SUBTRACTION -> l - r;
            case MULTIPLICATION -> l * r;
            case DIVISION, MODULO -> {
                if (r == 0) {
                    throw new HandlesProgramException("Divide by zero! Reality nearly collapsed.");
                }
                yield b.operator() == HandlesBlock.DIVISION ? l / r : Math.floorMod(l, r);
            }
            case EQUALS -> l == r ? 1 : 0;
            case NOT_EQUAL -> l != r ? 1 : 0;
            case LESS_THAN -> l < r ? 1 : 0;
            case LESS_THAN_EQUAL -> l <= r ? 1 : 0;
            case GREATER_THAN -> l > r ? 1 : 0;
            case GREATER_THAN_EQUAL -> l >= r ? 1 : 0;
            default -> throw new HandlesProgramException("Unknown operator " + b.operator().name() + "!");
        };
    }

    private Integer optional(Expression expression) {
        return expression == null ? null : evaluate(expression);
    }

    private void step() {
        if (++steps > MAX_STEPS) {
            throw new HandlesProgramException("The program ran for too long, so I stopped it.");
        }
    }

    private void effect() {
        if (++actions > MAX_ACTIONS) {
            throw new HandlesProgramException("The program did too many things at once, so I stopped it.");
        }
    }
}
