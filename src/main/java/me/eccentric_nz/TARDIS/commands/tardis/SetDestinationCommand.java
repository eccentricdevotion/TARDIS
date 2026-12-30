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
import me.eccentric_nz.TARDIS.advanced.CircuitChecker;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardisID;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import me.eccentric_nz.TARDIS.enumeration.Flag;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.upgrades.SystemTree;
import me.eccentric_nz.TARDIS.upgrades.SystemUpgradeChecker;
import me.eccentric_nz.TARDIS.utility.protection.Parameters;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * @author eccentric_nz
 */
public class SetDestinationCommand {

    private static final Pattern LETTERS_NUMBERS = Pattern.compile("[A-Za-z0-9_]{2,16}");
    private final TARDIS plugin;

    public SetDestinationCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void doSetDestination(Player player, String name) {
        if (TARDISPermission.hasPermission(player, "tardis.save")) {
            String uuid = player.getUniqueId().toString();
            ResultSetTardisID rs = new ResultSetTardisID(plugin);
            if (!rs.fromUUID(uuid)) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_TARDIS");
                return;
            }
            if (plugin.getConfig().getBoolean("difficulty.system_upgrades") && !new SystemUpgradeChecker(plugin).has(uuid, SystemTree.SAVES)) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "SYS_NEED", "Saves");
                return;
            }
            if (!LETTERS_NUMBERS.matcher(name).matches()) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "DEST_NAME_NOT_VALID");
            } else if (name.equalsIgnoreCase("hide") || name.equalsIgnoreCase("rebuild") || name.equalsIgnoreCase("home")) {
                plugin.getMessenger().sendColouredCommand(player, "SAVE_RESERVED", "/tardis home", plugin);
            } else {
                int id = rs.getTardisId();
                CircuitChecker tcc = null;
                if (plugin.getConfig().getBoolean("difficulty.circuits") && !plugin.getUtils().inGracePeriod(player, true)) {
                    tcc = new CircuitChecker(plugin, id);
                    tcc.getCircuits();
                }
                if (tcc != null && !tcc.hasMemory()) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_MEM_CIRCUIT");
                    return;
                }
                // check they are not in the tardis
                HashMap<String, Object> wherettrav = new HashMap<>();
                wherettrav.put("uuid", uuid);
                wherettrav.put("tardis_id", id);
                ResultSetTravellers rst = new ResultSetTravellers(plugin, wherettrav, false);
                if (rst.resultSet()) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PB_IN_TARDIS");
                    return;
                }
                // get location player is looking at
                Block b = player.getTargetBlock(plugin.getGeneralKeeper().getTransparent(), 50);
                Location l = b.getLocation();
                if (plugin.getTardisArea().isInExistingArea(l)) {
                    plugin.getMessenger().sendColouredCommand(player, "AREA_NO_SETDEST", "/tardistravel area [area name]", plugin);
                    return;
                }
                String world = l.getWorld().getKey().getKey();
                if (!plugin.getConfig().getBoolean("travel.include_default_world") && plugin.getConfig().getBoolean("creation.default_world") && world.equals(plugin.getConfig().getString("creation.default_world_name", "tardis_timevortex").toLowerCase(Locale.ROOT))) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_WORLD_TRAVEL");
                    return;
                }
                // check the world is not excluded
                if (!plugin.getPlanetsConfig().getBoolean("planets." + world + ".time_travel")) {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PB_IN_WORLD");
                    return;
                }
                if (!plugin.getPluginRespect().getRespect(l, new Parameters(player, Flag.getDefaultFlags()))) {
                    return;
                }
                if (TARDISPermission.hasPermission(player, "tardis.exile") && plugin.getConfig().getBoolean("travel.exile")) {
                    String areaPerm = plugin.getTardisArea().getExileArea(player);
                    if (plugin.getTardisArea().areaCheckInExile(areaPerm, l)) {
                        plugin.getMessenger().send(player, TardisModule.TARDIS, "EXILE_NO_TRAVEL");
                        return;
                    }
                }
                String dw = l.getWorld().getKey().asString();
                int dx = l.getBlockX();
                int dy = l.getBlockY() + 1;
                int dz = l.getBlockZ();
                HashMap<String, Object> set = new HashMap<>();
                set.put("tardis_id", id);
                set.put("dest_name", name);
                set.put("world", dw);
                set.put("x", dx);
                set.put("y", dy);
                set.put("z", dz);
                if (plugin.getQueryFactory().doSyncInsert("destinations", set) < 0) {

                } else {
                    plugin.getMessenger().send(player, TardisModule.TARDIS, "DEST_SAVED", name);
                }
            }
        } else {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PERMS");
        }
    }
}
