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
import me.eccentric_nz.TARDIS.planets.TARDISWorldResolver;
import org.bukkit.World;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... a list of locations the TARDIS can
 * travel to.
 *
 * @author eccentric_nz
 */
public class ResultSetHomeLocation extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private int home_id;
    private int tardis_id;
    private World world;
    private int x;
    private int y;
    private int z;
    private COMPASS direction;
    private boolean submarine;
    private String preset;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the next locations table.
     *
     * @param plugin an instance of the main class.
     * @param where  a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     */
    public ResultSetHomeLocation(TARDIS plugin, HashMap<String, Object> where) {
        super(plugin);
        this.where = where;
    }

    /**
     * Retrieves an SQL ResultSet from the destinations table. This method builds an SQL query string from the
     * parameters supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "homes" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        home_id = rs.getInt("home_id");
                        tardis_id = rs.getInt("tardis_id");
                        world = TARDISWorldResolver.getFromString(rs.getString("world"));
                        x = rs.getInt("x");
                        y = rs.getInt("y");
                        z = rs.getInt("z");
                        direction = COMPASS.valueOf(rs.getString("direction"));
                        submarine = rs.getBoolean("submarine");
                        preset = rs.getString("preset");
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for homes table! " + e.getMessage());
            return false;
        }
        return world != null;
    }

    public World getWorld() {
        return world;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public COMPASS getDirection() {
        return direction;
    }

    public boolean isSubmarine() {
        return submarine;
    }

    public String getPreset() {
        return preset;
    }
}
