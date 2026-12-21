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
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

public class TARDISVastialListener implements Listener {

    private final TARDIS plugin;

    public TARDISVastialListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onWhiteConcretePowderMine(BlockBreakEvent event) {
        Location location = event.getBlock().getLocation();
        String key = location.getWorld().getKey().getKey();
        if (!key.equals("telos") && !key.equals("whoniverse")) {
            return;
        }
        if (!event.getBlock().getType().equals(Material.WHITE_CONCRETE_POWDER)) {
            return;
        }
        if (key.equals("whoniverse")) {
            for (PlayableRegion region : CompositeGrid.PLAYABLE) {
                if (region.contains(location) && !region.id().equals("Telos")) {
                    return;
                }
            }
        }
        if (TARDISConstants.RANDOM.nextInt(100) < plugin.getPlanetsConfig().getInt("planets.telos.vastial.gunpowder_chance")) {
            int size = event.getBlock().getDrops().size();
            event.getBlock().getDrops().clear();
            location.getWorld().dropItemNaturally(location, ItemStack.of(Material.GUNPOWDER, size));
        }
    }
}
