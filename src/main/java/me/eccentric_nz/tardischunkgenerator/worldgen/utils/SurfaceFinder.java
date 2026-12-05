package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.Material;
import org.bukkit.generator.LimitedRegion;

public class SurfaceFinder {

    public static int getY(LimitedRegion region, int x, int z, int minY, int maxY) {
        for (int y = maxY - 1; y >= minY; y--) {
            Material type = region.getType(x, y, z);
            if (type.isSolid() && !type.isAir()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }
}
