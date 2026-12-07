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
package me.eccentric_nz.TARDIS.rooms.games.pong;

public class Lines {

    /**
     * Playing canvas is 15 x 29 pixels. The extra line displays the score.
     */
    private static final char[][] CANVAS = new char[16][29];

    static {
        for (int r = 0; r < 16; r++) {
            for (int c = 0; c < 29; c++) {
                CANVAS[r][c] = GameChar.space;
            }
        }
        // net
        for (int n = 1; n < 14; n += 2) {
            CANVAS[n][14] = GameChar.net;
        }
        // paddles
        for (int p = 6; p < 9; p++) {
            CANVAS[p][1] = GameChar.paddle;
            CANVAS[p][27] = GameChar.paddle;
        }
    }

    /**
     * Returns a deep copy of the base canvas.
     * Callers can never modify the original.
     */
    public static char[][] newCanvas() {
        char[][] copy = new char[CANVAS.length][];
        for (int i = 0; i < CANVAS.length; i++) {
            copy[i] = CANVAS[i].clone();
        }
        return copy;
    }
}
