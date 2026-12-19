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
import io.papermc.paper.datacomponent.item.Weapon;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.CraftingDifficulty;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

/*
easy_shape:RIR,RIR,-S-
easy_ingredients.R:LAVA_BUCKET=Rust Bucket
easy_ingredients.I:IRON_INGOT
easy_ingredients.S:STICK
hard_shape:RIR,RIR,DSD
hard_ingredients.R:LAVA_BUCKET=Rust Bucket
hard_ingredients.I:IRON_INGOT
hard_ingredients.D:DIAMOND
hard_ingredients.S:STICK
result:IRON_SWORD
amount:1
lore:Dalek Virus Dispenser
*/

public class RustPlagueSwordRecipe {

    private final TARDIS plugin;

    public RustPlagueSwordRecipe(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void addRecipe() {
        ItemStack is = ItemStack.of(Material.IRON_SWORD, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Rust Plague Sword"));
        is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Rust Plague Sword")
                .build());
        is.setData(DataComponentTypes.LORE, ItemLore.lore().addLine(Component.text("Dalek Virus Dispenser")).build());
        // set weapon component
        Weapon weapon = Weapon.weapon()
                .itemDamagePerAttack(8)
                .build();
        is.setData(DataComponentTypes.WEAPON, weapon);
        NamespacedKey key = new NamespacedKey(plugin, "rust_plague_sword");
        ShapedRecipe r = new ShapedRecipe(key, is);
        ItemStack exact = ItemStack.of(Material.LAVA_BUCKET, 1);
        exact.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Rust Bucket"));
        exact.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Rust Bucket")
                .build());
        if (plugin.getCraftingDifficulty() == CraftingDifficulty.HARD) {
            r.shape("RIR", "RIR", "DSD");
            r.setIngredient('D', Material.DIAMOND);
        } else {
            r.shape("RIR", "RIR", " S ");
        }
        r.setIngredient('R', RecipeChoice.exactChoice(exact));
        r.setIngredient('I', Material.IRON_INGOT);
        r.setIngredient('S', Material.STICK);
        plugin.getServer().addRecipe(r);
        plugin.getFigura().getShapedRecipes().put("Rust Plague Sword", r);
    }
}
