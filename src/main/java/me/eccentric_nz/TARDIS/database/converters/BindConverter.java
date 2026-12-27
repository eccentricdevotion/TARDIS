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
import java.util.Locale;

public class BindConverter extends AbstractConverter {

    public BindConverter(TARDIS plugin) {
        super(plugin);
    }

    public void update() {
        Integer count = transaction("old bind records", (connection) -> {
            int i = 0;
            String select = "SELECT tardis_id, type, bind, dest_name, preset FROM " + prefix + "destinations WHERE bind != ''";
            String insert = "INSERT INTO " + prefix + "bind (tardis_id, type, location, name) VALUES (?, ?, ?, ?)";
            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement(insert);
                 ResultSet rs = statement.executeQuery(select)) {
                while (rs.next()) {
                    int type = rs.getInt("type");
                    String name = switch (type) {
                        case 6 -> rs.getString("preset"); // transmat
                        case 5 -> rs.getString("preset").toUpperCase(Locale.ROOT); // chameleon
                        default -> rs.getString("dest_name");
                    };
                    ps.setInt(1, rs.getInt("tardis_id"));
                    ps.setInt(2, type);
                    ps.setString(3, rs.getString("bind"));
                    ps.setString(4, name);
                    ps.addBatch();
                    i++;
                }
                ps.executeBatch();
            }
            return i;
        });
        if (count != null && count > 0) {
            message("Converted " + count + " old bind records");
        }
    }
}
