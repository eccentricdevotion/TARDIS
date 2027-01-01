package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreLayout;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreTomb;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class TrenzaloreLavaRiverPopulator extends BlockPopulator {

    private static final int DEPTH = 3;

    private final TrenzaloreTomb tomb;

    public TrenzaloreLavaRiverPopulator(TrenzaloreTomb tomb) {
        this.tomb = tomb;
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        TrenzaloreLayout layout = new TrenzaloreLayout(worldInfo.getSeed(), tomb);
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        // read all the heights before changing anything (one extra block on each side for neighbours)
        int[][] height = new int[18][18];
        for (int x = 0; x < 18; x++) {
            for (int z = 0; z < 18; z++) {
                height[x][z] = TrenzaloreLayout.ground(region, startX + x - 1, startZ + z - 1);
            }
        }
        for (int x = 1; x <= 16; x++) {
            for (int z = 1; z <= 16; z++) {
                int wx = startX + x - 1;
                int wz = startZ + z - 1;
                int surface = height[x][z];
                if (TrenzaloreLayout.isVoid(surface)) {
                    continue;
                }
                if (layout.isLava(wx, wz)) {
                    // sit below the lowest neighbour so the lava can't spill over the banks
                    int low = Math.min(surface,
                            Math.min(Math.min(height[x - 1][z], height[x + 1][z]), Math.min(height[x][z - 1], height[x][z + 1])));
                    // leave a rim at the edge of a region, so the lava can't pour into the void
                    if (TrenzaloreLayout.isVoid(low)) {
                        continue;
                    }
                    int level = low - 1;
                    TrenzaloreLayout.clearAbove(region, wx, level, wz, surface - level + 20);
                    for (int y = level; y > level - DEPTH; y--) {
                        region.setType(wx, y, wz, Material.LAVA);
                    }
                    region.setType(wx, level - DEPTH, wz, random.nextInt(4) == 0 ? Material.MAGMA_BLOCK : Material.BLACKSTONE);
                } else if (layout.isBank(wx, wz)) {
                    TrenzaloreLayout.clearAbove(region, wx, surface, wz, 20);
                    for (int y = surface; y > surface - DEPTH - 1; y--) {
                        region.setType(wx, y, wz, scorched(random));
                    }
                }
            }
        }
    }

    private Material scorched(Random random) {
        int r = random.nextInt(10);
        if (r < 4) {
            return Material.BLACKSTONE;
        }
        if (r < 7) {
            return Material.BASALT;
        }
        return r < 9 ? Material.TUFF : Material.MAGMA_BLOCK;
    }
}
