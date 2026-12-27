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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.eccentric_nz.TARDIS.ARS.ARSMethods;
import me.eccentric_nz.TARDIS.TARDIS;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class HellBentUpdater extends AbstractConverter {

    public HellBentUpdater(TARDIS plugin) {
        super(plugin);
    }

    public boolean convert() {
        Integer count = transaction("Hell Bent ARS", (connection) -> {
            int i = 0;
            String select = "SELECT " + prefix + "ars.ars_id, " + prefix + "ars.json FROM " + prefix + "tardis, " + prefix + "ars WHERE "
                    + prefix + "tardis.size = 'HELL_BENT' AND " + prefix + "tardis.tardis_id = " + prefix + "ars.tardis_id";
            Gson gson = new GsonBuilder().disableHtmlEscaping().create();
            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement("UPDATE " + prefix + "ars SET json = ? WHERE ars_id = ?");
                 ResultSet rs = statement.executeQuery(select)) {
                while (rs.next()) {
                    String[][][] data = ARSMethods.getGridFromJSON(rs.getString("json"));
                    if (data[1][4][4].equals("WHITE_GLAZED_TERRACOTTA")) {
                        data[1][4][4] = "CINNABAR";
                        ps.setString(1, gson.toJson(data));
                        ps.setInt(2, rs.getInt("ars_id"));
                        ps.addBatch();
                        i++;
                    }
                }
                ps.executeBatch();
            }
            return i;
        });
        if (count != null && count > 0) {
            message("Converted " + count + " Hell Bent ARS records");
        }
        return count != null;
    }
}
