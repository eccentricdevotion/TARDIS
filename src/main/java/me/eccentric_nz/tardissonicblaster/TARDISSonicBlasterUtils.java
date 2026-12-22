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
package me.eccentric_nz.tardissonicblaster;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * Item helpers. Identity and charge live in the item's PersistentDataContainer, so
 * renaming a golden hoe in an anvil can't fake a blaster, and no database lookup is
 * needed on every click.
 *
 * @author eccentric_nz
 */
public class TARDISSonicBlasterUtils {

    private static NamespacedKey blasterKey;
    private static NamespacedKey batteryKey;
    private static NamespacedKey chargeKey;

    /**
     * Must be called before any recipe is built or any item is checked.
     */
    public static void init(TARDIS plugin) {
        blasterKey = new NamespacedKey(plugin, "is_sonic_blaster");
        batteryKey = new NamespacedKey(plugin, "is_blaster_battery");
        chargeKey = new NamespacedKey(plugin, "blaster_charge");
    }

    public static void markBlaster(ItemStack item) {
        item.editMeta(meta -> meta.getPersistentDataContainer().set(blasterKey, PersistentDataType.BYTE, (byte) 1));
    }

    public static void markBattery(ItemStack item) {
        item.editMeta(meta -> meta.getPersistentDataContainer().set(batteryKey, PersistentDataType.BYTE, (byte) 1));
    }

    public static boolean isBlaster(ItemStack item) {
        if (item.getType() != Material.GOLDEN_HOE || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer().has(blasterKey, PersistentDataType.BYTE);
    }

    public static boolean isBattery(ItemStack item) {
        if (item.getType() != Material.BUCKET || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer().has(batteryKey, PersistentDataType.BYTE);
    }

    public static int getCharge(ItemStack blaster) {
        ItemMeta meta = blaster.getItemMeta();
        if (meta == null) {
            return 0;
        }
        return meta.getPersistentDataContainer().getOrDefault(chargeKey, PersistentDataType.INTEGER, 0);
    }

    public static void setCharge(ItemStack blaster, int charge) {
        blaster.editMeta(meta -> meta.getPersistentDataContainer().set(chargeKey, PersistentDataType.INTEGER, Math.max(0, charge)));
    }
}
