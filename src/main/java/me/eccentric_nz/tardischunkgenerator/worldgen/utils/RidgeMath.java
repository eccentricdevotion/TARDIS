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
package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.util.noise.SimplexOctaveGenerator;

public class RidgeMath {

    /**
     * returns the exact added ridge height at any (x, z) coordinate,
     * or 0 if (x, z) is not on a ridge.
     */
    public static int getRidgeHeightAt(long seed, int x, int z) {
        SimplexOctaveGenerator ridgeNoise = new SimplexOctaveGenerator(seed, 3);
        ridgeNoise.setScale(0.006);

        SimplexOctaveGenerator warpNoise = new SimplexOctaveGenerator(seed + 10, 2);
        warpNoise.setScale(0.015);

        SimplexOctaveGenerator heightNoise = new SimplexOctaveGenerator(seed + 20, 3);
        heightNoise.setScale(0.035);

        double warpX = x + warpNoise.noise(x, z, 0.5, 0.5, true) * 18.0;
        double warpZ = z + warpNoise.noise(z + 500, x - 500, 0.5, 0.5, true) * 18.0;

        double n = ridgeNoise.noise(warpX, warpZ, 0.5, 0.5, true);
        double ridgeFactor = 1.0 - Math.abs(n);

        double ridgeThreshold = 0.86;
        if (ridgeFactor <= ridgeThreshold) {
            return 0;
        }

        double strength = (ridgeFactor - ridgeThreshold) / (1.0 - ridgeThreshold);
        double hMod = (heightNoise.noise(x, z, 0.5, 0.5, true) + 1.0) * 0.5;

        return (int) (Math.pow(strength, 1.4) * 34 * (0.4 + 0.6 * hMod));
    }
}

