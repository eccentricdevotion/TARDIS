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
package me.eccentric_nz.TARDIS.database.converters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.eccentric_nz.TARDIS.TARDIS;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class WallConverter extends AbstractConverter {

    private static final java.util.List<String> WALLS = java.util.List.of("cobblestone_wall", "mossy_cobblestone_wall", "stone_brick_wall",
            "mossy_stone_brick_wall", "andesite_wall", "diorite_wall", "granite_wall", "sandstone_wall", "red_sandstone_wall",
            "brick_wall", "prismarine_wall", "nether_brick_wall", "red_nether_brick_wall", "end_stone_brick_wall");

    public WallConverter(TARDIS plugin) {
        super(plugin);
    }

    public void processArchives() {
        Integer count = transaction("archive wall data", (connection) -> {
            int i = 0;
            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement("UPDATE " + prefix + "archive SET data = ? WHERE archive_id = ?");
                 ResultSet rs = statement.executeQuery("SELECT archive_id, data FROM " + prefix + "archive")) {
                while (rs.next()) {
                    JsonObject json = JsonParser.parseString(rs.getString("data")).getAsJsonObject();
                    if (fixArchive(json)) {
                        ps.setString(1, json.toString());
                        ps.setInt(2, rs.getInt("archive_id"));
                        ps.addBatch();
                        i++;
                    }
                }
                ps.executeBatch();
            }
            return i;
        });
        if (count == null) {
            return;
        }
        if (count > 0) {
            message("Converted " + count + " archive wall block data records");
        }
        plugin.getConfig().set("conversions.archive_wall_data", true);
        plugin.saveConfig();
    }

    private boolean fixArchive(JsonObject json) {
        boolean changed = false;
        for (JsonElement level : json.getAsJsonArray("input")) {
            for (JsonElement row : (JsonArray) level) {
                for (JsonElement cell : (JsonArray) row) {
                    JsonObject block = cell.getAsJsonObject();
                    String data = block.get("data").getAsString();
                    String fixed = fixWallData(data);
                    if (!fixed.equals(data)) {
                        block.addProperty("data", fixed);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    /*
     * minecraft:cobblestone_wall[east=true,north=false,...] becomes minecraft:cobblestone_wall[east=low,north=none,...]
     */
    private String fixWallData(String data) {
        if (WALLS.stream().noneMatch(data::contains)) {
            return data;
        }
        for (String side : List.of("east", "north", "south", "west")) {
            data = data.replace(side + "=false", side + "=none").replace(side + "=true", side + "=low");
        }
        return data;
    }
}
