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
package me.eccentric_nz.TARDIS.rooms.games;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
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

public class GamesInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final Inventory inventory;

    public GamesInventory(TARDIS plugin) {
        this.plugin = plugin;
        this.inventory = plugin.getServer().createInventory(this, 9, Component.text("TARDIS Gaming Computer", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Constructs an inventory for the Gaming Computer Menu GUI.
     *
     * @return an Array of itemStacks (an inventory)
     */
    private ItemStack[] getItemStack() {
        ItemStack[] items = new ItemStack[9];
        // 0 info
        ItemStack info = ItemStack.of(GUIChameleonConstructor.INFO.material(), 1);
        info.setData(DataComponentTypes.CUSTOM_NAME, Component.text(plugin.getChameleonGuis().getString("INFO", "Info")));
        info.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                Component.text("Click the disk for"),
                Component.text("the game you want to play."),
                Component.text("Before playing Tetris, you"),
                Component.text("can set the start level,"),
                Component.text("and must have no item"),
                Component.text("in your first hotbar slot.")
        )));
        items[0] = info;
        // 1 connect four
        ItemStack connect = ItemStack.of(Material.MUSIC_DISC_OTHERSIDE, 1);
        connect.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Connect 4"));
        connect.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(TARDISConstants.HIDE)
                .build());
        items[1] = connect;
        // pong & tetris require tardis_zero_room world
        boolean zero = plugin.getConfig().getBoolean("allow.zero_room");
        if (zero) {
            // 2 pong
            ItemStack pong = ItemStack.of(Material.MUSIC_DISC_OTHERSIDE, 1);
            pong.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Pong"));
            pong.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
            items[2] = pong;
        }
        // 3 stone magma ice
        ItemStack stonemagmaice = ItemStack.of(Material.MUSIC_DISC_OTHERSIDE, 1);
        stonemagmaice.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Stone Magma Ice"));
        stonemagmaice.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(TARDISConstants.HIDE)
                .build());
        items[3] = stonemagmaice;
        // 4 tic tac toe
        ItemStack tictactoe = ItemStack.of(Material.MUSIC_DISC_OTHERSIDE, 1);
        tictactoe.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Tic Tac Toe"));
        tictactoe.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(TARDISConstants.HIDE)
                .build());
        items[4] = tictactoe;
        if (zero) {
            // 5 tetris
            ItemStack tetris = ItemStack.of(Material.MUSIC_DISC_OTHERSIDE, 1);
            tetris.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Tetris"));
            tetris.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
            items[5] = tetris;
            // 6 tetris start level = up tp 30
            ItemStack level = ItemStack.of(Material.FIREWORK_ROCKET, 1);
            level.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Start level"));
            level.setData(DataComponentTypes.LORE, ItemLore.lore().addLine(Component.text("0")).build());
            level.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
            items[6] = level;
        }
        // 8 close
        items[8] = GUIItemFactory.close();
        return items;
    }
}
