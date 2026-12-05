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
package me.eccentric_nz.TARDIS.schematic.getters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;

public class ItemStackGetter {

    public static JsonObject getJson(ItemStack item) {
        JsonObject object = new JsonObject();
        if (item != null) {
            Material type = item.getType();
            object.addProperty("item", type.toString());
            if (ComponentUtils.isModelled(item)) {
                object.addProperty("cmd", item.getData(DataComponentTypes.ITEM_MODEL).value());
            }
            if (item.hasData(DataComponentTypes.CUSTOM_NAME)) {
                object.addProperty("name", ComponentUtils.stripColour(item.getData(DataComponentTypes.CUSTOM_NAME)));
            }
            if (ComponentUtils.hasLore(item)) {
                JsonArray lore = new JsonArray();
                for (Component component : item.getData(DataComponentTypes.LORE).lines()) {
                    lore.add(ComponentUtils.stripColour(component));
                }
                object.add("lore", lore);
            }
            if (Tag.ITEMS_BANNERS.isTagged(type) && item.hasData(DataComponentTypes.BANNER_PATTERNS)) {
                JsonObject state = BannerGetter.getJson(item.getData(DataComponentTypes.BANNER_PATTERNS), null);
                object.add("banner", state);
            }
            if (type == Material.SHIELD && item.hasData(DataComponentTypes.BASE_COLOR)) {
                JsonObject state = BannerGetter.getJson(item.getData(DataComponentTypes.BANNER_PATTERNS), item.getData(DataComponentTypes.BASE_COLOR));
                object.add("banner", state);
            }
        }
        return object;
    }
}
