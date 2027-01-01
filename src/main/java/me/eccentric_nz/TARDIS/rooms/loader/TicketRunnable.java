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
package me.eccentric_nz.TARDIS.rooms.loader;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetArtronLevelID;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetChunkTickets;
import org.bukkit.Chunk;
import org.bukkit.World;

import java.util.HashMap;
import java.util.List;

public class TicketRunnable implements Runnable {

    private final TARDIS plugin;
    private final int amount;

    public TicketRunnable(TARDIS plugin) {
        this.plugin = plugin;
        this.amount = plugin.getArtronConfig().getInt("chunk_tickets", 10);
    }

    @Override
    public void run() {
        // get chunk tickets
        ResultSetChunkTickets rsc = new ResultSetChunkTickets(plugin);
        List<Integer> ids = rsc.getIds();
        if (!ids.isEmpty()) {
            for (int id : ids) {
                ResultSetChunkTickets rsct = new ResultSetChunkTickets(plugin);
                int count = rsct.count(id);
                if (count > 0) {
                    int remove = amount * count;
                    // check TARDIS has energy to recharge
                    ResultSetArtronLevelID rsa = new ResultSetArtronLevelID(plugin);
                    // must always have at least 500 Artron energy remaining
                    if (!rsa.fromId(id) || rsa.getArtronLevel() < remove + 500 || !rsa.isPowered()) {
                        // remove chunk tickets
                        clearTickets(id);
                    } else {
                        // remove some energy
                        HashMap<String, Object> where = new HashMap<>();
                        where.put("tardis_id", id);
                        plugin.getQueryFactory().alterEnergyLevel("tardis", -remove, where, null);
                    }
                }
            }
        }
    }

    private void clearTickets(int id) {
        // remove chunk tickets
        ResultSetChunkTickets rsct = new ResultSetChunkTickets(plugin);
        World world = null;
        if (rsct.fromId(id)) {
            for (Ticket t : rsct.getData()) {
                if (world == null) {
                    world = t.world();
                }
                Chunk chunk = world.getChunkAt(t.x(), t.z());
                chunk.removePluginChunkTicket(plugin);
            }
        }
//        // delete chunk records
//        HashMap<String, Object> where = new HashMap<>();
//        where.put("tardis_id", id);
//        where.put("ticket", 1);
//        plugin.getQueryFactory().doDelete("chunks", where);
    }
}
