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
package me.eccentric_nz.TARDIS.commands;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;

public class GravityUtility {

    private final TARDIS plugin;
    private final HashMap<String, Double> gravityDirection = new HashMap<>();

    public GravityUtility(TARDIS plugin) {
        this.plugin = plugin;
        gravityDirection.put("down", 0D);
        gravityDirection.put("up", 1D);
        gravityDirection.put("north", 2D);
        gravityDirection.put("west", 3D);
        gravityDirection.put("south", 4D);
        gravityDirection.put("east", 5D);

    }

    public void make(Player player, String direction, double distance, double velocity) {
        if (!plugin.getConfig().getBoolean("allow.external_gravity")) {
            // check they are still in the TARDIS world
            if (!plugin.getUtils().inTARDISWorld(player)) {
                String mess_stub = (player.getLocation().getWorld().getKey().getKey().toLowerCase(Locale.ROOT).contains("tardis_world_")) ? "GRAVITY_OWN_WORLD" : "GRAVITY_A_WORLD";
                plugin.getMessenger().send(player, TardisModule.TARDIS, mess_stub);
                return;
            }
        }
        if (velocity > plugin.getConfig().getDouble("growth.gravity_max_velocity")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "GRAVITY_FAST");
            return;
        }
        UUID uuid = player.getUniqueId();
        plugin.getTrackerKeeper().getGravity().put(uuid, new Double[]{gravityDirection.get(direction), distance, velocity});
        plugin.getMessenger().send(player, TardisModule.TARDIS, "GRAVITY_CLICK_SAVE");
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> plugin.getTrackerKeeper().getGravity().remove(uuid), 1200L);

    }

    public void remove(Player player) {
        UUID uuid = player.getUniqueId();
        plugin.getTrackerKeeper().getGravity().put(uuid, new Double[]{6D});
        plugin.getMessenger().send(player, TardisModule.TARDIS, "GRAVITY_CLICK_REMOVE");
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> plugin.getTrackerKeeper().getGravity().remove(uuid), 1200L);
    }
}
