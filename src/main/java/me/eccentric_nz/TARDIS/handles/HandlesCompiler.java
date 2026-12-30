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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Turns the blocks of a program disk into a {@link HandlesScript}. Empty slots are ignored, so blocks are read in slot
 * order. A compiler instance is single use.
 */
public class HandlesCompiler {

    private static final Set<HandlesBlock> COMPARISONS = Set.of(HandlesBlock.EQUALS, HandlesBlock.NOT_EQUAL,
            HandlesBlock.LESS_THAN, HandlesBlock.LESS_THAN_EQUAL, HandlesBlock.GREATER_THAN, HandlesBlock.GREATER_THAN_EQUAL);
    private static final int MAX_DEPTH = 16;

    private final List<HandlesToken> tokens;
    private int pos = 0;
    private int loops = 0;
    private int depth = 0;
    private HandlesBlock header;
    private HandlesBlock referenced;
    private boolean companionEvent = false;

    public HandlesCompiler(List<HandlesToken> tokens) {
        this.tokens = tokens;
    }

    public HandlesScript compile() {
        if (tokens.isEmpty()) {
            throw new HandlesProgramException("The program is empty!");
        }
        List<Statement> body;
        // "COMPANIONS ENTER" reacts to other people, "TIME_LORD ENTER" is the same as "ENTER"
        if ((peek() == HandlesBlock.COMPANIONS || peek() == HandlesBlock.TIME_LORD) && (peek(1) == HandlesBlock.ENTER || peek(1) == HandlesBlock.EXIT)) {
            companionEvent = peek() == HandlesBlock.COMPANIONS;
            pos++;
        }
        if (peek().getCategory() == HandlesCategory.EVENT) {
            body = eventProgram();
        } else {
            body = block();
        }
        if (pos < tokens.size()) {
            throw error("unexpected " + name(peek()));
        }
        HandlesBlock event = header != null ? header : referenced;
        String trigger = event == null ? null : companionEvent ? "C_" + event.name() : event.name();
        if (companionEvent && referenced != null && referenced != HandlesBlock.ARTRON) {
            throw new HandlesProgramException("You can only have one event per program!");
        }
        // another event used in a condition could never be true
        if (header != null && referenced != null && referenced != header && referenced != HandlesBlock.ARTRON) {
            throw new HandlesProgramException("You can only have one event per program!");
        }
        return new HandlesScript(trigger, body);
    }

    private List<Statement> eventProgram() {
        header = peek();
        List<Statement> body;
        // "ARTRON < 100 DO ..." is shorthand for an IF
        if (header == HandlesBlock.ARTRON && COMPARISONS.contains(peek(1))) {
            Expression condition = expression();
            accept(HandlesBlock.DO);
            body = List.of(new If(condition, block(), List.of()));
        } else {
            pos++;
            accept(HandlesBlock.DO);
            body = block();
        }
        accept(HandlesBlock.END);
        return body;
    }

    private List<Statement> block() {
        if (++depth > MAX_DEPTH) {
            throw error("too many nested blocks");
        }
        List<Statement> statements = new ArrayList<>();
        while (pos < tokens.size() && peek() != HandlesBlock.END && peek() != HandlesBlock.ELSE && peek() != HandlesBlock.ELSE_IF) {
            statements.add(statement());
        }
        depth--;
        return statements;
    }

    private Statement statement() {
        HandlesBlock block = peek();
        pos++;
        return switch (block) {
            case IF -> ifStatement();
            case FOR -> forStatement();
            case BREAK -> {
                if (loops == 0) {
                    pos--;
                    throw error("BREAK can only be used inside a FOR loop");
                }
                yield new Break();
            }
            case VARIABLE -> {
                int index = variableIndex();
                expect(HandlesBlock.ASSIGNMENT);
                yield new Assign(index, expression());
            }
            case DOOR -> action(block, HandlesBlock.OPEN, HandlesBlock.CLOSE, HandlesBlock.LOCK, HandlesBlock.UNLOCK);
            case LIGHTS, SIEGE -> action(block, HandlesBlock.ON, HandlesBlock.OFF);
            case POWER -> action(block, HandlesBlock.ON, HandlesBlock.OFF, HandlesBlock.SHOW, HandlesBlock.REDSTONE);
            case TRAVEL -> travel();
            case SAY -> say(HandlesBlock.TIME_LORD);
            case TIME_LORD, COMPANIONS -> {
                expect(HandlesBlock.SAY);
                yield say(block);
            }
            case HIDE, REBUILD, SCAN, TAKE_OFF, LAND, COME_HERE -> new Command(block);
            default -> {
                pos--;
                if (block.getCategory() == HandlesCategory.EVENT) {
                    throw error("an event must be the first block, or part of a condition");
                }
                throw error(name(block) + " can't start an instruction");
            }
        };
    }

