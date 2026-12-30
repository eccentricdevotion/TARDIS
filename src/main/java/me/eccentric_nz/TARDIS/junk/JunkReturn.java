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
package me.eccentric_nz.TARDIS.junk;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.destroyers.DestroyData;
import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import me.eccentric_nz.TARDIS.enumeration.SpaceTimeThrottle;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import java.util.UUID;

/**
 * @author eccentric_nz
 */
public class JunkReturn {

    private final TARDIS plugin;

    public JunkReturn(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void recall(CommandSender sender, boolean noCheck) {
        if (!sender.hasPermission("tardis.admin")) {
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "CMD_ADMIN");
            return;
        }
        if (plugin.getGeneralKeeper().isJunkTravelling()) {
            // already on the way somewhere
            return;
        }
        JunkLocation tjl = new JunkLocation(plugin);
        // always call this, as it also loads the id, current and home locations
        boolean notHome = tjl.isNotHome();
        if (tjl.getCurrent() == null || tjl.getHome() == null || tjl.getHome().getWorld() == null) {
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "JUNK_NOT_FOUND");
            return;
        }
        if (noCheck || notHome) {
            Location home = tjl.getHome();
            // fly home
            DestroyData dd = new DestroyData();
            dd.setLocation(tjl.getCurrent());
            dd.setDirection(COMPASS.SOUTH);
            dd.setHide(false);
            dd.setOutside(false);
            dd.setSubmarine(false);
            dd.setTardisID(tjl.getId());
            dd.setThrottle(SpaceTimeThrottle.JUNK);
            // the rebuild at home needs a player
            dd.setPlayer(plugin.getServer().getOfflinePlayer(UUID.fromString("00000000-aaaa-bbbb-cccc-000000000000")));
            // set the destination before takeoff
            plugin.getGeneralKeeper().setJunkDestination(home);
            plugin.getPresetDestroyer().destroyPreset(dd);
            // fly my pretties
            plugin.getGeneralKeeper().setJunkTravelling(true);
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "JUNK_RETURN");
        } else {
            plugin.getMessenger().send(sender, TardisModule.TARDIS, "JUNK_AT_HOME");
        }
    }
}
