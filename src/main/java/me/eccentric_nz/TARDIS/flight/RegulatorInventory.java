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
package me.eccentric_nz.TARDIS.flight;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * The Directional Unit is part of the Main Time Mechanism. It takes the Space-Time Coordinates for departure and
 * arrival and converts them into Epsilon Coordinates for travel through the Space-Time Vortex. For this reason it is
 * essential to accurately know your current location to ensure a successful flight.
 *
 * @author eccentric_nz
 */
class RegulatorInventory implements InventoryHolder {

    private final Inventory inventory;

    RegulatorInventory(TARDIS plugin) {
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("Helmic Regulator", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private ItemStack[] getItemStack() {
        ItemStack[] is = new ItemStack[54];
        for (int col = 0; col < 37; col += 9) {
            for (int row = 0; row < 5; row++) {
                int s = col + row;
                if (s != 20) {
                    is[s] = ItemStack.of(Material.BLACK_STAINED_GLASS_PANE, 1);
                }
            }
        }
        // direction pad up
        ItemStack pad_up = ItemStack.of(Material.LIME_WOOL, 1);
        pad_up.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Up"));
        is[16] = pad_up;
        // regulator
        ItemStack wobbler = ItemStack.of(Material.BLUE_WOOL, 1);
        wobbler.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Regulator"));
        is[20] = wobbler;
        // direction pad left
        ItemStack pad_left = ItemStack.of(Material.LIME_WOOL, 1);
        pad_left.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Left"));
        is[24] = pad_left;
        // direction pad right
        ItemStack pad_right = ItemStack.of(Material.LIME_WOOL, 1);
        pad_right.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Right"));
        is[26] = pad_right;
        // direction pad down
        ItemStack pad_down = ItemStack.of(Material.LIME_WOOL, 1);
        pad_down.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Down"));
        is[34] = pad_down;

        return is;
    }
}
