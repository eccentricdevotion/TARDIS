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
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the location of the TARDIS Police Box
 * blocks.
 *
 * @author eccentric_nz
 */
public class ResultSetConsole extends AbstractResultSet {

    private final int tardis_id;
    private Block sign;
    private String preset;
    private String world;
    private String location;
    private String x;
    private String y;
    private String z;
    private String artronLevel;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the blocks table.
     *
     * @param plugin    - an instance of the main class
     * @param tardis_id - the tardis_id to get the data for
     */
    public ResultSetConsole(TARDIS plugin, int tardis_id) {
        super(plugin);
        this.tardis_id = tardis_id;
    }

    public void locationAsync(final ResultSetControlCallback callback) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            boolean hasResult = locationData();
            // go back to the tick loop
            Bukkit.getScheduler().runTask(plugin, () -> {
                // call the callback with the result
                callback.onDone(hasResult, this);
            });
        });
    }

    /**
     * Retrieves an SQL ResultSet from the tardis, current and controls tables. This method builds an SQL query string
     * from the parameters supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean locationData() {
        String query = "SELECT " + prefix + "current.*, " + prefix + "controls.location " + "FROM " + prefix + "tardis, " + prefix + "current, " + prefix + "controls " + "WHERE " + prefix + "controls.type = 22 AND " + prefix + "tardis.tardis_id = ? AND " + prefix + "tardis.abandoned = 0 " + "AND " + prefix + "tardis.tardis_id = " + prefix + "current.tardis_id " + "AND " + prefix + "tardis.tardis_id = " + prefix + "controls.tardis_id";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, tardis_id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    Location l = TARDISStaticLocationGetters.getLocationFromBukkitString(rs.getString("location"));
                    if (l == null || !l.getChunk().isLoaded()) {
                        //                    plugin.debug("Control sign chunk was not loaded...");
                        return false;
                    }
                    sign = l.getBlock();
                    world = rs.getString("world");
                    x = rs.getString("x");
                    y = rs.getString("y");
                    z = rs.getString("z");
                    location = x + ", " + y + ", " + z;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for console tables! " + e.getMessage());
            return false;
        }
        return true;
    }

    public void artronAsync(final ResultSetControlCallback callback) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            boolean hasResult = artronData();
            // go back to the tick loop
            Bukkit.getScheduler().runTask(plugin, () -> {
                // call the callback with the result
                callback.onDone(hasResult, this);
            });
        });
    }

    /**
     * Retrieves an SQL ResultSet from the tardis, current and controls tables. This method builds an SQL query string
     * from the parameters supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean artronData() {
        String query = "SELECT " + prefix + "tardis.artron_level, " + prefix + "tardis.chameleon_preset, " + prefix + "controls.location " + "FROM " + prefix + "tardis, " + prefix + "controls " + "WHERE " + prefix + "controls.type = 22 AND " + prefix + "tardis.tardis_id = ? AND " + prefix + "tardis.abandoned = 0 " + "AND " + prefix + "tardis.tardis_id = " + prefix + "controls.tardis_id";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, tardis_id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    Location l = TARDISStaticLocationGetters.getLocationFromBukkitString(rs.getString("location"));
                    if (l == null || !l.getChunk().isLoaded()) {
                        return false;
                    }
                    sign = l.getBlock();
                    artronLevel = rs.getString("artron_level");
                    preset = rs.getString("chameleon_preset");
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for controls table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public Block getSign() {
        return sign;
    }

    public String getPreset() {
        return preset;
    }

    public String getWorld() {
        return world;
    }

    public String getX() {
        return x;
    }

    public String getY() {
        return y;
    }

    public String getZ() {
        return z;
    }

    public String getArtronLevel() {
        return artronLevel;
    }

    public interface ResultSetControlCallback {
        void onDone(boolean hasResult, ResultSetConsole resultSetConsole);
    }
}
