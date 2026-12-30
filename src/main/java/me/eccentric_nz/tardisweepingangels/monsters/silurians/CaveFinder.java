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
package me.eccentric_nz.tardisweepingangels.monsters.silurians;

import me.eccentric_nz.TARDIS.travel.Check;
import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CaveFinder {

    private static final List<BlockFace> directions = new ArrayList<>(List.of(BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH));

    public static Location searchSpawnPoint(Location playerLocation, boolean checkSlimeChunk) {
        World w = playerLocation.getWorld();
        int sx = playerLocation.getBlockX();
        int sy = playerLocation.getBlockY();
        int sz = playerLocation.getBlockZ();
        if (worldCheck(w)) {
            int plusx = sx + 24;
            int plusz = sz + 24;
            int minusx = sx - 24;
            int minusz = sz - 24;
            int step = 4;
            // search in a random direction
            Collections.shuffle(directions);
            for (int i = 0; i < 4; i++) {
                switch (directions.get(i)) {
                    case EAST -> {
                        for (int east = plusx; east > sx; east -= step) {
                            Check chk = isThereRoom(w, east, sz, sy, checkSlimeChunk);
                            if (chk.isSafe()) {
                                return new Location(w, east, chk.getY(), sz);
                            }
                        }
                    }
                    case SOUTH -> {
                        for (int south = plusz; south > sz; south -= step) {
                            Check chk = isThereRoom(w, sx, south, sy, checkSlimeChunk);
                            if (chk.isSafe()) {
                                return new Location(w, sx, chk.getY(), south);
                            }
                        }
                    }
                    case WEST -> {
                        for (int west = minusx; west < sx; west += step) {
                            Check chk = isThereRoom(w, west, sz, sy, checkSlimeChunk);
                            if (chk.isSafe()) {
                                return new Location(w, west, chk.getY(), sz);
                            }
                        }
                    }
                    default -> { // NORTH
                        for (int north = minusz; north < sz; north += step) {
                            Check chk = isThereRoom(w, sx, north, sy, checkSlimeChunk);
                            if (chk.isSafe()) {
                                return new Location(w, sx, chk.getY(), north);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public static int getLowestAirBlock(World world, int x, int y, int z) {
        while (world.getBlockAt(x, y, z).getRelative(BlockFace.DOWN).getType().isAir() && y > world.getMinHeight() + 7) {
            y--;
        }
        return y;
    }

    public static boolean worldCheck(World world) {
        if (world.getGenerator() != null && !world.getGenerator().shouldGenerateCaves()) {
            // caves not generated
            return false;
        }
        Location spawn = world.getSpawnLocation();
        int y = world.getHighestBlockYAt(spawn);
        if (y < world.getMinHeight() + 15) {
            // possibly a flat world
            return false;
        } else if (world.getBlockAt(spawn.getBlockX(), world.getMinHeight(), spawn.getBlockZ()).getType().isAir()) {
            // possibly a void world
            return false;
        } else {
            // move 20 blocks north
            spawn.setZ(spawn.getBlockZ() - 100);
            int ny = world.getHighestBlockYAt(spawn);
            spawn.setX(spawn.getBlockX() + 100);
            int ey = world.getHighestBlockYAt(spawn);
            spawn.setZ(spawn.getBlockZ() + 100);
            int sy = world.getHighestBlockYAt(spawn);
            // possibly a flat world too
            return (y != ny || y != ey || y != sy);
        }
    }

    private static Check isThereRoom(World w, int x, int z, int sy, boolean checkSlimeChunk) {
        Check ret = new Check();
        ret.setSafe(false);
        for (int y = sy + 8; y > sy - 8; y--) {
            if (w.getBlockAt(x, y, z).getType().isAir()) {
                int yy = getLowestAirBlock(w, x, y, z);
                // check there is enough height for the Silurian
                if (yy <= y - 2 && Tag.BASE_STONE_OVERWORLD.isTagged(w.getBlockAt(x - 1, yy - 1, z - 1).getType())) {
                    // check there is room for the Silurian
                    if (w.getBlockAt(x - 1, yy, z - 1).getType().isAir()
                            && w.getBlockAt(x - 1, yy, z).getType().isAir()
                            && w.getBlockAt(x - 1, yy, z + 1).getType().isAir()
                            && w.getBlockAt(x, yy, z - 1).getType().isAir()
                            && w.getBlockAt(x, yy, z + 1).getType().isAir()
                            && w.getBlockAt(x + 1, yy, z - 1).getType().isAir()
                            && w.getBlockAt(x + 1, yy, z).getType().isAir()
                            && w.getBlockAt(x + 1, yy, z + 1).getType().isAir()) {
                        ret.setSafe(!checkSlimeChunk || w.getBlockAt(x, yy, z).getChunk().isSlimeChunk());
                        ret.setY(yy);
                    }
                }
            }
        }
        return ret;
    }
}
