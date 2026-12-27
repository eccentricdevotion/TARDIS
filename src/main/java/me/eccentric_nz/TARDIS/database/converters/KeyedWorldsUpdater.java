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

public class KeyedWorldsUpdater extends AbstractConverter {

    // "name=" followed by anything that isn't a closing brace or comma
    private static final Pattern NAME = Pattern.compile("name=([^},]+)");
    private final String defaultWorld;

    public KeyedWorldsUpdater(TARDIS plugin) {
        super(plugin);
        defaultWorld = plugin.getServer().getLevelDirectory().toAbsolutePath().normalize().getFileName().toString();
    }

    public boolean setKeys() {
        List<SQLTable> tables = List.of(
                new SQLTable("artron_powered", "a_id"), new SQLTable("bind", "bind_id"), new SQLTable("blocks", "b_id"),
                new SQLTable("camera", "c_id"), new SQLTable("controls", "c_id"), new SQLTable("flight", "f_id"),
                new SQLTable("forcefield", "uuid"), new SQLTable("games", "game_id", "player_location"),
                new SQLTable("games", "game_id", "tetris_board"), new SQLTable("games", "game_id", "tetris_sign"),
                new SQLTable("gravity_well", "g_id"), new SQLTable("junk", "id", "save_sign"), new SQLTable("junk", "id", "handbrake"),
                new SQLTable("portals", "portal_id", "portal"), new SQLTable("portals", "portal_id", "teleport"),
                new SQLTable("seeds", "seed_id"), new SQLTable("vaults", "v_id"),
                new SQLTable("beacons", "beacon_id"), // vortex manipulator
                new SQLTable("items", "item_id") // shop
        );
        Map<SQLTable, Integer> counts = transaction("non-world-keyed locations", (connection) -> {
            Map<SQLTable, Integer> changed = new LinkedHashMap<>();
            for (SQLTable t : tables) {
                changed.put(t, rewrite(connection, t.table(), t.id(), List.of(t.column()),
                        " WHERE " + t.column() + " LIKE '%name=%'", this::keyBukkitLocation));
            }
            return changed;
        });
        if (counts == null) {
            return false;
        }
        counts.forEach((t, count) -> {
            if (count > 0) {
                message("Converted " + count + " " + t.table() + " location records to use world keys.");
            }
        });
        return true;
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
