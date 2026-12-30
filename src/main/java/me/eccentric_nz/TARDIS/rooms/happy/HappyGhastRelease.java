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
package me.eccentric_nz.TARDIS.rooms.happy;

import io.papermc.paper.entity.Leashable;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.mobfarming.HappyGhastUtils;
import me.eccentric_nz.TARDIS.move.DoorListener;
import me.eccentric_nz.TARDIS.travel.TARDISDoorLocation;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Switch;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;

public class HappyGhastRelease {

    private final TARDIS plugin;

    public HappyGhastRelease(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void undock(Block block, int id) {
        // only if unpowering the lever
        if (block.getBlockData() instanceof Switch lever && !lever.isPowered()) {
            return;
        }
        // find the happy ghast
        for (Entity e : block.getWorld().getNearbyEntities(block.getLocation(), 10, 10, 10)) {
            if (e instanceof HappyGhast ghast) {
                release(ghast, id);
            }
        }
    }

    private void release(HappyGhast ghast, int id) {
        // get the exit location
        TARDISDoorLocation dl = DoorListener.getDoor(0, id);
        Location l = dl.getLocation();
        // set the entity's direction as you would for a player when exiting
        switch (dl.getDirection()) {
            case NORTH -> {
                l.setZ(l.getZ() + 4.5f);
                l.setYaw(0.0f);
            }
            case WEST -> {
                l.setX(l.getX() + 4.5f);
                l.setYaw(270.0f);
            }
            case SOUTH -> {
                l.setZ(l.getZ() - 4.5f);
                l.setYaw(180.0f);
            }
            default -> {
                l.setX(l.getX() - 4.5f);
                l.setYaw(90.0f);
            }
        }
        // find any towed boat, and release all leads
        Leashable leashed = HappyGhastUtils.getLeashed(ghast);
        if (leashed != null) {
            leashed.setLeashHolder(null);
        }
        // entities can't change worlds while carrying passengers
        List<Entity> passengers = ghast.getPassengers();
        ghast.eject();
        ghast.teleportAsync(l).thenAccept(success -> {
            if (!success) {
                return;
            }
            ghast.setPersistenceRequired(true);
            ghast.setPersistent(true);
            if (leashed instanceof Boat boat) {
                boat.eject();
                boat.teleportAsync(l).thenAccept(moved -> {
                    if (moved) {
                        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> boat.setLeashHolder(ghast), 2L);
                    }
                });
            }
            for (Entity passenger : passengers) {
                passenger.teleportAsync(l.clone().add(0, 4, 0)).thenAccept(moved -> {
                    if (!moved) {
                        return;
                    }
                    plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> ghast.addPassenger(passenger), 2L);
                    // remove player from travellers table
                    if (passenger instanceof Player) {
                        HashMap<String, Object> where = new HashMap<>();
                        where.put("uuid", passenger.getUniqueId().toString());
                        plugin.getQueryFactory().doDelete("travellers", where);
                    }
                });
            }
        });
    }
}
