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

    private static final double RIDGE_SCALE = 0.004;
    private static final double WARP_SCALE = 0.015;
    private static final double HEIGHT_SCALE = 0.035;
    private static final double RIDGE_THRESHOLD = 0.80;

    // thread-local cache so async chunk worker threads never contend or recreate noise tables
    private static final ThreadLocal<NoiseBundle> NOISE_CACHE = new ThreadLocal<>();

    public static NoiseBundle getGenerators(long seed) {
        NoiseBundle bundle = NOISE_CACHE.get();
        if (bundle == null || bundle.seed() != seed) {
            SimplexOctaveGenerator ridgeNoise = new SimplexOctaveGenerator(seed, 3);
            ridgeNoise.setScale(RIDGE_SCALE);
            SimplexOctaveGenerator warpNoise = new SimplexOctaveGenerator(seed + 10, 2);
            warpNoise.setScale(WARP_SCALE);
            SimplexOctaveGenerator heightNoise = new SimplexOctaveGenerator(seed + 20, 3);
            heightNoise.setScale(HEIGHT_SCALE);
            bundle = new NoiseBundle(seed, ridgeNoise, warpNoise, heightNoise);
            NOISE_CACHE.set(bundle);
        }
        return bundle;
    }

    public static double getRidgeFactorAt(long seed, int x, int z) {
        NoiseBundle bundle = getGenerators(seed);
        SimplexOctaveGenerator warpNoise = bundle.warpNoise();
        SimplexOctaveGenerator ridgeNoise = bundle.ridgeNoise();
        // warp coordinates by up to ±18 blocks for organic S-curves
        double warpX = x + warpNoise.noise(x, z, 0.5, 0.5, true) * 18.0;
        double warpZ = z + warpNoise.noise(z + 500, x - 500, 0.5, 0.5, true) * 18.0;
        double n = ridgeNoise.noise(warpX, warpZ, 0.5, 0.5, true);
        return 1.0 - Math.abs(n);
    }

    public static int getRidgeHeightAt(long seed, int x, int z) {
        double ridgeFactor = getRidgeFactorAt(seed, x, z);
        if (ridgeFactor <= RIDGE_THRESHOLD) {
            return 0;
        }
        NoiseBundle bundle = getGenerators(seed);
        double strength = (ridgeFactor - RIDGE_THRESHOLD) / (1.0 - RIDGE_THRESHOLD);
        double hMod = (bundle.heightNoise().noise(x, z, 0.5, 0.5, true) + 1.0) * 0.5;
        return (int) (Math.pow(strength, 1.4) * 34 * (0.4 + 0.6 * hMod));
    }
}
