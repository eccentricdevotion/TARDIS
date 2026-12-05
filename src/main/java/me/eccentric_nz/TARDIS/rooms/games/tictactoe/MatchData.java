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
package me.eccentric_nz.TARDIS.rooms.games.tictactoe;

import org.bukkit.Material;

public class MatchData {

    private final boolean[] used = {false, false, false, false, false, false, false, false, false};
    private final Material[] board = {MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol(), MatchState.NOT_STARTED.getSymbol()};
    private final int[] compUsed = {10, 10, 10, 10, 10, 10, 10, 10, 10};
    private int c = 0;
    private int turn = 0;
    private MatchState matchState = MatchState.NOT_STARTED;
    private int count = 0;

    public boolean[] getUsed() {
        return used;
    }

    public Material[] getBoard() {
        return board;
    }

    public int[] getCompUsed() {
        return compUsed;
    }

    public int getC() {
        return c;
    }

    public void setC(int c) {
        this.c = c;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public MatchState getMatchState() {
        return matchState;
    }

    public void setMatchState(MatchState matchState) {
        this.matchState = matchState;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
