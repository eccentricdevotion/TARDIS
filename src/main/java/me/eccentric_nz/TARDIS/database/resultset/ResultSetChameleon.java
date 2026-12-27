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
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the chameleon location of the TARDIS
 * interior.
 *
 * @author eccentric_nz
 */
public class ResultSetChameleon extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private final HashMap<String, String> data = new HashMap<>();

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the chameleon table.
     *
     * @param plugin an instance of the main class.
     * @param where  a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     */
    public ResultSetChameleon(TARDIS plugin, HashMap<String, Object> where) {
        super(plugin);
        this.where = where;
    }

    /**
     * Retrieves an SQL ResultSet from the chameleon table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = "";
        if (where != null) {
            StringBuilder sbw = new StringBuilder();
            where.forEach((key, value) -> sbw.append(key).append(" = ? AND "));
            wheres = " WHERE " + sbw.substring(0, sbw.length() - 5) + " AND active = 1";
        }
        String query = "SELECT * FROM " + prefix + "chameleon" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        ResultSetMetaData rsmd = rs.getMetaData();
                        int columns = rsmd.getColumnCount();
                        for (int i = 1; i <= columns; i++) {
                            data.put(rsmd.getColumnName(i), rs.getString(i));
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for chameleon table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public HashMap<String, String> getData() {
        return data;
    }
}
