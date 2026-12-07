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
import me.eccentric_nz.TARDIS.areas.EditAreasInventory;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetAreas;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class AreaEdit {

    public void open(TARDIS plugin, String name, Player player) {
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
        // open edit gui to allow removal of added locations
        player.openInventory(new EditAreasInventory(plugin, rsaId.getArea().areaId()).getInventory());
    }
}
