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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.schematic.SchematicGZip;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A schematic that has been read and parsed, ready to be placed. Cells are indexed [level][row][column].
 *
 * @param cells the parsed blocks
 * @param json  the whole schematic, for entities (may be empty for generated interiors)
 * @author eccentric_nz
 */
public record SchematicBlocks(Cell[][][] cells, JsonObject json) {

    public record Cell(BlockData data, JsonObject json) {
    }

    public int height() {
        return cells.length;
    }

    public int width() {
        return cells[0].length;
    }

    public int length() {
        return cells[0][0].length;
    }

    /**
     * Reads a schematic. Does file I/O, so call it off the main thread. Must not touch the world.
     */
    public static SchematicBlocks read(TARDIS plugin, Schematic schematic) {
        JsonObject obj = SchematicGZip.getObject(plugin, "consoles", schematic.getPermission(), schematic.isCustom());
        return obj == null ? null : parse(plugin, obj);
    }

    /**
     * Parses schematic JSON, such as an archived console. Safe to call off the main thread.
     */
    public static SchematicBlocks parse(TARDIS plugin, JsonObject obj) {
        JsonObject dimensions = obj.getAsJsonObject("dimensions");
        int h = dimensions.get("height").getAsInt();
        int w = dimensions.get("width").getAsInt();
        int l = dimensions.get("length").getAsInt();
        JsonArray input = obj.getAsJsonArray("input");
        // a schematic has few distinct block states, so only parse each one once
        Map<String, BlockData> palette = new HashMap<>();
        Cell[][][] cells = new Cell[h][w][l];
        for (int y = 0; y < h; y++) {
            JsonArray level = input.get(y).getAsJsonArray();
            for (int x = 0; x < w; x++) {
                JsonArray row = level.get(x).getAsJsonArray();
                for (int z = 0; z < l; z++) {
                    JsonObject c = row.get(z).getAsJsonObject();
                    BlockData data = palette.computeIfAbsent(c.get("data").getAsString(), (s) -> blockData(plugin, s));
                    cells[y][x][z] = new Cell(data, c);
                }
            }
        }
        return new SchematicBlocks(cells, obj);
    }

    private static BlockData blockData(TARDIS plugin, String state) {
        try {
            return plugin.getServer().createBlockData(state);
        } catch (IllegalArgumentException e) {
            // old archived consoles can have legacy wall block states, so fall back to the bare material
            String name = state.split("\\[")[0].split(":")[1].toUpperCase(Locale.ROOT);
            return plugin.getServer().createBlockData(Material.valueOf(name));
        }
    }

    /**
     * Wraps a generated block array, such as a Fade interior.
     */
    static SchematicBlocks of(BlockData[][][] blocks) {
        Cell[][][] cells = new Cell[blocks.length][blocks[0].length][blocks[0][0].length];
        for (int y = 0; y < blocks.length; y++) {
            for (int x = 0; x < blocks[y].length; x++) {
                for (int z = 0; z < blocks[y][x].length; z++) {
                    cells[y][x][z] = new Cell(blocks[y][x][z], null);
                }
            }
        }
        return new SchematicBlocks(cells, new JsonObject());
    }
}
