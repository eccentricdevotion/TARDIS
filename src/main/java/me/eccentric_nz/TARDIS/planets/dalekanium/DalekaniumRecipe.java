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

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.Base64;
import java.util.Locale;

public class DalekaniumRecipe {

    private final TARDIS plugin;
    private final String SERIALIZED = "H4sIAAAAAAAA/2WPTW4CMQyF30Ch07ADsWLbU7DmDN2OrIwBi8RGiQd6m161YQUSG0uWP7+fAMyxOpDTD5cqpsDmr8dMRqyzKMdCR98Xug9STOdYRJvUAXQBIVq+mrJ67fD9pFnjmdRzOwynJG3ajUuRkdvT9snFqbrlQSlzh6U4JYno8eH86wgHSnwhlSn3D9dkBYv7WZwRsHsTyTZyGsbW4wuf1YvoqfaPmK9Cbf8Hzo1+QfAAAAA=";
    public ItemStack DALEKANIUM = ItemStack.deserializeBytes(Base64.getDecoder().decode(SERIALIZED));

    public DalekaniumRecipe(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void register(String name, ItemStack result, String s1, String s2, String s3) {
        NamespacedKey key = new NamespacedKey(plugin, "dalekanium_" + name.toLowerCase(Locale.ROOT));
        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape(s1, s2, s3);
        recipe.setIngredient('D', RecipeChoice.exactChoice(DALEKANIUM));
        if (s3.contains("S")) {
            recipe.setIngredient('S', Material.STICK);
        }
        plugin.getServer().addRecipe(recipe);
        plugin.getFigura().getShapedRecipes().put("Dalekanium " + name, recipe);
    }
}
