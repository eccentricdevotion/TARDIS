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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A TARDIS control room, also referred to as a console room, is any place on a TARDIS that contains a functioning
 * control console. This flight deck also functions as a point of exit. A control room's look can be changed over time,
 * to suit one's tastes and personality. The process by which an operator can transform a control room is fairly simple,
 * once compared by the Fifth Doctor to changing a "desktop theme".
 *
 * @author eccentric_nz
 */
public class ResultSetInteractionsFromId extends AbstractResultSet {

    private final int id;
    private final List<UUID> uuids = new ArrayList<>();

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the interactions table.
     *
     * @param plugin an instance of the main class.
     */
    public ResultSetInteractionsFromId(TARDIS plugin, int id) {
        super(plugin);
        this.id = id;
    }

    /**
     * Retrieves an SQL ResultSet from the interactions table. This method builds an SQL query string from the
     * parameters supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String query = "SELECT * FROM " + prefix + "interactions WHERE tardis_id = ?";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        try {
                            UUID uuid = UUID.fromString(rs.getString("uuid"));
                            uuids.add(uuid);
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for interactions table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public List<UUID> getUuids() {
        return uuids;
    }
}
