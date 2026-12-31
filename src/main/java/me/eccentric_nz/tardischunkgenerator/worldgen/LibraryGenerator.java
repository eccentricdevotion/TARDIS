package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.tardischunkgenerator.worldgen.biomeproviders.LibraryBiomeProvider;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.CustomBiomeSetter;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.LibraryLootPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.LibraryTreePopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.LibraryPlan;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.ChiseledBookshelf;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class LibraryGenerator extends ChunkGenerator {

    private static final Material[] STONES = {
            Material.POLISHED_BLACKSTONE, Material.POLISHED_DEEPSLATE, Material.POLISHED_TUFF,
            Material.POLISHED_ANDESITE, Material.POLISHED_DIORITE
    };

    private final int originX, originZ; // region's minimum block coordinates
    private final Map<Long, LibraryPlan> plans = new ConcurrentHashMap<>();

    public LibraryGenerator(int originChunkX, int originChunkZ) {
        this.originX = originChunkX << 4;
        this.originZ = originChunkZ << 4;
    }

    private LibraryPlan plan(long seed) {
        return plans.computeIfAbsent(seed, LibraryPlan::new);
    }

    @Override
    public void generateSurface(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData data) {
        LibraryPlan plan = plan(info.getSeed());
        for (int cx = 0; cx < 16; cx++) {
            for (int cz = 0; cz < 16; cz++) {
                int x = (chunkX << 4) + cx - originX;
                int z = (chunkZ << 4) + cz - originZ;
                int ground = plan.height(x, z);
                byte type = plan.type(x, z);
                int min = data.getMinHeight();
                data.setBlock(cx, min, cz, Material.BEDROCK);
                data.setRegion(cx, min + 1, cz, cx + 1, 0, cz + 1, Material.DEEPSLATE);
                data.setRegion(cx, 0, cz, cx + 1, ground - 3, cz + 1, Material.STONE);
                data.setRegion(cx, ground - 3, cz, cx + 1, ground, cz + 1, Material.DIRT);
                data.setBlock(cx, ground, cz, switch (type) {
                    case LibraryPlan.PATH -> Material.SMOOTH_STONE;
                    case LibraryPlan.ROAD -> Material.TUFF_BRICKS;
                    case LibraryPlan.SQUARE -> (x / 4 + z / 4) % 2 == 0 ? Material.POLISHED_ANDESITE : Material.POLISHED_DIORITE;
                    case LibraryPlan.WALL -> Material.STONE;
                    default -> Material.GRASS_BLOCK;
                });
                if (type == LibraryPlan.WALL) {
                    wall(plan, data, cx, cz, x, z, ground);
                }
                int[] tower = plan.tower(x, z);
                if (tower != null) {
                    tower(plan, data, cx, cz, x, z, ground, type, tower);
                }
                if (type == LibraryPlan.SQUARE && x % 6 == 0 && z % 6 == 0) {
                    data.setBlock(cx, ground + 1, cz, lectern("east"));
                }
            }
        }
        patches(data, info.getSeed(), chunkX, chunkZ);
        caves(plan, data, chunkX, chunkZ);
        ores(data, random);
    }

    private record Patch(Material material, int count, int minY, int maxY) {
    }

    // maxY stays below the lowest ground level, so patches never reach the city
    private static final List<Patch> PATCHES = List.of(
            new Patch(Material.GRANITE, 2, 0, 58),
            new Patch(Material.DIORITE, 2, 0, 58),
            new Patch(Material.ANDESITE, 2, 0, 58),
            new Patch(Material.DIRT, 5, 0, 58),
            new Patch(Material.GRAVEL, 8, -56, 58));

    /**
     * also paints the overlap from neighbouring chunks' patches, so none are cut off at borders
     */
    private void patches(ChunkData data, long seed, int chunkX, int chunkZ) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Random random = new Random(seed ^ ((chunkX + dx) * 341873128712L + (chunkZ + dz) * 132897987541L));
                for (Patch patch : PATCHES) {
                    for (int i = 0; i < patch.count(); i++) {
                        int x = dx * 16 + random.nextInt(16), z = dz * 16 + random.nextInt(16);
                        int y = patch.minY() + random.nextInt(patch.maxY() - patch.minY());
                        double rx = 2 + random.nextDouble() * 2, ry = 1.5 + random.nextDouble(), rz = 2 + random.nextDouble() * 2;
                        blob(data, patch.material(), x, y, z, rx, ry, rz);
                    }
                }
            }
        }
    }

    private void blob(ChunkData data, Material material, int x, int y, int z, double rx, double ry, double rz) {
        for (int bx = Math.max(0, (int) (x - rx)); bx <= Math.min(15, (int) (x + rx)); bx++) {
            for (int bz = Math.max(0, (int) (z - rz)); bz <= Math.min(15, (int) (z + rz)); bz++) {
                for (int by = (int) Math.floor(y - ry); by <= y + ry; by++) {
                    double a = (bx - x) / rx, b = (by - y) / ry, c = (bz - z) / rz;
                    if (a * a + b * b + c * c > 1) {
                        continue;
                    }
                    Material current = data.getType(bx, by, bz);
                    if (current == Material.STONE || current == Material.DEEPSLATE) {
                        data.setBlock(bx, by, bz, material);
                    }
                }
            }
        }
    }

    private void caves(LibraryPlan plan, ChunkData data, int chunkX, int chunkZ) {
        int min = data.getMinHeight();
        for (int cx = 0; cx < 16; cx++) {
            for (int cz = 0; cz < 16; cz++) {
                int x = (chunkX << 4) + cx - originX;
                int z = (chunkZ << 4) + cz - originZ;
                int ground = plan.height(x, z);
                for (int y = min + 5; y < ground - 8; y++) {
                    if (plan.cave(x, y, z)) {
                        data.setBlock(cx, y, cz, y < -54 ? Material.LAVA : Material.CAVE_AIR);
                    }
                }
            }
        }
    }

    private static BlockData lectern(String facing) {
        return Material.LECTERN.createBlockData("[facing=" + facing + ",has_book=true]");
    }

    private record Ore(Material stone, Material deepslate, int veins, int size, int minY, int maxY) {
    }

    private static final List<Ore> ORES = List.of(
            new Ore(Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE, 20, 14, 0, 62),
            new Ore(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, 14, 9, -56, 56),
            new Ore(Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE, 10, 10, -16, 60),
            new Ore(Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, 4, 8, -60, 32),
            new Ore(Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE, 7, 8, -60, 15),
            new Ore(Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE, 3, 7, -32, 32),
            new Ore(Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE, 4, 5, -60, 15));

    /**
     * veins are random walks, clipped to the chunk, that only replace solid rock
     */
    private void ores(ChunkData data, Random random) {
        for (Ore ore : ORES) {
            for (int v = 0; v < ore.veins(); v++) {
                int x = random.nextInt(16), z = random.nextInt(16);
                int y = ore.minY() + random.nextInt(ore.maxY() - ore.minY());
                for (int i = 0; i < ore.size(); i++) {
                    if (x >= 0 && x < 16 && z >= 0 && z < 16) {
                        Material current = data.getType(x, y, z);
                        if (current == Material.STONE || current == Material.GRANITE || current == Material.DIORITE
                                || current == Material.ANDESITE) {
                            data.setBlock(x, y, z, ore.stone());
                        }
                        if (current == Material.DEEPSLATE) {
                            data.setBlock(x, y, z, ore.deepslate());
                        }
                    }
                    switch (random.nextInt(3)) {
                        case 0 -> x += random.nextBoolean() ? 1 : -1;
                        case 1 -> y += random.nextBoolean() ? 1 : -1;
                        default -> z += random.nextBoolean() ? 1 : -1;
                    }
                }
            }
        }
    }

    /**
     * bookshelf faces framed by stone pillars, 7 high
     */
    private void wall(LibraryPlan plan, ChunkData data, int cx, int cz, int x, int z, int ground) {
        int openSides = 0;
        if (plan.type(x + 1, z) != LibraryPlan.WALL) {
            openSides++;
        }
        if (plan.type(x - 1, z) != LibraryPlan.WALL) {
            openSides++;
        }
        if (plan.type(x, z + 1) != LibraryPlan.WALL) {
            openSides++;
        }
        if (plan.type(x, z - 1) != LibraryPlan.WALL) {
            openSides++;
        }
        boolean face = openSides > 0;
        boolean pillar = Math.floorMod(x + z, 5) == 0;
        for (int y = ground + 1; y <= ground + 7; y++) {
            boolean shelf = face && !pillar && y > ground + 1 && y < ground + 6;
            if (shelf && openSides == 1 && hash(x, y, z) < 0.12) { // corners have two open sides
                data.setBlock(cx, y, cz, chiseled(plan, x, y, z));
            } else {
                data.setBlock(cx, y, cz, shelf ? Material.BOOKSHELF : stone(plan, x, y, z));
            }
        }
        if (face && pillar && hash(x, ground, z) < 0.2) {
            data.setBlock(cx, ground + 8, cz, Material.LANTERN);
        }
    }

    /**
     * faces the open side, with a random set of slots filled (the books go in later)
     */
    private BlockData chiseled(LibraryPlan plan, int x, int y, int z) {
        ChiseledBookshelf shelf = (ChiseledBookshelf) Material.CHISELED_BOOKSHELF.createBlockData();
        shelf.setFacing(plan.type(x + 1, z) != LibraryPlan.WALL ? BlockFace.EAST
                : plan.type(x - 1, z) != LibraryPlan.WALL ? BlockFace.WEST
                : plan.type(x, z + 1) != LibraryPlan.WALL ? BlockFace.SOUTH : BlockFace.NORTH);
        for (int slot = 0; slot < 6; slot++) {
            shelf.setSlotOccupied(slot, hash(x + slot * 7919, y, z) < 0.6);
        }
        return shelf;
    }

    private void tower(LibraryPlan plan, ChunkData data, int cx, int cz, int x, int z, int ground, byte type, int[] t) {
        int lx = t[0], lz = t[1], base = t[2], top = base + t[3] * 6;
        boolean edge = lx == 0 || lx == 13 || lz == 0 || lz == 13;
        boolean inner = !edge && (lx == 1 || lx == 12 || lz == 1 || lz == 12);
        int along = (lx == 0 || lx == 13) ? lz : lx;
        boolean frame = along == 0 || along == 4 || along == 9 || along == 13;
        // carry the walls up to the tower floor; corridors stay open underneath
        if (type == LibraryPlan.WALL) {
            for (int y = ground + 8; y < base; y++) {
                data.setBlock(cx, y, cz, stone(plan, x, y, z));
            }
        }
        for (int y = base; y <= top; y++) {
            int level = (y - base) % 6;
            if (level == 0) {
                boolean spawner = y < top && lx == 7 && lz == 7 && hash(x, y, z) < 0.12;
                data.setBlock(cx, y, cz, spawner ? Material.SPAWNER : stone(plan, x, y, z));
            } else if (edge) {
                boolean window = !frame && level >= 2 && level <= 4;
                data.setBlock(cx, y, cz, window ? Material.GLASS : stone(plan, x, y, z));
            } else if (inner && level <= 3) {
                data.setBlock(cx, y, cz, Material.BOOKSHELF);
            } else if (level == 1 && y < top && lx == 8 && lz == 8) {
                data.setBlock(cx, y, cz, lectern("west"));
            } else if (level == 1 && y < top && lx == 10 && lz == 10 && hash(x, y, z) < 0.15) {
                data.setBlock(cx, y, cz, Material.CHEST);
            }
        }
        if (edge) {
            data.setBlock(cx, top + 1, cz, stone(plan, x, top + 1, z)); // parapet
        }
        // ladder on a central pole, from the corridor floor to the roof
        if (lx == 4 && lz == 4) {
            for (int y = ground + 1; y <= top; y++) {
                data.setBlock(cx, y, cz, stone(plan, x, y, z));
            }
        } else if (lx == 5 && lz == 4) {
            Directional ladder = (Directional) Material.LADDER.createBlockData();
            ladder.setFacing(BlockFace.EAST);
            for (int y = ground + 1; y <= top; y++) {
                data.setBlock(cx, y, cz, ladder);
            }
        }
    }

    private Material stone(LibraryPlan plan, int x, int y, int z) {
        double t = 0.5 + plan.blend(x, y, z) * 0.8 + (hash(x, y, z) - 0.5) * 0.15;
        return STONES[Math.clamp((int) (t * STONES.length), 0, STONES.length - 1)];
    }

    /**
     * 0..1, the same for a position no matter which thread or order asks
     */
    private static double hash(int x, int y, int z) {
        long h = x * 341873128712L + z * 132897987541L + y * 42317861L;
        h = (h ^ (h >>> 29)) * 0xBF58476D1CE4E5B9L;
        return ((h ^ (h >>> 32)) >>> 11) * 0x1.0p-53;
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(@NotNull WorldInfo worldInfo) {
        return new LibraryBiomeProvider();
    }

    @Override
    public @NotNull List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        List<BlockPopulator> populators = new ArrayList<>();
        populators.add(new LibraryTreePopulator(plan(world.getSeed()), originX, originZ));
        populators.add(new LibraryLootPopulator(plan(world.getSeed()), originX, originZ));
        populators.add(new CustomBiomeSetter("library_city"));
        return populators;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }
}
