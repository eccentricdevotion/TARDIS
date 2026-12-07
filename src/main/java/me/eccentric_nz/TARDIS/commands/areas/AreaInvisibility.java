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
import me.eccentric_nz.TARDIS.enumeration.ChameleonPreset;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;

public class AreaInvisibility {
    
    public void set(TARDIS plugin, String name, String value, Player player) {
        HashMap<String, Object> invisWhere = new HashMap<>();
        invisWhere.put("area_name", name);
        ResultSetAreas rsaInvis = new ResultSetAreas(plugin, invisWhere, false, false);
        if (!rsaInvis.resultSet()) {
            plugin.getMessenger().sendColouredCommand(player, "AREA_NOT_FOUND", "/tardis list areas", plugin);
            return;
        }
        value = value.toUpperCase(Locale.ROOT);
        if (!value.equals("ALLOW") && !value.equals("DENY")) {
            try {
                ChameleonPreset.valueOf(value);
            } catch (IllegalArgumentException e) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "ARG_PRESET");
                return;
            }
        }
        HashMap<String, Object> invisSet = new HashMap<>();
        invisSet.put("invisibility", value);
        HashMap<String, Object> whereInvis = new HashMap<>();
        whereInvis.put("area_name", name);
        plugin.getQueryFactory().doUpdate("areas", invisSet, whereInvis);
        plugin.getMessenger().send(player, TardisModule.TARDIS, "AREA_INVISIBILITY_SET", name);
    }
}
