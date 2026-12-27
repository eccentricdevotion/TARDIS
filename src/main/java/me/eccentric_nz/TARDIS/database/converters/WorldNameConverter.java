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

import me.eccentric_nz.TARDIS.TARDIS;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class WorldNameConverter extends AbstractConverter {

    // "name=" followed by anything that isn't a closing brace or comma
    private static final Pattern NAME = Pattern.compile("name=([^},]+)");
    private final String defaultWorld;

    public WorldNameConverter(TARDIS plugin) {
        super(plugin);
        defaultWorld = plugin.getServer().getLevelDirectory().toAbsolutePath().normalize().getFileName().toString();
    }

    public boolean update() {
        Map<String, Integer> counts = transaction("non-keyed world names", (connection) -> {
            Map<String, Integer> changed = new LinkedHashMap<>();
            // world name columns: table, primary key
            String[][] worldTables = {
                    {"area_locations", "area_location_id"}, {"areas", "area_id"}, {"back", "back_id"}, {"chunks", "chunk_id"},
                    {"current", "current_id"}, {"deaths", "uuid"}, {"destinations", "dest_id"}, {"dispersed", "d_id"},
                    {"gardens", "garden_id"}, {"homes", "home_id"}, {"next", "next_id"}, {"plots", "plot_id"},
                    {"previewers", "uuid"}, {"saves", "save_id"}, {"transmats", "transmat_id"}
            };
            for (String[] t : worldTables) {
                changed.put(t[0], rewrite(connection, t[0], t[1], List.of("world"), "", this::key));
            }
            // location strings, "world:x:y:z" becomes "minecraft:world:x:y:z"
            changed.put("controls", rewrite(connection, "controls", "c_id", List.of("location"), " WHERE type IN (2,3,4,5)", this::key));
            changed.put("lamps", rewrite(connection, "lamps", "l_id", List.of("location"), "", this::key));
            changed.put("room_progress", rewrite(connection, "room_progress", "progress_id", List.of("location"), "", this::key));
            changed.put("doors", rewrite(connection, "doors", "door_id", List.of("door_location"), "", this::key));
            changed.put("interactions", rewrite(connection, "interactions", "i_id", List.of("uuid"), " WHERE control = 'CENTRE'", this::key));
            // each column is converted from its own value
            changed.put("tardis", rewrite(connection, "tardis", "tardis_id",
                    List.of("chunk", "creeper", "beacon", "eps", "rail", "renderer", "zero"), "", this::key));
            changed.put("farming", rewrite(connection, "farming", "farm_id",
                    List.of("allay", "apiary", "aquarium", "bamboo", "birdcage", "farm", "geode", "happy", "hutch", "igloo",
                            "iistubil", "lava", "mangrove", "nautilus", "pen", "stable", "stall", "village"), "", this::key));
            changed.put("sensors", rewrite(connection, "sensors", "sensor_id",
                    List.of("charging", "flight", "handbrake", "malfunction", "power"), "", this::key));
            return changed;
        });
        if (counts == null) {
            return false;
        }
        counts.forEach((table, count) -> {
            if (count > 0) {
                message("Converted " + count + " " + table + " world name records to keyed.");
            }
        });
        return true;
    }

    /*
     * Safe to apply more than once, as values that are already keyed are left alone.
     */
    private String key(String value) {
        if (value.isEmpty() || value.startsWith("minecraft:")) {
            return value;
        }
        if (value.startsWith("Location{")) {
            return keyBukkitLocation(value);
        }
        String[] parts = value.toLowerCase(Locale.ROOT).split(":", 2);
        return "minecraft:" + checkDefault(parts[0]) + (parts.length > 1 ? ":" + parts[1] : "");
    }

    private String checkDefault(String w) {
        if (w.equalsIgnoreCase(defaultWorld)) {
            return "overworld";
        } else if (w.equalsIgnoreCase(defaultWorld + "_nether")) {
            return "the_nether";
        } else if (w.equalsIgnoreCase(defaultWorld + "_the_end")) {
            return "the_end";
        }
        return w;
    }

    /*
     * Location{world=CraftWorld{name=TARDIS_TimeVortex},...} becomes Location{world=CraftWorld{key=minecraft:tardis_timevortex},...}
     */
    private String keyBukkitLocation(String location) {
        return NAME.matcher(location).replaceAll((match) -> "key=minecraft:" + checkDefault(match.group(1).toLowerCase(Locale.ROOT)));
    }
}
