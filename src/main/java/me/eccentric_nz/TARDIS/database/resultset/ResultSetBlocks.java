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
import me.eccentric_nz.TARDIS.database.data.ReplacedBlock;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Bukkit;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the location of the TARDIS Police Box
 * blocks.
 *
 * @author eccentric_nz
 */
public class ResultSetBlocks extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private final boolean multiple;
    private final List<ReplacedBlock> data = new ArrayList<>();
    private ReplacedBlock replacedBlock;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the blocks table.
     *
     * @param plugin   an instance of the main class.
     * @param where    a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     * @param multiple a boolean indicating whether multiple rows should be fetched
     */
    public ResultSetBlocks(TARDIS plugin, HashMap<String, Object> where, boolean multiple) {
        super(plugin);
        this.where = where;
        this.multiple = multiple;
    }

    public void resultSetAsync(final ResultSetBlocksCallback callback) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            boolean hasResult = resultSet();
            // go back to the tick loop
            Bukkit.getScheduler().runTask(plugin, () -> {
                // call the callback with the result
                callback.onDone(hasResult, this);
            });
        });
    }

    /**
     * Retrieves an SQL ResultSet from the blocks table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "blocks" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        String str = rs.getString("location");
                        String bd = rs.getString("data");
                        if (rs.wasNull() || bd.equals("0")) {
                            bd = "minecraft:air";
                        }
                        // deal with pre-1.17 grass_path database records
                        if (bd.contains("grass_path")) {
                            bd = "minecraft:dirt_path";
                        }
                        replacedBlock = new ReplacedBlock(rs.getInt("b_id"), rs.getInt("tardis_id"), TARDISStaticLocationGetters.getLocationFromBukkitString(str), str, plugin.getServer().createBlockData(bd), rs.getInt("police_box"));
                        if (multiple) {
                            data.add(replacedBlock);
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for blocks table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public ReplacedBlock getReplacedBlock() {
        return replacedBlock;
    }

    public List<ReplacedBlock> getData() {
        return data;
    }

    public interface ResultSetBlocksCallback {
        void onDone(boolean hasResult, ResultSetBlocks resultSetBlocks);
    }
}
