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
package me.eccentric_nz.TARDIS.commands.bind;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;

public class BindBiome {

    public void click(TARDIS plugin, Player player, Biome biome) {
        int id = BindUtility.checkForId(plugin, player);
        if (id != -1) {
            HashMap<String, Object> set = new HashMap<>();
            set.put("tardis_id", id);
            if (biome != null && !biome.equals(Biome.THE_VOID)) {
                set.put("type", 4);
                set.put("name", biome.getKey().getKey().toUpperCase(Locale.ROOT));
                int bind_id = plugin.getQueryFactory().doSyncInsert("bind", set);
                plugin.getTrackerKeeper().getBinder().put(player.getUniqueId(), bind_id);
                plugin.getMessenger().send(player, TardisModule.TARDIS, "BIND_CLICK");
            } else {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "BIOME_NOT_VALID");
            }
        }
    }
}
