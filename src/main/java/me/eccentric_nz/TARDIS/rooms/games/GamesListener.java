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
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.listeners.TARDISMenuListener;
import me.eccentric_nz.TARDIS.rooms.games.connect_four.ConnectFourInventory;
import me.eccentric_nz.TARDIS.rooms.games.pong.XiaoQiu;
import me.eccentric_nz.TARDIS.rooms.games.rockpaperscissors.StoneMagmaIceInventory;
import me.eccentric_nz.TARDIS.rooms.games.tetris.Play;
import me.eccentric_nz.TARDIS.rooms.games.tictactoe.NoughtsAndCrossesInventory;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISNumberParsers;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GamesListener extends TARDISMenuListener {

    private final TARDIS plugin;

    public GamesListener(TARDIS plugin) {
        super(plugin);
        this.plugin = plugin;
    }

    @EventHandler
    public void onGamesGUIClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof GamesInventory)) {
            return;
        }
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot < 0 || slot > 8) {
            return;
        }
        InventoryView view = event.getView();
        if (view.getItem(slot) == null) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        switch (slot) {
            case 1 -> player.openInventory(new ConnectFourInventory(plugin).getInventory());
            case 2 -> {
                // start pong game
                close(player);
                new XiaoQiu(plugin).startGame(player);
            }
            // start Stone Magma Ice game
            case 3 -> player.openInventory(new StoneMagmaIceInventory(plugin).getInventory());
            // start tic tac toe game
            case 4 -> player.openInventory(new NoughtsAndCrossesInventory(plugin).getInventory());
            case 5 -> {
                // get level
                ItemStack startLevel = view.getItem(6);
                ItemLore itemLore = startLevel.getData(DataComponentTypes.LORE);
                List<Component> lore;
                int level = 0;
                if (itemLore != null) {
                    lore = new ArrayList<>(startLevel.getData(DataComponentTypes.LORE).lines());
                    level = TARDISNumberParsers.parseInt(ComponentUtils.stripColour(lore.getFirst()));
                }
                if (level < 0) {
                    level = 0;
                }
                // start tetris game
                close(player);
                new Play(plugin).startGame(player, level);
            }
            case 6 -> {
                // set level
                ItemStack startLevel = view.getItem(6);
                ItemLore itemLore = startLevel.getData(DataComponentTypes.LORE);
                List<Component> lore;
                int level = 0;
                if (itemLore != null) {
                    lore = new ArrayList<>(itemLore.lines());
                    level = TARDISNumberParsers.parseInt(ComponentUtils.stripColour(lore.getFirst()));
                } else {
                    lore = new ArrayList<>();
                }
                level++;
                if (level > 30) {
                    level = 0;
                }
                lore.set(0, Component.text(level));
                startLevel.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
                view.setItem(6, startLevel);
            }
            case 8 -> close(player);
            default -> {
            }
        }
    }
}
