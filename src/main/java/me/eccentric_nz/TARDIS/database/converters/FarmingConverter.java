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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FarmingConverter extends AbstractConverter {

    private static final String[] ROOMS = {"birdcage", "farm", "hutch", "igloo", "stable", "stall", "village"};

    public FarmingConverter(TARDIS plugin) {
        super(plugin);
    }

    public void update() {
        Integer count = transaction("farming records", (connection) -> {
            try (Statement statement = connection.createStatement()) {
                // only convert into an empty table
                try (ResultSet rs = statement.executeQuery("SELECT farm_id FROM " + prefix + "farming")) {
                    if (rs.next()) {
                        return 0;
                    }
                }
                // which of the old columns does this database have?
                boolean sqlite = "sqlite".equals(plugin.getConfig().getString("storage.database"));
                List<String> present = new ArrayList<>();
                for (String room : ROOMS) {
                    String check = sqlite
                            ? "SELECT sql FROM sqlite_master WHERE tbl_name = '" + prefix + "tardis' AND sql LIKE '%" + room + "%'"
                            : "SHOW COLUMNS FROM " + prefix + "tardis LIKE '" + room + "'";
                    try (ResultSet rs = statement.executeQuery(check)) {
                        if (rs.next()) {
                            present.add(room);
                        }
                    }
                }
                StringBuilder select = new StringBuilder("SELECT tardis_id");
                present.forEach((room) -> select.append(", ").append(room));
                select.append(" FROM ").append(prefix).append("tardis");
                String insert = "INSERT INTO " + prefix + "farming (tardis_id, " + String.join(", ", ROOMS) + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                int i = 0;
                try (PreparedStatement ps = connection.prepareStatement(insert);
                     ResultSet rs = statement.executeQuery(select.toString())) {
                    while (rs.next()) {
                        ps.setInt(1, rs.getInt("tardis_id"));
                        for (int r = 0; r < ROOMS.length; r++) {
                            ps.setString(r + 2, present.contains(ROOMS[r]) ? rs.getString(ROOMS[r]) : "");
                        }
                        ps.addBatch();
                        i++;
                    }
                    ps.executeBatch();
                }
                return i;
            }
        });
        if (count != null && count > 0) {
            message("Converted " + count + " farming records");
        }
    }
}
