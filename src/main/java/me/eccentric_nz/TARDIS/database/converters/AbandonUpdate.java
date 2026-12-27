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
import me.eccentric_nz.TARDIS.database.data.Current;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetCurrentFromId;
import org.bukkit.Location;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Marks a TARDIS as abandoned. This runs while the server is in use, when other writes may be happening on the shared
 * connection, so unlike the conversions it doesn't use a transaction.
 */
public class AbandonUpdate extends AbstractConverter {

    private final int id;
    private final String uuid;

    public AbandonUpdate(TARDIS plugin, int id, String uuid) {
        super(plugin);
        this.id = id;
        this.uuid = uuid;
    }

    public void run() {
        try {
            Connection connection = connection();
            execute(connection, "UPDATE " + prefix + "tardis SET abandoned = 1, powered_on = 0, companions = '' WHERE tardis_id = ?", id);
            ResultSetCurrentFromId rsc = new ResultSetCurrentFromId(plugin, id);
            if (rsc.resultSet()) {
                Current current = rsc.getCurrent();
                Location location = current.location();
                for (String table : new String[]{"back", "homes"}) {
                    execute(connection, "UPDATE " + prefix + table + " SET world = ?, x = ?, y = ?, z = ?, direction = ?, submarine = ? WHERE tardis_id = ?",
                            location.getWorld().getKey().asString(), location.getBlockX(), location.getBlockY(), location.getBlockZ(),
                            current.direction().toString(), current.submarine() ? 1 : 0, id);
                }
            }
            execute(connection, "DELETE FROM " + prefix + "destinations WHERE tardis_id = ?", id);
            execute(connection, "DELETE FROM " + prefix + "junk WHERE tardis_id = ?", id);
            execute(connection, "UPDATE " + prefix + "storage SET tardis_id = -1 WHERE tardis_id = ?", id);
            if (plugin.getConfig().getInt("creation.count") > 0 && plugin.getConfig().getBoolean("abandon.reduce_count")) {
                execute(connection, "UPDATE " + prefix + "t_count SET count = count - 1 WHERE uuid = ?", uuid);
            }
        } catch (SQLException e) {
            plugin.debug("Update error for abandon! " + e.getMessage());
        }
    }
}
