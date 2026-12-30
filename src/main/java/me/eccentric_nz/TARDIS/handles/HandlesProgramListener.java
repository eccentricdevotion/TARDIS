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
package me.eccentric_nz.TARDIS.handles;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.advanced.SerializeInventory;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetProgram;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * The program editor. Everything in the top inventory is virtual: nothing can be taken out of it, and storage disks are
 * copied into a program rather than consumed.
 *
 * @author eccentric_nz
 */
public class HandlesProgramListener implements Listener {

    private static final List<Material> STORAGE_DISKS = List.of(Material.MUSIC_DISC_CHIRP, Material.MUSIC_DISC_WAIT, Material.MUSIC_DISC_CAT, Material.MUSIC_DISC_BLOCKS);
    private final TARDIS plugin;

    public HandlesProgramListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onHandlesGUIClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof HandlesProgramInventory editor)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        ItemStack cursor = player.getItemOnCursor();
        boolean holdingBlock = HandlesItems.isEditorItem(cursor);
        int slot = event.getRawSlot();
        ClickType click = event.getClick();
        if (slot < 0 || slot >= 54) {
            // outside the editor
            if (holdingBlock) {
                event.setCancelled(true);
                player.setItemOnCursor(null);
            } else if (click.isShiftClick() || click == ClickType.DOUBLE_CLICK) {
                event.setCancelled(true);
            }
            return;
        }
        event.setCancelled(true);
        if (click != ClickType.LEFT && click != ClickType.RIGHT) {
            return;
        }
        if (slot < HandlesItems.PROGRAM_SIZE) {
            edit(player, event.getInventory(), slot, click == ClickType.RIGHT);
            return;
        }
        switch (slot) {
            case 36 -> editor.showPalette(HandlesBlock.getControls(), 0);
            case 37 -> editor.showPalette(HandlesBlock.getOperators(), 0);
            case 38 -> editor.showPalette(HandlesBlock.getVariables(), 0);
            case 39 -> editor.showPalette(HandlesBlock.getNumbers(), 0);
            case 40 -> editor.showPalette(HandlesBlock.getEvents(), 0);
            case 41 -> editor.showPalette(HandlesBlock.getCommands(), 0);
            case 42 -> editor.showPalette(HandlesBlock.getSelectors(), 0);
            case 43 -> {
                // go to saved disks
                HandlesProgramInventory.keepDraft(player.getUniqueId(), editor);
                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () ->
                        player.openInventory(new HandlesSavedInventory(plugin, player.getUniqueId().toString()).getInventory()), 1L);
            }
            case 44 -> save(player, editor);
            case 45, 46, 47, 48, 49, 50, 51 -> {
                // don't overwrite a real item the player is holding
                if (cursor.isEmpty() || holdingBlock) {
                    ItemStack block = event.getInventory().getItem(slot);
                    player.setItemOnCursor(block == null || cursor.isSimilar(block) ? null : block.clone());
                }
            }
            case 52 -> editor.scroll(-1);
            case 53 -> editor.scroll(1);
            default -> {
            }
        }
    }

    /**
     * Left click picks up, places or swaps a block. Right click removes a block, or places one and keeps holding it.
     */
    private void edit(Player player, Inventory inventory, int slot, boolean right) {
        ItemStack cursor = player.getItemOnCursor();
        ItemStack there = inventory.getItem(slot);
        if (cursor.isEmpty()) {
            if (there != null) {
                inventory.setItem(slot, null);
                if (!right) {
                    player.setItemOnCursor(HandlesItems.tag(there.clone()));
                }
            }
        } else if (HandlesItems.isEditorItem(cursor)) {
            inventory.setItem(slot, cursor.asOne());
            if (!right) {
                player.setItemOnCursor(there == null ? null : HandlesItems.tag(there.clone()));
            }
        } else if (cursor.getType() == Material.PAPER && cursor.getData(DataComponentTypes.CUSTOM_NAME) != null) {
            // named paper becomes something to say, and the player keeps the paper
            inventory.setItem(slot, HandlesItems.text(cursor.getData(DataComponentTypes.CUSTOM_NAME)));
        } else if (STORAGE_DISKS.contains(cursor.getType())) {
            // the player keeps their disk
            inventory.setItem(slot, HandlesItems.tag(cursor.asOne()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHandlesGUIDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof HandlesProgramInventory)) {
            return;
        }
        boolean block = HandlesItems.isEditorItem(event.getOldCursor());
        if (!block && event.getRawSlots().stream().noneMatch(s -> s < 54)) {
            return;
        }
        event.setCancelled(true);
        // treat a tiny drag over one program slot as a click
        if (event.getRawSlots().size() == 1) {
            int slot = event.getRawSlots().iterator().next();
            if (slot < HandlesItems.PROGRAM_SIZE) {
                Player player = (Player) event.getWhoClicked();
                Inventory inventory = event.getInventory();
                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                    if (player.getOpenInventory().getTopInventory().equals(inventory)) {
                        edit(player, inventory, slot, false);
                    }
                }, 1L);
            }
        }
    }

    @EventHandler
    public void onHandlesProgramClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof HandlesProgramInventory)) {
            return;
        }
        Player player = (Player) event.getPlayer();
        if (HandlesItems.isEditorItem(player.getItemOnCursor())) {
            player.setItemOnCursor(null);
        }
    }

    private void save(Player player, HandlesProgramInventory editor) {
        ItemStack[] blocks = Arrays.copyOf(editor.getInventory().getContents(), HandlesItems.PROGRAM_SIZE);
        if (Arrays.stream(blocks).allMatch(is -> is == null || is.isEmpty())) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "HANDLES_NOTHING");
            return;
        }
        HandlesScript script;
        try {
            script = new HandlesCompiler(HandlesItems.tokenise(blocks)).compile();
        } catch (HandlesProgramException e) {
            // leave the editor open so it can be fixed
            plugin.getMessenger().handlesMessage(player, e.getMessage());
            return;
        }
        String serialized = SerializeInventory.itemStacksToString(blocks);
        String uuid = player.getUniqueId().toString();
        int pid = editor.getProgramId();
        ResultSetProgram rsp = new ResultSetProgram(plugin, pid);
        if (pid != 0 && rsp.resultSet() && rsp.getProgram().getUuid().equals(uuid)) {
            // update the existing program
            HashMap<String, Object> set = new HashMap<>();
            set.put("inventory", serialized);
            HashMap<String, Object> where = new HashMap<>();
            where.put("program_id", pid);
            plugin.getQueryFactory().doSyncUpdate("programs", set, where);
            plugin.getMessenger().handlesMessage(player, "Program updated.");
        } else {
            HashMap<String, Object> set = new HashMap<>();
            set.put("uuid", uuid);
            set.put("name", "Untitled Disk");
            set.put("inventory", serialized);
            set.put("parsed", "");
            set.put("checked", 1);
            pid = plugin.getQueryFactory().doSyncInsert("programs", set);
            dropDisk(player, pid);
        }
        HandlesProcessor.arm(plugin, player.getUniqueId(), pid, script.trigger());
        if (script.trigger() != null) {
            plugin.getMessenger().handlesMessage(player, "I will run this program on the " + script.trigger().replace("C_", "companion ").replace('_', ' ') + " event.");
        }
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> player.closeInventory(), 1L);
    }

    private void dropDisk(Player player, int pid) {
        ItemStack is = ItemStack.of(Material.MUSIC_DISC_WARD, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Handles Program Disk"));
        is.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                Component.text("Untitled Disk"),
                Component.text(pid),
                Component.text("Checked OUT")
        )));
        is.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(TARDISConstants.HIDE)
                .build());
        player.getWorld().dropItemNaturally(player.getLocation(), is);
        plugin.getMessenger().sendColouredCommand(player, "HANDLES_SAVED", "/tardishandles disk [name]", plugin);
    }
}
