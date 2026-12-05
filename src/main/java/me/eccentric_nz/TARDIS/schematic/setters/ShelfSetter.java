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
package me.eccentric_nz.TARDIS.schematic.setters;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bukkit.block.Block;
import org.bukkit.block.Shelf;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class ShelfSetter {

    public static void stock(Block block, JsonArray items) {
        Shelf shelf = (Shelf) block.getState();
        Inventory inventory = shelf.getInventory();
        for (int i = 0; i < 3; i++) {
            JsonObject item = items.get(i).getAsJsonObject();
            ItemStack is = ItemStackSetter.build(item);
            inventory.setItem(i, is);
        }
    }
}
