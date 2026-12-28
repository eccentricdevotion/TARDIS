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
package me.eccentric_nz.TARDIS.database;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetCurrentFromId;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.database.tool.Table;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;

/**
 * Do basic SQL INSERT, UPDATE and DELETE queries.
 *
 * @author eccentric_nz
 */
public class QueryFactory {

    private final TARDIS plugin;
    private final TARDISDatabaseConnection service = TARDISDatabaseConnection.getINSTANCE();
    private final String prefix;

    public QueryFactory(TARDIS plugin) {
        this.plugin = plugin;
        prefix = this.plugin.getPrefix();
    }

    /**
     * Inserts data into an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param table the database table name to insert the data into.
     * @param data  a HashMap&lt;String, Object&gt; of table fields and values to insert.
     */
    public void doInsert(String table, HashMap<String, Object> data) {
        DatabaseQueue.submit(new TARDISSQLInsert(plugin, table, new HashMap<>(data)));
    }

    /**
     * Inserts data into an SQLite database table. This method builds a prepared SQL statement from the parameters
     * supplied and then executes the insert.
     *
     * @param table the database table name to insert the data into.
     * @param data  a HashMap&lt;String, Object&gt; of table fields and values to insert.
     * @return the primary key of the record that was inserted
     */
    public int doSyncInsert(String table, HashMap<String, Object> data) {
        String query = "INSERT INTO " + prefix + table + " (" + String.join(",", data.keySet()) + ") VALUES ("
                + String.join(",", Collections.nCopies(data.size(), "?")) + ")";
        boolean mysql = service.isMySQL();
        if (!mysql) {
            query += " RETURNING " + Table.valueOf(table).getRowId();
        }
        try (PreparedStatement statement = mysql
                ? connection().prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)
                : connection().prepareStatement(query)) {
            SQLBuilder.bind(statement, 1, data.values());
            if (mysql) {
                statement.executeUpdate();
            }
            try (ResultSet rs = mysql ? statement.getGeneratedKeys() : statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            plugin.debug("Insert error for " + table + "! " + e.getMessage());
            return -1;
        } finally {
            SQLBuilder.clear(data);
        }
    }

    /**
     * Updates data in an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param table the database table name to update.
     * @param data  a HashMap&lt;String, Object&gt; of table fields and values update.
     * @param where a HashMap&lt;String, Object&gt; of table fields and values to select the records to update.
     */
    public void doUpdate(String table, HashMap<String, Object> data, HashMap<String, Object> where) {
        DatabaseQueue.submit(new TARDISSQLUpdate(plugin, table, new HashMap<>(data), new HashMap<>(where)));
    }

    /**
     * Updates data in an SQLite database table. This method executes the SQL on the main thread.
     *
     * @param table the database table name to update.
     * @param data  a HashMap&lt;String, Object&gt; of table fields and values update.
     * @param where a HashMap&lt;String, Object&gt; of table fields and values to select the records to update.
     */
    public void doSyncUpdate(String table, HashMap<String, Object> data, HashMap<String, Object> where) {
        new TARDISSQLUpdate(plugin, table, data, where).run();
        SQLBuilder.clear(data);
        SQLBuilder.clear(where);
    }

    /**
     * Deletes rows from an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param table the database table name to insert the data into.
     * @param where a HashMap&lt;String, Object&gt; of table fields and values to select the records to delete.
     */
    public void doDelete(String table, HashMap<String, Object> where) {
        DatabaseQueue.submit(new TARDISSQLDelete(plugin, table, new HashMap<>(where)));
    }

    /**
     * Deletes rows from an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param table the database table name to insert the data into.
     * @param where a HashMap&lt;String, Object&gt; of table fields and values to select the records to delete.
     * @return true or false depending on whether the data was deleted successfully
     */
    public boolean doSyncDelete(String table, HashMap<String, Object> where) {
        String query = "DELETE FROM " + prefix + table + " WHERE " + SQLBuilder.conditions(where);
        try (PreparedStatement statement = connection().prepareStatement(query)) {
            SQLBuilder.bind(statement, 1, where.values());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            plugin.debug("Delete error for " + table + "! " + e.getMessage());
            return false;
        } finally {
            SQLBuilder.clear(where);
        }
    }

