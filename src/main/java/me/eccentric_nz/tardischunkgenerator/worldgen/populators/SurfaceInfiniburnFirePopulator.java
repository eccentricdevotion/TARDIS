package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class SurfaceInfiniburnFirePopulator extends BlockPopulator {

    private final Tag<Material> infiniburnTag;
    private final int minPatches;
    private final int maxPatches;
    private final int triesPerPatch;
    private final int xzSpread;
    private final int ySpread;

    public SurfaceInfiniburnFirePopulator() {
        this(Tag.INFINIBURN_OVERWORLD, 1, 3, 96, 7, 3);
    }

    public SurfaceInfiniburnFirePopulator(Tag<Material> infiniburnTag, int minPatches, int maxPatches, int triesPerPatch, int xzSpread, int ySpread) {
        this.infiniburnTag = infiniburnTag;
        this.minPatches = minPatches;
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
        int patchCount = minPatches + random.nextInt(Math.max(1, maxPatches - minPatches + 1));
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
                if (infiniburnTag.isTagged(below)) {
                    limitedRegion.setType(x, y, z, Material.FIRE);
                }
            }
        }
    }
}
