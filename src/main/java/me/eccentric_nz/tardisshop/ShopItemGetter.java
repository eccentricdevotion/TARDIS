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
package me.eccentric_nz.tardisshop;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.blueprints.BlueprintGetter;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemRegistry;
import me.eccentric_nz.TARDIS.customblocks.TARDISSeedDisplayItem;
import me.eccentric_nz.TARDIS.enumeration.Desktops;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.tardisweepingangels.utils.HeadBuilder;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ShopItemGetter {

    public static ItemStack getTWAItem(ShopItem item) {
        if (item.getMaterial() == Material.BONE) {
            // K9
            return HeadBuilder.getK9();
        } else {
            // Monster head
            String m = item.toString().replace("_HEAD", "");
            Monster monster = Monster.valueOf(m);
            return HeadBuilder.getItemStack(monster);
        }
    }

    public static ItemStack getSeedItem(ShopItem item) {
        String schematic = item.toString().replace("_SEED", "");
        if (Desktops.getBY_NAMES().containsKey(schematic)) {
            Schematic s = Desktops.getBY_NAMES().get(schematic);
            ItemStack is;
            NamespacedKey model = TARDISSeedDisplayItem.CUSTOM.getCustomModel();
            if (s.isCustom()) {
                is = ItemStack.of(s.getSeedMaterial(), 1);
            } else {
                try {
                    TARDISDisplayItem tdi = TARDISDisplayItemRegistry.valueOf(s.getPermission().toUpperCase(Locale.ROOT));
                    model = tdi.getCustomModel();
                    is = ItemStack.of(tdi.getMaterial(), 1);
                } catch (IllegalArgumentException e) {
                    TARDIS.plugin.debug("Could not get display item for console! " + e.getMessage());
                    is = ItemStack.of(TARDISSeedDisplayItem.CUSTOM.getMaterial(), 1);
                }
            }
            NamespacedKey finalModel = model;
            is.editPersistentDataContainer(pdc -> {
                pdc.set(TARDIS.plugin.getCustomBlockKey(), PersistentDataType.STRING, finalModel.getKey());
            });
            // set display name
            is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toGold("TARDIS Seed Block"));
            ItemLore lore = ItemLore.lore()
                    .addLine(Component.text(schematic))
                    .addLine(Component.text("Walls: ORANGE_WOOL"))
                    .addLine(Component.text("Floors: LIGHT_GRAY_WOOL"))
                    .addLine(Component.text("Chameleon: FACTORY"))
                    .build();
            is.setData(DataComponentTypes.LORE, lore);
            return is;
        }
        return null;
    }

    public static ItemStack getShapeItem(ShopItem item, Player player) {
        String name = item.getDisplayName();
        ItemStack result;
        if (name.endsWith("Save Storage Disk") || name.endsWith("Preset Storage Disk") || name.endsWith("Biome Storage Disk") || name.endsWith("Player Storage Disk") || name.endsWith("Bowl of Custard") || name.endsWith("Jelly Baby")) {
            ShapelessRecipe recipe = TARDIS.plugin.getIncomposita().getShapelessRecipes().get(name);
            result = recipe.getResult();
        } else {
            ShapedRecipe recipe = TARDIS.plugin.getFigura().getShapedRecipes().get(name);
            if (recipe == null) {
                return null;
            }
            result = recipe.getResult();
        }
        if (name.endsWith("TARDIS Invisibility Circuit")) {
            // set the second line of lore
            List<Component> lore = new ArrayList<>(result.getData(DataComponentTypes.LORE).lines());
            Component uses = (TARDIS.plugin.getConfig().getInt("circuits.uses.invisibility", 5) == 0 || !TARDIS.plugin.getConfig().getBoolean("circuits.damage"))
                    ? Component.text("unlimited", NamedTextColor.YELLOW)
                    : Component.text(TARDIS.plugin.getConfig().getString("circuits.uses.invisibility", "5"), NamedTextColor.YELLOW);
            lore.set(1, uses);
            result.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        }
        if (name.endsWith("Blank Storage Disk") || name.endsWith("Save Storage Disk") || name.endsWith("Preset Storage Disk") || name.endsWith("Biome Storage Disk") || name.endsWith("Player Storage Disk") || name.endsWith("Authorised Control Disk")) {
            result.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(TARDISConstants.HIDE)
                    .build());
        }
        if (name.endsWith("TARDIS Key") || name.endsWith("Authorised Control Disk")) {
            result.editPersistentDataContainer(pdc -> pdc.set(TARDIS.plugin.getTimeLordUuidKey(), TARDIS.plugin.getPersistentDataTypeUUID(), player.getUniqueId()));
            List<Component> lore;
            ItemLore itemLore = result.getData(DataComponentTypes.LORE);
            if (itemLore == null) {
                lore = new ArrayList<>();
            } else {
                lore = new ArrayList<>(result.getData(DataComponentTypes.LORE).lines());
            }
            String what = name.endsWith("TARDIS Key") ? "key" : "disk";
            lore.add(Component.text("This " + what + " belongs to", NamedTextColor.AQUA).decorate(TextDecoration.ITALIC));
            lore.add(Component.text(player.getName(), NamedTextColor.AQUA).decorate(TextDecoration.ITALIC));
            result.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        }
        return result;
    }

    public static ItemStack getBlueprintItem(ShopItem item, Player player) {
        return new BlueprintGetter().blueprintItem(item.toString(), player);
    }
}
