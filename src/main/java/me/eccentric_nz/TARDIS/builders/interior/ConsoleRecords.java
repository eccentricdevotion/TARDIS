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
package me.eccentric_nz.TARDIS.builders.interior;

import com.google.gson.Gson;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.ConsoleSize;
import org.bukkit.World;

import java.util.Arrays;
import java.util.HashMap;

/**
 * The database records a new console needs, shared by the builders.
 *
 * @author eccentric_nz
 */
public class ConsoleRecords {

    private final TARDIS plugin;
    private final World world;
    private final int dbID;

    ConsoleRecords(TARDIS plugin, World world, int dbID) {
        this.plugin = plugin;
        this.world = world;
        this.dbID = dbID;
    }

    public String location(double x, int y, double z) {
        return world.getKey().asString() + ":" + x + ":" + y + ":" + z;
    }

    public String location(int x, int y, int z) {
        return world.getKey().asString() + ":" + x + ":" + y + ":" + z;
    }

    public void control(int type, String location) {
        plugin.getQueryFactory().insertSyncControl(dbID, type, location, 0);
    }

    public void door(int x, int y, int z) {
        HashMap<String, Object> setd = new HashMap<>();
        setd.put("tardis_id", dbID);
        setd.put("door_type", 1);
        setd.put("door_location", location(x, y, z));
        setd.put("door_direction", "SOUTH");
        plugin.getQueryFactory().doInsert("doors", setd);
    }

    public void lamp(int x, int y, int z) {
        HashMap<String, Object> setl = new HashMap<>();
        setl.put("tardis_id", dbID);
        setl.put("location", location(x, y, z));
        plugin.getQueryFactory().doInsert("lamps", setl);
    }

    /**
     * Insert the default ARS grid.
     *
     * @param control the material name of the console
     * @param size    the console size
     * @param uuid    the owner, or null for an abandoned TARDIS
     */
    public void ars(String control, ConsoleSize size, String uuid) {
        String[][][] grid = new String[3][9][9];
        for (String[][] level : grid) {
            for (String[] row : level) {
                Arrays.fill(row, "STONE");
            }
        }
        fillSlots(grid, size, control);
        HashMap<String, Object> seta = new HashMap<>();
        seta.put("tardis_id", dbID);
        if (uuid != null) {
            seta.put("uuid", uuid);
        }
        seta.put("json", new Gson().toJson(grid));
        plugin.getQueryFactory().doInsert("ars", seta);
    }

    /**
     * @return whether a console of this size occupies the ARS slot
     */
    public static boolean occupies(ConsoleSize size, int level, int x, int z) {
        // {levels, x width, z width}, starting from slot [1][4][4]
        int[] d = switch (size) {
            case MASSIVE -> new int[]{2, 3, 3};
            case WIDE -> new int[]{1, 3, 3};
            case TALL -> new int[]{2, 2, 2};
            case MEDIUM -> new int[]{1, 2, 2};
            default -> new int[]{1, 1, 1};
        };
        return level >= 1 && level < 1 + d[0] && x >= 4 && x < 4 + d[1] && z >= 4 && z < 4 + d[2];
    }

    public static void fillSlots(String[][][] grid, ConsoleSize size, String value) {
        for (int level = 0; level < grid.length; level++) {
            for (int x = 0; x < grid[level].length; x++) {
                for (int z = 0; z < grid[level][x].length; z++) {
                    if (occupies(size, level, x, z)) {
                        grid[level][x][z] = value;
                    }
                }
            }
        }
    }
}
