package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import me.eccentric_nz.TARDIS.TARDIS;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;

import java.util.Random;

/**
 * Where the giant TARDIS goes: one dry spot per area, picked from the world seed. The terrain is checked by asking the
 * noise generator for heights, so no chunks need to exist, and the answer doesn't depend on generation order.
 */
public class TrenzaloreTomb {

    private static final int ATTEMPTS = 200;
    /* half the width of the schematic */
    private static final int RADIUS = 15;

    private final World world;
    private final int minChunkX;
    private final int maxChunkX;
    private final int minChunkZ;
    private final int maxChunkZ;
    private volatile Spot spot;

    private TrenzaloreTomb(World world, int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ) {
        this.world = world;
        this.minChunkX = minChunkX;
        this.maxChunkX = maxChunkX;
        this.minChunkZ = minChunkZ;
        this.maxChunkZ = maxChunkZ;
    }

    /**
     * The Trenzalore region of the grid dimension
     */
    public static TrenzaloreTomb region(World world) {
        return new TrenzaloreTomb(world, 160, 287, 320, 447);
    }

    /**
     * A stand-alone Trenzalore world: within 512 blocks of 0, 0
     */
    public static TrenzaloreTomb standalone(World world) {
        return new TrenzaloreTomb(world, -32, 31, -32, 31);
    }

    public int chunkX() {
        return spot().chunkX();
    }

    public int chunkZ() {
        return spot().chunkZ();
    }

    /**
     * Block coordinate of the middle of the schematic
     */
    public int centreX() {
        return (chunkX() << 4) + 8;
    }

    public int centreZ() {
        return (chunkZ() << 4) + 8;
    }

    private Spot spot() {
        Spot result = spot;
        if (result == null) {
            synchronized (this) {
                result = spot;
                if (result == null) {
                    result = find();
                    spot = result;
                }
            }
        }
        return result;
    }

    private Spot find() {
        Random random = new Random(world.getSeed() ^ 0x7A2D15L);
        Spot first = null;
        for (int i = 0; i < ATTEMPTS; i++) {
            // stay two chunks inside the edges, so nothing crosses into a neighbouring region
            Spot candidate = new Spot(
                    minChunkX + 2 + random.nextInt(maxChunkX - minChunkX - 3),
                    minChunkZ + 2 + random.nextInt(maxChunkZ - minChunkZ - 3));
            if (first == null) {
                first = candidate;
            }
            if (isDry(candidate)) {
                TARDIS.plugin.debug("Giant TARDIS is at x=" + ((candidate.chunkX() << 4) + 8)
                        + " z=" + ((candidate.chunkZ() << 4) + 8) + " in " + world.getName());
                return candidate;
            }
        }
        Bukkit.getLogger().warning("No dry spot found for the giant TARDIS in " + world.getName());
        return first;
    }

    /**
     * Whether there is no water (and so no ice) anywhere under the footprint
     */
    private boolean isDry(Spot candidate) {
        ServerLevel level = ((CraftWorld) world).getHandle();
        ServerChunkCache chunks = level.getChunkSource();
        int centreX = (candidate.chunkX() << 4) + 8;
        int centreZ = (candidate.chunkZ() << 4) + 8;
        for (int x = centreX - RADIUS; x <= centreX + RADIUS; x += 3) {
            for (int z = centreZ - RADIUS; z <= centreZ + RADIUS; z += 3) {
                // the surface includes fluids, the ocean floor doesn't, so any difference is water
                int surface = chunks.getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, chunks.randomState());
                int floor = chunks.getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, chunks.randomState());
                if (surface > floor) {
                    return false;
                }
            }
        }
        return true;
    }

    private record Spot(int chunkX, int chunkZ) {
    }
}
