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
import me.eccentric_nz.TARDIS.enumeration.COMPASS;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the location of the TARDIS doors in
 * their different dimensions.
 *
 * @author eccentric_nz
 */
public class ResultSetDoors extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private final boolean multiple;
    private final ArrayList<HashMap<String, String>> data = new ArrayList<>();
    private int door_id;
    private int tardis_id;
    private int door_type;
    private String door_location;
    private COMPASS door_direction;
    private boolean locked;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the doors table.
     *
     * @param plugin   an instance of the main class.
     * @param where    a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     * @param multiple a boolean setting whether to retrieve more than on record, it true returns an ArrayList that can
     *                 be looped through later.
     */
    public ResultSetDoors(TARDIS plugin, HashMap<String, Object> where, boolean multiple) {
        super(plugin);
        this.where = where;
        this.multiple = multiple;
    }

    /**
     * Retrieves an SQL ResultSet from the doors table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "doors" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        if (multiple) {
                            HashMap<String, String> row = new HashMap<>();
                            ResultSetMetaData rsmd = rs.getMetaData();
                            int columns = rsmd.getColumnCount();
                            for (int i = 1; i < columns + 1; i++) {
                                row.put(rsmd.getColumnName(i).toLowerCase(Locale.ROOT), rs.getString(i));
                            }
                            data.add(row);
                        }
                        door_id = rs.getInt("door_id");
                        tardis_id = rs.getInt("tardis_id");
                        door_type = rs.getInt("door_type");
                        door_location = rs.getString("door_location");
                        door_direction = COMPASS.valueOf(rs.getString("door_direction"));
                        locked = rs.getBoolean("locked");
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for doors table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public int getDoor_id() {
        return door_id;
    }

    public int getTardis_id() {
        return tardis_id;
    }

    public int getDoor_type() {
        return door_type;
    }

    public String getDoor_location() {
        return door_location;
    }

    public COMPASS getDoor_direction() {
        return door_direction;
    }

    public boolean isLocked() {
        return locked;
    }

    public ArrayList<HashMap<String, String>> getData() {
        return data;
    }
}
