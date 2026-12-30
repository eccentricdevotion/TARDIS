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
package me.eccentric_nz.TARDIS.listeners;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.move.DoorListener;
import me.eccentric_nz.TARDIS.travel.TARDISDoorLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

/**
 * @author eccentric_nz
 */
public class TARDISEjectListener implements Listener {

    private final TARDIS plugin;

    public TARDISEjectListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (!plugin.getTrackerKeeper().getEjecting().containsKey(uuid)) {
            return;
        }
        // check they are still in the TARDIS world - they could have exited after running the command
        if (!plugin.getUtils().inTARDISWorld(player)) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "EJECT_WORLD");
            return;
        }
        Entity ent = event.getRightClicked();
        // only living entities
        if (!(ent instanceof LivingEntity)) {
            return;
        }
        // get the exit location
        TARDISDoorLocation dl = DoorListener.getDoor(0, plugin.getTrackerKeeper().getEjecting().get(uuid));
        Location l = dl.getLocation();
        // set the entity's direction as you would for a player when exiting
        switch (dl.getDirection()) {
            case NORTH -> {
                l.setZ(l.getZ() + 2.5f);
                l.setYaw(0.0f);
            }
            case WEST -> {
                l.setX(l.getX() + 2.5f);
                l.setYaw(270.0f);
            }
            case SOUTH -> {
                l.setZ(l.getZ() - 2.5f);
                l.setYaw(180.0f);
            }
            default -> {
                l.setX(l.getX() - 2.5f);
                l.setYaw(90.0f);
            }
        }
        switch (ent.getType()) {
            // can't eject OPs or TARDIS admins
            case PLAYER -> {
                Player p = (Player) ent;
                if (p.isOp() || TARDISPermission.hasPermission(p, "tardis.admin")) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "EJECT_PLAYER");
                    return;
                }
                // check the clicked player is in a TARDIS world
                if (!plugin.getUtils().inTARDISWorld(p)) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "EJECT_WORLD");
                    return;
                }
                // get tardis_id of the TARDIS player is in
                HashMap<String, Object> wheret = new HashMap<>();
                wheret.put("uuid", p.getUniqueId().toString());
                ResultSetTravellers rst = new ResultSetTravellers(plugin, wheret, false);
                int id = rst.resultSet() ? rst.getTardis_id() : -1;
                // teleport player and remove from travellers table
                plugin.getGeneralKeeper().getDoorListener().movePlayer(p, l, true, p.getWorld(), false, 0, true, false, id);
                plugin.getMessenger().send(p, TardisModule.TARDIS, "EJECT_MESSAGE", player.getName());
                HashMap<String, Object> where = new HashMap<>();
                where.put("uuid", p.getUniqueId().toString());
                plugin.getQueryFactory().doDelete("travellers", where);
            }
            case DONKEY, HORSE, MULE, SKELETON_HORSE, ZOMBIE_HORSE -> plugin.getMessenger().send(player, TardisModule.TARDIS, "EJECT_HORSE");
            case NAUTILUS -> {
                // handled by NautilusEjector
            }
            case CAT, WOLF -> {
                // only the owner can eject them
                Tameable tamed = (Tameable) ent;
                if (tamed.isTamed() && tamed.getOwner() != null && tamed.getOwner().getUniqueId().equals(uuid)) {
                    eject(event, ent, l, player);
                }
            }
            case ALLAY, AXOLOTL, BEE, CAMEL, CHICKEN, COW, FROG, LLAMA, MOOSHROOM, PANDA, PARROT, PIG, POLAR_BEAR,
                 RABBIT, SHEEP, SNIFFER, STRIDER, SULFUR_CUBE, VILLAGER -> eject(event, ent, l, player);
            default -> plugin.getMessenger().send(player, TardisModule.TARDIS, "EJECT_NOT_VALID");
        }
        // stop tracking player
        plugin.getTrackerKeeper().getEjecting().remove(uuid);
    }

    private void eject(PlayerInteractAtEntityEvent event, Entity entity, Location destination, Player player) {
        // stop the click doing anything else, e.g. taking an allay's item or opening villager trades
        event.setCancelled(true);
        if (entity instanceof LivingEntity living && living.isLeashed()) {
            if (living.getLeashHolder() instanceof LeashHitch hitch) {
                hitch.remove();
            }
            living.setLeashHolder(null);
            player.getInventory().addItem(ItemStack.of(Material.LEAD));
        }
        entity.eject();
        entity.leaveVehicle();
        entity.teleportAsync(destination);
    }
}
