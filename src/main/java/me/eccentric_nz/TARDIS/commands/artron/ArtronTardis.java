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
package me.eccentric_nz.TARDIS.commands.artron;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardisArtron;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ArtronTardis {

    public void transfer(TARDIS plugin, Player player, int amount) {
        // check item in hand
        ItemStack is = ArtronUtility.hasCell(plugin, player);
        if (is != null) {
            String playerUUID = player.getUniqueId().toString();
            ResultSetTardisArtron rs = new ResultSetTardisArtron(plugin);
            if (!rs.fromUUID(playerUUID)) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_TARDIS");
                return;
            }
            int current_level = rs.getArtronLevel();
            if (current_level - amount < plugin.getArtronConfig().getInt("comehere")) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "CELL_NO_TRANSFER");
                return;
            }
            ArtronUtility.chargeCell(plugin, is, player, amount, "tardis");
        }
    }
}
