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
package me.eccentric_nz.TARDIS.schematic.actions;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public class SchematicPosition {

    public void teleport(TARDIS plugin, Player player) {
        UUID uuid = player.getUniqueId();
        double x;
        double y;
        double z;
        if (plugin.getTrackerKeeper().getStartLocation().containsKey(uuid) && plugin.getTrackerKeeper().getEndLocation().containsKey(uuid)) {
            // get the raw coords
            x = plugin.getTrackerKeeper().getEndLocation().get(uuid).getBlockX() + 0.5d;
            y = plugin.getTrackerKeeper().getStartLocation().get(uuid).getBlockY() + 0.5d;
            z = plugin.getTrackerKeeper().getStartLocation().get(uuid).getBlockZ() + 0.5d;
        } else {
            Chunk chunk = player.getChunk();
            int cx = chunk.getX() * 16;
            int cz = chunk.getZ() * 16;
            x = cx + 15.5d;
            y = chunk.getWorld().getHighestBlockYAt(cx, cz) + 4.5d;
            z = cz + 0.5d;
        }
        Location location = new Location(player.getWorld(), x, y, z, player.getYaw(), 0);
        player.teleport(location);
    }
}
