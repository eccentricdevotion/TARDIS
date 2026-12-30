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
package me.eccentric_nz.TARDIS.commands.tardis;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.database.data.Transmat;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetDoors;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardisID;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTransmat;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTransmatList;
import me.eccentric_nz.TARDIS.desktop.PreviewData;
import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.planets.RoomsWorld;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.TARDIS.utility.TARDISStaticUtils;
import net.kyori.adventure.key.Key;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class TransmatUtility {

    public static void list(TARDIS plugin, Player player, int id) {
        Transmat transmat = null;
        if (plugin.getPlanetsConfig().getBoolean("planets.rooms.enabled") && plugin.getServer().getWorld(Key.key("rooms")) != null) {
            transmat = new RoomsWorld().getTransmat(plugin);
        }
        ResultSetTransmatList rslist = new ResultSetTransmatList(plugin, id);
        if (rslist.resultSet()) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT_LIST");
            for (Transmat t : rslist.getData()) {
                plugin.getMessenger().sendTransmat(player, t);
            }
            if (transmat != null) {
                plugin.getMessenger().sendTransmat(player, transmat);
            }
        } else {
            if (transmat != null) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT_LIST");
                plugin.getMessenger().sendTransmat(player, transmat);
            } else {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT_NO_LIST");
            }
        }
    }

    public static void toRoomsWorld(TARDIS plugin, Player player, int id) {
        if (!TARDISPermission.hasPermission(player, "tardis.transmat.rooms")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PERMS");
            return;
        }
        ResultSetTransmat rsm = new ResultSetTransmat(plugin, -1, "rooms");
        transmat(plugin, player, rsm);
        plugin.getTrackerKeeper().getPreviewers().put(player.getUniqueId(), new PreviewData(player.getLocation().clone(), player.getGameMode(), id));
        plugin.getMessenger().send(player, TardisModule.TARDIS, "PREVIEW_DONE");
    }

    public static void tp(TARDIS plugin, Player player, String to, Integer id) {
        if (to.equalsIgnoreCase("console")) {
            plugin.getGeneralKeeper().getRendererListener().transmat(player);
        } else {
            ResultSetTransmat rsm = new ResultSetTransmat(plugin, id, to);
            transmat(plugin, player, rsm);
        }
    }

    private static void transmat(TARDIS plugin, Player player, ResultSetTransmat rsm) {
        if (rsm.resultSet()) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT");
            Location tp_loc = rsm.getLocation();
            tp_loc.setYaw(rsm.getYaw());
            tp_loc.setPitch(player.getLocation().getPitch());
            plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                player.playSound(tp_loc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                player.teleport(tp_loc);
            }, 10L);
        } else {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT_NOT_FOUND");
        }
    }

    public static void transmat(TARDIS plugin, Player player) {
        String uuid = player.getUniqueId().toString();
        // get players TARDIS id
        ResultSetTardisID rst = new ResultSetTardisID(plugin);
        if (rst.fromUUID(uuid)) {
            int id = rst.getTardisId();
            HashMap<String, Object> wherei = new HashMap<>();
            wherei.put("door_type", 1);
            wherei.put("tardis_id", id);
            ResultSetDoors rsi = new ResultSetDoors(plugin, wherei, false);
            if (rsi.resultSet()) {
                COMPASS innerD = rsi.getDoor_direction();
                String doorLocStr = rsi.getDoor_location();
                World cw = TARDISStaticLocationGetters.getWorldFromSplitString(doorLocStr);
                Location tardis_loc = TARDISStaticLocationGetters.getLocationFromDB(doorLocStr);
                int x = tardis_loc.getBlockX();
                int z = tardis_loc.getBlockZ();
                switch (innerD) {
                    case NORTH -> {
                        // z -ve
                        tardis_loc.setX(x + 0.5);
                        tardis_loc.setZ(z - 0.5);
                    }
                    case EAST -> {
                        // x +ve
                        tardis_loc.setX(x + 1.5);
                        tardis_loc.setZ(z + 0.5);
                    }
                    case SOUTH -> {
                        // z +ve
                        tardis_loc.setX(x + 0.5);
                        tardis_loc.setZ(z + 1.5);
                    }
                    // WEST
                    default -> {
                        // x -ve
                        tardis_loc.setX(x - 0.5);
                        tardis_loc.setZ(z + 0.5);
                    }
                }
                // enter TARDIS!
                cw.getChunkAt(tardis_loc).load();
                float yaw = player.getLocation().getYaw();
                float pitch = player.getLocation().getPitch();
                tardis_loc.setPitch(pitch);
                // get players direction so we can adjust yaw if necessary
                COMPASS d = COMPASS.valueOf(TARDISStaticUtils.getPlayersDirection(player, false));
                if (!innerD.equals(d)) {
                    switch (d) {
                        case NORTH -> yaw += plugin.getGeneralKeeper().getDoorListener().adjustYaw[0][innerD.ordinal() / 2];
                        case WEST -> yaw += plugin.getGeneralKeeper().getDoorListener().adjustYaw[1][innerD.ordinal() / 2];
                        case SOUTH -> yaw += plugin.getGeneralKeeper().getDoorListener().adjustYaw[2][innerD.ordinal() / 2];
                        // EAST
                        default -> yaw += plugin.getGeneralKeeper().getDoorListener().adjustYaw[3][innerD.ordinal() / 2];
                    }
                }
                tardis_loc.setYaw(yaw);
                World playerWorld = player.getLocation().getWorld();
                plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT");
                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                    plugin.getGeneralKeeper().getDoorListener().movePlayer(player, tardis_loc, false, playerWorld, false, 3, true, false, id);
                    // put player into travellers table
                    HashMap<String, Object> set = new HashMap<>();
                    set.put("tardis_id", id);
                    set.put("uuid", player.getUniqueId().toString());
                    plugin.getQueryFactory().doInsert("travellers", set);
                }, 5L);
            }
        }
    }
}
