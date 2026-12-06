package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.planets.dalekanium.DarkStarAlloy;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.SurfaceFinder;
import org.bukkit.Material;
import org.bukkit.block.BrushableBlock;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public class DarkStarAlloyPopulator extends BlockPopulator {

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion limitedRegion) {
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
