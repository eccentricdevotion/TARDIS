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

public enum MatchState {
    NOT_STARTED,
    IN_PROGRESS,
    DRAW(Material.PINK_GLAZED_TERRACOTTA),
    PLAYER_TURN(Material.CYAN_GLAZED_TERRACOTTA),
    PLAYER_WON(Material.GOLD_BLOCK),
    TARDIS_TURN(Material.RED_GLAZED_TERRACOTTA),
    TARDIS_WON(Material.LAPIS_BLOCK);

    private final Material symbol;

    MatchState(Material symbol) {
        this.symbol = symbol;
    }

    MatchState() {
        this.symbol = Material.LIGHT_GRAY_WOOL;
    }

    public Material getSymbol() {
        return symbol;
    }

    public boolean isNotPlayerTurn() {
        switch (this) {
            case DRAW, PLAYER_WON, TARDIS_TURN, TARDIS_WON -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isGameOver() {
        switch (this) {
            case DRAW, NOT_STARTED, PLAYER_WON, TARDIS_WON -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
