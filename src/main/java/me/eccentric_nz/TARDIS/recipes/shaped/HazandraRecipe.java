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
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.CraftingDifficulty;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

/*
easy_shape:ARA,RDR,ARA
easy_ingredients.A:AMETHYST_SHARD
easy_ingredients.D:DIAMOND
easy_ingredients.R:REDSTONE
hard_shape:AGA,RDR,AGA
hard_ingredients.G:GLOWSTONE_DUST
easy_ingredients.A:AMETHYST_SHARD
easy_ingredients.D:DIAMOND
easy_ingredients.R:REDSTONE
result:EMERALD
amount:1
*/

public class HazandraRecipe {

    private final TARDIS plugin;

    public HazandraRecipe(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void addRecipe() {
        ItemStack is = ItemStack.of(Material.EMERALD, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Hazandra"));
        is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Hazandra")
                .build());
        NamespacedKey key = new NamespacedKey(plugin, "hazandra");
        ShapedRecipe r = new ShapedRecipe(key, is);
        if (plugin.getCraftingDifficulty() == CraftingDifficulty.HARD) {
            r.shape("AGA", "RDR", "AGA");
            r.setIngredient('G', Material.GLOWSTONE_DUST);
        } else {
            r.shape("ARA", "RDR", "ARA");
        }
        r.setIngredient('D', Material.DIAMOND);
        r.setIngredient('A', Material.AMETHYST_SHARD);
        r.setIngredient('R', Material.REDSTONE);
        plugin.getServer().addRecipe(r);
        plugin.getFigura().getShapedRecipes().put("Hazandra", r);
    }
}
