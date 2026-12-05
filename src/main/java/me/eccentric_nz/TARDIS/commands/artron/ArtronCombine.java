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
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ArtronCombine {

    public void meld(TARDIS plugin, Player player) {
        // check item in hand
        ItemStack is = ArtronUtility.hasCell(plugin, player);
        if (is != null) {
            int max = plugin.getArtronConfig().getInt("full_charge");
            ItemStack offhand = player.getInventory().getItemInOffHand();
            if (!ComponentUtils.isNamed(offhand, "Artron Storage Cell")) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "CELL_IN_HAND");
                return;
            }
            if (offhand.getAmount() > 1) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "CELL_ONE");
                return;
            }
            // get the artron levels of each storage cell
            int mainLevel = ArtronUtility.getLevel(is);
            int offLevel = ArtronUtility.getLevel(offhand);
            if (mainLevel <= 0 || offLevel <= 0) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "CELL_NOT_CHARGED");
                return;
            }
            int combined = mainLevel + offLevel;
            int remainder = 0;
            if (combined > max) {
                remainder = combined - max;
                combined = max;
            }
            ArtronUtility.setLevel(is, combined, player, true);
            ArtronUtility.setLevel(offhand, remainder, player, false);
        }
    }
}
