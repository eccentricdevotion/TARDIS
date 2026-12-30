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
package me.eccentric_nz.TARDIS.handles;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between inventory items and program blocks.
 */
final class HandlesItems {

    static final int PROGRAM_SIZE = 36;

    private static NamespacedKey key() {
        return new NamespacedKey(TARDIS.plugin, "handles_block");
    }

    static ItemStack create(HandlesBlock block) {
        Material material = block.getCategory() == HandlesCategory.BUTTON ? Material.BOWL : Material.PAPER;
        ItemStack is = ItemStack.of(material, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, Component.text(block.getDisplayName()));
        is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString(block.getDisplayName())
                .build());
        if (block.getLore() != null) {
            is.setData(DataComponentTypes.LORE, ItemLore.lore(block.getLore()));
        }
        if (block.getModel() != null) {
            is.setData(DataComponentTypes.ITEM_MODEL, block.getModel());
        }
        tag(is);
        return is;
    }

    /**
     * The message is kept in the lore, which is saved with the program.
     */
    static ItemStack text(Component message) {
        ItemStack is = create(HandlesBlock.TEXT);
        is.setData(DataComponentTypes.LORE, ItemLore.lore(List.of(message)));
        return is;
    }

    /**
     * Marks an item as belonging to the editor.
     */
    static ItemStack tag(ItemStack is) {
        is.editPersistentDataContainer(pdc -> pdc.set(key(), PersistentDataType.BYTE, (byte) 1));
        return is;
    }

    /**
     * @return true if the item is a block created by the editor, which must never reach a player's inventory
     */
    static boolean isEditorItem(ItemStack is) {
        return is != null && !is.isEmpty() && is.getPersistentDataContainer().has(key());
    }

    static HandlesBlock blockOf(ItemStack is) {
        if (is == null || is.isEmpty()) {
            return null;
        }
        Component name = is.getData(DataComponentTypes.CUSTOM_NAME);
        return name == null ? null : HandlesBlock.BY_NAME.get(ComponentUtils.stripColour(name));
    }

    static List<String> loreOf(ItemStack is) {
        List<String> lines = new ArrayList<>();
        ItemLore lore = is.getData(DataComponentTypes.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                lines.add(ComponentUtils.stripColour(line));
            }
        }
        return lines;
    }

    static List<HandlesToken> tokenise(ItemStack[] inventory) {
        List<HandlesToken> tokens = new ArrayList<>();
        for (int slot = 0; slot < Math.min(PROGRAM_SIZE, inventory.length); slot++) {
            ItemStack is = inventory[slot];
            if (is == null || is.isEmpty()) {
                continue;
            }
            HandlesBlock block = blockOf(is);
            if (block == null || block.getCategory() == HandlesCategory.BUTTON) {
                throw new HandlesProgramException("I don't recognise the item in row " + (slot / 9 + 1) + ", column " + (slot % 9 + 1) + "!");
            }
            tokens.add(new HandlesToken(block, slot, loreOf(is)));
        }
        return tokens;
    }
}
