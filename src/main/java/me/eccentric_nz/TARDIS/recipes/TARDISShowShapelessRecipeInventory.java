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
package me.eccentric_nz.TARDIS.recipes;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.custommodels.keys.SonicVariant;
import me.eccentric_nz.TARDIS.enumeration.RecipeCategory;
import me.eccentric_nz.TARDIS.enumeration.RecipeItem;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TARDISShowShapelessRecipeInventory implements InventoryHolder {

    private final ShapelessRecipe recipe;
    private final Inventory inventory;
    private final String str;
    private int rowWidth = 9;
    private final boolean pocket;

    public TARDISShowShapelessRecipeInventory(TARDIS plugin, ShapelessRecipe recipe, String str, boolean pocket) {
        this.recipe = recipe;
        this.str = str;
        this.pocket = pocket;
        if (pocket) {
            this.rowWidth = 6;
        }
        this.inventory = plugin.getServer().createInventory(this, 27, Component.text(str + " recipe", NamedTextColor.DARK_RED));
        this.inventory.setContents(getRecipeItems());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private ItemStack[] getRecipeItems() {
        ItemStack[] stacks = new ItemStack[27];
        List<RecipeChoice> ingredients = recipe.getChoiceList();
        int glowstoneCount = 0;
        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack item = null;
            RecipeChoice choice = ingredients.get(i);
            if (choice instanceof RecipeChoice.ExactChoice exact) {
                item = exact.getChoices().getFirst();
            } else if (choice instanceof RecipeChoice.ItemTypeChoice itc) {
                ItemType type = RegistryAccess.registryAccess()
                        .getRegistry(RegistryKey.ITEM)
                        .get(itc.itemTypes().values().iterator().next());
                item = type.createItemStack();
            } else if (choice instanceof RecipeChoice.MaterialChoice mat) {
                item = ItemStack.of(mat.getChoices().getFirst());
            }
            if (item == null) {
                continue;
            }
            if (item.getType().equals(Material.GLOWSTONE_DUST)) {
                String dn = getDisplayName(str, glowstoneCount);
                item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite(dn));
                glowstoneCount++;
            }
            if (item.getType().equals(Material.MUSIC_DISC_STRAD)) {
                item.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Blank Storage Disk"));
                item.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                        .addHiddenComponents(TARDISConstants.HIDE)
                        .build());
            }
            if (item.getType().equals(Material.BLAZE_ROD)) {
                item.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Sonic Screwdriver"));
                item.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                        .addFloats(SonicVariant.TENTH.getFloats())
                        .build());
            }
            stacks[i * rowWidth] = item;
        }
        ItemStack result = recipe.getResult();
        result.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite(str));
        if (str.equals("Blank Storage Disk") || str.equals("Save Storage Disk") || str.equals("Preset Storage Disk") || str.equals("Biome Storage Disk") || str.equals("Player Storage Disk") || str.equals("Authorised Control Disk")) {
            result.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
        }
        RecipeItem recipeItem = RecipeItem.getByName(str);
        if (recipeItem != RecipeItem.NOT_FOUND) {
            if (recipeItem.getCategory().equals(RecipeCategory.SONIC_UPGRADES)) {
                result.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Sonic Screwdriver"));
                result.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                        Component.text("Upgrades:"),
                        Component.text(str)
                )));
            }
        }
        result.setAmount(1);
        stacks[pocket ? 11 : 17] = result;
        return stacks;
    }

    private String getDisplayName(String recipe, int quartzCount) {
        switch (recipe) {
            case "TARDIS Locator" -> {
                return "TARDIS Locator Circuit"; // 1965
            }
            case "Stattenheim Remote" -> {
                return "TARDIS Stattenheim Circuit"; // 1963
            }
            case "TARDIS Chameleon Circuit", "TARDIS Remote Key" -> {
                return "TARDIS Materialisation Circuit"; // 1964
            }
            case "TARDIS Invisibility Circuit", "Perception Filter" -> {
                return "Perception Circuit"; // 1978
            }
            case "Sonic Screwdriver", "Server Admin Circuit", "Sonic Dock" -> {
                return "Sonic Oscillator"; // 1967
            }
            case "Fob Watch", "Preset Storage Disk", "TARDIS Television" -> {
                return "TARDIS Chameleon Circuit"; // 1966
            }
            case "TARDIS Biome Reader", "Emerald Upgrade" -> {
                return "Emerald Environment Circuit"; // 1972
            }
            case "Rift Manipulator" -> {
                return "Rift Circuit"; // 1983
            }
            case "Admin Upgrade" -> {
                return "Server Admin Circuit";
            }
            case "Bio-scanner Upgrade" -> {
                return "Bio-scanner Circuit";
            }
            case "Redstone Upgrade" -> {
                return "Redstone Activator Circuit";
            }
            case "Diamond Upgrade" -> {
                return "Diamond Disruptor Circuit";
            }
            case "Painter Upgrade" -> {
                return "Painter Circuit";
            }
            case "Ignite Upgrade" -> {
                return "Ignite Circuit";
            }
            case "Pickup Arrows Upgrade" -> {
                return "Pickup Arrows Circuit";
            }
            case "Knockback Upgrade" -> {
                return "Knockback Circuit";
            }
            case "Brush Upgrade" -> {
                return "Brush Circuit";
            }
            case "Conversion Upgrade" -> {
                return "Conversion Circuit";
            }
            default -> {  // TARDIS Stattenheim Circuit"
                if (quartzCount == 0) {
                    return "TARDIS Locator Circuit"; // 1965
                } else {
                    return "TARDIS Materialisation Circuit"; // 1964
                }
            }
        }
    }
}
