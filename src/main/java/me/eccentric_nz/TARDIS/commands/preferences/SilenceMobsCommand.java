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
package me.eccentric_nz.TARDIS.commands.preferences;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.planets.TARDISWorldResolver;
import me.eccentric_nz.TARDIS.utility.TARDISNumberParsers;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class SilenceMobsCommand {

    private final TARDIS plugin;

    public SilenceMobsCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void toggle(Player player, String arg) {
        // get the player's TARDIS
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", player.getUniqueId().toString());
        ResultSetTardis rst = new ResultSetTardis(plugin, where, "", false);
        if (rst.resultSet()) {
            boolean on_off = arg.equalsIgnoreCase("on");
            // get ARS chunks
            String[] tc = rst.getTardis().getChunk().split(":");
            int cx = TARDISNumberParsers.parseInt(tc[2]);
            int cz = TARDISNumberParsers.parseInt(tc[3]);
            World world = TARDISWorldResolver.getFromString(tc[1]);
            if (world != null) {
                // get ARS chunks - 3 high x 9 wide x 9 deep
                for (int x = -4; x < 5; x++) {
                    for (int z = -4; z < 5; z++) {
                        Chunk c = world.getChunkAt(cx + x, cz + z);
                        // get entities in the chunk
                        for (Entity e : c.getEntities()) {
                            if (e instanceof Creature creature) {
                                creature.setSilent(on_off);
                            }
                        }
                    }
                }
            }
        } else {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_TARDIS");
        }
    }
}
