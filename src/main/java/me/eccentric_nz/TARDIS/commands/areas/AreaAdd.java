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
package me.eccentric_nz.TARDIS.commands.areas;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetAreas;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class AreaAdd {

    public void setLocation(TARDIS plugin, String name, Player player) {
        // get area_id of specified area
        HashMap<String, Object> wherea = new HashMap<>();
        wherea.put("area_name", name);
        ResultSetAreas rsaId = new ResultSetAreas(plugin, wherea, false, false);
        if (!rsaId.resultSet()) {
            plugin.getMessenger().sendColouredCommand(player, "AREA_NOT_FOUND", "/tardis list areas", plugin);
            return;
        }
        if (rsaId.getArea().grid()) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "AREA_NOT_GRID");
            return;
        }
        // get player's location
        Location location = player.getLocation();
        HashMap<String, Object> add = new HashMap<>();
        add.put("area_id", rsaId.getArea().areaId());
        add.put("world", location.getWorld().getKey().asString());
        add.put("x", location.getBlockX());
        add.put("y", location.getBlockY());
        add.put("z", location.getBlockZ());
        plugin.getQueryFactory().doInsert("area_locations", add);
        plugin.getMessenger().send(player, TardisModule.TARDIS, "AREA_ADD_LOCATION", name);
    }
}
