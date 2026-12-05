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

import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.rooms.games.GameUtils;
import me.eccentric_nz.TARDIS.rooms.games.tetris.GameSound;
import me.eccentric_nz.TARDIS.rooms.games.tictactoe.MatchState;

public class Ball {

    static final int WIDTH = 29;
    static final int HEIGHT = 16;
    final Pong pong;
    int x, y;
    int vx, vy;

    public Ball(int y, Pong pong) {
        this.x = 14;
        this.y = y;
        this.pong = pong;
        int[] d = GameUtils.DIRECTIONS[TARDISConstants.RANDOM.nextInt(GameUtils.DIRECTIONS.length)];
        vx = d[0];
        vy = d[1];
    }

    public void update() {
        if (x == 0) {
            // tardis wins point
            pong.updateScore(MatchState.TARDIS_WON);
            pong.playSound(GameSound.POINT);
//            pong.reducePeriod();
            pong.reset();
            return;
        }
        if (x == 28) {
            // player wins point
            pong.updateScore(MatchState.PLAYER_WON);
            pong.playSound(GameSound.POINT);
            // game speeds up every five points
            pong.reducePeriod();
            pong.reset();
            return;
        }
        pong.setChar(y, x, GameChar.space);
        int nextX = x + vx;
        int nextY = y + vy;
        // walls
        if (nextX < 0 || nextX >= WIDTH) {
            pong.playSound(GameSound.BOUNCE);
            vx = -vx;
        }
        if (nextY < 0 || nextY >= HEIGHT) {
            pong.playSound(GameSound.BOUNCE);
            vy = -vy;
        }
        nextX = x + vx;
        nextY = y + vy;
        // paddles
        PaddlePosition position = detectPaddle(y, nextX);
        if (position == PaddlePosition.NONE) {
            x = nextX;
        } else {
//            TARDIS.plugin.debug(position.toString());
            applyPaddleBounce(position);
            pong.playSound(GameSound.PADDLE);
        }
        // update grid
        pong.setChar(nextY, nextX, GameChar.ball);
        if (x == 2 && vx > 0) {
            pong.updatePaddle(position);
        }
        if (x == 13 || x == 15) {
            // reset net
            for (int n = 1; n < 14; n += 2) {
                pong.setChar(n, 14, GameChar.net);
            }
        }
        y = nextY;
    }

    private PaddlePosition detectPaddle(int y, int x) {
        if (pong.getCANVAS()[y][x] == GameChar.paddle) {
            if (y == 0 || pong.getCANVAS()[y - 1][x] == GameChar.space) {
                return x == 1 ? PaddlePosition.PLAYER_TOP : PaddlePosition.TARDIS_TOP;
            } else if (y == 15 || y + 1 < 16 && pong.getCANVAS()[y + 1][x] == GameChar.space) {
                return x == 1 ? PaddlePosition.PLAYER_BOTTOM : PaddlePosition.TARDIS_BOTTOM;
            } else {
                return x == 1 ? PaddlePosition.PLAYER_MIDDLE : PaddlePosition.TARDIS_MIDDLE;
            }
        } else {
            return PaddlePosition.NONE;
        }
    }

    private void applyPaddleBounce(PaddlePosition position) {
        vy = switch (position) {
            case PLAYER_TOP, TARDIS_TOP -> -1;
            case PLAYER_BOTTOM, TARDIS_BOTTOM -> 1;
            default -> 0;
        };
        // always reverse horizontal direction
        vx = -vx;
        // loop-breaking randomness
        if (TARDISConstants.RANDOM.nextBoolean()) {
            if (vy == 0) {
                vy = TARDISConstants.RANDOM.nextBoolean() ? 1 : -1;
            } else {
                vy = -vy;
            }
        }
    }
}
