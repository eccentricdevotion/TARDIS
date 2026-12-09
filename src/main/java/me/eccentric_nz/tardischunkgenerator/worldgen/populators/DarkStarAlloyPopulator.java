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

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.planets.dalekanium.DarkStarAlloy;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.SurfaceFinder;
import org.bukkit.Material;
import org.bukkit.block.BrushableBlock;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class DarkStarAlloyPopulator extends BlockPopulator {

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        // 1% spawn chance per chunk
        if (random.nextDouble() > 0.01) {
            return;
        }
        // pick a center inside the chunk with a 1-block margin
        int worldX = (chunkX << 4) + 1 + random.nextInt(14);
        int worldZ = (chunkZ << 4) + 1 + random.nextInt(14);
        // get the y coordinate
        int surfaceY = SurfaceFinder.getY(limitedRegion, worldX, worldZ, worldInfo.getMinHeight(), worldInfo.getMaxHeight());
        if (surfaceY == Integer.MIN_VALUE) {
            return;
        }
        // only spawn if the surface block directly underneath is Red Sand
        if (limitedRegion.getType(worldX, surfaceY, worldZ) != Material.RED_SAND) {
            return;
        }
        TARDIS.plugin.debug(String.format("Dark Star Alloy at %s %s %s", worldX, surfaceY, worldZ));
        limitedRegion.setBlockData(worldX, surfaceY, worldZ, Material.SUSPICIOUS_SAND.createBlockData());
        if (limitedRegion.getBlockState(worldX, surfaceY, worldZ) instanceof BrushableBlock brushable) {
            brushable.setItem(DarkStarAlloy.DARK_STAR_ALLOY);
            brushable.update(true, false);
        }
    }
}
