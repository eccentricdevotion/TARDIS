package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.util.noise.SimplexNoiseGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * Immutable 2D plan of the library city, built once from the world seed.
 * All coordinates are region-local (0..2047). "g" coordinates are inside the maze grid.
 */
public final class LibraryPlan {

    public static final int SIZE = 2048, MARGIN = 14;
    public static final byte WALL = 0, PATH = 1, ROAD = 2, MEDIAN = 3, SQUARE = 4, OUTSIDE = 5;

    private static final int CELLS = 202, PITCH = 10, THICK = 4; // fine maze: 4 wall + 6 corridor
    private static final int EXTENT = CELLS * PITCH + THICK;
    private static final int NODES = 21; // road junctions, 100 apart
    private static final int SITES = 67; // one tower site per 3x3 cells

    private final byte[] types = new byte[SIZE * SIZE];
    private final int[][] towerBase = new int[SITES][SITES];
    private final int[][] towerFloors = new int[SITES][SITES];
    private final SimplexNoiseGenerator terrain, blend, caveA, caveB;

    public LibraryPlan(long seed) {
        terrain = new SimplexNoiseGenerator(seed);
        blend = new SimplexNoiseGenerator(seed ^ 0x5EEDL);
        caveA = new SimplexNoiseGenerator(seed ^ 0xCA7EL);
        caveB = new SimplexNoiseGenerator(seed ^ 0x7077L);
        SplittableRandom random = new SplittableRandom(seed);
        boolean[][][] fine = maze(CELLS, 0.10, random);
        boolean[][][] roads = maze(NODES, 0.30, random);
        boolean[][] square = squares(random);
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                types[x * SIZE + z] = classify(x - MARGIN, z - MARGIN, fine, roads, square);
            }
        }
        towers(random);
    }

    /**
     * result[0][x][z] = open to the east, result[1][x][z] = open to the south
     */
    private static boolean[][][] maze(int n, double braid, SplittableRandom random) {
        boolean[][][] open = new boolean[2][n][n];
        boolean[] seen = new boolean[n * n];
        int[] stack = new int[n * n];
        int top = 1;
        seen[0] = true;
        while (top > 0) {
            int x = stack[top - 1] / n, z = stack[top - 1] % n;
            List<int[]> next = new ArrayList<>(List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}));
            next.removeIf(d -> x + d[0] < 0 || x + d[0] >= n || z + d[1] < 0 || z + d[1] >= n || seen[(x + d[0]) * n + z + d[1]]);
            if (next.isEmpty()) {
                top--;
                continue;
            }
            int[] d = next.get(random.nextInt(next.size()));
            int nx = x + d[0], nz = z + d[1];
            open[d[0] != 0 ? 0 : 1][Math.min(x, nx)][Math.min(z, nz)] = true;
            seen[nx * n + nz] = true;
            stack[top++] = nx * n + nz;
        }
        for (int x = 0; x < n; x++) {
            for (int z = 0; z < n; z++) {
                if (x < n - 1 && random.nextDouble() < braid) open[0][x][z] = true;
                if (z < n - 1 && random.nextDouble() < braid) open[1][x][z] = true;
            }
        }
        return open;
    }

    private static boolean[][] squares(SplittableRandom random) {
        boolean[][] square = new boolean[CELLS][CELLS];
        for (int i = 0; i < 12; i++) {
            int w = random.nextInt(4, 9), d = random.nextInt(4, 9);
            int x = random.nextInt(CELLS - w), z = random.nextInt(CELLS - d);
            for (int a = x; a < x + w; a++) {
                for (int b = z; b < z + d; b++) square[a][b] = true;
            }
        }
        return square;
    }

    private static byte classify(int gx, int gz, boolean[][][] fine, boolean[][][] roads, boolean[][] square) {
        if (gx < 0 || gz < 0 || gx >= EXTENT || gz >= EXTENT) return OUTSIDE;
        int ux = gx % 100, uz = gz % 100;
        boolean bandX = ux >= 4 && ux < 20; // north-south road
        boolean bandZ = uz >= 4 && uz < 20; // east-west road
        if (bandX && bandZ) return ROAD;
        if (bandX && segment(gz) >= 0 && roads[1][gx / 100][segment(gz)]) {
            return ux >= 10 && ux < 14 && gz % 30 >= 4 ? MEDIAN : ROAD;
        }
        if (bandZ && segment(gx) >= 0 && roads[0][segment(gx)][gz / 100]) {
            return uz >= 10 && uz < 14 && gx % 30 >= 4 ? MEDIAN : ROAD;
        }
        int cx = gx / PITCH, cz = gz / PITCH, lx = gx % PITCH, lz = gz % PITCH;
        if (cx < CELLS && cz < CELLS && square[cx][cz] && lx >= THICK && lz >= THICK) {
            return SQUARE;
        }
        // gates through the outer wall every 100 blocks
        if ((gx < THICK || gx >= EXTENT - THICK) && lz >= THICK && cz % 10 == 5) {
            return PATH;
        }
        if ((gz < THICK || gz >= EXTENT - THICK) && lx >= THICK && cx % 10 == 5) {
            return PATH;
        }
        if (cx == CELLS || cz == CELLS) {
            return WALL;
        }
        if (lx >= THICK && lz >= THICK) {
            return PATH;
        }
        if (lx < THICK && lz >= THICK) {
            return cx > 0 && fine[0][cx - 1][cz] ? PATH : WALL;
        }
        if (lx >= THICK) {
            return cz > 0 && fine[1][cx][cz - 1] ? PATH : WALL;
        }
        return WALL; // corner pillar
    }

    /**
     * index of the road segment between two junctions, or -1
     */
    private static int segment(int g) {
        int s = Math.floorDiv(g - 20, 100);
        return s >= 0 && s < NODES - 1 ? s : -1;
    }

    private void towers(SplittableRandom random) {
        int[][] downtown = {
                {random.nextInt(SITES), random.nextInt(SITES)},
                {random.nextInt(SITES), random.nextInt(SITES)},
                {random.nextInt(SITES), random.nextInt(SITES)}
        };
        for (int i = 0; i < SITES; i++) {
            for (int j = 0; j < SITES; j++) {
                if (random.nextDouble() > 0.6) {
                    continue;
                }
                int startX = MARGIN + i * 30, startZ = MARGIN + j * 30, ground = 0;
                boolean clear = true;
                for (int x = startX; x < startX + 14; x++) {
                    for (int z = startZ; z < startZ + 14; z++) {
                        byte type = type(x, z);
                        clear &= type == WALL || type == PATH;
                        ground = Math.max(ground, height(x, z));
                    }
                }
                if (!clear) {
                    continue;
                }
                double nearest = Double.MAX_VALUE;
                for (int[] p : downtown) nearest = Math.min(nearest, Math.hypot(i - p[0], j - p[1]));
                towerBase[i][j] = ground + 7;
                towerFloors[i][j] = random.nextInt(2, 5) + (int) Math.max(0, 4 - nearest / 4);
            }
        }
    }

    public byte type(int x, int z) {
        return x < 0 || z < 0 || x >= SIZE || z >= SIZE ? OUTSIDE : types[x * SIZE + z];
    }

    /**
     * ground level: gentle rolling plains
     */
    public int height(int x, int z) {
        return 70 + (int) Math.round(6 * terrain.noise(x / 220.0, z / 220.0) + 1.5 * terrain.noise(x / 60.0, z / 60.0));
    }

    /**
     * the tower covering this column, or null. {localX, localZ, baseY, floors}
     */
    public int[] tower(int x, int z) {
        int gx = x - MARGIN, gz = z - MARGIN;
        if (gx < 0 || gz < 0) {
            return null;
        }
        int i = gx / 30, j = gz / 30;
        if (i >= SITES || j >= SITES || gx % 30 >= 14 || gz % 30 >= 14 || towerFloors[i][j] == 0) {
            return null;
        }
        return new int[]{gx % 30, gz % 30, towerBase[i][j], towerFloors[i][j]};
    }

    /**
     * open caverns where the first noise is high, winding tunnels where both are near zero
     */
    public boolean cave(int x, int y, int z) {
        double a = caveA.noise(x / 48.0, y / 32.0, z / 48.0);
        if (a > 0.65) {
            return true;
        }
        double b = caveB.noise(x / 48.0, y / 32.0, z / 48.0);
        return a * a + b * b < 0.01;
    }

    public double blend(int x, int y, int z) {
        return blend.noise(x / 180.0, y / 60.0, z / 180.0);
    }
}
