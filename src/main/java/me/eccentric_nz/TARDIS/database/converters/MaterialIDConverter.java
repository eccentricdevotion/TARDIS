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
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.database.converters.lookup.LegacyColourTable;
import me.eccentric_nz.TARDIS.database.converters.lookup.LegacyIdTable;
import me.eccentric_nz.TARDIS.database.converters.lookup.LegacyTypeTable;
import org.bukkit.Material;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

public class MaterialIDConverter extends AbstractConverter {

    private static final List<Integer> COLOURED = List.of(35, 95, 159, 160, 171, 251, 252);

    public MaterialIDConverter(TARDIS plugin) {
        super(plugin);
    }

    public void checkCondenserData() {
        Integer count = transaction("condenser materials", (connection) ->
                rewrite(connection, "condenser", "c_id", List.of("block_data"), "", this::modernName));
        finish(count, "condenser IDs", "conversions.condenser_materials");
    }

    public void checkPlayerPrefsData() {
        Integer count = transaction("player_prefs materials", (connection) ->
                rewrite(connection, "player_prefs", "pp_id", List.of("wall", "floor", "siege_wall", "siege_floor"), "", this::modernName));
        finish(count, "player_prefs IDs", "conversions.player_prefs_materials");
    }

    public void checkBlockData() {
        Integer count = transaction("block materials", (connection) -> {
            boolean sqlite = "sqlite".equals(plugin.getConfig().getString("storage.database"));
            String check = sqlite
                    ? "SELECT sql FROM sqlite_master WHERE tbl_name = '" + prefix + "blocks' AND sql LIKE '%block INTEGER DEFAULT 0%'"
                    : "SHOW COLUMNS FROM " + prefix + "blocks LIKE 'block'";
            int i = 0;
            try (Statement statement = connection.createStatement()) {
                // only databases that still have the numeric block column need converting
                try (ResultSet rs = statement.executeQuery(check)) {
                    if (!rs.next()) {
                        return 0;
                    }
                }
                try (PreparedStatement ps = connection.prepareStatement("UPDATE " + prefix + "blocks SET data = ? WHERE b_id = ?");
                     ResultSet rs = statement.executeQuery("SELECT b_id, block, data FROM " + prefix + "blocks")) {
                    while (rs.next()) {
                        ps.setString(1, blockData(rs.getInt("block"), rs.getInt("data")));
                        ps.setInt(2, rs.getInt("b_id"));
                        ps.addBatch();
                        i++;
                    }
                    ps.executeBatch();
                }
            }
            return i;
        });
        finish(count, "blocks IDs", "conversions.block_materials");
    }

    private void finish(Integer count, String what, String flag) {
        // leave the flag unset after a failure, so that it is tried again
        if (count == null) {
            return;
        }
        if (count > 0) {
            message("Converted " + count + " " + what + " to material names");
        }
        plugin.getConfig().set(flag, true);
        plugin.saveConfig();
    }

    private String modernName(String name) {
        if (Material.getMaterial(name) != null) {
            return name;
        }
        return Objects.requireNonNullElse(LegacyTypeTable.LOOKUP.get(name), name);
    }

    private String blockData(int id, int data) {
        Material material = LegacyIdTable.LOOKUP.get(id);
        if (material == null) {
            plugin.debug("Could not convert legacy material, defaulting to AIR!");
            return TARDISConstants.AIR.getAsString();
        }
        if (data != 0 && COLOURED.contains(id) && LegacyColourTable.LOOKUP.get(data) != null) {
            String white = material.toString();
            material = Material.valueOf(white.replace(white.split("_")[0], LegacyColourTable.LOOKUP.get(data)));
        }
        return material.createBlockData().getAsString();
    }
}
