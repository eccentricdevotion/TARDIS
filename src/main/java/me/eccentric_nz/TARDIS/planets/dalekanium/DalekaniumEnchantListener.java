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
import org.bukkit.Material;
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

public class DalekaniumEnchantListener implements Listener {

    private final TARDIS plugin;

    public DalekaniumEnchantListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getFirstItem();   // dalekanium item
        ItemStack second = inv.getSecondItem(); // enchanted book
        if (first == null || second == null || second.getType() != Material.ENCHANTED_BOOK) {
            return;
        }
        // is it actually a dalekanium item
        if (!isCustomItem(first)) {
            return;
        }
        // read enchantments stored on the book
        ItemEnchantments bookData = second.getData(DataComponentTypes.STORED_ENCHANTMENTS);
        if (bookData == null || bookData.enchantments().isEmpty()) {
            return;
        }
        // merge existing item enchantments with the book's enchantments
        ItemEnchantments existingData = first.getData(DataComponentTypes.ENCHANTMENTS);
        Map<Enchantment, Integer> merged = new HashMap<>();
        if (existingData != null) {
            merged.putAll(existingData.enchantments());
        }
        int addedCost = 0;
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> entry : bookData.enchantments().entrySet()) {
            Enchantment enchant = entry.getKey();
            int bookLevel = entry.getValue();
            // filter which enchantments this specific custom item accepts
            if (!CustomEnchantFilter.isAllowedForCustomItem(first, enchant)) {
                continue;
            }
            // check for conflicts with already-applied enchantments
            boolean conflicts = merged.keySet().stream()
                    .anyMatch(existing -> !existing.equals(enchant) && existing.conflictsWith(enchant));
            if (conflicts) {
                continue;
            }
            int currentLevel = merged.getOrDefault(enchant, 0);
            int finalLevel;
            if (currentLevel == bookLevel && bookLevel < enchant.getMaxLevel()) {
                finalLevel = bookLevel + 1; // Combine equal levels (e.g., Sharpness IV + IV -> V)
            } else {
                finalLevel = Math.max(currentLevel, bookLevel);
            }
            if (finalLevel > currentLevel) {
                merged.put(enchant, finalLevel);
                // scale XP cost per enchantment added
                addedCost += finalLevel * 2;
                changed = true;
            }
        }
        if (!changed) {
            return;
        }
        // build the result item & apply merged enchantments
        ItemStack result = first.clone();
        result.setData(DataComponentTypes.ENCHANTMENTS, ItemEnchantments.itemEnchantments(merged));
        // preserve item renaming if the player typed a custom name in the anvil
        AnvilView view = event.getView();
        String renameText = view.getRenameText();
        if (renameText != null && !renameText.isBlank()) {
            result.setData(DataComponentTypes.CUSTOM_NAME, Component.text(renameText));
            addedCost += 1;
        }
        // account for prior anvil work penalty (REPAIR_COST component)
        int priorWorkCost = first.getDataOrDefault(DataComponentTypes.REPAIR_COST, 0);
        int totalCost = Math.max(1, priorWorkCost + addedCost);
        result.setData(DataComponentTypes.REPAIR_COST, (priorWorkCost * 2) + 1);
        // set the output item and XP level cost on the AnvilView
        event.setResult(result);
        view.setRepairCost(totalCost);
    }

    private boolean isCustomItem(ItemStack item) {
        // check for custom "Dalekanium" name
        return item.getPersistentDataContainer().has(plugin.getDalekaniumKey(), PersistentDataType.STRING);
    }
}

