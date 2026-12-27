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
import net.kyori.adventure.key.Key;
import org.bukkit.Location;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the location of special areas the
 * TARDIS can travel to.
 *
 * @author eccentric_nz
 */
public class ResultSetAreaLocations extends AbstractResultSet {

    private final int id;
    private final List<Location> locations = new ArrayList<>();

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the area_locations table.
     *
     * @param plugin an instance of the main class.
     * @param id     the area_id to get the locations for.
     */
    public ResultSetAreaLocations(TARDIS plugin, int id) {
        super(plugin);
        this.id = id;
    }

    /**
     * Retrieves an SQL ResultSet from the areas table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String query = "SELECT * FROM " + prefix + "area_locations WHERE area_id = ?";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        locations.add(
                                new Location(
                                        plugin.getServer().getWorld(Key.key(rs.getString("world"))),
                                        rs.getInt("x"),
                                        rs.getInt("y"),
                                        rs.getInt("z")
                                )
                        );
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for area_locations table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public List<Location> getLocations() {
        return locations;
    }
}
