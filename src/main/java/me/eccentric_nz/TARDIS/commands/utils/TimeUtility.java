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
package me.eccentric_nz.TARDIS.commands.utils;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetCurrentFromId;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.enumeration.Time;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class TimeUtility {

    public static void setTime(TARDIS plugin, int ticks, Player player) {
        World world = getWorld(plugin, player);
        if (world == null) {
            // can't change time in TARDIS world
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TIME_TARDIS");
            return;
        }
        world.setTime(ticks);
        plugin.getMessenger().send(player, TardisModule.TARDIS, "TIME_SET", String.format("%s", ticks), world.getKey().getKey());
    }

    public static void setTime(TARDIS plugin, String t, Player player) {
        World world = getWorld(plugin, player);
        if (world == null) {
            // can't change time in TARDIS world
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TIME_TARDIS");
            return;
        }
        Time time = Time.getByName().get(t);
        if (time != null) {
            long ticks = time.getTicks();
            world.setTime(ticks);
            plugin.getMessenger().send(player, TardisModule.TARDIS, "TIME_SET", String.format("%s", ticks), world.getKey().getKey());
        }
    }

    public static World getWorld(TARDIS plugin, Player player) {
        Location location = player.getLocation();
        World world = location.getWorld();
        if (plugin.getUtils().inTARDISWorld(player)) {
            // get TARDIS player is in
            int id = plugin.getTardisAPI().getIdOfTARDISPlayerIsIn(player);
            // get current TARDIS location
            ResultSetCurrentFromId rsc = new ResultSetCurrentFromId(plugin, id);
            if (rsc.resultSet()) {
                world = rsc.getCurrent().location().getWorld();
            } else {
                return null;
            }
        }
        return world;
    }
}
