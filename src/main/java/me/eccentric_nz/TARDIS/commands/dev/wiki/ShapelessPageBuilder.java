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
package me.eccentric_nz.TARDIS.commands.dev.wiki;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.datacomponent.item.PotionContents;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.info.TARDISDescription;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;

import java.util.List;

public class ShapelessPageBuilder extends PageBuilder {

    private final TARDIS plugin;

    public ShapelessPageBuilder(TARDIS plugin) {
        super(plugin);
        this.plugin = plugin;
    }

    public void compile() {
        // all shapeless recipes
        for (String key : plugin.getIncomposita().getShapelessRecipes().keySet()) {
            plugin.debug(key);
            String data = formatShapeless(key);
            if (!data.isEmpty()) {
                save(TARDISStringUtils.toDashedLowercase(key), data);
            }
        }
    }

    private String formatShapeless(String item) {
        String crafting = TARDISStringUtils.toLowercaseDashed(item);
        // get ingredients
        String easyIngredients;
        // get recipe arrays
        String easyTable;
        easyIngredients = getIngredients(item);
        easyTable = getShapelessTable(item);
        String desc = String.format("The %s is used to ", item);
        try {
            String info = TARDISStringUtils.toEnumUppercase(item) + "_INFO";
            TARDISDescription description = TARDISDescription.valueOf(info);
            desc = description.getDesc();
        } catch (IllegalArgumentException ignored) {
        }
        String SHAPELESS = """
                ---
                layout: default
                title: %s
                ---

                import Recipe from "@site/src/components/Recipe";

                %s
                ===================

                %s

                ## Crafting
                            
                `/trecipe %s`

                | Ingredients | Crafting recipe |
                | ----------- | --------------- |
                | %s | <Recipe icons={%s} /> |
                """;
        // itemName, itemName, description, recipeCommand, List.of(spacedIngredientName, scoredIngredientName), List.of(scoredIngredientName...)
        return String.format(SHAPELESS, item, item, desc, crafting, easyIngredients, easyTable);
    }

    private String getIngredients(String item) {
        StringBuilder ingredientBuilder = new StringBuilder();
        String prefix = "";
        for (RecipeChoice choice : plugin.getIncomposita().getShapelessRecipes().get(item).getChoiceList()) {
            String link = getLink(choice);
            ingredientBuilder.append(prefix);
            prefix = "<br/>";
            ingredientBuilder.append(link);
        }
        return ingredientBuilder.toString();
    }

    private String getShapelessTable(String item) {
        StringBuilder tableBuilder = new StringBuilder("[");
        // get ingredient
        String dashed = "";
        List<RecipeChoice> shapeless = plugin.getIncomposita().getShapelessRecipes().get(item).getChoiceList();
        for (RecipeChoice choice : shapeless) {
            if (choice instanceof RecipeChoice.ItemTypeChoice mat) {
                dashed = TARDISStringUtils.toLowercaseDashed(TARDISStringUtils.capitalise(List.copyOf(mat.itemTypes().values()).getFirst().key().value()));
            }
            if (choice instanceof RecipeChoice.ExactChoice exact) {
                ItemStack is = exact.getChoices().getFirst();
                switch (is.getType()) {
                    case POTION -> {
                        PotionContents pm = is.getData(DataComponentTypes.POTION_CONTENTS);
                        String potion = pm.potion().name();
                        dashed = TARDISStringUtils.toLowercaseDashed("Potion of " + TARDISStringUtils.capitalise(potion));
                    }
                    case ENCHANTED_BOOK -> {
                        ItemEnchantments bm = is.getData(DataComponentTypes.STORED_ENCHANTMENTS);
                        String enchant = bm.enchantments().keySet().stream().findFirst().toString();
                        String cap = TARDISStringUtils.capitalise(enchant);
                        dashed = TARDISStringUtils.toLowercaseDashed("Enchanted Book of " + cap);
                    }
                    default -> dashed = TARDISStringUtils.toLowercaseDashed(ComponentUtils.stripColour(is.getData(DataComponentTypes.CUSTOM_NAME)));
                }
            }
            tableBuilder.append("'").append(dashed).append("'").append(",");
        }
        tableBuilder.append("'air',".repeat(Math.max(0, 9 - shapeless.size())));
        // get result
        String result = TARDISStringUtils.toLowercaseDashed(item);
        tableBuilder.append("'").append(result).append("'").append("]");
        return tableBuilder.toString();
    }
}
