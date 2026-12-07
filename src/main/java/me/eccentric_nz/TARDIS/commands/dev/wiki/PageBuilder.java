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
import io.papermc.paper.registry.TypedKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.RecipeItem;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class PageBuilder {

    private final TARDIS plugin;

    public PageBuilder(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void save(String filename, String contents) {
        File wikiDir = new File(plugin.getDataFolder() + File.separator + "wiki");
        if (!wikiDir.exists()) {
            boolean result = wikiDir.mkdir();
            if (result && wikiDir.setWritable(true) && wikiDir.setExecutable(true)) {
                plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Created wiki directory.");
            }
        }
        File file = new File(plugin.getDataFolder() + File.separator + "wiki" + File.separator + TARDISStringUtils.toLowercaseDashed(filename) + ".mdx");
        // save to file
        try {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
                bw.write(contents);
            }
        } catch (IOException e) {
            plugin.debug("Could not create and write to " + filename + "! " + e.getMessage());
        }
    }

    public String getLink(RecipeChoice choice) {
        String ingredient;
        String MINECRAFT = "[%s](https://minecraft.wiki/w/%s)";
        String link = MINECRAFT;
        if (choice instanceof RecipeChoice.ItemTypeChoice mat) {
            TypedKey<ItemType> firstItem = List.copyOf(mat.itemTypes().values()).getFirst();
            ingredient = TARDISStringUtils.capitalise(firstItem.key().value());
            // MINECRAFT = "[%s](https://minecraft.wiki/w/%s)";
            link = String.format(MINECRAFT, ingredient, ingredient.replaceAll(" ", "_"));
        }
        if (choice instanceof RecipeChoice.ExactChoice exact) {
            ItemStack is = exact.getChoices().getFirst();
            switch (is.getType()) {
                case POTION -> {
                    PotionContents pm = is.getData(DataComponentTypes.POTION_CONTENTS);
                    String potion = pm.potion().name();
                    ingredient = "Potion of " + TARDISStringUtils.capitalise(potion);
                    link = String.format(MINECRAFT, ingredient, ingredient.replaceAll(" ", "_"));
                }
                case ENCHANTED_BOOK -> {
                    ItemEnchantments bm = is.getData(DataComponentTypes.STORED_ENCHANTMENTS);
                    String enchant = bm.enchantments().keySet().stream().findFirst().toString();
                    String cap = TARDISStringUtils.capitalise(enchant);
                    ingredient = "Enchanted Book of " + cap;
                    link = String.format(MINECRAFT, ingredient, ingredient.replaceAll(" ", "_"));
                }
                default -> {
                    String dn = ComponentUtils.stripColour(is.getData(DataComponentTypes.CUSTOM_NAME));
                    RecipeItem recipeItem = RecipeItem.getByName(dn);
                    String folder = recipeItem.getCategory().toString().toLowerCase(Locale.ROOT);
                    String WIKI = "[%s](/recipes/%s/%s)";
                    link = String.format(WIKI, folder, dn, TARDISStringUtils.toLowercaseDashed(dn));
                }
            }
        }
        return link;
    }
}
