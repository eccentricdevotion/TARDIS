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
package me.eccentric_nz.tardisregeneration;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetRegenerations;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class RegenerationUtility {

    public static void set(TARDIS plugin, CommandSender sender, Player player, int amount, boolean add) {
        if (!sender.hasPermission("tardis.admin")) {
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "CMD_ADMIN");
            return;
        }
        String uuid = player.getUniqueId().toString();
        int max = plugin.getRegenerationConfig().getInt("regenerations", 15);
        if (amount < 0 || amount > max) {
            plugin.getMessenger().send(sender, TardisModule.REGENERATION, "ARG_REGENERATION");
            return;
        }
        // get current regenerations
        ResultSetRegenerations rsr = new ResultSetRegenerations(plugin);
        if (rsr.fromUUID(uuid)) {
            int setA = rsr.getCount() + (add ? amount : -amount);
            if (setA < 0) {
                setA = 0;
            }
            if (setA > max) {
                setA = max;
            }
            HashMap<String, Object> set = new HashMap<>();
            set.put("regenerations", setA);
            HashMap<String, Object> where = new HashMap<>();
            where.put("uuid", uuid);
            plugin.getQueryFactory().doUpdate("player_prefs", set, where);
            plugin.getMessenger().send(sender, TardisModule.REGENERATION, "REGENERATION_SET", player.getName(), setA);
        }
    }

    public static void block(TARDIS plugin, Player player, String o) {
        if (!o.equals("on") && !o.equals("off")) {
            plugin.getMessenger().send(player, TardisModule.REGENERATION, "PREF_ON_OFF", "regeneration block");
            return;
        }
        HashMap<String, Object> set = new HashMap<>();
        set.put("regen_block_on", o.equals("on") ? 1 : 0);
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", player.getUniqueId().toString());
        plugin.getQueryFactory().doUpdate("player_prefs", set, where);
        plugin.getMessenger().send(player, TardisModule.REGENERATION, "REGENERATION_BLOCK", o);
    }

    public static void force(TARDIS plugin, CommandSender sender, Player player, boolean consume) {
        if (!sender.hasPermission("tardis.admin")) {
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "CMD_ADMIN");
            return;
        }
        new Regenerator().processPlayer(plugin, player, consume);
    }
}
