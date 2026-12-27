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
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ControlsConverter extends AbstractConverter {

    public ControlsConverter(TARDIS plugin) {
        super(plugin);
    }

    public void update() {
        // chameleon (31), save sign (32), scanner (33) and condenser (34) move from the tardis table to controls
        String[] columns = {"chameleon", "save_sign", "scanner", "condenser"};
        Integer count = transaction("old TARDIS controls", (connection) -> {
            int i = 0;
            String select = "SELECT tardis_id, " + String.join(", ", columns) + " FROM " + prefix + "tardis";
            String insert = "INSERT INTO " + prefix + "controls (tardis_id, type, location) VALUES (?, ?, ?)";
            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement(insert);
                 ResultSet rs = statement.executeQuery(select)) {
                while (rs.next()) {
                    for (int c = 0; c < columns.length; c++) {
                        String location = getLocationFromString(rs.getString(columns[c]));
                        if (location != null) {
                            ps.setInt(1, rs.getInt("tardis_id"));
                            ps.setInt(2, 31 + c);
                            ps.setString(3, location);
                            ps.addBatch();
                            i++;
                        }
                    }
                }
                ps.executeBatch();
            }
            return i;
        });
        if (count != null && count > 0) {
            message("Converted " + count + " old TARDIS control records");
        }
    }

    /**
     * @return the location, or null if the string is empty or malformed
     */
    private String getLocationFromString(String s) {
        if (s == null) {
            return null;
        }
        String[] split = s.split(":");
        if (split.length < 4) {
            return null;
        }
        int i = split.length == 5 ? 1 : 0;
        return TARDISStaticLocationGetters.makeLocationStr(split[i], split[i + 1], split[i + 2], split[i + 3]);
    }
}
