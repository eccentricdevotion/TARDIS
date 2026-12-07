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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.schematic.SchematicGZip;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.RidgeMath;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;

import java.io.InputStream;
import java.util.Random;

public class KarnSpaceWreckPopulator extends BlockPopulator {

    private final TARDIS plugin;
    // 1 ship per 256x256 block region (16x16 chunks)
    private static final int REGION_SIZE = 256;
    // keep a margin from region edges so ships never overlap neighboring regions
    private static final int REGION_MARGIN = 48;
    // schematic holder
    private final ShipSchematic ship;
    // loot table
    LootTable lootTable;

    public KarnSpaceWreckPopulator(TARDIS plugin) {
        this.plugin = plugin;
        BlockData[][][] blocks = loadShip();
        this.ship = new ShipSchematic(blocks);
        NamespacedKey key = new NamespacedKey("tardis", "dalekanium");
        lootTable = plugin.getServer().getLootTable(key);
    }

    private BlockData[][][] loadShip() {
        String path = "schematics/dalek_ship.tschm";
        // get inputStream
        InputStream stream = plugin.getResource(path);
        if (stream != null) {
            // get JSON
            JsonObject obj = SchematicGZip.unzip(stream);
            // get dimensions
            JsonObject dimensions = obj.get("dimensions").getAsJsonObject();
            int h = dimensions.get("height").getAsInt() - 1;
            int w = dimensions.get("width").getAsInt();
            int d = dimensions.get("length").getAsInt() - 1;
            BlockData[][][] data = new BlockData[h][w][d];
            // get input array
            JsonArray arr = obj.get("input").getAsJsonArray();
            for (int y = 0; y < h; y++) {
                JsonArray floor = arr.get(y).getAsJsonArray();
                for (int x = 0; x < w; x++) {
                    JsonArray r = floor.get(x).getAsJsonArray();
                    for (int z = 0; z < d; z++) {
                        JsonObject c = r.get(z).getAsJsonObject();
                        data[y][x][z] = plugin.getServer().createBlockData(c.get("data").getAsString());
                    }
                }
            }
            return data;
        }
        return null;
    }

    public record ShipSchematic(BlockData[][][] blocks) {
        public int sizeY() {
            return blocks.length;
        }

        public int sizeX() {
            return blocks[0].length;
        }

