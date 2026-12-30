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
package me.eccentric_nz.TARDIS.mobfarming;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetDoors;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.move.DoorListener;
import me.eccentric_nz.TARDIS.travel.TARDISDoorLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Nautilus;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class NautilusEjector {

    public void transport(TARDIS plugin, Nautilus inner_nautilus, int id, Player player) {
        // get exit location
        HashMap<String, Object> whered = new HashMap<>();
        whered.put("tardis_id", id);
        whered.put("door_type", 1);
        ResultSetDoors rsd = new ResultSetDoors(plugin, whered, false);
        if (rsd.resultSet() && rsd.isLocked()) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "DOOR_NEED_UNLOCK");
            return;
        }
        // get the exit location
        TARDISDoorLocation dl = DoorListener.getDoor(0, id);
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
        World world = l.getWorld();
        // check there is a water block for the nautilus to be teleported to
        boolean water = false;
        while (!world.getChunkAt(l).isLoaded()) {
            world.getChunkAt(l).load();
        }
        for (BlockFace face : plugin.getGeneralKeeper().getSurrounding()) {
            if (l.getBlock().getRelative(BlockFace.DOWN).getRelative(face).getType() == Material.WATER) {
                water = true;
                break;
            }
        }
        if (!water) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NAUTILUS_WATER");
            return;
        }
        // eject player, then move the same nautilus outside
        if (inner_nautilus.eject()) {
            inner_nautilus.teleportAsync(l).thenAccept(success -> {
                if (!success) {
                    return;
                }
                // teleport player and remove from travellers table
                plugin.getGeneralKeeper().getDoorListener().movePlayer(player, l, true, player.getWorld(), false, 0, true, false, id);
                HashMap<String, Object> where = new HashMap<>();
                where.put("uuid", player.getUniqueId().toString());
                plugin.getQueryFactory().doDelete("travellers", where);
                // set player as passenger
                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> inner_nautilus.addPassenger(player), 10L);
            });
        }
    }
}
