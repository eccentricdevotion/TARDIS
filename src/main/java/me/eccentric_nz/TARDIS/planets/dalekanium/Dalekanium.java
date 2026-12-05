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

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.registry.keys.tags.BlockTypeTagKeys;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Base64;

/**
 * Dalekanium — also spelt Dalekenium, and known to the Thals as Skaronium — is the metal of which Dalek casings are made,
 * as well as ships of the Dalek Fleet.
 *
 * @author eccentric_nz
 */
public class Dalekanium {

    public ItemStack getDalekanium() {
        ItemStack DALEKANIUM = ItemStack.of(Material.RAW_IRON);
        DALEKANIUM.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium"));
        DALEKANIUM.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium")
                .build());
        DALEKANIUM.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return DALEKANIUM;
    }

    public String serialise(ItemStack is) {
        return Base64.getEncoder().encodeToString(is.serializeAsBytes());
    }

    /**
     * Creates recipes for Dalekanium armour, tools, and weapons.
     * Sets armour durability, midway between Diamond and Netherite
     * Helmet - 365
     * Chestplate - 560
     * Leggings - 525
     * Boots - 455
     */
    public void addRecipes(TARDIS plugin) {
        DalekaniumItem builder = new DalekaniumItem();
        DalekaniumRecipe recipe = new DalekaniumRecipe(plugin);
        // ** armour **
        // helmet
        ItemStack helmet = builder.createCustomArmour("Helmet", 365, EquipmentSlot.HEAD);
        recipe.register("Helmet", helmet, "DDD", "D D", "   ");
        // chestplate
        ItemStack chestplate = builder.createCustomArmour("Chestplate", 560, EquipmentSlot.CHEST);
        recipe.register("Chestplate", chestplate, "D D", "DDD", "DDD");
        // leggings
        ItemStack leggings = builder.createCustomArmour("Leggings", 525, EquipmentSlot.LEGS);
        recipe.register("Leggings", leggings, "DDD", "D D", "D D");
        // boots
        ItemStack boots = builder.createCustomArmour("Boots", 455, EquipmentSlot.FEET);
        recipe.register("Boots", boots, "   ", "D D", "D D");
        // ** tools **
        // axe
        ItemStack axe = builder.createCustomTool(
                "Axe",
                BlockTypeTagKeys.MINEABLE_AXE,
                8.0f,
                5.0d,
                1.2d
        );
        recipe.register("Axe", axe, "DD ", "DS ", " S ");
        // pickaxe
        ItemStack pickaxe = builder.createCustomTool(
                "Pickaxe",
                BlockTypeTagKeys.MINEABLE_PICKAXE,
                8.0f,
                9.0d,
                1.0d
        );
        recipe.register("Pickaxe", pickaxe, "DDD", " S ", " S ");
        // hoe
        ItemStack hoe = builder.createCustomTool(
                "Hoe",
                BlockTypeTagKeys.MINEABLE_HOE,
                8.0f,
                1.0d,
                4.0d
        );
        recipe.register("Hoe", hoe, "DD ", " S ", " S ");
        // shovel
        ItemStack shovel = builder.createCustomTool(
                "Shovel",
                BlockTypeTagKeys.MINEABLE_SHOVEL,
                8.0f,
                5.5d,
                1.0d
        );
        recipe.register("Shovel", shovel, " D ", " S ", " S ");
        // ** weapons **
        // sword
        ItemStack sword = builder.createCustomSword();
        recipe.register("Sword", sword, " D ", " D ", " S ");
        // spear
        ItemStack spear = builder.createCustomSpear();
        recipe.register("Spear", spear, "  D", " S ", "S  ");
    }
}