    /**
     * Adds or removes Artron Energy from an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param table  the database table name to insert the data into.
     * @param amount the amount of energy to add or remove (use a negative value)
     * @param where  a HashMap&lt;String, Object&gt; of table fields and values to select the records to alter.
     * @param p      the player who receives the success message.
     */
    public void alterEnergyLevel(String table, int amount, HashMap<String, Object> where, Player p) {
        DatabaseQueue.submit(new TARDISSQLAlterEnergy(plugin, table, amount, new HashMap<>(where), p));
    }

    /**
     * Removes condenser block counts from an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param amount the amount of blocks to remove
     * @param where  a HashMap&lt;String, Object&gt; of table fields and values to select the records to alter.
     */
    public void alterCondenserBlockCount(int amount, HashMap<String, Object> where) {
        DatabaseQueue.submit(new TARDISSQLCondenserUpdate(plugin, amount, new HashMap<>(where)));
    }

    /**
     * Inserts or updates data in a database table. This method executes the SQL in a separate thread.
     *
     * @param id       the TARDIS id.
     * @param type     the type of sensor to insert.
     * @param location the string location of the sensor
     */
    public void upsertSensor(int id, String type, String location) {
        DatabaseQueue.submit(new TARDISSQLUpsertSensor(plugin, id, type, location));
    }

    /**
     * Inserts or updates data in a database table. This method executes the SQL in a separate thread.
     *
     * @param id   the TARDIS id.
     * @param type the type of sensor to remove.
     */
    public void removeSensor(int id, String type) {
        DatabaseQueue.submit(new TARDISSQLRemoveSensor(plugin, id, type));
    }

    /**
     * Inserts or updates data in a database table. This method executes the SQL in a separate thread.
     *
     * @param id     the TARDIS id.
     * @param preset the custom preset name
     */
    public void upsertCustomPreset(int id, String preset) {
        DatabaseQueue.submit(new TARDISSQLUpsertCustomPreset(plugin, id, preset));
    }

    /**
     * Inserts or updates data in a database table. This method executes the SQL in a separate thread.
     *
     * @param id        the TARDIS id.
     * @param type      the type of control to insert.
     * @param location  the string location of the control
     * @param secondary what level the control is (0 primary, 1 secondary (BAKER), 2 tertiary (WOOD))
     */
    public void insertControl(int id, int type, String location, int secondary) {
        DatabaseQueue.submit(new TARDISSQLInsertControl(plugin, id, type, location, secondary));
    }

    /**
     * Inserts or updates data in a database table. This method executes the SQL in a separate thread.
     *
     * @param id        the TARDIS id.
     * @param type      the type of control to insert.
     * @param location  the string location of the control
     * @param secondary what level the control is (0 primary, 1 secondary (BAKER), 2 tertiary (WOOD))
     */
    public void insertSyncControl(int id, int type, String location, int secondary) {
        new TARDISSQLInsertControl(plugin, id, type, location, secondary).run();
    }

    /**
     * Inserts data into an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param data a HashMap&lt;String, Object&gt; of table fields and values to insert.
     */
    public void insertLocations(HashMap<String, Object> data) {
        DatabaseQueue.submit(new TARDISSQLInsertLocations(plugin, new HashMap<>(data)));
    }

    /**
     * Updates data in an SQLite database table. This method executes the SQL in a separate thread.
     *
     * @param data a HashMap&lt;String, Object&gt; of table fields and values to update.
     * @param id   the tardis_id
     */
    public void updateLocations(HashMap<String, Object> data, int id) {
        DatabaseQueue.submit(new TARDISSQLUpdateLocations(plugin, new HashMap<>(data), id));
    }

    /**
     * Updates the Artron condenser block count for a specific block.
     *
     * @param new_size   the newly calculated total number of blocks condensed
     * @param id         the tardis_id of the record to update
     * @param block_data the block_data of the record to update
     */
    public void updateCondensedBlockCount(int new_size, int id, String block_data) {
        execute("condenser update", "UPDATE " + prefix + "condenser SET block_count = ? WHERE tardis_id = ? AND block_data = ?", new_size, id, block_data);
    }

