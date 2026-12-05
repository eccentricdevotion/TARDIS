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
import me.eccentric_nz.TARDIS.custommodels.keys.ChameleonVariant;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.flight.vehicle.InterpolatedAnimation;
import me.eccentric_nz.TARDIS.flight.vehicle.VehicleUtility;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

public class MountCommand {

    private final TARDIS plugin;

    public MountCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void test(Player player, boolean mount) {
        if (mount) {
            // get the armour stand the player is looking at
            Location observerPos = player.getEyeLocation();
            RayTraceResult result = observerPos.getWorld().rayTraceEntities(observerPos, observerPos.getDirection(), 16.0d, (s) -> s.getType() == EntityType.ARMOR_STAND);
            if (result == null) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "WA_STAND");
                return;
            }
            ArmorStand as = (ArmorStand) result.getHitEntity();
            if (as != null) {
                ItemStack box = ItemStack.of(Material.BLUE_DYE, 1);
                box.setData(DataComponentTypes.ITEM_MODEL, ChameleonVariant.BLUE_CLOSED.getKey());
                ItemDisplay display = VehicleUtility.getItemDisplay(player, box, 1.75f);
                int period = 40;
                plugin.getTrackerKeeper().setAnimateTask(plugin.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, new InterpolatedAnimation(display, period), 5, period));
                as.addPassenger(player);
            }
        } else {
            // unmount
            for (Entity e : player.getPassengers()) {
                e.eject();
                e.remove();
            }
            Entity vehicle = player.getVehicle();
            vehicle.eject();
            plugin.getServer().getScheduler().cancelTask(plugin.getTrackerKeeper().getAnimateTask());
        }
    }
}
