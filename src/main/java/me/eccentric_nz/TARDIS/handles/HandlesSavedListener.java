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
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.listeners.TARDISMenuListener;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISNumberParsers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * @author eccentric_nz
 */
public class HandlesSavedListener extends TARDISMenuListener {

    private static final int PROGRAM_SLOTS = 45;
    private final TARDIS plugin;
    private final HashMap<UUID, Integer> selectedSlot = new HashMap<>();

    public HandlesSavedListener(TARDIS plugin) {
        super(plugin);
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onHandlesGUIClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof HandlesSavedInventory)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        UUID uuid = player.getUniqueId();
        int slot = event.getRawSlot();
        ClickType click = event.getClick();
        if (slot < 0 || slot >= 54) {
            if (click.isShiftClick() || click == ClickType.DOUBLE_CLICK) {
                event.setCancelled(true);
            }
            return;
        }
        event.setCancelled(true);
        if (click != ClickType.LEFT && click != ClickType.RIGHT) {
            return;
        }
        Inventory inventory = event.getInventory();
        if (slot < PROGRAM_SLOTS) {
            ItemStack disk = inventory.getItem(slot);
            if (disk == null) {
                return;
            }
            ItemStack cursor = player.getItemOnCursor();
            if (cursor.isEmpty()) {
                if (Integer.valueOf(slot).equals(selectedSlot.remove(uuid))) {
                    highlight(inventory, -1);
                } else {
                    selectedSlot.put(uuid, slot);
                    highlight(inventory, slot);
                }
            } else if (cursor.getType() == Material.MUSIC_DISC_WARD && programId(cursor) == programId(disk)) {
                // check in
                update(programId(disk), "checked", 0);
                player.setItemOnCursor(null);
                setChecked(disk, "Checked IN");
            }
            return;
        }
        switch (slot) {
            // back to editor
            case 45 -> open(player, () -> HandlesProgramInventory.fromDraft(plugin, uuid).getInventory());
            case 47, 48, 49, 51 -> {
                Integer selected = selectedSlot.get(uuid);
                ItemStack disk = selected == null ? null : inventory.getItem(selected);
                if (disk == null) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "HANDLES_SELECT");
                    return;
                }
                int pid = programId(disk);
                if (slot == 47) {
                    // load program
                    HandlesProgramInventory.discardDraft(uuid);
                    open(player, () -> new HandlesProgramInventory(plugin, pid).getInventory());
                } else if (slot == 48) {
                    // deactivate program
                    update(pid, "parsed", "");
                    List<Component> lore = lore(disk);
                    lore.removeIf(line -> ComponentUtils.stripColour(line).equals("Running"));
                    disk.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
                } else if (slot == 49) {
                    // delete program
                    HashMap<String, Object> where = new HashMap<>();
                    where.put("program_id", pid);
                    plugin.getQueryFactory().doDelete("programs", where);
                    inventory.setItem(selected, null);
                    selectedSlot.remove(uuid);
                } else {
                    checkOut(player, disk, pid);
                }
            }
            case 53 -> close(player);
            default -> { }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHandlesGUIDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder(false) instanceof HandlesSavedInventory && event.getRawSlots().stream().anyMatch(s -> s < 54)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHandlesSavedClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder(false) instanceof HandlesSavedInventory) {
            selectedSlot.remove(event.getPlayer().getUniqueId());
        }
    }

    private void open(Player player, java.util.function.Supplier<Inventory> inventory) {
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> player.openInventory(inventory.get()), 1L);
    }

    private void checkOut(Player player, ItemStack disk, int pid) {
        List<Component> lore = lore(disk);
        if (lore.size() > 2 && ComponentUtils.stripColour(lore.get(2)).equals("Checked OUT")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "HANDLES_CHECKED");
            return;
        }
        setChecked(disk, "Checked OUT");
        update(pid, "checked", 1);
        ItemStack copy = disk.clone();
        List<Component> copied = lore(copy);
        copied.removeIf(line -> ComponentUtils.stripColour(line).equals("Selected"));
        copy.setData(DataComponentTypes.LORE, ItemLore.lore(copied));
        player.getWorld().dropItemNaturally(player.getLocation(), copy);
    }

    private void update(int pid, String column, Object value) {
        HashMap<String, Object> set = new HashMap<>();
        set.put(column, value);
        HashMap<String, Object> where = new HashMap<>();
        where.put("program_id", pid);
        plugin.getQueryFactory().doSyncUpdate("programs", set, where);
    }

    private static List<Component> lore(ItemStack is) {
        ItemLore lore = is.getData(DataComponentTypes.LORE);
        return lore == null ? new ArrayList<>() : new ArrayList<>(lore.lines());
    }

    private static int programId(ItemStack is) {
        List<Component> lore = lore(is);
        return lore.size() < 2 ? -1 : TARDISNumberParsers.parseInt(ComponentUtils.stripColour(lore.get(1)));
    }

    private static void setChecked(ItemStack disk, String checked) {
        List<Component> lore = lore(disk);
        if (lore.size() > 2) {
            lore.set(2, Component.text(checked));
            disk.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        }
    }

    /**
     * Marks one program as selected, and un-marks all the others.
     */
    private void highlight(Inventory inventory, int slot) {
        for (int s = 0; s < PROGRAM_SLOTS; s++) {
            ItemStack is = inventory.getItem(s);
            if (is != null) {
                List<Component> lore = lore(is);
                lore.removeIf(line -> ComponentUtils.stripColour(line).equals("Selected"));
                if (s == slot) {
                    lore.add(Component.text("Selected", NamedTextColor.GREEN));
                }
                is.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
            }
        }
    }
}
