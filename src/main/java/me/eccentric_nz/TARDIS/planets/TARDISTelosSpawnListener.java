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
package me.eccentric_nz.TARDIS.planets;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class TARDISTelosSpawnListener implements Listener {

    private final TARDIS plugin;

    public TARDISTelosSpawnListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCybermanSpawn(CreatureSpawnEvent event) {
        if (!event.getLocation().getWorld().getKey().getKey().equalsIgnoreCase("telos")) {
            return;
        }
        CreatureSpawnEvent.SpawnReason spawnReason = event.getSpawnReason();
        // if configured prevent spawns (unless from spawners and plugins)
        if (!plugin.getPlanetsConfig().getBoolean("planets.telos.spawn_other_mobs") && spawnReason != CreatureSpawnEvent.SpawnReason.SPAWNER && spawnReason != CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
            return;
        }
        if (spawnReason == CreatureSpawnEvent.SpawnReason.SPAWNER) {
            if (!event.getEntity().getType().equals(EntityType.ZOMBIE)) {
                return;
            }
            LivingEntity le = event.getEntity();
            // it's a Cyberman - disguise it!
            plugin.getTardisAPI().setCyberEquipment(le, false);
        }
    }
}
