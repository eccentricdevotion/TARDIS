package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreLayout;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreSchematic;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreTomb;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.Wall;
import org.bukkit.block.sign.Side;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

/**
 * Covers the land between the lava rivers with graves. All graves face south (+Z).
 */
public class TrenzaloreGraveyardPopulator extends BlockPopulator {

    /* density: one grave per plot */
    private static final int PLOT_X = 5;
    private static final int PLOT_Z = 6;
    /* at most one mausoleum per cell of this size */
    private static final int CELL = 48;
    private static final double MAUSOLEUM_CHANCE = 0.5;
    /* change these to match your schematic file names */
    private static final String[] SCHEMATICS = {"mausoleum_dark", "mausoleum_light"};

    private static final Stone[] WEATHERED = {
            new Stone(Material.MOSSY_COBBLESTONE, Material.MOSSY_COBBLESTONE_STAIRS),
            new Stone(Material.MOSSY_STONE_BRICKS, Material.MOSSY_STONE_BRICK_STAIRS),
            new Stone(Material.STONE, Material.STONE_STAIRS),
            new Stone(Material.COBBLESTONE, Material.COBBLESTONE_STAIRS),
            new Stone(Material.ANDESITE, Material.ANDESITE_STAIRS)
    };
    private static final Stone[] POLISHED = {
            new Stone(Material.POLISHED_ANDESITE, Material.POLISHED_ANDESITE_STAIRS),
            new Stone(Material.POLISHED_GRANITE, Material.POLISHED_GRANITE_STAIRS),
            new Stone(Material.POLISHED_DIORITE, Material.POLISHED_DIORITE_STAIRS)
    };
    private static final Material[] WALLS = {
            Material.COBBLESTONE_WALL, Material.STONE_BRICK_WALL, Material.DIORITE_WALL, Material.MOSSY_COBBLESTONE_WALL
    };
    private static final Material[] FLOWERS = {
            Material.POTTED_POPPY, Material.POTTED_CORNFLOWER, Material.POTTED_ALLIUM,
            Material.POTTED_RED_TULIP, Material.POTTED_WHITE_TULIP
    };
    private static final String[] EPITAPHS = {
            "Fell defending", "Held the line", "Never forgotten", "Silence fell", "At rest", "Stood firm"
    };
    private static final String[] NAMES = {
            "Barnable", "Abramal", "Marta", "Elias", "Old Tom", "Clement", "Ada", "A Soldier", "Unknown"
    };

    private final List<TrenzaloreSchematic> mausoleums = new ArrayList<>();

    private final TrenzaloreTomb tomb;

