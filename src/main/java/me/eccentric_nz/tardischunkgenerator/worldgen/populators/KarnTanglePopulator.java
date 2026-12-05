/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.type.CopperBulb;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KarnTanglePopulator extends BlockPopulator {

    private static final int MAX_HEIGHT = 6;
    private static final int RADIUS = 1; // 3x3 footprint
    private static final int[][] DIRS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion region) {
        // 15% spawn chance per chunk
        if (random.nextDouble() > 0.15) {
            return;
        }
        // pick a center inside the chunk with a 1-block margin
        int worldX = (chunkX << 4) + 1 + random.nextInt(14);
        int worldZ = (chunkZ << 4) + 1 + random.nextInt(14);
        // get the y coordinate
        int surfaceY = findSurfaceY(region, worldX, worldZ, worldInfo.getMinHeight(), worldInfo.getMaxHeight());
        if (surfaceY == Integer.MIN_VALUE || surfaceY + MAX_HEIGHT >= worldInfo.getMaxHeight()) {
            return;
        }
        // only spawn if the surface block directly underneath is Red Sand
        if (region.getType(worldX, surfaceY, worldZ) != Material.RED_SAND) {
            return;
        }
        generateTangle(region, random, worldX, surfaceY + 1, worldZ);
    }

    private int findSurfaceY(LimitedRegion region, int x, int z, int minY, int maxY) {
        for (int y = maxY - 1; y >= minY; y--) {
            Material type = region.getType(x, y, z);
            if (type.isSolid() && !type.isAir()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private void generateTangle(LimitedRegion region, Random random, int baseX, int baseY, int baseZ) {
        // [x: 0..2][y: 0..5][z: 0..2]
        boolean[][][] grid = new boolean[3][MAX_HEIGHT][3];
        List<int[]> placedCoords = new ArrayList<>();
        growFractalBranch(grid, placedCoords, random, 0, 0, 0, random.nextInt(4), 3);
        if (placedCoords.isEmpty()) {
            return;
        }
        Material bars = getBars(random);
        // choose which node becomes the lit Copper Bulb
        List<int[]> midNodes = placedCoords.stream()
                .filter(p -> p[1] >= 1 && p[1] <= MAX_HEIGHT - 2)
                .toList();
        int[] bulbPos = midNodes.isEmpty()
                ? placedCoords.get(random.nextInt(placedCoords.size()))
                : midNodes.get(random.nextInt(midNodes.size()));
        // place all bars and the bulb in a single pass with pre-calculated MultipleFacing states
        for (int[] pos : placedCoords) {
            int lx = pos[0];
            int ly = pos[1];
            int lz = pos[2];
            int wx = baseX + lx;
            int wy = baseY + ly;
            int wz = baseZ + lz;
            if (!region.isInRegion(wx, wy, wz)) {
                continue;
            }
            // check if the block being replaced is water before overwriting it
            Material existingType = region.getType(wx, wy, wz);
            boolean isSubmerged = (existingType == Material.WATER);
            // place the lit Copper Bulb at the chosen coordinate
            if (lx == bulbPos[0] && ly == bulbPos[1] && lz == bulbPos[2]) {
                CopperBulb bulbData = (CopperBulb) getBulb(bars).createBlockData();
                bulbData.setLit(true);
                region.setBlockData(wx, wy, wz, bulbData);
                continue;
            }
            // build Copper Bars BlockData with connections resolved directly from the local grid & world
            MultipleFacing barData = (MultipleFacing) bars.createBlockData();
            barData.setFace(BlockFace.NORTH, isConnected(grid, region, lx, ly, lz - 1, wx, wy, wz - 1, bars));
            barData.setFace(BlockFace.SOUTH, isConnected(grid, region, lx, ly, lz + 1, wx, wy, wz + 1, bars));
            barData.setFace(BlockFace.WEST, isConnected(grid, region, lx - 1, ly, lz, wx - 1, wy, wz, bars));
            barData.setFace(BlockFace.EAST, isConnected(grid, region, lx + 1, ly, lz, wx + 1, wy, wz, bars));
            // set waterlogged if in water
            if (barData instanceof Waterlogged waterlogged) {
                waterlogged.setWaterlogged(isSubmerged);
            }
            region.setBlockData(wx, wy, wz, barData);
        }
    }

    /**
     * Checks if a neighboring coordinate has another tangle node (bar or bulb) or a solid world block.
     */
    private boolean isConnected(boolean[][][] grid, LimitedRegion region, int nlx, int nly, int nlz, int nwx, int nwy, int nwz, Material bars) {
        // check if occupied by another part of this tangle (bars or the copper bulb)
        if (Math.abs(nlx) <= RADIUS && nly >= 0 && nly < MAX_HEIGHT && Math.abs(nlz) <= RADIUS) {
            if (grid[nlx + 1][nly][nlz + 1]) {
                return true;
            }
        }
        // also connect to adjacent solid terrain blocks (like red sandstone cliffs)
        if (region.isInRegion(nwx, nwy, nwz)) {
            Material neighbor = region.getType(nwx, nwy, nwz);
            return neighbor == bars || neighbor.isOccluding();
        }
        return false;
    }

    private void growFractalBranch(boolean[][][] grid, List<int[]> placed, Random random, int x, int y, int z, int dirIndex, int depth) {
        if (depth <= 0 || y >= MAX_HEIGHT || Math.abs(x) > RADIUS || Math.abs(z) > RADIUS) {
            return;
        }
        if (!grid[x + 1][y][z + 1]) {
            grid[x + 1][y][z + 1] = true;
            placed.add(new int[]{x, y, z});
        }
        int twist = random.nextBoolean() ? 1 : 3;
        int nextDir = (dirIndex + twist) % 4;
        int nx = x + DIRS[nextDir][0];
        int nz = z + DIRS[nextDir][1];
        if (Math.abs(nx) <= RADIUS && Math.abs(nz) <= RADIUS) {
            if (!grid[nx + 1][y][nz + 1]) {
                grid[nx + 1][y][nz + 1] = true;
                placed.add(new int[]{nx, y, nz});
            }
            growFractalBranch(grid, placed, random, nx, y + 1, nz, nextDir, depth);
        } else {
            growFractalBranch(grid, placed, random, x, y + 1, z, (dirIndex + 2) % 4, depth);
        }
        if (random.nextDouble() < 0.65 && y + 1 < MAX_HEIGHT) {
            int branchDir = (dirIndex + 2) % 4;
            int bx = Math.clamp(x + DIRS[branchDir][0], -RADIUS, RADIUS);
            int bz = Math.clamp(z + DIRS[branchDir][1], -RADIUS, RADIUS);
            growFractalBranch(grid, placed, random, bx, y + 1, bz, branchDir, depth - 1);
        }
    }

    private Material getBars(Random random) {
        return switch (random.nextInt(4)) {
            case 0 -> Material.WAXED_COPPER_BARS;
            case 1 -> Material.WAXED_OXIDIZED_COPPER_BARS;
            case 2 -> Material.WAXED_WEATHERED_COPPER_BARS;
            default -> Material.WAXED_EXPOSED_COPPER_BARS;
        };
    }

    private static Material getBulb(Material bars) {
        return Material.valueOf(bars.toString().replace("BARS", "BULB"));
    }
}

