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
import me.eccentric_nz.TARDIS.database.data.Lamp;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;
import org.bukkit.Material;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * A fission lamp was a type of lamp used around the 50th century. They were very powerful. According to the Tenth
 * Doctor, they would outlast the sun. The Library made extensive use of fission lamps. Nonetheless, they were no match
 * for a swarm of Vashta Nerada, whose spread was slowed down by the light from the lamps but not stopped.
 *
 * @author eccentric_nz
 */
public class ResultSetLamps extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private final boolean multiple;
    private final List<Lamp> data = new ArrayList<>();
    private Lamp lamp = null;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the lamps table.
     *
     * @param plugin   an instance of the main class.
     * @param where    a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     * @param multiple a boolean indicating whether multiple rows should be fetched
     */
    public ResultSetLamps(TARDIS plugin, HashMap<String, Object> where, boolean multiple) {
        super(plugin);
        this.where = where;
        this.multiple = multiple;
    }

    /**
     * Retrieves an SQL ResultSet from the lamps table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "lamps" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        Location loc = TARDISStaticLocationGetters.getLocationFromDB(rs.getString("location"));
                        if (loc != null) {
                            String materialOnStr = rs.getString("material_on");
                            Material materialOn = null;
                            if (materialOnStr != null && !materialOnStr.isEmpty()) {
                                try {
                                    materialOn = Material.valueOf(materialOnStr);
                                } catch (IllegalArgumentException ignored) {
                                }
                            }
                            String materialOffStr = rs.getString("material_off");
                            Material materialOff = null;
                            if (materialOffStr != null && !materialOffStr.isEmpty()) {
                                try {
                                    materialOff = Material.valueOf(materialOffStr);
                                } catch (IllegalArgumentException ignored) {
                                }
                            }
                            float percentage = Math.clamp(rs.getFloat("percentage"), 0.0f, 1.0f);
                            if (multiple) {
                                data.add(new Lamp(loc.getBlock(), materialOn, materialOff, percentage));
                            }
                            lamp = new Lamp(loc.getBlock(), materialOn, materialOff, percentage);
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for lamps table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public List<Lamp> getData() {
        return data;
    }

    public Lamp getLamp() {
        return lamp;
    }
}
