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
package me.eccentric_nz.TARDIS.commands.dev;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import me.eccentric_nz.tardisweepingangels.equip.ArmourStandEquipment;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;

public class RomanCommand {

    public void equip(Player player, String which) {
        // get the armour stand player is looking at
        Location observerPos = player.getEyeLocation();
        RayTraceResult result = observerPos.getWorld().rayTraceEntities(observerPos, observerPos.getDirection(), 16.0d, (s) -> s.getType() == EntityType.ARMOR_STAND);
        if (result == null) {
            TARDIS.plugin.getMessenger().send(player, TardisModule.TARDIS, "WA_STAND");
            return;
        }
        ArmorStand as = (ArmorStand) result.getHitEntity();
        if (as != null) {
            as.setArms(false);
            as.getPersistentDataContainer().set(TARDIS.plugin.getHeadBlockKey(), PersistentDataType.INTEGER, 1);
            ItemStack head = ItemStack.of(Material.CHISELED_QUARTZ_BLOCK, 1);
            head.setData(DataComponentTypes.CUSTOM_NAME, Component.text(TARDISStringUtils.capitalise(which)));
            head.setData(DataComponentTypes.ITEM_MODEL, new NamespacedKey(TARDIS.plugin, which));
            ArmourStandEquipment.setHelmetOnly(as, head);
        }
    }
}
