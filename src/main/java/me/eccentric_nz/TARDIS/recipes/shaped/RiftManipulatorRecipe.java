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
import me.eccentric_nz.TARDIS.custommodels.keys.CircuitVariant;
import me.eccentric_nz.TARDIS.enumeration.CraftingDifficulty;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

/*
easy_shape:-A-,ACA,RAR
easy_ingredients.A:NETHER_BRICK=Acid Battery
easy_ingredients.C:GLOWSTONE_DUST=Rift Circuit
easy_ingredients.R:REDSTONE
hard_shape:-A-,ACA,NAN
hard_ingredients.A:NETHER_BRICK=Acid Battery
hard_ingredients.C:GLOWSTONE_DUST=Rift Circuit
hard_ingredients.N:NETHER_STAR
result:BEACON
amount:1
*/

public class RiftManipulatorRecipe {

    private final TARDIS plugin;

    public RiftManipulatorRecipe(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void addRecipe() {
        ItemStack is = ItemStack.of(Material.BEACON, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Rift Manipulator"));
        is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Rift Manipulator")
                .build());
        NamespacedKey key = new NamespacedKey(plugin, "rift_manipulator");
        ShapedRecipe r = new ShapedRecipe(key, is);
        ItemStack rift = ItemStack.of(Material.GLOWSTONE_DUST, 1);
        rift.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Rift Circuit"));
        rift.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addFloats(CircuitVariant.RIFT.getFloats())
                .build());
        ItemStack acid = ItemStack.of(Material.NETHER_BRICK, 1);
        acid.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Acid Battery"));
        acid.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Acid Battery")
                .build());
        if (plugin.getCraftingDifficulty() == CraftingDifficulty.HARD) {
            r.shape(" A ", "ACA", "NAN");
            r.setIngredient('N', Material.NETHER_STAR);
        } else {
            r.shape(" A ", "ACA", "RAR");
            r.setIngredient('R', Material.REDSTONE);
        }
        r.setIngredient('A', RecipeChoice.exactChoice(acid));
        r.setIngredient('C', RecipeChoice.exactChoice(rift));
        plugin.getServer().addRecipe(r);
        plugin.getFigura().getShapedRecipes().put("Rift Manipulator", r);
    }
}
