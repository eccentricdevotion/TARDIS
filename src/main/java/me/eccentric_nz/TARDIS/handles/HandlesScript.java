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

import java.util.List;

/**
 * A compiled Handles program.
 *
 * @param trigger the name of the event that runs the program, or null if it runs immediately
 * @param body    the statements to execute
 */
public record HandlesScript(String trigger, List<Statement> body) {

    public sealed interface Statement {
    }

    public record If(Expression condition, List<Statement> then, List<Statement> otherwise) implements Statement {
    }

    public record For(int variable, Expression from, Expression to, List<Statement> body) implements Statement {
    }

    public record Break() implements Statement {
    }

    public record Assign(int variable, Expression value) implements Statement {
    }

    /**
     * A selector plus what to do with it, e.g. DOOR + LOCK
     */
    public record Action(HandlesBlock selector, HandlesBlock action) implements Statement {
    }

    public record Command(HandlesBlock command) implements Statement {
    }

    /**
     * A TARDIS journey. kind is RANDOM, HOME, RECHARGER, one of the disk blocks, or null for coordinates.
     */
    public record Travel(HandlesBlock kind, HandlesToken disk, Expression x, Expression y,
                         Expression z) implements Statement {
    }

    /**
     * A message to the Time Lord or the companions aboard
     */
    public record Say(HandlesBlock target, List<Part> parts) implements Statement {
    }

    public sealed interface Part {
    }

    public record Words(String text) implements Part {
    }

    public record VisitorName() implements Part {
    }

    public record Value(Expression value) implements Part {
    }

    public sealed interface Expression {
    }

    public record Literal(int value) implements Expression {
    }

    public record Variable(int index) implements Expression {
    }

    /**
     * Something read from the game: ARTRON, X, Y, Z, DOOR (locked), OPEN (door open), LIGHTS, POWER, SIEGE, TIME_LORD, COMPANIONS, FLYING, LANDED, HIDDEN or COIN
     */
    public record Sensor(HandlesBlock block) implements Expression {
    }

    public record Random(Expression bound) implements Expression {
    }

    public record Negate(Expression value) implements Expression {
    }

    public record Binary(HandlesBlock operator, Expression left, Expression right) implements Expression {
    }
}
