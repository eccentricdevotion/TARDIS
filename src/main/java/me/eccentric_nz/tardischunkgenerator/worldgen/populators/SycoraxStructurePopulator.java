package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreLayout;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreSchematic;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.logging.Level;

/**
 * Places clusters of 1-3 Sycorax buildings, 32 to 48 chunks apart. Each cluster is built by a single chunk: its
 * LimitedRegion is 48 blocks square, which holds a 2 x 2 arrangement of 24 block plots.
 */
public class SycoraxStructurePopulator extends BlockPopulator {

    /* one cluster per cell; the jitter gives a spacing of 9 to 15 chunks between neighbours */
    private static final int CELL = 12;
    private static final int JITTER = 3;
    private static final int PLOT = 24;
    /* steeper sites than this are skipped */
    private static final int MAX_SLOPE = 6;
    private static final String[] SCHEMATICS = {"sycorax_building", "sycorax_ruin", "sycorax_tower"};

    private final List<TrenzaloreSchematic> schematics = new ArrayList<>();

    public SycoraxStructurePopulator(TARDIS plugin) {
        for (String name : SCHEMATICS) {
            String path = "schematics/" + name + ".tschm";
            try (InputStream stream = plugin.getResource(path)) {
                if (stream == null) {
                    plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "Schematic not found in jar: " + path);
                    continue;
                }
                TrenzaloreSchematic s = TrenzaloreSchematic.load(stream);
                if (s.width() > PLOT || s.length() > PLOT) {
                    plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, name + " is too big, skipping it");
                } else {
                    schematics.add(s);
                }
            } catch (IOException | RuntimeException e) {
                plugin.getLogger().log(Level.WARNING, "Could not load " + path, e);
            }
        }
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        if (schematics.isEmpty()) {
            return;
        }
        int cellX = Math.floorDiv(chunkX, CELL);
        int cellZ = Math.floorDiv(chunkZ, CELL);
        Random r = new Random(worldInfo.getSeed() ^ (cellX * 341873128712L + cellZ * 132897987541L));
        if (chunkX != cellX * CELL + r.nextInt(JITTER + 1) || chunkZ != cellZ * CELL + r.nextInt(JITTER + 1)) {
            return;
        }
        int wanted = 2 + r.nextInt(3);
        List<Integer> plots = new ArrayList<>(List.of(0, 1, 2, 3));
        Collections.shuffle(plots, r);
        List<Building> built = new ArrayList<>();
        // if a plot is wet or too steep, try the next one
        for (int plot : plots) {
            if (built.size() == wanted) {
                break;
            }
            TrenzaloreSchematic s = schematics.get(r.nextInt(schematics.size()));
            StructureRotation rotation = StructureRotation.values()[r.nextInt(4)];
            boolean sideways = rotation == StructureRotation.CLOCKWISE_90 || rotation == StructureRotation.COUNTERCLOCKWISE_90;
            int width = sideways ? s.length() : s.width();
            int length = sideways ? s.width() : s.length();
            int x = (chunkX << 4) - 16 + (plot % 2) * PLOT + r.nextInt(PLOT - width + 1);
            int z = (chunkZ << 4) - 16 + (plot / 2) * PLOT + r.nextInt(PLOT - length + 1);
            Integer base = findBase(region, x, z, width, length);
            if (base != null) {
                Building building = new Building(x, base, z, width, length);
                build(region, r, building, s, rotation);
                built.add(building);
            }
        }
        if (!built.isEmpty()) {
            placeSpawner(region, r, built);
        }
    }

    /**
     * The median ground height, or null if the site is wet or too steep
     */
    private Integer findBase(LimitedRegion region, int x, int z, int width, int length) {
        int[] heights = new int[width * length];
        int i = 0;
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < length; dz++) {
                int y = TrenzaloreLayout.ground(region, x + dx, z + dz);
                if (TrenzaloreLayout.isVoid(y) || isWet(region, x + dx, y, z + dz)) {
                    return null;
                }
                heights[i++] = y;
            }
        }
        Arrays.sort(heights);
        // ignore the most extreme tenth at each end
        if (heights[heights.length * 9 / 10] - heights[heights.length / 10] > MAX_SLOPE) {
            return null;
        }
        return heights[heights.length / 2];
    }

    private boolean isWet(LimitedRegion region, int x, int y, int z) {
        Material m = region.getType(x, y, z);
        // ground() reports one block above lava
        return m == Material.WATER || Tag.ICE.isTagged(m) || region.getType(x, y - 1, z) == Material.LAVA;
    }

    private void build(LimitedRegion region, Random r, Building b, TrenzaloreSchematic s, StructureRotation rotation) {
        for (int sx = 0; sx < s.width(); sx++) {
            for (int sz = 0; sz < s.length(); sz++) {
                if (isEmpty(s, sx, sz)) {
                    continue; // leave the terrain alone
                }
                int x = b.x() + switch (rotation) {
                    case NONE -> sx;
                    case CLOCKWISE_90 -> s.length() - 1 - sz;
                    case CLOCKWISE_180 -> s.width() - 1 - sx;
                    case COUNTERCLOCKWISE_90 -> sz;
                };
                int z = b.z() + switch (rotation) {
                    case NONE -> sz;
                    case CLOCKWISE_90 -> sx;
                    case CLOCKWISE_180 -> s.length() - 1 - sz;
                    case COUNTERCLOCKWISE_90 -> s.width() - 1 - sx;
                };
                int ground = TrenzaloreLayout.ground(region, x, z);
                Material surface = region.getType(x, ground, z);
                // fill any gap underneath with the local terrain
                Material fill = surface == Material.GRASS_BLOCK ? Material.DIRT : surface;
                for (int y = ground + 1; y <= b.y(); y++) {
                    region.setType(x, y, z, y == b.y() ? surface : fill);
                }
                boolean edge = sx == 0 || sz == 0 || sx == s.width() - 1 || sz == s.length() - 1;
                for (int level = 0; level < s.height(); level++) {
                    BlockData data = s.blocks()[level][sx][sz].clone();
                    if (level == 0) {
                        // a ragged floor, with patches of the local ground showing through
                        if (data.getMaterial().isAir() || r.nextInt(100) < (edge ? 45 : 12)) {
                            continue;
                        }
                    }
                    data.rotate(rotation);
                    if (data instanceof Leaves leaves) {
                        leaves.setPersistent(true); // so they don't decay
                    }
                    region.setBlockData(x, b.y() + level, z, data);
                }
                TrenzaloreLayout.clearAbove(region, x, b.y() + s.height() - 1, z, 6);
            }
        }
    }

    private boolean isEmpty(TrenzaloreSchematic s, int x, int z) {
        for (int level = 0; level < s.height(); level++) {
            if (!s.blocks()[level][x][z].getMaterial().isAir()) {
                return false;
            }
        }
        return true;
    }

    /**
     * One zombie spawner, set into the ground a few blocks from one of the buildings
     */
    private void placeSpawner(LimitedRegion region, Random r, List<Building> built) {
        for (int i = 0; i < 100; i++) {
            Building b = built.get(r.nextInt(built.size()));
            int x = b.x() - 3 + r.nextInt(b.width() + 6);
            int z = b.z() - 3 + r.nextInt(b.length() + 6);
            if (built.stream().anyMatch(other -> other.contains(x, z)) || !region.isInRegion(x, b.y(), z)) {
                continue;
            }
            int y = TrenzaloreLayout.ground(region, x, z);
            if (TrenzaloreLayout.isVoid(y) || isWet(region, x, y, z) || Math.abs(y - b.y()) > 3) {
                continue;
            }
            // replaces the surface block, so the top of the spawner is level with the ground
            region.setType(x, y, z, Material.SPAWNER);
            if (region.getBlockState(x, y, z) instanceof CreatureSpawner spawner) {
                EntitySnapshot zombie = Bukkit.getEntityFactory().createEntitySnapshot("{id:\"minecraft:zombie\"}");
                // block light min and max, then sky light min and max
                spawner.setSpawnedEntity(new SpawnerEntry(zombie, 1, new SpawnRule(0, 15, 0, 15)));
                spawner.update(true, false);
            }
            TrenzaloreLayout.clearAbove(region, x, y, z, 2);
            return;
        }
    }

    private record Building(int x, int y, int z, int width, int length) {

        boolean contains(int px, int pz) {
            return px >= x && px < x + width && pz >= z && pz < z + length;
        }
    }
}
