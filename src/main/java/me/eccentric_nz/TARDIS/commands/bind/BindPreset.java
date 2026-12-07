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
import me.eccentric_nz.TARDIS.enumeration.ChameleonPreset;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;

public class BindPreset {

    public void click(TARDIS plugin, Player player, String which) {
        int id = BindUtility.checkForId(plugin, player);
        if (id != -1) {
            HashMap<String, Object> set = new HashMap<>();
            set.put("tardis_id", id);
            if (which.equalsIgnoreCase("OFF") || which.equalsIgnoreCase("ADAPT")) {
                set.put("name", which.toUpperCase(Locale.ROOT));
            } else {
                // check valid preset
                ChameleonPreset preset;
                if (plugin.getCustomModelConfig().getConfigurationSection("models").getKeys(false).contains(which)) {
                    set.put("name", "ITEM:" + which);
                } else {
                    try {
                        preset = ChameleonPreset.valueOf(which.toUpperCase(Locale.ROOT));
                    } catch (IllegalArgumentException e) {
                        // abort
                        plugin.getMessenger().send(player, TardisModule.TARDIS, "ARG_PRESET");
                        return;
                    }
                    set.put("name", preset.toString());
                }
            }
            set.put("type", 5);
            int bind_id = plugin.getQueryFactory().doSyncInsert("bind", set);
            plugin.getTrackerKeeper().getBinder().put(player.getUniqueId(), bind_id);
            plugin.getMessenger().send(player, TardisModule.TARDIS, "BIND_CLICK");
        }
    }
}
