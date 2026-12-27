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
import java.util.HashMap;

/**
 * Chronomium was a time-active element that displaced time around it. In its unprocessed form, chronomium slowed down
 * time around it. In its refined state, it could be used to accelerate time, achieve time travel, and protect against
 * temporal fields.
 *
 * @author eccentric_nz
 */
public class ResultSetAchievements extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private int a_id;
    private String amount;
    private boolean completed;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the achievements table.
     *
     * @param plugin an instance of the main class.
     * @param where  a String location to check.
     */
    public ResultSetAchievements(TARDIS plugin, HashMap<String, Object> where) {
        super(plugin);
        this.where = where;
    }

    /**
     * Retrieves an SQL ResultSet from the achievements table. This method returns true if a matching record was found.
     *
     * @return true or false
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "achievements" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    a_id = rs.getInt("a_id");
                    amount = rs.getString("amount");
                    if (rs.wasNull()) {
                        amount = "";
                    }
                    completed = rs.getBoolean("completed");
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for achievements table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public int getA_id() {
        return a_id;
    }

    public String getAmount() {
        return amount;
    }

    public boolean isCompleted() {
        return completed;
    }
}
