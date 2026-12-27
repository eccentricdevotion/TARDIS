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
import me.eccentric_nz.TARDIS.database.data.Planet;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.World;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... a list of locations the TARDIS can
 * travel to.
 *
 * @author eccentric_nz
 */
public class ResultSetPlanets extends AbstractResultSet {

    private final List<Planet> data = new ArrayList<>();
    private final int id;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the destinations table.
     *
     * @param plugin an instance of the main class.
     * @param id     the tardis id to get saves for.
     */
    public ResultSetPlanets(TARDIS plugin, int id) {
        super(plugin);
        this.id = id;
    }

    /**
     * Retrieves an SQL ResultSet from the destinations table. This method builds an SQL query string from the
     * parameters supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String query = "SELECT DISTINCT world FROM " + prefix + "destinations WHERE tardis_id = ?";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        String planet = rs.getString("world");
                        World world = plugin.getServer().getWorld(Key.key(planet));
                        if (world != null) {
                            String key = world.getKey().getKey();
                            Material material;
                            try {
                                String m = plugin.getPlanetsConfig().getString("planets." + key + ".icon");
                                material = (m != null) ? Material.valueOf(m) : getIcon(world.getEnvironment());
                            } catch (IllegalArgumentException e) {
                                material = getIcon(world.getEnvironment());
                            }
                            data.add(new Planet(key, material));
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for destinations table when getting dimensions! " + e.getMessage());
            return false;
        }
        return true;
    }

    public List<Planet> getData() {
        Collections.sort(data);
        return data;
    }

    private Material getIcon(World.Environment environment) {
        return switch (environment) {
            case NETHER -> Material.NETHERRACK;
            case THE_END -> Material.END_STONE;
            default -> Material.STONE;
        };
    }
}
