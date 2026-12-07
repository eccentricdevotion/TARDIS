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
package me.eccentric_nz.TARDIS.rooms.games.tictactoe;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.GUIArs;
import me.eccentric_nz.TARDIS.custommodels.GUIChameleonConstructor;
import me.eccentric_nz.TARDIS.custommodels.GUIItemFactory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NoughtsAndCrossesInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final Inventory inventory;

    public NoughtsAndCrossesInventory(TARDIS plugin) {
        this.plugin = plugin;
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("Tic Tac Toe", NamedTextColor.DARK_RED));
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
        info.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                Component.text("Click an empty slot to place your mark."),
                Component.text("The TARDIS will choose soon after."),
                Component.text("PLAYER is noughts."),
                Component.text("TARDIS is crosses."),
                Component.text("Click the reset button to play again.")
        )));
        items[0] = info;
        // play grid
        int[] grid = new int[]{3, 4, 5, 12, 13, 14, 21, 22, 23};
        ItemStack wool = ItemStack.of(MatchState.NOT_STARTED.getSymbol());
        wool.setData(DataComponentTypes.CUSTOM_NAME, Component.text(" "));
        for (int g : grid) {
            items[g] = wool;
        }
        // player turn
        ItemStack player = ItemStack.of(Material.TARGET, 1);
        player.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Player"));
        items[7] = player;
        // player indicator
        ItemStack turn = ItemStack.of(MatchState.PLAYER_TURN.getSymbol(), 1);
        turn.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Player"));
        items[8] = turn;
        // tardis turn
        ItemStack tardis = ItemStack.of(Material.TARGET, 1);
        tardis.setData(DataComponentTypes.CUSTOM_NAME, Component.text("TARDIS"));
        items[16] = tardis;
        // 45 reset
        ItemStack reset = ItemStack.of(GUIArs.BUTTON_RESET.material(), 1);
        reset.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Reset game"));
        items[45] = reset;
        // 35 close
        items[53] = GUIItemFactory.close();
        return items;
    }
}
