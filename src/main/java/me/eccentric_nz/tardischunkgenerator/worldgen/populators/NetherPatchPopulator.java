package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

/**
 * Replaces ragged circles of grass with another block, then lights some of it.
 */
public abstract class NetherPatchPopulator extends BlockPopulator {

    private final int minPatches, maxPatches;
    private final Material fire;

    protected NetherPatchPopulator(int minPatches, int maxPatches, Material fire) {
        this.minPatches = minPatches;
        this.maxPatches = maxPatches;
        this.fire = fire;
    }

    /**
     * the block to use for one column of a patch
     */
    protected abstract Material ground(Random random);

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        int patches = minPatches + random.nextInt(maxPatches - minPatches + 1);
        for (int i = 0; i < patches; i++) {
            int originX = (chunkX << 4) + random.nextInt(16);
            int originZ = (chunkZ << 4) + random.nextInt(16);
            int radius = 2 + random.nextInt(3);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    // the random term gives a ragged edge
                    if (dx * dx + dz * dz <= radius * radius - random.nextInt(radius * 3)) {
                        place(region, random, originX + dx, originZ + dz);
                    }
                }
            }
        }
    }

    private void place(LimitedRegion region, Random random, int x, int z) {
        int y = region.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
        if (!region.isInRegion(x, y, z)) {
            return;
        }
        // step down to the surface block itself
        while (y > 60 && !region.getType(x, y, z).isSolid()) y--;
        if (region.getType(x, y, z) != Material.GRASS_BLOCK || !region.isInRegion(x, y + 2, z)) {
            return;
        }
        region.setType(x, y, z, ground(random));
        // plants can't stay on the new ground
        if (region.getType(x, y + 2, z) == Material.TALL_GRASS) region.setType(x, y + 2, z, Material.AIR);
        Material above = region.getType(x, y + 1, z);
        if (above == Material.WATER) {
            return;
        }
        region.setType(x, y + 1, z, random.nextInt(8) == 0 ? fire : Material.AIR);
    }
}