        public int sizeZ() {
            return blocks[0][0].length;
        }
    }

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion region) {
        if (ship == null) {
            return;
        }
        int chunkMinX = chunkX << 4;
        int chunkMinZ = chunkZ << 4;
        int chunkMaxX = chunkMinX + 15;
        int chunkMaxZ = chunkMinZ + 15;
        // check the grid region this chunk belongs to (and neighbors in case a ship spans a region edge)
        int regX = Math.floorDiv(chunkMinX, REGION_SIZE);
        int regZ = Math.floorDiv(chunkMinZ, REGION_SIZE);
        for (int rx = regX - 1; rx <= regX + 1; rx++) {
            for (int rz = regZ - 1; rz <= regZ + 1; rz++) {
                tryPasteRegionSlice(worldInfo, region, rx, rz, chunkMinX, chunkMinZ, chunkMaxX, chunkMaxZ);
            }
        }
    }

    private void tryPasteRegionSlice(WorldInfo worldInfo, LimitedRegion region, int rx, int rz, int chunkMinX, int chunkMinZ, int chunkMaxX, int chunkMaxZ) {
        long regionSeed = worldInfo.getSeed() ^ (rx * 341873128712L) ^ (rz * 132897987541L);
        Random regRand = new Random(regionSeed);
        // 55% chance for a region to contain a crash site
        if (regRand.nextDouble() > 0.55) {
            return;
        }
        boolean submerge = regRand.nextBoolean();
        int originX = (rx * REGION_SIZE) + REGION_MARGIN + regRand.nextInt(REGION_SIZE - REGION_MARGIN * 2);
        int originZ = (rz * REGION_SIZE) + REGION_MARGIN + regRand.nextInt(REGION_SIZE - REGION_MARGIN * 2);
        // if this is a ridge-embedded ship, search the region mathematically to snap onto a real ridge
        if (!submerge) {
            int[] ridgeSpot = findRidgeSpotInRegion(worldInfo.getSeed(), rx, rz, regRand);
            if (ridgeSpot == null) {
                return; // no tall ridge exists in this region
            }
            // offset the saucer slightly off the ridge spine so half of it juts out dramatically
            double angle = regRand.nextDouble() * Math.PI * 2;
            int offset = (int) (Math.min(ship.sizeX(), ship.sizeZ()) * 0.35);
            int centerX = ridgeSpot[0] + (int) (Math.cos(angle) * offset);
            int centerZ = ridgeSpot[1] + (int) (Math.sin(angle) * offset);
            originX = centerX - (ship.sizeX() / 2);
            originZ = centerZ - (ship.sizeZ() / 2);
        }
        int shipMaxX = originX + ship.sizeX() - 1;
        int shipMaxZ = originZ + ship.sizeZ() - 1;
        // fast bounding-box check
        if (chunkMaxX < originX || chunkMinX > shipMaxX || chunkMaxZ < originZ || chunkMinZ > shipMaxZ) {
            return;
        }
        int centerX = originX + (ship.sizeX() / 2);
        int centerZ = originZ + (ship.sizeZ() / 2);
        int anchorY = resolveAnchorY(worldInfo.getSeed(), region, ship, centerX, centerZ, chunkMinX, chunkMinZ, submerge);
        if (anchorY == -1) {
            return;
        }
        int startX = Math.max(chunkMinX, originX);
        int endX = Math.min(chunkMaxX, shipMaxX);
        int startZ = Math.max(chunkMinZ, originZ);
        int endZ = Math.min(chunkMaxZ, shipMaxZ);
        plugin.debug("dalek ship (" + (submerge ? "vertical" : "ridge") + ") at: " + startX + ", " + startZ);
        for (int worldX = startX; worldX <= endX; worldX++) {
            int localX = worldX - originX;
            for (int worldZ = startZ; worldZ <= endZ; worldZ++) {
                int localZ = worldZ - originZ;
                for (int localY = 0; localY < ship.sizeY(); localY++) {
                    int worldY = anchorY + localY;
                    if (worldY <= worldInfo.getMinHeight() || worldY >= worldInfo.getMaxHeight()) continue;
                    BlockData data = ship.blocks()[localY][localX][localZ];
                    if (data == null || data.getMaterial() == Material.SPONGE) {
                        continue;
                    }
                    region.setBlockData(worldX, worldY, worldZ, data);
                    if (lootTable != null && region.getBlockState(worldX, worldY, worldZ) instanceof Lootable lootable) {
                        lootable.setLootTable(lootTable);
                        ((BlockState) lootable).update(true, false);
                    }
                }
            }
        }
    }

    private int resolveAnchorY(long seed, LimitedRegion region, ShipSchematic ship, int centerX, int centerZ, int chunkMinX, int chunkMinZ, boolean submerge) {
        int ridgeHeight = RidgeMath.getRidgeHeightAt(seed, centerX, centerZ);
        if (submerge) {
            if (ridgeHeight > 4) {
                return -1;
            }
            return 66 - (int) (ship.sizeY() * 0.35);
        }
        // ridge ship
        if (ridgeHeight < 16) {
            return -1;
        }
        // check if (centerX, centerZ) is within LimitedRegion's safe ±16 block buffer
        boolean inSafeBuffer = centerX >= chunkMinX - 16 && centerX <= chunkMinX + 31 && centerZ >= chunkMinZ - 16 && centerZ <= chunkMinZ + 31;
        if (inSafeBuffer) {
            // scan actual top solid block placed by Vanilla + RidgePopulator
            int actualTopY = region.getWorld().getMaxHeight() - 1;
            while (actualTopY > 0 && !region.getType(centerX, actualTopY, centerZ).isSolid()) {
                actualTopY--;
            }
            // if actualTopY is low (e.g., RidgePopulator skipped it because of water/river), ABORT!
            // a real 16+ block ridge on Y>=62 ground will ALWAYS reach at least Y = 78.
            if (actualTopY < 78) {
                return -1;
            }
            return actualTopY - (ship.sizeY() / 2) - 4;
        }
        // fallback only if ship is wider than 32 blocks and this chunk is on the far edge
        int ridgeTopY = 66 + ridgeHeight;
        return ridgeTopY - (ship.sizeY() / 2) - 4;
    }


    /**
     * Deterministically samples candidate points in the region to locate a tall ridge spine.
     * Pure math (no chunk/block access), so every chunk gets the exact same result in ~0.01ms.
     */
    private int[] findRidgeSpotInRegion(long seed, int rx, int rz, Random regRand) {
        int minX = (rx * REGION_SIZE) + REGION_MARGIN;
        int minZ = (rz * REGION_SIZE) + REGION_MARGIN;
        int span = REGION_SIZE - (REGION_MARGIN * 2);

        // Try up to 60 deterministic spots in this region to find a ridge >= 16 blocks tall
        for (int attempt = 0; attempt < 60; attempt++) {
            int testX = minX + regRand.nextInt(span);
            int testZ = minZ + regRand.nextInt(span);

            if (RidgeMath.getRidgeHeightAt(seed, testX, testZ) >= 16) {
                return new int[]{testX, testZ};
            }
        }
        return null;
    }
}

