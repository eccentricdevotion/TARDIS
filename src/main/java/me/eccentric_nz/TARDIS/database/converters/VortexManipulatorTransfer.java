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
package me.eccentric_nz.TARDIS.database.converters;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class VortexManipulatorTransfer extends AbstractConverter {

    private String vmPrefix = "";

    public VortexManipulatorTransfer(TARDIS plugin) {
        super(plugin);
    }

    public boolean transferData() {
        // try-with-resources ignores a null connection
        try (Connection vm = getVMConnection()) {
            if (vm == null) {
                return true;
            }
            // one transaction for all four tables, so a retry after a failure can't duplicate rows
            Map<String, Integer> counts = transaction("vortex manipulator transfer", (connection) -> {
                Map<String, Integer> copied = new LinkedHashMap<>();
                copied.put("beacons", transfer(vm, connection, "beacons",
                        "uuid, location, block_type", "uuid, location, block_data"));
                String saves = "uuid, save_name, world, x, y, z, yaw, pitch";
                copied.put("saves", transfer(vm, connection, "saves", saves, saves));
                copied.put("manipulators", transfer(vm, connection, "manipulator", "uuid, tachyon_level", "uuid, tachyon_level"));
                String messages = "uuid_to, uuid_from, message, date, `read`";
                copied.put("messages", transfer(vm, connection, "messages", messages, messages));
                return copied;
            });
            if (counts == null) {
                return false;
            }
            counts.forEach((what, count) -> {
                if (count > 0) {
                    message("Transferred " + count + " vortex " + what + " to database");
                }
            });
            return true;
        } catch (SQLException e) {
            plugin.debug("Cannot connect the Vortex Manipulator database! " + e.getMessage());
            return false;
        }
    }

    private int transfer(Connection from, Connection to, String table, String fromColumns, String toColumns) throws SQLException {
        String questions = "?" + ", ?".repeat(toColumns.split(",").length - 1);
        return copy(from, "SELECT " + fromColumns + " FROM " + vmPrefix + table,
                to, "INSERT INTO " + prefix + table + " (" + toColumns + ") VALUES (" + questions + ")");
    }

    /**
     * @return a connection to the old database, or null if there isn't one
     */
    private Connection getVMConnection() throws SQLException {
        File folder = new File(plugin.getDataFolder().getAbsoluteFile().getParentFile(), "TARDISVortexManipulator");
        File config = new File(folder, "config.yml");
        if (!config.exists()) {
            return null;
        }
        FileConfiguration vm = YamlConfiguration.loadConfiguration(config);
        if ("mysql".equals(vm.getString("storage.database"))) {
            vmPrefix = vm.getString("storage.mysql.prefix", "");
            String url = "jdbc:mysql://" + vm.getString("storage.mysql.host") + ":" + vm.getString("storage.mysql.port") + "/"
                    + vm.getString("storage.mysql.database") + (vm.getBoolean("storage.mysql.useSSL") ? "" : "?useSSL=false");
            return DriverManager.getConnection(url, vm.getString("storage.mysql.user"), vm.getString("storage.mysql.password"));
        }
        File database = new File(folder, "TVM.db");
        return database.exists() ? DriverManager.getConnection("jdbc:sqlite:" + database.getPath()) : null;
    }
}
