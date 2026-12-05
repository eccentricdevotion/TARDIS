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
package me.eccentric_nz.tardisweepingangels.commands;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardisweepingangels.utils.TeamAdder;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

public class TeamCommand {

    private final TARDIS plugin;

    public TeamCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void join(CommandSender sender) {
        Player player = null;
        if (sender instanceof Player) {
            player = (Player) sender;
        }
        if (player == null) {
            plugin.getMessenger().send(sender, TardisModule.MONSTERS, "CMD_PLAYER");
            return;
        }
        // get the entity the player is targeting
        Location observerPos = player.getEyeLocation();
        RayTraceResult result = observerPos.getWorld().rayTraceEntities(observerPos, observerPos.getDirection(), 8.0d);
        if (result == null) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "WA_TEAM_LOOK");
            return;
        }
        Entity entity = result.getHitEntity();
        if (entity != null) {
            // add entity to the team
            TeamAdder.joinTeam(entity);
            plugin.getMessenger().send(player, TardisModule.MONSTERS, "WA_TEAM");
        } else {
            plugin.getMessenger().send(sender, TardisModule.MONSTERS, "WA_TEAM_LOOK");
        }
    }
}
