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
import me.eccentric_nz.TARDIS.api.event.TARDISArtronEvent;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

class TARDISSQLAlterEnergy extends DatabaseTask {

    private final String table;
    private final int amount;
    private final HashMap<String, Object> where;
    private final Player player;

    TARDISSQLAlterEnergy(TARDIS plugin, String table, int amount, HashMap<String, Object> where, Player player) {
        super(plugin);
        this.table = table;
        this.amount = amount;
        this.where = where;
        this.player = player;
    }

    @Override
    protected void execute() throws SQLException {
        List<Object> values = new ArrayList<>();
        values.add(amount);
        values.addAll(where.values());
        update("UPDATE " + prefix + table + " SET artron_level = artron_level + ? WHERE " + SQLBuilder.conditions(where), values.toArray());
        // only tell the player once the energy has actually been taken
        if (amount < 0 && player != null) {
            int id = where.get("tardis_id") instanceof Integer i ? i : 0;
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (id > 0) {
                    plugin.getMessenger().sendArtron(player, id, Math.abs(amount));
                    plugin.getPM().callEvent(new TARDISArtronEvent(player, amount, id));
                } else {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "ENERGY_USED", String.format("%d", Math.abs(amount)));
                }
            });
        }
    }
}
