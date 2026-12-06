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
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.Weapon;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Base64;

/**
 * Dark star alloy is a material that goes "through armour plating like a knife through people."
 * On Gallifrey, the Doctor gave the Master a brooch made out of dark star alloy. Missy used the brooch to pierce
 * a Dalek's casing, allowing the Daleks left on Skaro to rot and liquefy, to pass through the armour and kill the
 * creature within.
 *
 * @author eccentric_nz
 */
public class DarkStarAlloy {

    private static final String SERIALIZED = "H4sIAAAAAAAA/32RTU4CQRCFC1EYxoX/P4mauPAG7lip8QAmJmwnxXQJnekf0l0j4GW8ikezehSBQKxFb7rqey/v5QBt2H9GxgGFqL0DOPnMYEcrOLXaURnwjftUjn0RxxhUG/ZKXzsGgFYOeentxDtyHHtws9xH5qCHNVNhvdJvWtC5XOxksMvzCcHF2iqWVaHQ4og60EGb8A+X0EwGPT+hgJyc9VCp4h1NTT8Gr5eUIUYq1lAiFY1nyCxqN0anYCF+viEeJ0TqT/urfd/Mv9pX27Ub0qZ0DofL/SmhZCaxrwRscfbrG6C724bL9a/4A9cflHJvwd1KNa4UCbbSQTEyWl7/TiFoRdLP2XKvrCN7Wzi01IKOZjS6bCKhGcPBM4bq9pUx3D4a4+dZatn4AHvTsWYS/1cbJGmWjJhm7EE3St9uFLNkb4MG24ykwxyOX+qhGHmqq0rzIMUrjCO5VDr2FRqq0OnawoESZIohFNggJb6VSBfRpfkG10DpntICAAA=";
    public static ItemStack DARK_STAR_ALLOY = ItemStack.deserializeBytes(Base64.getDecoder().decode(SERIALIZED));

    public ItemStack getDarkStarAlloy() {
        ItemStack DARK_STAR_ALLOY = ItemStack.of(Material.ECHO_SHARD);
        DARK_STAR_ALLOY.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dark Star Alloy"));
        DARK_STAR_ALLOY.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dark Star Alloy")
                .build());
        DARK_STAR_ALLOY.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        DARK_STAR_ALLOY.editPersistentDataContainer(pdc ->
                pdc.set(TARDIS.plugin.getDalekaniumKey(), PersistentDataType.STRING, "dark_star_alloy")
        );
        // set stack size to 1 & configure durability
        DARK_STAR_ALLOY.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        DARK_STAR_ALLOY.setData(DataComponentTypes.MAX_DAMAGE, 1796);
        DARK_STAR_ALLOY.setData(DataComponentTypes.DAMAGE, 0);
        // make attacks consume 1 durability
        Weapon weapon = Weapon.weapon()
                .itemDamagePerAttack(1)
                .disableBlockingForSeconds(0.0f)
                .build();
        DARK_STAR_ALLOY.setData(DataComponentTypes.WEAPON, weapon);
        // add Attack Damage & Attack Speed (Base player damage is 1.0, base speed is 4.0)
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.itemAttributes()
                .addModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                        NamespacedKey.minecraft("base_attack_damage"),
                        6.0,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND
                ))
                .addModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                        NamespacedKey.minecraft("base_attack_speed"),
                        -2.4,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND
                ))
                .build();
        DARK_STAR_ALLOY.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
        return DARK_STAR_ALLOY;
    }

    public String serialise(ItemStack is) {
        return Base64.getEncoder().encodeToString(is.serializeAsBytes());
    }
}
