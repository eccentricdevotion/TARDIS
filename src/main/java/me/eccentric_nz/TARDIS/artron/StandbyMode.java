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
package me.eccentric_nz.TARDIS.artron;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.data.Current;
import me.eccentric_nz.TARDIS.database.data.StandbyData;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetCurrentFromId;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetStandby;
import me.eccentric_nz.TARDIS.enumeration.ChameleonPreset;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.TARDISSounds;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;

import java.util.HashMap;

/**
 * @author eccentric_nz
 */
public class StandbyMode implements Runnable {

    private final TARDIS plugin;
    private final int amount;

    public StandbyMode(TARDIS plugin) {
        this.plugin = plugin;
        amount = this.plugin.getArtronConfig().getInt("standby");
    }

    @Override
    public void run() {
        // get TARDISes that are powered on
        HashMap<Integer, StandbyData> ids = new ResultSetStandby(plugin).onStandby();
        ids.forEach((key, standbyData) -> {
            int id = key;
            int level = standbyData.level();
            // not while travelling or recharging
            if (isTravelling(id) || isNearCharger(id)) {
                return; // skips this TARDIS only, as we're inside the forEach lambda
            }
            // only until they hit zero
            if (level > amount) {
                int remove = amount;
                // if TARDIS force field is on drain more power
                if (plugin.getTrackerKeeper().getActiveForceFields().containsKey(standbyData.uuid())) {
                    remove *= 3;
                }
                remove = Math.min(remove, level);
                // remove some energy
                HashMap<String, Object> where = new HashMap<>();
                where.put("tardis_id", id);
                plugin.getQueryFactory().alterEnergyLevel("tardis", -remove, where, null);
            } else {
                plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                    // power down!
                    HashMap<String, Object> wherep = new HashMap<>();
                    wherep.put("tardis_id", id);
                    HashMap<String, Object> setp = new HashMap<>();
                    setp.put("powered_on", 0);
                    OfflinePlayer player = plugin.getServer().getOfflinePlayer(standbyData.uuid());
                    if (player.isOnline()) {
                        TARDISSounds.playTARDISSound(player.getPlayer().getLocation(), "power_down");
                        plugin.getMessenger().send(player.getPlayer(), TardisModule.TARDIS, "POWER_OFF_AUTO");
                    }
                    long delay = 0;
                    // if hidden, rebuild
                    if (standbyData.hidden()) {
                        plugin.getServer().dispatchCommand(plugin.getConsole(), "tardisremote " + player.getName() + " rebuild");
                        if (player.isOnline()) {
                            plugin.getMessenger().send(player.getPlayer(), TardisModule.TARDIS, "POWER_FAIL");
                        }
                        delay = 20L;
                    }
                    // police box lamp, delay it in case the TARDIS needs rebuilding
                    if (standbyData.preset().equals(ChameleonPreset.ADAPTIVE) || standbyData.preset().usesArmourStand()) {
                        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> new AdaptiveBoxLampToggler(plugin).toggleLamp(id, false, standbyData.preset()), delay);
                    }
                    // if lights are on, turn them off
                    if (standbyData.lights()) {
                        new LightToggler(plugin).flickSwitch(id, standbyData.uuid(), true, standbyData.lightType());
                    }
                    // if beacon is on turn it off
                    new BeaconToggler(plugin).flickSwitch(standbyData.uuid(), id, false);
                    // update database
                    plugin.getQueryFactory().doUpdate("tardis", setp, wherep);
                    // if force field is on, disable it
                    plugin.getTrackerKeeper().getActiveForceFields().remove(standbyData.uuid());
                }, 1L);
            }
        });
    }

    private boolean isTravelling(int id) {
        return (plugin.getTrackerKeeper().getDematerialising().contains(id) || plugin.getTrackerKeeper().getMaterialising().contains(id) || plugin.getTrackerKeeper().getInVortex().contains(id) || plugin.getTrackerKeeper().getDestinationVortex().containsKey(id));
    }

    /**
     * Checks whether the TARDIS is near a recharge location.
     */
    private boolean isNearCharger(int id) {
        ResultSetCurrentFromId rs = new ResultSetCurrentFromId(plugin, id);
        if (plugin.getTrackerKeeper().getDestinationVortex().containsKey(id) || !rs.resultSet()) {
            return false;
        }
        Current current = rs.getCurrent();
        if (current.location().getWorld() == null) {
            return false;
        }
        // get Police Box location
        // check location is within configured blocks of a recharger
        for (Location l : plugin.getGeneralKeeper().getRechargers()) {
            if (plugin.getUtils().compareLocations(current.location(), l)) {
                return true;
            }
        }
        return false;
    }
}
