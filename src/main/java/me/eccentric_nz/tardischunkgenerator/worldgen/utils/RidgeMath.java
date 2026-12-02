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

