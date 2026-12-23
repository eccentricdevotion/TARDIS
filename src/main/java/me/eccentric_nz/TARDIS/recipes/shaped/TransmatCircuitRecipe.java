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
package me.eccentric_nz.TARDIS.recipes.shaped;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.keys.CircuitVariant;
import me.eccentric_nz.TARDIS.enumeration.CraftingDifficulty;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.List;

/*
easy_shape:-C-,CHC,RCR
easy_ingredients.C:CHORUS_FRUIT
easy_ingredients.H:EMERLAD Hazandra
easy_ingredients.R:REPEATER
hard_shape:ECE,CHC,RCR
hard_ingredients.C:CHORUS_FRUIT
hard_ingredients.H:EMERLAD Hazandra
hard_ingredients.E:ENDER_PEARL
hard_ingredients.R:REPEATER
result:GLOWSTONE_DUST
amount:1
*/

public class TransmatCircuitRecipe {

    private final TARDIS plugin;

    public TransmatCircuitRecipe(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void addRecipe() {
        ItemStack is = ItemStack.of(Material.GLOWSTONE_DUST, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Transmat Circuit"));
        is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addFloats(CircuitVariant.TRANSMAT.getFloats())
                .addString("Transmat Circuit")
                .build());
        is.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                Component.text("Uses left"),
                Component.text("1", NamedTextColor.YELLOW)
        )));
        ItemStack exact = ItemStack.of(Material.EMERALD, 1);
        exact.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Hazandra"));
        exact.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Hazandra")
                .build());
        NamespacedKey key = new NamespacedKey(plugin, "transmat_circuit");
        ShapedRecipe r = new ShapedRecipe(key, is);
        if (plugin.getCraftingDifficulty() == CraftingDifficulty.HARD) {
            r.shape("ECE", "CHC", "RCR");
            r.setIngredient('E', Material.ENDER_PEARL);
        } else {
            r.shape(" C ", "CHC", "RCR");
        }
        r.setIngredient('C', Material.CHORUS_FRUIT);
        r.setIngredient('H', RecipeChoice.exactChoice(exact));
        r.setIngredient('R', Material.REPEATER);
        plugin.getServer().addRecipe(r);
        plugin.getFigura().getShapedRecipes().put("Transmat Circuit", r);
    }
}
