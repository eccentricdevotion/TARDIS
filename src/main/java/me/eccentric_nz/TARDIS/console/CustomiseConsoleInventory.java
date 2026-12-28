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
package me.eccentric_nz.TARDIS.console;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.console.models.ColourType;
import me.eccentric_nz.TARDIS.custommodels.GUIArs;
import me.eccentric_nz.TARDIS.custommodels.GUICompanion;
import me.eccentric_nz.TARDIS.custommodels.GUIItemFactory;
import me.eccentric_nz.TARDIS.rotors.Rotor;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class CustomiseConsoleInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final Inventory inventory;

    public CustomiseConsoleInventory(TARDIS plugin) {
        this.plugin = plugin;
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("Customise Console", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private ItemStack[] getItemStack() {
        ItemStack[] consoles = new ItemStack[54];
        // info
        ItemStack info = ItemStack.of(Material.BOOK, 1);
        info.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Instructions"));
        info.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(
                Component.text("Choose your desired time rotor"),
                Component.text("Choose your desired console"),
                Component.text("Click on the Save button"),
                Component.text("to apply your choices.")
        )));
        consoles[0] = info;
        // rotors
        int r = 9;
        for (Map.Entry<String,Rotor> rotor: Rotor.byName.entrySet()) {
            ItemStack is = ItemStack.of(Material.LIGHT_GRAY_DYE);
            is.setData(DataComponentTypes.ITEM_MODEL, rotor.getValue().offModel());
            is.setData(DataComponentTypes.CUSTOM_NAME, Component.text(TARDISStringUtils.capitalise(rotor.getKey())));
            consoles[r] = is;
            r++;
            if (r > 17) {
                break;
            }
        }
        // prev next
        // scroll left
        ItemStack scroll_left = ItemStack.of(GUIArs.BUTTON_SCROLL_L.material(), 1);
        scroll_left.setData(DataComponentTypes.CUSTOM_NAME, Component.text(plugin.getLanguage().getString("BUTTON_SCROLL_L", "Scroll left")));
        consoles[18] = scroll_left;
        // scroll right
        ItemStack scroll_right = ItemStack.of(GUIArs.BUTTON_SCROLL_R.material(), 1);
        scroll_right.setData(DataComponentTypes.CUSTOM_NAME, Component.text(plugin.getLanguage().getString("BUTTON_SCROLL_R", "Scroll right")));
        consoles[26] = scroll_right;
        // consoles
        int c = 27;
        for (Map.Entry<Material, NamespacedKey> colour : ColourType.BY_MATERIAL.entrySet()) {
            // get colour name
            String name = colour.getValue().getKey().replace("console_", "");
            ItemStack is = ItemStack.of(colour.getKey(), 1);
            String dn = TARDISStringUtils.capitalise(name) + " Console";
            is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite(dn));
            consoles[c] = is;
            c++;
            if (c > 35) {
                break;
            }
        }
        // scroll left
        consoles[36] = scroll_left;
        // scroll right
        consoles[44] = scroll_right;
        // save
        ItemStack save = ItemStack.of(Material.BOWL, 1);
        save.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Save"));
        consoles[49] = save;
        // close
        consoles[GUICompanion.BUTTON_CLOSE.slot()] = GUIItemFactory.close();

        return consoles;
    }
}