    private Statement ifStatement() {
        Expression condition = expression();
        expect(HandlesBlock.DO);
        List<Statement> then = block();
        List<Statement> otherwise = List.of();
        if (accept(HandlesBlock.ELSE_IF)) {
            if (++depth > MAX_DEPTH) {
                throw error("too many ELSE IF blocks");
            }
            // the nested IF consumes the shared END
            otherwise = List.of(ifStatement());
            depth--;
        } else {
            if (accept(HandlesBlock.ELSE)) {
                accept(HandlesBlock.DO);
                otherwise = block();
            }
            expect(HandlesBlock.END);
        }
        return new If(condition, then, otherwise);
    }

    private Statement forStatement() {
        expect(HandlesBlock.VARIABLE);
        int index = variableIndex();
        expect(HandlesBlock.ASSIGNMENT);
        Expression from = expression();
        expect(HandlesBlock.TO);
        Expression to = expression();
        expect(HandlesBlock.DO);
        loops++;
        List<Statement> body = block();
        loops--;
        expect(HandlesBlock.END);
        return new For(index, from, to, body);
    }

    private Statement action(HandlesBlock selector, HandlesBlock... allowed) {
        // "=" (or "==") between the selector and the action is optional
        if (!accept(HandlesBlock.ASSIGNMENT)) {
            accept(HandlesBlock.EQUALS);
        }
        for (HandlesBlock a : allowed) {
            if (accept(a)) {
                return new Action(selector, a);
            }
        }
        List<String> names = new ArrayList<>();
        for (HandlesBlock a : allowed) {
            names.add(a.name());
        }
        throw error(name(selector) + " needs one of " + String.join(", ", names));
    }

    private Statement travel() {
        HandlesBlock next = peek();
        if (next == null) {
            throw error("TRAVEL needs a destination");
        }
        if (next == HandlesBlock.RANDOM || next == HandlesBlock.HOME || next == HandlesBlock.RECHARGER) {
            pos++;
            return new Travel(next, null, null, null, null);
        }
        if (next.getCategory() == HandlesCategory.DISK && next != HandlesBlock.TEXT) {
            return new Travel(next, tokens.get(pos++), null, null, null);
        }
        Expression x = null;
        Expression y = null;
        Expression z = null;
        while (peek() == HandlesBlock.X || peek() == HandlesBlock.Y || peek() == HandlesBlock.Z) {
            HandlesBlock axis = peek();
            if ((axis == HandlesBlock.X && x != null) || (axis == HandlesBlock.Y && y != null) || (axis == HandlesBlock.Z && z != null)) {
                throw error(axis.name() + " is given twice");
            }
            pos++;
            Expression value = expression();
            switch (axis) {
                case X -> x = value;
                case Y -> y = value;
                default -> z = value;
            }
        }
        if (x == null && y == null && z == null) {
            throw error(name(next) + " is not a destination");
        }
        return new Travel(null, null, x, y, z);
    }

    private Statement say(HandlesBlock target) {
        List<Part> parts = new ArrayList<>();
        while (true) {
            HandlesBlock next = peek();
            if (next == null) {
                break;
            }
            if (next == HandlesBlock.TEXT) {
                String text = String.join(" ", tokens.get(pos).data());
                pos++;
                parts.add(new Words(text));
            } else if (next == HandlesBlock.VISITOR) {
                pos++;
                parts.add(new VisitorName());
            } else if (isDigit(next)) {
                parts.add(new Value(new Literal(number())));
            } else if (next == HandlesBlock.VARIABLE && !startsAssignment()) {
                pos++;
                parts.add(new Value(new Variable(variableIndex())));
            } else if (next == HandlesBlock.ARTRON || next == HandlesBlock.X || next == HandlesBlock.Y || next == HandlesBlock.Z
                    || (next == HandlesBlock.COMPANIONS && peek(1) != HandlesBlock.SAY)) {
                pos++;
                parts.add(new Value(new Sensor(next)));
            } else {
                break;
            }
        }
        if (parts.isEmpty()) {
            throw error("SAY needs something to say");
        }
        return new Say(target, parts);
    }

    /**
     * @return true if the VARIABLE block here begins the next instruction
     */
    private boolean startsAssignment() {
        int i = pos + 1;
        while (i < tokens.size() && isDigit(tokens.get(i).block())) {
            i++;
        }
        return i < tokens.size() && tokens.get(i).block() == HandlesBlock.ASSIGNMENT;
    }

    /* Expressions, lowest precedence first: OR, AND, comparison, + -, * / %, unary */

    private Expression expression() {
        Expression left = and();
        while (accept(HandlesBlock.OR)) {
            left = new Binary(HandlesBlock.OR, left, and());
        }
        return left;
    }

    private Expression and() {
        Expression left = comparison();
        while (accept(HandlesBlock.AND)) {
            left = new Binary(HandlesBlock.AND, left, comparison());
        }
        return left;
    }

