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
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.io.InputStream;
import java.util.Random;

public class KarnSpaceWreckPopulator extends BlockPopulator {

    private final TARDIS plugin;
    // 1 ship per 256x256 block region (16x16 chunks)
    private static final int REGION_SIZE = 256;
    // keep a margin from region edges so ships never overlap neighboring regions
    private static final int REGION_MARGIN = 48;

    //    private final List<ShipSchematic> schematics;
    private final ShipSchematic ship;

//    public CrashSitePopulator(List<ShipSchematic> schematics) {
//        this.schematics = schematics;
//    }

    public KarnSpaceWreckPopulator(TARDIS plugin) {
        this.plugin = plugin;
        BlockData[][][] blocks = loadShip();
        this.ship = new ShipSchematic(blocks, CrashType.SUBMERGED_VERTICAL);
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

    public enum CrashType {
        SUBMERGED_VERTICAL, // buried in sand, sticking out vertically
        EMBEDDED_RIDGE      // sticking horizontally out of a ridge
    }

    public record ShipSchematic(BlockData[][][] blocks, CrashType type) {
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
        // random number generator for this specific 256x256 region
        long regionSeed = worldInfo.getSeed() ^ (rx * 341873128712L) ^ (rz * 132897987541L);
        Random regRand = new Random(regionSeed);
        // 40% chance for a region to contain a crash site
        if (regRand.nextDouble() > 0.40) {
            return;
        }
//        ShipSchematic ship = schematics.get(regRand.nextInt(schematics.size()));
        // pick an origin point inside the safe margin of this region
        int originX = (rx * REGION_SIZE) + REGION_MARGIN + regRand.nextInt(REGION_SIZE - REGION_MARGIN * 2);
        int originZ = (rz * REGION_SIZE) + REGION_MARGIN + regRand.nextInt(REGION_SIZE - REGION_MARGIN * 2);
        // bounding box of the ship in world coordinates
        int shipMaxX = originX + ship.sizeX() - 1;
        int shipMaxZ = originZ + ship.sizeZ() - 1;
        // fast bounding-box check: If this chunk doesn't intersect the ship, exit immediately!
        if (chunkMaxX < originX || chunkMinX > shipMaxX || chunkMaxZ < originZ || chunkMinZ > shipMaxZ) {
            return;
        }
        // determine anchor Y coordinate
        // Note: To keep Y identical across all chunks the ship touches, calculate Y at the ship's center
        // using a deterministic height estimate or sample within the LimitedRegion if within ±16 blocks.
        int centerX = originX + (ship.sizeX() / 2);
        int centerZ = originZ + (ship.sizeZ() / 2);
        // only paste if the ship's center is within LimitedRegion's safe 16-block buffer,
        // OR use a fixed/deterministic base Y so distant chunks agree on exact height.
        int anchorY = resolveAnchorY(region, ship, centerX, centerZ, chunkMinX, chunkMinZ, worldInfo.getMaxHeight());
        if (anchorY == -1) {
            // invalid terrain (e.g., underwater or no ridge found)
            return;
        }
        // paste ONLY the X/Z slice that belongs to this 16x16 chunk
        int startX = Math.max(chunkMinX, originX);
        int endX = Math.min(chunkMaxX, shipMaxX);
        int startZ = Math.max(chunkMinZ, originZ);
        int endZ = Math.min(chunkMaxZ, shipMaxZ);
        for (int worldX = startX; worldX <= endX; worldX++) {
            int localX = worldX - originX;
            for (int worldZ = startZ; worldZ <= endZ; worldZ++) {
                int localZ = worldZ - originZ;
                for (int localY = 0; localY < ship.sizeY(); localY++) {
                    int worldY = anchorY + localY;
                    if (worldY <= worldInfo.getMinHeight() || worldY >= worldInfo.getMaxHeight()) continue;
                    BlockData data = ship.blocks()[localY][localX][localZ];
//                    if (data == null || data.getMaterial().isAir()) {
                    if (data == null) {
                        continue;
                    }
                    // Optional: Use STRUCTURE_VOID in your schematics to represent "do not overwrite terrain"
                    if (data.getMaterial() == Material.STRUCTURE_VOID) {
                        continue;
                    }
                    region.setBlockData(worldX, worldY, worldZ, data);
                }
            }
        }
    }

    private int resolveAnchorY(LimitedRegion region, ShipSchematic ship, int centerX, int centerZ, int chunkMinX, int chunkMinZ, int maxY) {
        // ensure centerX/centerZ is inside LimitedRegion's safe buffer (chunk ± 16 blocks)
        if (centerX < chunkMinX - 16 || centerX > chunkMinX + 31 || centerZ < chunkMinZ - 16 || centerZ > chunkMinZ + 31) {
            // for ships larger than 32x32, compute a deterministic Y from your height/ridge noise
            // instead of reading blocks outside the LimitedRegion buffer.
            return 72;
        }
        int surfaceY = maxY - 1;
        while (surfaceY > 0 && !region.getType(centerX, surfaceY, centerZ).isSolid()) {
            surfaceY--;
        }
        if (surfaceY < 62) {
            // don't spawn underwater
            return -1;
        }
        if (ship.type() == CrashType.SUBMERGED_VERTICAL) {
            // bury the bottom 35% of the ship into the sand
            return surfaceY - (int) (ship.sizeY() * 0.35);
        } else {
            // EMBEDDED_RIDGE: require elevated ridge terrain (e.g. y > 82) so it sticks out of a cliff
            if (surfaceY < 82) {
                return -1;
            }
            // embed mid-way up the ridge wall
            return surfaceY - (ship.sizeY() / 2) - 4;
        }
    }
}

