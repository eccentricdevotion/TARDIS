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

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ShopTransfer extends AbstractConverter {

    public ShopTransfer(TARDIS plugin) {
        super(plugin);
    }

    public boolean transferData() {
        File file = new File(plugin.getDataFolder().getAbsoluteFile().getParentFile(), "TARDISShop" + File.separator + "TARDISShop.db");
        if (!file.exists()) {
            return true;
        }
        try (Connection shop = DriverManager.getConnection("jdbc:sqlite:" + file.getPath())) {
            Integer count = transaction("shop items", (connection) -> copy(shop, "SELECT item, location, cost FROM items",
                    connection, "INSERT INTO " + prefix + "items (item, location, cost) VALUES (?, ?, ?)"));
            if (count != null && count > 0) {
                message("Transferred " + count + " shop items to database");
            }
            return count != null;
        } catch (SQLException e) {
            plugin.debug("Cannot connect to the TARDISShop database! " + e.getMessage());
            return false;
        }
    }
}
