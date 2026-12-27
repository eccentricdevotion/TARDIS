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

public class DispersalUpdater extends AbstractConverter {

    public DispersalUpdater(TARDIS plugin) {
        super(plugin);
    }

    public void updateTardis_ids() {
        Integer count = transaction("dispersed records", (connection) -> {
            int i = 0;
            try (Statement statement = connection.createStatement();
                 PreparedStatement select = connection.prepareStatement("SELECT tardis_id FROM " + prefix + "tardis WHERE uuid = ?");
                 PreparedStatement update = connection.prepareStatement("UPDATE " + prefix + "dispersed SET tardis_id = ? WHERE d_id = ?");
                 ResultSet rs = statement.executeQuery("SELECT d_id, uuid FROM " + prefix + "dispersed")) {
                while (rs.next()) {
                    select.setString(1, rs.getString("uuid"));
                    try (ResultSet tardis = select.executeQuery()) {
                        if (tardis.next()) {
                            update.setInt(1, tardis.getInt("tardis_id"));
                            update.setInt(2, rs.getInt("d_id"));
                            i += update.executeUpdate();
                        }
                    }
                }
            }
            return i;
        });
        if (count != null && count > 0) {
            message("Updated " + count + " dispersed records");
        }
    }
}
