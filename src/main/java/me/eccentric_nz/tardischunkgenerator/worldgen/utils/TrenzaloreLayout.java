package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.util.noise.SimplexNoiseGenerator;

import java.util.Random;

/**
 * Seed-based layout shared by the Trenzalore populators, so that every chunk agrees on where things go, no matter what
 * order chunks generate in. Instances are immutable, so they are safe to use from any generation thread.
 */
public final class TrenzaloreLayout {

    /* river tuning: bigger threshold = wider lava, smaller scale = longer, lazier bends */
    private static final double MAIN_SCALE = 1.0 / 180;
    private static final double MAIN_WIDTH = 0.030;
    private static final double CRACK_SCALE = 1.0 / 70;
    private static final double CRACK_WIDTH = 0.022;
    private static final double BANK = 0.035;

    private final SimplexNoiseGenerator main;
    private final SimplexNoiseGenerator crack;
    private final SimplexNoiseGenerator warp;

    private final int tombX;
    private final int tombZ;

    public TrenzaloreLayout(long seed, TrenzaloreTomb tomb) {
        tombX = tomb.centreX();
        tombZ = tomb.centreZ();
        main = new SimplexNoiseGenerator(new Random(seed ^ 0x1A7AL));
        crack = new SimplexNoiseGenerator(new Random(seed ^ 0xC4ACL));
        warp = new SimplexNoiseGenerator(new Random(seed ^ 0x3A49L));
    }

    public boolean isLava(int x, int z) {
        return !isTomb(x, z) && distance(x, z) < 0;
    }

    /**
     * Lava or the scorched ground beside it
     */
    public boolean isBank(int x, int z) {
        return !isTomb(x, z) && distance(x, z) < BANK;
    }

    /**
     * The ground reserved for the giant TARDIS, plus a small margin
     */
    public boolean isTomb(int x, int z) {
        return Math.abs(x - tombX) <= 17 && Math.abs(z - tombZ) <= 17;
    }

    /**
     * Negative inside a river, otherwise how far (in noise units) from the nearest one
     */
    private double distance(int x, int z) {
        // jitter the coordinates so the rivers look like jagged cracks rather than smooth curves
        double wx = x + warp.noise(x / 17.0, z / 17.0) * 6;
        double wz = z + warp.noise(z / 17.0 + 100, x / 17.0) * 6;
        double river = Math.abs(main.noise(wx * MAIN_SCALE, wz * MAIN_SCALE)) - MAIN_WIDTH;
        double branch = Math.abs(crack.noise(wx * CRACK_SCALE, wz * CRACK_SCALE)) - CRACK_WIDTH;
        return Math.min(river, branch);
    }

    /**
     * Whether a ground height means there is no terrain, as in the empty buffers between grid regions
     */
    public static boolean isVoid(int ground) {
        return ground <= -64;
    }

    /**
     * The Y coordinate of the terrain surface, ignoring trees, plants and snow layers. Lava placed by the river
     * populator counts as one block higher, so that levels don't keep sinking across chunk borders.
     */
    public static int ground(LimitedRegion region, int x, int z) {
        int y = region.getHighestBlockYAt(x, z, HeightMap.WORLD_SURFACE);
        while (y > -64) {
            Material m = region.getType(x, y, z);
            if (m == Material.LAVA) {
                return y + 1;
            }
            if (m == Material.WATER || (m.isSolid() && !Tag.LOGS.isTagged(m) && !Tag.LEAVES.isTagged(m))) {
                break;
            }
            y--;
        }
        return y;
    }

    /**
     * Removes trees, plants and snow (and optionally terrain) from a column
     */
    public static void clearAbove(LimitedRegion region, int x, int y, int z, int height) {
        for (int i = y + 1; i <= y + height; i++) {
            if (region.isInRegion(x, i, z) && !region.getType(x, i, z).isAir()) {
                region.setType(x, i, z, Material.AIR);
            }
        }
    }
}
