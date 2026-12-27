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
 * Many facts, figures, and formulas are contained within the Matrix, including... the locations of the TARDIS vaults.
 *
 * @author eccentric_nz
 */
public class ResultSetTardisTimeLordName extends AbstractResultSet {

    private String owner;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the vaults table.
     *
     * @param plugin an instance of the main class.
     */
    public ResultSetTardisTimeLordName(TARDIS plugin) {
        super(plugin);
    }

    /**
     * Attempts to see whether the supplied TARDIS id is in the tardis table. This method builds an SQL query string
     * from the parameters supplied and then executes the query.
     *
     * @param id the TARDIS id to check
     * @return true or false depending on whether the Time Lord uuid exists in the table
     */
    public boolean fromID(int id) {
        String query = "SELECT owner FROM " + prefix + "tardis WHERE tardis_id = ? AND abandoned = 0";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    owner = rs.getString("owner");
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for tardis [time lord name from TARDIS id] table! " + e.getMessage());
            return false;
        }
    }

    public String getOwner() {
        return owner;
    }
}
