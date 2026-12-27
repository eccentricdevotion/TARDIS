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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the locations of the TARDIS library.
 *
 * @author eccentric_nz
 */
public class ResultSetLibrary extends AbstractResultSet {

    private String location;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the vaults table.
     *
     * @param plugin an instance of the main class.
     */
    public ResultSetLibrary(TARDIS plugin) {
        super(plugin);
    }

    /**
     * Retrieves an SQL ResultSet from the vaults table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean fromLocation(String location) {
        String query = "SELECT * FROM " + prefix + "vaults WHERE location = ? AND chest_type = 'LIBRARY'";
        try (PreparedStatement statement = prepare(query)) {
            statement.setString(1, location);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.isBeforeFirst();
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for [vaults] library table! " + e.getMessage());
            return false;
        }
    }

    public boolean fromId(int id) {
        String query = "SELECT location FROM " + prefix + "vaults WHERE tardis_id = ? AND chest_type = 'LIBRARY'";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    location = rs.getString("location");
                    return true;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for [vaults] library table! " + e.getMessage());
            return false;
        }
        return false;
    }

    public String getLocation() {
        return location;
    }
}