    private Expression comparison() {
        // "DOOR == OPEN" asks a different question to "DOOR == LOCK", so it reads a different sensor
        if (peek() == HandlesBlock.DOOR && (peek(1) == HandlesBlock.EQUALS || peek(1) == HandlesBlock.NOT_EQUAL)
                && (peek(2) == HandlesBlock.OPEN || peek(2) == HandlesBlock.CLOSE)) {
            HandlesBlock operator = peek(1);
            int open = peek(2) == HandlesBlock.OPEN ? 1 : 0;
            pos += 3;
            return new Binary(operator, new Sensor(HandlesBlock.OPEN), new Literal(open));
        }
        // "TARDIS == HIDDEN"
        if (peek() == HandlesBlock.TARDIS) {
            HandlesBlock operator = peek(1);
            HandlesBlock state = peek(2);
            if ((operator != HandlesBlock.EQUALS && operator != HandlesBlock.NOT_EQUAL)
                    || (state != HandlesBlock.FLYING && state != HandlesBlock.LANDED && state != HandlesBlock.HIDDEN)) {
                throw error("compare TARDIS with FLYING, LANDED or HIDDEN");
            }
            pos += 3;
            return new Binary(operator, new Sensor(state), new Literal(1));
        }
        Expression left = sum();
        if (peek() != null && COMPARISONS.contains(peek())) {
            HandlesBlock operator = peek();
            pos++;
            return new Binary(operator, left, sum());
        }
        return left;
    }

    private Expression sum() {
        Expression left = product();
        while (peek() == HandlesBlock.ADDITION || peek() == HandlesBlock.SUBTRACTION) {
            HandlesBlock operator = peek();
            pos++;
            left = new Binary(operator, left, product());
        }
        return left;
    }

    private Expression product() {
        Expression left = unary();
        while (peek() == HandlesBlock.MULTIPLICATION || peek() == HandlesBlock.DIVISION || peek() == HandlesBlock.MODULO) {
            HandlesBlock operator = peek();
            pos++;
            left = new Binary(operator, left, unary());
        }
        return left;
    }

    private Expression unary() {
        HandlesBlock block = peek();
        if (block == null) {
            throw error("something is missing at the end");
        }
        if (isDigit(block)) {
            return new Literal(number());
        }
        pos++;
        if (block.getCategory() == HandlesCategory.EVENT) {
            if (block != HandlesBlock.ARTRON) {
                if (referenced != null && referenced != block && referenced != HandlesBlock.ARTRON) {
                    throw error("you can only have one event per program");
                }
                referenced = block;
                // we only run when the event fires, so it is always true
                return new Literal(1);
            }
            if (referenced == null) {
                referenced = block;
            }
            // ARTRON is also a value, so it never replaces another event
            return new Sensor(block);
        }
        return switch (block) {
            case SUBTRACTION -> {
                if (++depth > MAX_DEPTH) {
                    throw error("too many minus signs");
                }
                Expression value = unary();
                depth--;
                yield new Negate(value);
            }
            case RANDOM -> {
                if (peek() == null || !isDigit(peek()) && peek() != HandlesBlock.VARIABLE) {
                    throw error("Random number must be followed by a number or variable");
                }
                yield new Random(unary());
            }
            case VARIABLE -> new Variable(variableIndex());
            case ON, LOCK -> new Literal(1);
            case OFF, UNLOCK -> new Literal(0);
            case COIN, X, Y, Z, DOOR, LIGHTS, POWER, SIEGE, TIME_LORD, COMPANIONS -> new Sensor(block);
            default -> {
                pos--;
                throw error(name(block) + " is not a value");
            }
        };
    }

    /* Helpers */

    /**
     * A VARIABLE block may be followed by number blocks to choose a different variable.
     */
    private int variableIndex() {
        return peek() != null && isDigit(peek()) ? number() : 0;
    }

    private int number() {
        StringBuilder digits = new StringBuilder();
        while (peek() != null && isDigit(peek())) {
            digits.append(peek().getDisplayName());
            pos++;
            if (digits.length() > 9) {
                throw error("that number is too big");
            }
        }
        return Integer.parseInt(digits.toString());
    }

    private static boolean isDigit(HandlesBlock block) {
        return block.getCategory() == HandlesCategory.NUMBER && block != HandlesBlock.COIN && block != HandlesBlock.RANDOM;
    }

    private HandlesBlock peek() {
        return peek(0);
    }

    private HandlesBlock peek(int ahead) {
        // Set.of() does not permit contains(null)
        int i = pos + ahead;
        return i < tokens.size() ? tokens.get(i).block() : (ahead == 0 ? null : HandlesBlock.END);
    }

    private boolean accept(HandlesBlock block) {
        if (peek() == block) {
            pos++;
            return true;
        }
        return false;
    }

    private void expect(HandlesBlock block) {
        if (!accept(block)) {
            throw error("expected " + block.name() + (peek() == null ? " at the end" : " but found " + name(peek())));
        }
    }

    private static String name(HandlesBlock block) {
        return isDigit(block) ? "the number " + block.getDisplayName() : block.name().replace('_', ' ');
    }

    private HandlesProgramException error(String message) {
        int slot = tokens.get(Math.min(pos, tokens.size() - 1)).slot();
        // slots are shown to players as row / column
        return new HandlesProgramException("Row " + (slot / 9 + 1) + ", column " + (slot % 9 + 1) + ": " + message + "!");
    }
}
