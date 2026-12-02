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
package me.eccentric_nz.tardisweepingangels.equip;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.keys.*;
import me.eccentric_nz.tardisweepingangels.TARDISWeepingAngels;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * @author eccentric_nz
 */
public class Equipper {

    private final Monster monster;
    private final LivingEntity le;
    private final boolean disguise;

    public Equipper(Monster monster, LivingEntity le, boolean disguise) {
        this.monster = monster;
        this.le = le;
        this.disguise = disguise;
    }

    public void setHelmetAndInvisibility() {
        // set persistent
        le.setPersistent(true);
        // set custom armour!
        EntityEquipment ee = setArmour(le, monster);
        // set age
        if (le instanceof Ageable ageable) {
            ageable.setAdult();
        }
        if (!(le instanceof Player)) {
            // make the entity invisible
            Bukkit.getScheduler().scheduleSyncDelayedTask(TARDIS.plugin, () -> {
                PotionEffect invisibility = new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 1, false, false);
                le.addPotionEffect(invisibility);
                PotionEffect resistance = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 360000, 3, false, false);
                le.addPotionEffect(resistance);
            });
        }
        // no boots
        ee.setBoots(null);
        // don't drop items when killed
        if (disguise) {
            PotionEffect potionEffect = new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 1, true, false);
            le.addPotionEffect(potionEffect);
        } else {
            ee.setItemInMainHandDropChance(0);
            ee.setItemInOffHandDropChance(0);
            ee.setHelmetDropChance(0);
            ee.setChestplateDropChance(0);
            ee.setLeggingsDropChance(0);
            // don't pick up items
            le.setCanPickupItems(false);
            // make silent
            le.setSilent(true);
            le.setCollidable(true);
            le.setPersistent(true);
            // set TWA data
            le.getPersistentDataContainer().set(TARDISWeepingAngels.PDC_KEYS.get(monster), PersistentDataType.INTEGER, monster.ordinal());
        }
    }

    private EntityEquipment setArmour(LivingEntity entity, Monster monster) {
        EntityEquipment ee = entity.getEquipment();
        NamespacedKey armourKey = new ArmourEquipper().dress(entity, monster);
        // hands / weapons if needed
        ItemStack hand = null;
        ItemStack offhand = null;
        switch (monster) {
            case ANGEL_OF_LIBERTY -> {
                // torch
                hand = ItemStack.of(Material.TORCH);
                hand.setData(DataComponentTypes.ITEM_MODEL, Features.ANGEL_OF_LIBERTY_TORCH.getKey());
                if (!disguise) {
                    // set entity scale
                    entity.getAttribute(Attribute.SCALE).setBaseValue(2.5d);
                }
            }
            case THE_BEAST -> {
                if (!disguise) {
                    // set entity scale
                    entity.getAttribute(Attribute.SCALE).setBaseValue(2.5d);
                }
            }
            case CLAWRANTULAR -> {
                // organic claw
                hand = ItemStack.of(Material.IRON_NUGGET);
                hand.setData(DataComponentTypes.ITEM_MODEL, ClawrantularVariant.CLAWRANTULAR_ARM.getKey());
                // metal claw
                offhand = ItemStack.of(Material.IRON_NUGGET);
                offhand.setData(DataComponentTypes.ITEM_MODEL, ClawrantularVariant.CLAWRANTULAR_CLAW.getKey());
            }
            case CLOCKWORK_DROID -> {
                ArmourVariant variant = getVariant(armourKey);
                // key
                hand = ItemStack.of(Material.GOLD_NUGGET);
                hand.setData(DataComponentTypes.ITEM_MODEL, variant.equals(ArmourVariant.CLOCKWORK_DROID) ? DroidVariant.CLOCKWORK_DROID_KEY.getKey() : DroidVariant.CLOCKWORK_DROID_FEMALE_KEY.getKey());
            }
            case CYBERMAN -> {
                ArmourVariant variant = getVariant(armourKey);
                switch (variant) {
                    case CYBERMAN -> {
                        // weapon
                        hand = ItemStack.of(Material.IRON_NUGGET);
                        hand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.CYBER_WEAPON.getKey());
                    }
                    case WOOD_CYBERMAN -> {
                        // weapon
                        hand = ItemStack.of(Material.SPRUCE_BUTTON);
                        hand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.WOOD_CYBER_WEAPON.getKey());
                    }
                    case CYBERMAN_INVASION -> {
                        hand = ItemStack.of(Material.IRON_NUGGET);
                        hand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.CYBERMAN_INVASION_ARM.getKey());
                        offhand = ItemStack.of(Material.IRON_NUGGET);
                        offhand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.CYBERMAN_INVASION_ARM.getKey());
                    }
                    case CYBER_LORD, CYBERMAN_RISE, CYBERMAN_MOONBASE -> {
                        hand = ItemStack.of(Material.IRON_NUGGET);
                        hand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.CYBERMAN_RISE_ARM.getKey());
                        offhand = ItemStack.of(Material.IRON_NUGGET);
                        offhand.setData(DataComponentTypes.ITEM_MODEL, CybermanVariant.CYBERMAN_RISE_ARM.getKey());
                    }
                    default -> {
                    }
                }
            }
            case EMPTY_CHILD -> {
                if (!disguise) {
                    // set entity scale
                    entity.getAttribute(Attribute.SCALE).setBaseValue(0.725d);
                }
            }
            case HATH -> {
                // weapon
                hand = ItemStack.of(monster.getMaterial());
                hand.setData(DataComponentTypes.ITEM_MODEL, HathVariant.HATH_WEAPON.getKey());
            }
            case HEADLESS_MONK -> {
                // sword
                hand = ItemStack.of(Material.GOLDEN_SWORD);
                hand.setData(DataComponentTypes.ITEM_MODEL, MonkVariant.HEADLESS_MONK_SWORD.getKey());
            }
            case ICE_WARRIOR -> {
                // dagger
                hand = ItemStack.of(Material.IRON_SWORD);
                hand.setData(DataComponentTypes.ITEM_MODEL, IceWarriorVariant.ICE_WARRIOR_DAGGER.getKey());
            }
            case JUDOON -> {
                // weapon
                hand = ItemStack.of(Material.END_ROD);
                hand.setData(DataComponentTypes.ITEM_MODEL, JudoonVariant.JUDOON_WEAPON_RESTING.getKey());
            }
            case MIRE -> {
                // both hands/arms
                hand = ItemStack.of(Material.NETHERITE_SCRAP);
                hand.setData(DataComponentTypes.ITEM_MODEL, MireVariant.MIRE_RIGHT_ARM.getKey());
                offhand = ItemStack.of(Material.NETHERITE_SCRAP);
                offhand.setData(DataComponentTypes.ITEM_MODEL, MireVariant.MIRE_LEFT_ARM.getKey());
            }
            case SEA_DEVIL -> {
                // invisible trident
                hand = ItemStack.of(Material.TRIDENT, 1);
                hand.setData(DataComponentTypes.ITEM_MODEL, DalekVariant.DALEK_BOW.getKey());
            }
            case SILENT -> {
                // both hands
                hand = ItemStack.of(Material.END_STONE_BRICK_SLAB);
                hand.setData(DataComponentTypes.ITEM_MODEL, SilentVariant.SILENCE_HAND.getKey());
                offhand = ItemStack.of(Material.END_STONE_BRICK_SLAB);
                offhand.setData(DataComponentTypes.ITEM_MODEL, SilentVariant.SILENCE_OFFHAND.getKey());
            }
            case SILURIAN -> {
                // gun
                hand = ItemStack.of(Material.BOW, 1);
                hand.setData(DataComponentTypes.ITEM_MODEL, SilurianVariant.SILURIAN_GUN.getKey());
            }
            case SLITHEEN -> {
                // both hands
                hand = ItemStack.of(Material.TURTLE_EGG);
                hand.setData(DataComponentTypes.ITEM_MODEL, SlitheenVariant.SLITHEEN_CLAW_RIGHT.getKey());
                offhand = ItemStack.of(Material.TURTLE_EGG);
                offhand.setData(DataComponentTypes.ITEM_MODEL, SlitheenVariant.SLITHEEN_CLAW_LEFT.getKey());
            }
            case SONTARAN -> {
                // weapon
                hand = ItemStack.of(Material.END_ROD);
                hand.setData(DataComponentTypes.ITEM_MODEL, SontaranVariant.SONTARAN_WEAPON.getKey());
            }
            default -> {
            }
        }
        ee.setItemInMainHand(hand);
        ee.setItemInOffHand(offhand);
        return ee;
    }

    private ArmourVariant getVariant(NamespacedKey key) {
        for (ArmourVariant v : ArmourVariant.values()) {
            if (v.getKey().equals(key)) {
                return v;
            }
        }
        return null;
    }
}
