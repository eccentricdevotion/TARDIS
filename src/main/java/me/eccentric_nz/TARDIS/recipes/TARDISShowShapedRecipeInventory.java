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
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TARDISShowShapedRecipeInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final ShapedRecipe recipe;
    private final Inventory inventory;
    private final String str;
    private int rowWidth = 9;
    private final boolean pocket;

    public TARDISShowShapedRecipeInventory(TARDIS plugin, ShapedRecipe recipe, String str, boolean pocket) {
        this.plugin = plugin;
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
        String[] recipeShape = recipe.getShape();
        Map<Character, RecipeChoice> ingredientMap = recipe.getChoiceMap();
        int glowstoneCount = 0;
        for (int j = 0; j < recipeShape.length; j++) {
            for (int k = 0; k < recipeShape[j].length(); k++) {
                ItemStack item = null;
                RecipeChoice choice = ingredientMap.get(recipeShape[j].toCharArray()[k]);
                if (choice instanceof RecipeChoice.ExactChoice exact) {
                    item = exact.getChoices().getFirst();
                } else if (choice instanceof RecipeChoice.ItemTypeChoice i) {
                    ItemType type = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ITEM)
                            .get(i.itemTypes().values().iterator().next());
                    item = type.createItemStack();
                } else if (choice instanceof RecipeChoice.MaterialChoice mat) {
                    item = ItemStack.of(mat.getChoices().getFirst());
                }
                if (item == null) {
                    continue;
                }
                if (item.getType().equals(Material.GLOWSTONE_DUST) && !str.endsWith("Tie")) {
                    String dn = getDisplayName(str, glowstoneCount);
                    item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite(dn));
                    glowstoneCount++;
                }
                if (str.endsWith("TARDIS Remote Key")) {
                    Material material;
                    try {
                        material = Material.valueOf(plugin.getConfig().getString("preferences.key"));
                    } catch (IllegalArgumentException e) {
                        material = Material.GOLD_NUGGET;
                    }
                    if (item.getType().equals(material)) {
                        item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("TARDIS Key"));
                    }
                }
                if (str.equals("Acid Battery") && item.getType().equals(Material.WATER_BUCKET)) {
                    item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Acid Bucket"));
                }
                if (str.equals("Rift Manipulator") && item.getType().equals(Material.NETHER_BRICK)) {
                    item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Acid Battery"));
                }
                if (str.equals("Rust Plague Sword") && item.getType().equals(Material.LAVA_BUCKET)) {
                    item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Rust Bucket"));
                }
                stacks[j * rowWidth + k] = item;
            }
        }
        ItemStack result = recipe.getResult();
        result.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite(str));
        if (str.equals("TARDIS Invisibility Circuit")) {
            // set the second line of lore
            List<Component> lore = new ArrayList<>(result.getData(DataComponentTypes.LORE).lines());
            Component uses = (plugin.getConfig().getString("circuits.uses.invisibility", "5").equals("0") || !plugin.getConfig().getBoolean("circuits.damage"))
                    ? Component.text("unlimited", NamedTextColor.YELLOW)
                    : Component.text(plugin.getConfig().getString("circuits.uses.invisibility", "5"), NamedTextColor.YELLOW);
            lore.set(1, uses);
            result.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        }
        if (str.equals("Blank Storage Disk") || str.equals("Save Storage Disk") || str.equals("Preset Storage Disk") || str.equals("Biome Storage Disk") || str.equals("Player Storage Disk") || str.equals("Authorised Control Disk")) {
            result.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
        }
        if (str.startsWith("Door")) {
            String r = str.replace("Door ", "").toLowerCase(Locale.ROOT);
            if (r.equals("door")) {
                r = "tardis_door";
            }
            result.setData(DataComponentTypes.ITEM_MODEL, new NamespacedKey(plugin, r + "_closed"));
        }
        if (str.startsWith("Time Rotor")) {
            String r = str.replace("Time Rotor ", "").toLowerCase(Locale.ROOT);
            result.setData(DataComponentTypes.ITEM_MODEL, new NamespacedKey(plugin, "time_rotor_" + r + "_off"));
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
