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
package me.eccentric_nz.TARDIS.rooms.games.connect_four;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.GUIArs;
import me.eccentric_nz.TARDIS.custommodels.GUIChameleonConstructor;
import me.eccentric_nz.TARDIS.custommodels.GUIItemFactory;
import me.eccentric_nz.TARDIS.rooms.games.rockpaperscissors.Letters;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ConnectFourInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final Inventory inventory;

    public ConnectFourInventory(TARDIS plugin) {
        this.plugin = plugin;
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("Connect 4", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private ItemStack[] getItemStack() {
        ItemStack[] items = new ItemStack[54];
        // 0 info
        ItemStack info = ItemStack.of(GUIChameleonConstructor.INFO.material(), 1);
        info.setData(DataComponentTypes.CUSTOM_NAME, Component.text(plugin.getChameleonGuis().getString("INFO", "Info")));
        info.lore(List.of(
            Component.text("Click a slot at the top of a column to drop a block."),
            Component.text("The TARDIS will choose shortly after."),
            Component.text("First to connect four blocks wins!"),
            Component.text("Click the reset button to play again.")
        ));
        items[8] = info;
        // define grid
        ItemStack hole = ItemStack.of(Material.BLUE_CONCRETE_POWDER);
        hole.setData(DataComponentTypes.CUSTOM_NAME, Component.text(" "));
        for (int j = 0; j < 53; j += 9) {
            for (int k = 0; k < 7; k++) {
                int slot = j + k;
                items[slot] = hole;
            }
        }
        // 17 game result
        ItemStack game = ItemStack.of(Material.TARGET, 1);
        game.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Game result"));
        items[17] = game;
        // 26 playing
        ItemStack banner = Letters.P(DyeColor.ORANGE, DyeColor.WHITE);
        banner.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Playing"));
        items[26] = banner;
        // 44 reset
        ItemStack reset = ItemStack.of(GUIArs.BUTTON_RESET.material(), 1);
        reset.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Reset game"));
        items[44] = reset;
        // 53 close
        items[53] = GUIItemFactory.close();
        return items;
    }
}
