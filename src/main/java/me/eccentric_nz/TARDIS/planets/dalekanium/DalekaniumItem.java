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
import io.papermc.paper.datacomponent.item.*;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.BlockTypeKeys;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.keys.Whoniverse;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.util.TriState;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.BlockType;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;

public class DalekaniumItem {

    Repairable repairByItems = Repairable.repairable(RegistrySet.keySet(RegistryKey.ITEM, ItemTypeKeys.RAW_IRON));

    public ItemStack createCustomArmour(String name, int maxDurability, EquipmentSlot slot) {
        ItemStack armour = ItemStack.of(Material.RAW_COPPER, 1);
        armour.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium " + name));
        armour.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium " + name)
                .build());
        armour.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        armour.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(slot)
                .allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, TypedKey.create(RegistryKey.ENTITY_TYPE, EntityType.PLAYER.getKey())))
                .assetId(Whoniverse.DALEKANIUM.getKey())
                .dispensable(true)
                .build());
        armour.setData(DataComponentTypes.MAX_DAMAGE, maxDurability);
        armour.setData(DataComponentTypes.DAMAGE, 0);
        // allow enchanting table & set enchantability value
        armour.setData(DataComponentTypes.ENCHANTABLE, Enchantable.enchantable(12));
        // allow anvil repair using dalekanium (raw_iron)
        armour.setData(DataComponentTypes.REPAIRABLE, repairByItems);
        // add attributes
        double amount = 3.0;
        EquipmentSlotGroup group = EquipmentSlotGroup.ARMOR;
        switch (slot) {
            case FEET -> group = EquipmentSlotGroup.FEET;
            case HEAD -> group = EquipmentSlotGroup.HEAD;
            case CHEST -> {
                amount = 8.0;
                group = EquipmentSlotGroup.CHEST;
            }
            case LEGS -> {
                amount = 6.0;
                group = EquipmentSlotGroup.LEGS;
            }
        }
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.itemAttributes()
                .addModifier(
                        Attribute.ARMOR,
                        new AttributeModifier(
                                new NamespacedKey("tardis", name.toLowerCase(Locale.ROOT) + "_armor"),
                                amount,
                                AttributeModifier.Operation.ADD_NUMBER,
                                group
                        )
                )
                .addModifier(
                        Attribute.ARMOR_TOUGHNESS,
                        new AttributeModifier(
                                new NamespacedKey("tardis", name.toLowerCase(Locale.ROOT) + "_toughness"),
                                2.5,
                                AttributeModifier.Operation.ADD_NUMBER,
                                group
                        )
                )
                .build();
        armour.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
        // set pdc identifier for enchantments
        armour.editPersistentDataContainer(pdc ->
                pdc.set(TARDIS.plugin.getDalekaniumKey(), PersistentDataType.STRING, name.toLowerCase(Locale.ROOT))
        );
        return armour;
    }

    private ItemStack createBaseItem(String name, double attackDamage, double attackSpeed) {
        Material material = Material.valueOf("WOODEN_" + name.toUpperCase(Locale.ROOT));
        ItemStack item = ItemStack.of(material);
        item.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium " + name));
        item.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium " + name)
                .build());
        // set stack size to 1 & configure durability
        item.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        item.setData(DataComponentTypes.MAX_DAMAGE, 1796);
        item.setData(DataComponentTypes.DAMAGE, 0);
        // add Attack Damage & Attack Speed (Base player damage is 1.0, base speed is 4.0)
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.itemAttributes()
                .addModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                        NamespacedKey.minecraft("base_attack_damage"),
                        attackDamage - 1.0, // Vanilla displays (1.0 + modifier)
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND
                ))
                .addModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                        NamespacedKey.minecraft("base_attack_speed"),
                        attackSpeed - 4.0, // e.g., 1.6 speed -> -2.4 modifier
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND
                ))
                .build();
        item.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
        item.setData(DataComponentTypes.ENCHANTABLE, Enchantable.enchantable(12));
        // allow Anvil repair using Dalekanium (raw_iron)
        item.setData(DataComponentTypes.REPAIRABLE, repairByItems);
        // set pdc identifier for enchantments
        item.editPersistentDataContainer(pdc ->
                pdc.set(TARDIS.plugin.getDalekaniumKey(), PersistentDataType.STRING, name.toLowerCase(Locale.ROOT))
        );
        return item;
    }

    public ItemStack createCustomTool(String name, TagKey<BlockType> mineableTag, float miningSpeed, double damage, double speed) {
        ItemStack tool = createBaseItem(name, damage, speed);
        var blockRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK);
        Tool toolComponent = Tool.tool()
                .defaultMiningSpeed(1.0f)
                .damagePerBlock(1) // Lose 1 durability per block broken
                // boost speed & allow drops for the target tool tag
                .addRule(Tool.rule(
                        blockRegistry.getTag(mineableTag),
                        miningSpeed,
                        TriState.TRUE
                ))
                .build();
        tool.setData(DataComponentTypes.TOOL, toolComponent);
        if (name.equals("Axe")) {
            Weapon weapon = Weapon.weapon()
                    .itemDamagePerAttack(1)
                    .disableBlockingForSeconds(5.0f)
                    .build();
            tool.setData(DataComponentTypes.WEAPON, weapon);
        }
        return tool;
    }

    public ItemStack createCustomSword() {
        ItemStack sword = createBaseItem("Sword", 7.0, 1.6);
        // make attacks consume 1 durability
        Weapon weapon = Weapon.weapon()
                .itemDamagePerAttack(1)
                .disableBlockingForSeconds(0.0f)
                .build();
        sword.setData(DataComponentTypes.WEAPON, weapon);
        // fast cobweb breaking + 2 durability cost per block mined (like vanilla swords)
        Tool swordTool = Tool.tool()
                .damagePerBlock(2)
                .addRule(Tool.rule(
                        RegistrySet.keySet(RegistryKey.BLOCK, BlockTypeKeys.COBWEB),
                        15.0f,
                        TriState.TRUE
                ))
                .build();
        sword.setData(DataComponentTypes.TOOL, swordTool);
        return sword;
    }

    public ItemStack createCustomSpear() {
        ItemStack spear = createBaseItem("Spear", 6.0, 1.1);
        // deduct durability on hit
        spear.setData(DataComponentTypes.WEAPON, Weapon.weapon()
                .itemDamagePerAttack(1)
                .build());
        // stab animation & piercing thrust (hits entities in a line, prevents breaking blocks)
        spear.setData(DataComponentTypes.ATTACK_ANIMATION, SwingAnimation.swingAnimation()
                .type(SwingAnimation.Animation.STAB)
                .build());
        spear.setData(DataComponentTypes.PIERCING_WEAPON, PiercingWeapon.piercingWeapon()
                .dealsKnockback(true)
                .dismounts(false)
                .build());
        // momentum-based charge attack when holding right-click
        spear.setData(DataComponentTypes.KINETIC_WEAPON, KineticWeapon.kineticWeapon()
                .damageMultiplier(1.5f)
                .forwardMovement(0.5f)
                .build());
        spear.setData(DataComponentTypes.USE_EFFECTS, UseEffects.useEffects()
                .canSprint(true)
                .speedMultiplier(0.7f)
                .build());
        return spear;
    }
}
