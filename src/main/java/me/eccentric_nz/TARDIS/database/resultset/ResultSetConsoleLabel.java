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
package me.eccentric_nz.TARDIS.database.resultset;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResultSetConsoleLabel extends AbstractResultSet {

    private final int id;
    private Location location;

    public ResultSetConsoleLabel(TARDIS plugin, int id) {
        super(plugin);
        this.id = id;
    }

    public boolean resultSet() {
        String query = "SELECT uuid FROM " + prefix + "interactions WHERE tardis_id = ? AND control = 'CENTRE'";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    location = TARDISStaticLocationGetters.getLocationFromDB(rs.getString("uuid"));
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for interactions centre location! " + e.getMessage());
            return false;
        }
    }

    public Location getLocation() {
        return location;
    }
}
