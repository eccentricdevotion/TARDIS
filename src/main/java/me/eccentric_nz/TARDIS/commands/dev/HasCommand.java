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
package me.eccentric_nz.TARDIS.commands.dev;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardischemistry.lab.Lab;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HasCommand {

    public void check(Player player) {
        ItemStack bleach = ItemStack.of(Material.WHITE_DYE);
        bleach.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Vanilla Bleach"));
        ItemStack model = bleach.clone();
        model.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Bleach Model"));
        model.setData(DataComponentTypes.ITEM_MODEL, Lab.Bleach.getModel());
        model.setData(DataComponentTypes.LORE, ItemLore.lore().addLine(Component.text("Lore")).build());
        player.getInventory().addItem(bleach, model);
        Bukkit.getScheduler().scheduleSyncDelayedTask(TARDIS.plugin, () -> {
            int i = 1;
            for (ItemStack item : player.getInventory().getContents()) {
                if (item != null && item.hasData(DataComponentTypes.LORE)) {
                    player.sendMessage(Component.text(i + " has lore component"));
                }
                i++;
            }
        }, 10);
    }
}
