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
package me.eccentric_nz.TARDIS.control.actions;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.rooms.loader.ChunkLoaderInventory;
import org.bukkit.entity.Player;

public class ChunkLoaderAction {

    private final TARDIS plugin;

    public ChunkLoaderAction(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void openGUI(Player player) {
        if (!TARDISPermission.hasPermission(player, "tardis.chunk_tickets")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PERMS");
            return;
        }
        if (plugin.getConfig().getBoolean("allow.chunk_tickets")) {
            player.openInventory(new ChunkLoaderInventory(plugin).getInventory());
        } else {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "LOADER_DISABLED");
        }
    }
}
