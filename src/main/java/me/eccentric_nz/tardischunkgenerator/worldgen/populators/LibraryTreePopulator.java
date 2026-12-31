package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.LibraryPlan;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class LibraryTreePopulator extends BlockPopulator {

    private final LibraryPlan plan;
    private final int originX, originZ;

    public LibraryTreePopulator(LibraryPlan plan, int originX, int originZ) {
        this.plan = plan;
        this.originX = originX;
        this.originZ = originZ;
    }

    @Override
    public void populate(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        for (int cx = 0; cx < 16; cx++) {
            for (int cz = 0; cz < 16; cz++) {
                int wx = (chunkX << 4) + cx, wz = (chunkZ << 4) + cz;
                int x = wx - originX, z = wz - originZ;
                if (plan.type(x, z) != LibraryPlan.MEDIAN) continue;
                int gx = x - LibraryPlan.MARGIN, gz = z - LibraryPlan.MARGIN;
                boolean spot = (gx % 100 == 11 && gz % 10 == 7) || (gz % 100 == 11 && gx % 10 == 7);
                if (spot) {
                    region.generateTree(new Location(null, wx, plan.height(x, z) + 1, wz), random, TreeType.TREE);
                }
            }
        }
    }
}
