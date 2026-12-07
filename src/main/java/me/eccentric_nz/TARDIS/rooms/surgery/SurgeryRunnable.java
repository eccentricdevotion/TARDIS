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
package me.eccentric_nz.TARDIS.rooms.surgery;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.rooms.kitchen.ChestData;
import me.eccentric_nz.TARDIS.rooms.kitchen.ChestUtility;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class SurgeryRunnable implements Runnable {

    private final TARDIS plugin;

    public SurgeryRunnable(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void run() {
        // get all players in TARDIS worlds
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player.getGameMode() != GameMode.SURVIVAL) {
                continue;
            }
            // must be in a TARDIS
            if (!plugin.getUtils().inTARDISWorld(player)) {
                continue;
            }
            // get the tardis the player is in
            int id = plugin.getTardisAPI().getIdOfTARDISPlayerIsIn(player.getUniqueId());
            // if there is a surgery room in the tardis
            ChestData chestData = ChestUtility.getSurgeryData(plugin, id);
            if (chestData.chest()) {
                Inventory inventory = ChestUtility.getChestInventory(chestData.location());
                // is the surgery chest empty - return
                if (inventory == null || inventory.isEmpty()) {
                    continue;
                }
                // do they have a potion effect?
                // is the effect a harmful one that can be reversed by drinking milk?
                List<PotionEffect> harmful = new ArrayList<>();
                for (PotionEffect effect : player.getActivePotionEffects()) {
                    if (effect.getType().getEffectCategory() == PotionEffectType.Category.HARMFUL) {
                        harmful.add(effect);
                    }
                }
                int slot;
                if (!harmful.isEmpty()) {
                    // does the surgery chest have milk in it
                    slot = inventory.first(Material.MILK_BUCKET);
                    if (slot == -1) {
                        continue;
                    }
                    // remove harmful effects from player
                    for (PotionEffect effect : harmful) {
                        player.removePotionEffect(effect.getType());
                    }
                    // remove milk bucket from chest - add one empty bucket
                    ChestUtility.removeItem(Material.MILK_BUCKET, chestData.location());
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "CLEARED");
                } else if (player.getHealth() < 2.0) { // else is the player's health below 2?
                    // does the surgery chest have healing potions in it?
                    HealingData healing = ChestUtility.getFirstHealingPotion(inventory);
                    if (healing != null) {
                        // heal the player
                        /*
                        1 => potion of healing I  4HP ❤️❤️
                        2 => potion of healing II 8HP ❤️❤️❤️❤️
                        */
                        int heal = healing.potency() * 4;
                        player.setHealth(player.getHealth() + heal);
                        // remove healing potion
                        ChestUtility.removeItem(healing.type(), chestData.location());
                        plugin.getMessenger().send(player, TardisModule.TARDIS, "HEAL", heal);
                    }
                }
            }
        }
    }
}
