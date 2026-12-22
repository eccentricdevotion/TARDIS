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
import org.bukkit.FluidCollisionMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

/**
 * Left-click = blast (works at range, in air or on a block).
 * Right-click = restore the last cut.
 * Sneak + right-click with a Blaster Battery in the offhand = recharge.
 */
public class TARDISSonicBlasterListener implements Listener {

    private final BlasterSettings settings;
    private final TARDISSonicBlasterAction blaster;

    public TARDISSonicBlasterListener(TARDIS plugin, BlasterSettings settings) {
        this.settings = settings;
        this.blaster = new TARDISSonicBlasterAction(plugin, settings);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() == Action.PHYSICAL) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!TARDISSonicBlasterUtils.isBlaster(item)) {
            return;
        }
        // stop block breaking, hoe tilling and block interaction while holding the blaster
        event.setCancelled(true);
        Action action = event.getAction();
        if (action.isLeftClick()) {
            if (settings.isCoolingDown(player.getUniqueId())) {
                blaster.showCooldown(player);
                return;
            }
            // our own ray trace so the gun works beyond normal reach and when swinging at air
            RayTraceResult hit = player.rayTraceBlocks(settings.getMaxDistance(), FluidCollisionMode.NEVER);
            if (hit != null) {
                blaster.blast(player, item, hit);
            }
        } else if (action.isRightClick()) {
            if (player.isSneaking() && blaster.recharge(player, item)) {
                return;
            }
            if (settings.isCoolingDown(player.getUniqueId())) {
                blaster.showCooldown(player);
                return;
            }
            blaster.restore(player, item);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        settings.getHistory().load(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        settings.forget(event.getPlayer().getUniqueId());
    }
}
