package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class SoulFirePopulator extends BlockPopulator {

    private final int maxPatches;
    private final int triesPerPatch;
    private final int xzSpread;
    private final int ySpread;

    public SoulFirePopulator() {
        this(5, 96, 7, 3);
    }

    public SoulFirePopulator(int maxPatches, int triesPerPatch, int xzSpread, int ySpread) {
        this.maxPatches = maxPatches;
        this.triesPerPatch = triesPerPatch;
        this.xzSpread = xzSpread;
        this.ySpread = ySpread;
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = worldInfo.getMinHeight();
        int maxY = worldInfo.getMaxHeight() - 1;
        int patchCount = random.nextInt(maxPatches + 1);
        for (int attempt = 0; attempt < patchCount; attempt++) {
            int originX = baseX + random.nextInt(16);
            int originZ = baseZ + random.nextInt(16);
            int originY = limitedRegion.getHighestBlockYAt(originX, originZ, HeightMap.MOTION_BLOCKING_NO_LEAVES) + 1;
            for (int t = 0; t < triesPerPatch; t++) {
                int x = originX + random.nextInt(xzSpread + 1) - random.nextInt(xzSpread + 1);
                int y = originY + random.nextInt(ySpread + 1) - random.nextInt(ySpread + 1);
                int z = originZ + random.nextInt(xzSpread + 1) - random.nextInt(xzSpread + 1);
                if (y <= minY || y > maxY) {
                    continue;
                }
                if (!limitedRegion.isInRegion(x, y, z) || !limitedRegion.isInRegion(x, y - 1, z)) {
                    continue;
                }
                if (!limitedRegion.getType(x, y, z).isAir()) {
                    continue;
                }
                Material below = limitedRegion.getType(x, y - 1, z);
                if (below == Material.SOUL_SOIL || below == Material.SOUL_SAND) {
                    limitedRegion.setType(x, y, z, Material.SOUL_FIRE);
                }
            }
        }
    }
}
