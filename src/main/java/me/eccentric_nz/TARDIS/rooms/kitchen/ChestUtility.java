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
package me.eccentric_nz.TARDIS.rooms.kitchen;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.PotionContents;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetVault;
import me.eccentric_nz.TARDIS.enumeration.SmelterChest;
import me.eccentric_nz.TARDIS.rooms.surgery.HealingData;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

public class ChestUtility {

    public static ChestData getKitchenData(TARDIS plugin, int id) {
        ResultSetVault rs = new ResultSetVault(plugin);
        boolean has = rs.fromIdAndChestType(id, SmelterChest.KITCHEN);
        Location location = has ? TARDISStaticLocationGetters.getLocationFromBukkitString(rs.getLocation()) : null;
        return new ChestData(id, has, location);
    }

    public static ChestData getSurgeryData(TARDIS plugin, int id) {
        ResultSetVault rs = new ResultSetVault(plugin);
        boolean has = rs.fromIdAndChestType(id, SmelterChest.SURGERY);
        Location location = has ? TARDISStaticLocationGetters.getLocationFromBukkitString(rs.getLocation()) : null;
        return new ChestData(id, has, location);
    }

    public static Inventory getChestInventory(Location location) {
        Block block = location.getBlock();
        if (block.getState() instanceof Chest chest) {
            return chest.getInventory();
        }
        return null;
    }

    public static void removeItem(Material material, Location location) {
        Block block = location.getBlock();
        if (block.getState() instanceof Chest chest) {
            Inventory inventory = chest.getInventory();
            int slot = inventory.first(material);
            if (slot != -1) {
                ItemStack item = inventory.getItem(slot);
                boolean wasMilk = item.getType() == Material.MILK_BUCKET;
                boolean wasStew = item.getType() == Material.MUSHROOM_STEW || item.getType() == Material.RABBIT_STEW || item.getType() == Material.BEETROOT_SOUP;
                boolean wasHoney = item.getType() == Material.HONEY_BOTTLE;
                int amount = item.getAmount() - 1;
                if (amount > 0) {
                    item.setAmount(amount);
                } else {
                    inventory.setItem(slot, null);
                }
                // return containers
                if (wasMilk) {
                    inventory.addItem(ItemStack.of(Material.BUCKET, 1));
                } else if (wasStew) {
                    inventory.addItem(ItemStack.of(Material.BOWL, 1));
                } else if (wasHoney) {
                    inventory.addItem(ItemStack.of(Material.GLASS_BOTTLE, 1));
                }
            }
        }
    }

    public static HealingData getFirstHealingPotion(Inventory inventory) {
        int slot = -1;
        // loop through all items in the inventory
        for (ItemStack item : inventory.getContents()) {
            slot++;
            // skip empty slots
            if (item == null || item.isEmpty()) {
                continue;
            }
            // is it a regular, splash, or lingering potion
            if (item.getType() == Material.POTION || item.getType() == Material.SPLASH_POTION || item.getType() == Material.LINGERING_POTION) {
                // check if the item contains the POTION_CONTENTS component
                if (item.hasData(DataComponentTypes.POTION_CONTENTS)) {
                    PotionContents contents = item.getData(DataComponentTypes.POTION_CONTENTS);
                    if (contents != null && contents.potion() == PotionType.HEALING) {
                        for (PotionEffect effect : contents.allEffects()) {
                            if (effect.getType().equals(PotionEffectType.INSTANT_HEALTH)) {
                                // 0 = Level I, 1 = Level II, add 1 to make restoring health easier
                                return new HealingData(slot, item.getType(), effect.getAmplifier() + 1);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
}
