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
import me.eccentric_nz.TARDIS.database.resultset.ResultSetDoors;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.move.DoorListener;
import me.eccentric_nz.TARDIS.travel.TARDISDoorLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;

/**
 * @author eccentric_nz
 */
public class TARDISRideableMobListener implements Listener {

    private final TARDIS plugin;
    private final List<EntityType> rideable = List.of(
            EntityType.CAMEL,
            EntityType.DONKEY,
            EntityType.HORSE,
            EntityType.LLAMA,
            EntityType.MULE,
            EntityType.PIG,
            EntityType.SKELETON_HORSE,
            EntityType.STRIDER,
            EntityType.ZOMBIE_HORSE
    );

    public TARDISRideableMobListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInteract(EntityInteractEvent event) {
        Entity e = event.getEntity();
        EntityType type = e.getType();
        if (rideable.contains(type)) {
            Material m = event.getBlock().getType();
            Entity passenger = (!e.getPassengers().isEmpty()) ? e.getPassengers().getFirst() : null;
            if (passenger != null && m.equals(Material.OAK_PRESSURE_PLATE)) {
                if (passenger instanceof Player p) {
                    String pworld = p.getLocation().getWorld().getKey().getKey();
                    HashMap<String, Object> wherep = new HashMap<>();
                    wherep.put("uuid", p.getUniqueId().toString());
                    ResultSetTravellers rst = new ResultSetTravellers(plugin, wherep, false);
                    if (rst.resultSet() && pworld.contains("tardis")) {
                        int id = rst.getTardis_id();
                        HashMap<String, Object> whered = new HashMap<>();
                        whered.put("tardis_id", id);
                        whered.put("door_type", 1);
                        ResultSetDoors rsd = new ResultSetDoors(plugin, whered, false);
                        if (rsd.resultSet() && rsd.isLocked()) {
                            plugin.getMessenger().send(p, TardisModule.TARDIS, "DOOR_NEED_UNLOCK");
                            return;
                        }
                        // get spawn location
                        TARDISDoorLocation dl = DoorListener.getDoor(0, id);
                        Location l = dl.getLocation();
                        // set the horse's direction as you would for a player when exiting
                        switch (dl.getDirection()) {
                            case NORTH -> {
                                l.setZ(l.getZ() + 5);
                                l.setYaw(0.0f);
                            }
                            case WEST -> {
                                l.setX(l.getX() + 5);
                                l.setYaw(270.0f);
                            }
                            case SOUTH -> {
                                l.setZ(l.getZ() - 5);
                                l.setYaw(180.0f);
                            }
                            default -> {
                                l.setX(l.getX() - 5);
                                l.setYaw(90.0f);
                            }
                        }
                        // eject player, then move the same mount outside
                        if (e.eject()) {
                            if (e instanceof LivingEntity living && living.isLeashed()) {
                                if (living.getLeashHolder() instanceof LeashHitch hitch) {
                                    hitch.remove();
                                }
                                living.setLeashHolder(null);
                                p.getInventory().addItem(ItemStack.of(Material.LEAD));
                            }
                            e.teleportAsync(l).thenAccept(success -> {
                                if (!success) {
                                    return;
                                }
                                // riding an untamed horse or camel out claims it
                                if (e instanceof AbstractHorse horse && !(horse instanceof Llama) && !horse.isTamed()) {
                                    horse.setTamed(true);
                                    horse.setOwner(p);
                                }
                                if (e instanceof Mob mob) {
                                    mob.setPersistenceRequired(false);
                                    mob.setPersistent(true);
                                }
                                // teleport player and remove from travellers table
                                plugin.getGeneralKeeper().getDoorListener().movePlayer(p, l, true, p.getWorld(), false, 0, true, false, id);
                                HashMap<String, Object> where = new HashMap<>();
                                where.put("uuid", p.getUniqueId().toString());
                                plugin.getQueryFactory().doDelete("travellers", where);
                                // set player as passenger
                                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> e.addPassenger(p), 10L);
                            });
                        }
                    }
                }
            }
        }
    }
}
