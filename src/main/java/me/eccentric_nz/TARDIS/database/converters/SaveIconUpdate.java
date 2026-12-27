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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SaveIconUpdate extends AbstractConverter {

    public SaveIconUpdate(TARDIS plugin) {
        super(plugin);
    }

    public void addIcons() {
        Integer count = transaction("saved destination icons", (connection) -> {
            int i = 0;
            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement("UPDATE " + prefix + "destinations SET icon = ? WHERE dest_id = ?");
                 ResultSet rs = statement.executeQuery("SELECT dest_id, slot FROM " + prefix + "destinations")) {
                while (rs.next()) {
                    int slot = rs.getInt("slot");
                    if (slot != -1) {
                        ps.setString(1, TARDISConstants.GUI_IDS.get(slot).toString());
                        ps.setInt(2, rs.getInt("dest_id"));
                        ps.addBatch();
                        i++;
                    }
                }
                ps.executeBatch();
            }
            return i;
        });
        if (count != null && count > 0) {
            message("Added " + count + " saved destination icons");
        }
    }
}
