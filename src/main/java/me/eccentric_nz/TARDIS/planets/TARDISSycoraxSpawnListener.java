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
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import me.eccentric_nz.tardisweepingangels.equip.Equipper;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

/**
 * @author eccentric_nz
 */
public final class TARDISSycoraxSpawnListener implements Listener {

    private final TARDIS plugin;

    public TARDISSycoraxSpawnListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSycoraxSpawn(CreatureSpawnEvent event) {
        String key = event.getLocation().getWorld().getKey().getKey();
        if (!key.equals("sycorax") && !key.equals("whoniverse")) {
            return;
        }
        CreatureSpawnEvent.SpawnReason spawnReason = event.getSpawnReason();
        // if configured prevent spawns (unless from spawners and plugins)
        if (!plugin.getPlanetsConfig().getBoolean("planets.sycorax.spawn_other_mobs")
                && spawnReason != CreatureSpawnEvent.SpawnReason.SPAWNER
                && spawnReason != CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
            return;
        }
        if (spawnReason == CreatureSpawnEvent.SpawnReason.SPAWNER) {
            if (!event.getEntity().getType().equals(EntityType.ZOMBIE)) {
                return;
            }
            if (key.equals("whoniverse")) {
                for (PlayableRegion region : CompositeGrid.PLAYABLE) {
                    if (region.contains(event.getLocation()) && !region.id().equals("Sycorax")) {
                        return;
                    }
                }
            }
            LivingEntity le = event.getEntity();
            // it's a Cyberman - disguise it!
            new Equipper(Monster.SYCORAX, le, false).setHelmetAndInvisibility();
        }
    }
}
