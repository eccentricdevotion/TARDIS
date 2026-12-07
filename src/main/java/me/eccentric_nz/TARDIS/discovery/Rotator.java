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
package me.eccentric_nz.TARDIS.discovery;

import org.bukkit.Material;

public class Rotator {

    public Material[][][] counterClockwise90(Material[][][] original) {
        int yLength = original.length;
        int xLength = original[0].length;
        int zLength = original[0][0].length;
        // the new array swaps X and Z dimensions
        Material[][][] rotated = new Material[yLength][zLength][xLength];
        for (int y = 0; y < yLength; y++) {
            for (int x = 0; x < xLength; x++) {
                for (int z = 0; z < zLength; z++) {
                    // rotate coordinates
                    int newZ = xLength - 1 - x;
                    rotated[y][z][newZ] = original[y][x][z];
                }
            }
        }
        return rotated;
    }
}
