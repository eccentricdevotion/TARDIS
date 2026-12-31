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
package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Random;

public class KarnBlockSwapPopulator extends BlockPopulator {

    // map of sand* blocks -> red sand* blocks
    private static final Map<Material, Material> REPLACEMENTS = Map.of(
            Material.SAND, Material.RED_SAND,
            Material.SANDSTONE, Material.RED_SANDSTONE,
            Material.CHISELED_SANDSTONE, Material.CHISELED_RED_SANDSTONE,
            Material.CUT_SANDSTONE, Material.CUT_RED_SANDSTONE,
            Material.SANDSTONE_STAIRS, Material.RED_SANDSTONE_STAIRS,
            Material.SANDSTONE_SLAB, Material.RED_SANDSTONE_SLAB,
            Material.SANDSTONE_WALL, Material.RED_SANDSTONE_WALL
    );

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        int maxY = worldInfo.getMaxHeight();
        // start at y=20 instead of minHeight (-64) to save CPU time
        // as sand and sandstone is distributed mainly between y 20 -> world height
        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                for (int y = 20; y < maxY; y++) {
                    Material currentType = limitedRegion.getType(x, y, z);
                    // skip air quickly
                    if (currentType.isAir()) {
                        continue;
                    }
                    Material replacement = REPLACEMENTS.get(currentType);
                    if (replacement != null) {
                        limitedRegion.setType(x, y, z, replacement);
                    }
                }
            }
        }
    }
}