    public TrenzaloreGraveyardPopulator(TARDIS plugin, TrenzaloreTomb tomb) {
        this.tomb = tomb;
        for (String name : SCHEMATICS) {
            // resource paths inside a jar always use '/', whatever the operating system
            String path = "schematics/" + name + ".tschm";
            try (InputStream stream = plugin.getResource(path)) {
                if (stream == null) {
                    plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "Schematic not found in jar: " + path);
                    continue;
                }
                TrenzaloreSchematic s = TrenzaloreSchematic.load(stream);
                if (s.width() > 16 || s.length() > 16) {
                    plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, name + " is wider than 16 blocks, skipping it");
                } else {
                    mausoleums.add(s);
                }
            } catch (IOException | RuntimeException e) {
                plugin.getLogger().log(Level.WARNING, "Could not load " + path, e);
            }
        }
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        long seed = worldInfo.getSeed();
        TrenzaloreLayout layout = new TrenzaloreLayout(seed, tomb);
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        // a structure belongs to the chunk that contains its north-west corner
        // cells aren't chunk aligned, so check every cell this chunk touches
        for (int cx = Math.floorDiv(startX, CELL); cx <= Math.floorDiv(startX + 15, CELL); cx++) {
            for (int cz = Math.floorDiv(startZ, CELL); cz <= Math.floorDiv(startZ + 15, CELL); cz++) {
                Site site = site(seed, cx, cz);
                if (site != null && site.x() >> 4 == chunkX && site.z() >> 4 == chunkZ) {
                    mausoleum(region, layout, site);
                }
            }
        }
        for (int px = Math.floorDiv(startX + PLOT_X - 1, PLOT_X); px * PLOT_X < startX + 16; px++) {
            for (int pz = Math.floorDiv(startZ + PLOT_Z - 1, PLOT_Z); pz * PLOT_Z < startZ + 16; pz++) {
                grave(region, layout, seed, random, px * PLOT_X, pz * PLOT_Z);
            }
        }
    }

    // mausoleums
    private Site site(long seed, int cellX, int cellZ) {
        if (mausoleums.isEmpty()) {
            return null;
        }
        Random r = new Random(seed ^ (cellX * 341873128712L + cellZ * 132897987541L));
        if (r.nextDouble() > MAUSOLEUM_CHANCE) {
            return null;
        }
        TrenzaloreSchematic s = mausoleums.get(r.nextInt(mausoleums.size()));
        // keep a margin so neighbouring mausoleums never touch
        int x = cellX * CELL + 4 + r.nextInt(CELL - 8 - s.width());
        int z = cellZ * CELL + 4 + r.nextInt(CELL - 8 - s.length());
        return new Site(x, z, s);
    }

    private void mausoleum(LimitedRegion region, TrenzaloreLayout layout, Site site) {
        TrenzaloreSchematic s = site.schematic();
        List<Integer> heights = new ArrayList<>();
        for (int x = site.x(); x < site.x() + s.width(); x++) {
            for (int z = site.z(); z < site.z() + s.length(); z++) {
                if (layout.isBank(x, z) || layout.isTomb(x, z)) {
                    return;
                }
                int g = TrenzaloreLayout.ground(region, x, z);
                if (TrenzaloreLayout.isVoid(g) || isWet(region.getType(x, g, z))) {
                    return;
                }
                heights.add(g);
            }
        }
        heights.sort(Integer::compareTo);
        int base = heights.get(heights.size() / 2);
        for (int x = 0; x < s.width(); x++) {
            for (int z = 0; z < s.length(); z++) {
                int wx = site.x() + x;
                int wz = site.z() + z;
                // fill any gap under the floor
                for (int y = TrenzaloreLayout.ground(region, wx, wz) + 1; y <= base; y++) {
                    region.setType(wx, y, wz, Material.COARSE_DIRT);
                }
                TrenzaloreLayout.clearAbove(region, wx, base, wz, 20);
                for (int level = 0; level < s.height(); level++) {
                    // the first schematic level replaces the ground block
                    region.setBlockData(wx, base + level, wz, s.blocks()[level][x][z]);
                }
            }
        }
    }

    /**
     * Water, or any kind of ice
     */
    private boolean isWet(Material material) {
        return material == Material.WATER || Tag.ICE.isTagged(material);
    }

    private boolean reserved(long seed, int x1, int z1, int x2, int z2) {
        for (int cx = Math.floorDiv(x1, CELL); cx <= Math.floorDiv(x2, CELL); cx++) {
            for (int cz = Math.floorDiv(z1, CELL); cz <= Math.floorDiv(z2, CELL); cz++) {
                Site s = site(seed, cx, cz);
                if (s != null && x2 >= s.x() - 2 && x1 < s.x() + s.schematic().width() + 2
                        && z2 >= s.z() - 2 && z1 < s.z() + s.schematic().length() + 2) {
                    return true;
                }
            }
        }
        return false;
    }

    // graves
    private void grave(LimitedRegion region, TrenzaloreLayout layout, long seed, Random random, int x, int z) {
        int type = random.nextInt(10); // 0-2 coffin, 3-4 polished, 5-6 cross, 7 double, 8-9 small
        int width = type <= 4 ? 4 : type <= 6 ? 3 : type == 7 ? 2 : 1;
        int length = type <= 4 ? 4 : 3;
        // coffin graves have a pot either side, so the headstone starts one block in
        int left = type <= 4 ? x + 1 : x + random.nextInt(2);
        int minX = type <= 4 ? x : left;
        if (reserved(seed, minX, z, minX + width - 1, z + length - 1)) {
            return;
        }
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int i = minX; i < minX + width; i++) {
            for (int j = z; j < z + length; j++) {
                if (layout.isBank(i, j) || layout.isTomb(i, j)) {
                    return;
                }
                int g = TrenzaloreLayout.ground(region, i, j);
                if (TrenzaloreLayout.isVoid(g) || isWet(region.getType(i, g, j))) {
                    return;
                }
                low = Math.min(low, g);
                high = Math.max(high, g);
            }
        }
        if (high - low > 2) {
            return; // too steep
        }
        int y = (low + high + 1) / 2;
        // level the plot
        for (int i = minX; i < minX + width; i++) {
            for (int j = z; j < z + length; j++) {
                Material top = region.getType(i, TrenzaloreLayout.ground(region, i, j), j);
                for (int k = TrenzaloreLayout.ground(region, i, j) + 1; k <= y; k++) {
                    region.setType(i, k, j, Material.DIRT);
                }
                TrenzaloreLayout.clearAbove(region, i, y, j, 16);
                if (region.getType(i, y, j) == Material.DIRT) {
                    region.setType(i, y, j, top);
                }
            }
        }
        if (type <= 2) {
            coffin(region, left, y, z, WEATHERED[random.nextInt(WEATHERED.length)]);
        } else if (type <= 4) {
            polished(region, random, left, y, z, POLISHED[random.nextInt(POLISHED.length)]);
        } else if (type <= 6) {
            cross(region, random, left, y, z);
        } else if (type == 7) {
            doubleStone(region, random, left, y, z, POLISHED[random.nextInt(POLISHED.length)]);
        } else {
            small(region, random, left, y, z, WEATHERED[random.nextInt(WEATHERED.length)]);
        }
    }

    /**
     * Tall notched headstone with a coffin lid in front
     */
    private void coffin(LimitedRegion region, int x, int y, int z, Stone stone) {
        for (int i = 0; i < 2; i++) {
            // the tall side of each stair points to the middle of the headstone
            BlockFace in = i == 0 ? BlockFace.EAST : BlockFace.WEST;
            region.setType(x + i, y + 1, z, stone.block());
            region.setBlockData(x + i, y + 2, z, stair(stone, in, true));
            region.setBlockData(x + i, y + 3, z, stair(stone, in, false));
        }
        lid(region, x, y, z + 1, 3);
    }

    /**
     * Rounded polished headstone with a name plate, lid and two flower pots
     */
    private void polished(LimitedRegion region, Random random, int x, int y, int z, Stone stone) {
        for (int i = 0; i < 2; i++) {
            region.setType(x + i, y + 1, z, stone.block());
            region.setType(x + i, y + 2, z, stone.block());
            region.setBlockData(x + i, y + 3, z, stair(stone, i == 0 ? BlockFace.EAST : BlockFace.WEST, false));
        }
        sign(region, x, y + 2, z + 1, pick(random, NAMES), pick(random, EPITAPHS));
        sign(region, x + 1, y + 2, z + 1, "R.I.P.", "");
        lid(region, x, y, z + 1, 2);
        pot(region, random, x - 1, y, z + 1);
        pot(region, random, x + 2, y, z + 1);
    }

    private void cross(LimitedRegion region, Random random, int x, int y, int z) {
        Material wall = WALLS[random.nextInt(WALLS.length)];
        region.setBlockData(x + 1, y + 1, z, wall(wall));
        region.setBlockData(x + 1, y + 2, z, wall(wall));
        region.setBlockData(x, y + 3, z, wall(wall, BlockFace.EAST));
        region.setBlockData(x + 1, y + 3, z, wall(wall, BlockFace.EAST, BlockFace.WEST));
        region.setBlockData(x + 2, y + 3, z, wall(wall, BlockFace.WEST));
        region.setBlockData(x + 1, y + 4, z, wall(wall));
        sign(region, x + 1, y + 3, z + 1, pick(random, NAMES), pick(random, EPITAPHS));
        region.setType(x + 1, y, z + 1, Material.GRAVEL);
        pot(region, random, x + 1, y, z + 1);
    }

    /**
     * Low two-wide stone: one side taller than the other
     */
    private void doubleStone(LimitedRegion region, Random random, int x, int y, int z, Stone stone) {
        region.setType(x, y + 1, z, stone.block());
        region.setBlockData(x, y + 2, z, stair(stone, BlockFace.NORTH, false));
        region.setType(x + 1, y + 1, z, stone.block());
        sign(region, x, y + 1, z + 1, pick(random, NAMES), pick(random, EPITAPHS));
        pot(region, random, x + 1, y, z + 1);
        region.setType(x, y, z + 2, Material.GRAVEL);
        region.setType(x + 1, y, z + 2, Material.GRAVEL);
    }

    private void small(LimitedRegion region, Random random, int x, int y, int z, Stone stone) {
        // tall side to the front, so the sign sits flush
        region.setBlockData(x, y + 1, z, stair(stone, BlockFace.SOUTH, false));
        sign(region, x, y + 1, z + 1, pick(random, NAMES), "");
        region.setType(x, y, z + 1, Material.GRAVEL);
        region.setType(x, y, z + 2, Material.GRAVEL);
        if (random.nextBoolean()) {
            pot(region, random, x, y, z + 2);
        }
    }

    // block helpers
    /**
     * Two rows of lecterns sunk into the ground, sloping down and outwards to look like an open lid
     */
    private void lid(LimitedRegion region, int x, int y, int z, int length) {
        for (int i = 0; i < 2; i++) {
            Directional lectern = (Directional) Material.LECTERN.createBlockData();
            // a lectern's low edge is on the side it faces
            lectern.setFacing(i == 0 ? BlockFace.WEST : BlockFace.EAST);
            for (int j = z; j < z + length; j++) {
                region.setBlockData(x + i, y, j, lectern);
                region.setType(x + i, y - 1, j, Material.COARSE_DIRT);
            }
        }
    }

    private BlockData stair(Stone stone, BlockFace facing, boolean upsideDown) {
        Stairs stairs = (Stairs) stone.stairs().createBlockData();
        stairs.setFacing(facing);
        stairs.setHalf(upsideDown ? Stairs.Half.TOP : Stairs.Half.BOTTOM);
        return stairs;
    }

    private BlockData wall(Material material, BlockFace... connections) {
        Wall wall = (Wall) material.createBlockData();
        for (BlockFace face : connections) {
            wall.setHeight(face, Wall.Height.LOW);
        }
        // keep the centre post, even on straight runs
        wall.setUp(true);
        return wall;
    }

    private void sign(LimitedRegion region, int x, int y, int z, String first, String second) {
        Directional data = (Directional) Material.OAK_WALL_SIGN.createBlockData();
        data.setFacing(BlockFace.SOUTH);
        region.setBlockData(x, y, z, data);
        BlockState state = region.getBlockState(x, y, z);
        if (state instanceof Sign sign) {
            sign.getSide(Side.FRONT).line(1, Component.text(first));
            sign.getSide(Side.FRONT).line(2, Component.text(second));
            sign.setWaxed(true);
            sign.update(true, false);
        }
    }

    private void pot(LimitedRegion region, Random random, int x, int y, int z) {
        region.setType(x, y + 1, z, FLOWERS[random.nextInt(FLOWERS.length)]);
    }

    private String pick(Random random, String[] options) {
        return options[random.nextInt(options.length)];
    }

    private record Stone(Material block, Material stairs) {
    }

    private record Site(int x, int z, TrenzaloreSchematic schematic) {
    }
}