    /**
     * Add a TARDIS id to the thevoid table.
     *
     * @param id the tardis_id to add
     */
    public void addToVoid(int id) {
        execute("thevoid insert", "INSERT INTO " + prefix + "thevoid (tardis_id) VALUES (?)", id);
    }

    /**
     * Claim an abandoned TARDIS.
     *
     * @param player the claiming player
     * @param id     the TARDIS id
     * @return true if the claim was a success
     */
    public boolean claimTARDIS(Player player, int id) {
        // check they don't already have a TARDIS
        HashMap<String, Object> where = new HashMap<>();
        UUID uuid = player.getUniqueId();
        where.put("uuid", uuid);
        if (new ResultSetTardis(plugin, where, "", false).resultSet()) {
            return false;
        }
        long now = TARDISPermission.hasPermission(player, "tardis.prune.bypass")
                ? Long.MAX_VALUE - TARDISConstants.RANDOM.nextInt(1000)
                : System.currentTimeMillis();
        String query = "UPDATE " + prefix + "tardis SET uuid = ?, owner = ?, last_known_name = ?, abandoned = 0, tardis_init = 1, powered_on = 1, lastuse = ? WHERE tardis_id = ?";
        if (execute("abandoned TARDIS claim", query, uuid, player.getName(), player.getName(), now, id) != 1) {
            return false;
        }
        execute("abandoned TARDIS claim", "UPDATE " + prefix + "ars SET uuid = ? WHERE tardis_id = ?", uuid, id);
        ResultSetCurrentFromId rsc = new ResultSetCurrentFromId(plugin, id);
        if (rsc.resultSet()) {
            Location current = rsc.getCurrent().location();
            // add one block as we subtracted one from the chunk location when spawning
            int chunkX = current.getBlockX() + 1 >> 4;
            int chunkZ = current.getBlockZ() + 1 >> 4;
            execute("structure claim", "UPDATE " + prefix + "structures SET claimed = 1 WHERE world = ? AND origin_chunk_x = ? AND origin_chunk_z = ?",
                    current.getWorld().getKey().asString(), chunkX, chunkZ);
        }
        return true;
    }

    private Connection connection() {
        service.testConnection(service.getConnection());
        return service.getConnection();
    }

    private int execute(String what, String query, Object... values) {
        try (PreparedStatement statement = connection().prepareStatement(query)) {
            SQLBuilder.bind(statement, 1, Arrays.asList(values));
            return statement.executeUpdate();
        } catch (SQLException e) {
            plugin.debug("Error for " + what + "! " + e.getMessage());
            return 0;
        }
    }

    /**
     * Update a players mob farming preference
     *
     * @param uuid  the players unique id
     * @param room  the room to set the preference for
     * @param onOff 1 for on, 0 for off
     */
    public void updateFarmingPref(UUID uuid, String room, int onOff) {
        execute("farming prefs update", "UPDATE " + prefix + "farming_prefs SET " + room + " = ? WHERE uuid = ?", onOff, uuid);
    }

    public void doMonsterIncrement(int id) {
        execute("monsters update", "UPDATE " + prefix + "tardis SET monsters = monsters + 1 WHERE tardis_id = ?", id);
    }

    public void doAutonomousSaveUpdate(int old, int auto) {
        if (old != -1) {
            execute("autonomous save update", "UPDATE " + prefix + "destinations SET autonomous = 0 WHERE dest_id = ?", old);
        }
        execute("autonomous save update", "UPDATE " + prefix + "destinations SET autonomous = 1 WHERE dest_id = ?", auto);
    }

    public void insertEye(int id) {
        execute("eyes insert", "INSERT INTO " + prefix + "eyes (tardis_id) VALUES (?)", id);
    }

    public void setRegenerationCount(UUID uuid, int reduced) {
        execute("regeneration update", "UPDATE " + prefix + "player_prefs SET regenerations = ? WHERE uuid = ?", reduced, uuid);
    }
}
