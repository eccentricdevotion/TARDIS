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
package me.eccentric_nz.TARDIS.planets.dalekanium;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public class DalekaniumCombineListener implements Listener {

    private final TARDIS plugin;

    public DalekaniumCombineListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getFirstItem();
        ItemStack second = inv.getSecondItem();
        if (first == null || second == null) {
            return;
        }
        String firstId = getCustomId(first);
        String secondId = getCustomId(second);
        // If neither is a custom item, let vanilla handle it
        if (firstId == null && secondId == null) {
            return;
        }
        // prevent vanilla from combining a custom item with a vanilla item or a DIFFERENT custom item
        if (firstId == null || !firstId.equals(secondId)) {
            if (first.getType() == second.getType()) {
                event.setResult(null);
            }
            return;
        }
        ItemStack result = first.clone();
        int addedCost = 0;
        boolean changed = false;
        // combine Durability (if both items use MAX_DAMAGE)
        Integer maxDamage = first.getData(DataComponentTypes.MAX_DAMAGE);
        if (maxDamage != null && maxDamage > 0) {
            int firstDamage = first.getDataOrDefault(DataComponentTypes.DAMAGE, 0);
            int secondDamage = second.getDataOrDefault(DataComponentTypes.DAMAGE, 0);
            if (firstDamage > 0) {
                int firstRemaining = maxDamage - firstDamage;
                int secondRemaining = maxDamage - secondDamage;
                // vanilla adds a 12% bonus durability when combining two items
                int bonus = (int) Math.floor(maxDamage * 0.12);
                int newRemaining = Math.min(maxDamage, firstRemaining + secondRemaining + bonus);
                int newDamage = Math.max(0, maxDamage - newRemaining);
                if (newDamage < firstDamage) {
                    result.setData(DataComponentTypes.DAMAGE, newDamage);
                    addedCost += 2;
                    changed = true;
                }
            }
        }
        // merge Enchantments from both items
        ItemEnchantments firstEnchants = first.getData(DataComponentTypes.ENCHANTMENTS);
        ItemEnchantments secondEnchants = second.getData(DataComponentTypes.ENCHANTMENTS);
        Map<Enchantment, Integer> merged = new HashMap<>();
        if (firstEnchants != null) {
            merged.putAll(firstEnchants.enchantments());
        }
        if (secondEnchants != null && !secondEnchants.enchantments().isEmpty()) {
            for (Map.Entry<Enchantment, Integer> entry : secondEnchants.enchantments().entrySet()) {
                Enchantment enchant = entry.getKey();
                int secondLevel = entry.getValue();
                // skip conflicting enchantments
                boolean conflicts = merged.keySet().stream()
                        .anyMatch(existing -> !existing.equals(enchant) && existing.conflictsWith(enchant));
                if (conflicts) {
                    continue;
                }
                int currentLevel = merged.getOrDefault(enchant, 0);
                int finalLevel = (currentLevel == secondLevel && secondLevel < enchant.getMaxLevel())
                        ? secondLevel + 1
                        : Math.max(currentLevel, secondLevel);
                if (finalLevel > currentLevel) {
                    merged.put(enchant, finalLevel);
                    addedCost += finalLevel * 2;
                    changed = true;
                }
            }
        }
        // handle renaming
        AnvilView view = event.getView();
        String renameText = view.getRenameText();
        if (renameText != null && !renameText.isBlank()) {
            result.setData(DataComponentTypes.CUSTOM_NAME, Component.text(renameText));
            addedCost += 1;
            changed = true;
        }
        if (!changed) {
            event.setResult(null);
            return;
        }
        if (!merged.isEmpty()) {
            result.setData(DataComponentTypes.ENCHANTMENTS, ItemEnchantments.itemEnchantments(merged));
        }
        // calculate prior work penalty (takes the higher of the two items, plus 1 step)
        int firstWork = first.getDataOrDefault(DataComponentTypes.REPAIR_COST, 0);
        int secondWork = second.getDataOrDefault(DataComponentTypes.REPAIR_COST, 0);
        int baseWorkCost = Math.max(firstWork, secondWork);
        int totalCost = Math.max(1, firstWork + secondWork + addedCost);
        result.setData(DataComponentTypes.REPAIR_COST, (baseWorkCost * 2) + 1);
        event.setResult(result);
        view.setRepairCost(totalCost);
    }

    private String getCustomId(ItemStack item) {
        return item.getPersistentDataContainer().get(plugin.getDalekaniumKey(), PersistentDataType.STRING);
    }
}
