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
package me.eccentric_nz.TARDIS.handles;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetProgramFromEvent;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.event.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Runs armed programs when their event happens.
 */
public class HandlesEventListener implements Listener {

    /**
     * Stops a program that causes its own event from looping
     */
    private static final long COOLDOWN = 5000;
    private final Map<String, Long> lastRun = new HashMap<>();

    @EventHandler
    public void onHandlesArtron(TARDISArtronEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "ARTRON");
    }

    @EventHandler
    public void onHandlesSiegeOff(TARDISSiegeOffEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "SIEGE_OFF");
    }

    @EventHandler
    public void onHandlesSiegeOn(TARDISSiegeEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "SIEGE_ON");
    }

    @EventHandler
    public void onHandlesMaterialise(TARDISMaterialisationEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "MATERIALISE");
    }

    @EventHandler
    public void onHandlesDematerialise(TARDISDematerialisationEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "DEMATERIALISE");
    }

    @EventHandler
    public void onHandlesEnter(TARDISEnterEvent event) {
        UUID visitor = event.getPlayer().getUniqueId();
        onEvent(visitor, "ENTER");
        // tell the owner's Handles, if this is somebody else's TARDIS
        UUID owner = event.getOwner();
        if (owner != null && !owner.equals(visitor)) {
            onEvent(owner, "C_ENTER", visitor);
        }
    }

    @EventHandler
    public void onHandlesExit(TARDISExitEvent event) {
        UUID visitor = event.getPlayer().getUniqueId();
        onEvent(visitor, "EXIT");
        // tell the owner's Handles, if this is somebody else's TARDIS
        UUID owner = event.getOwner();
        if (owner != null && !owner.equals(visitor)) {
            onEvent(owner, "C_EXIT", visitor);
        }
    }

    @EventHandler
    public void onHandlesHADS(TARDISHADSEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "HADS");
    }

    @EventHandler
    public void onHandlesLogout(PlayerQuitEvent event) {
        // the player will be gone next tick, so this one can't wait
        if (enabled()) {
            run(event.getPlayer(), "LOG_OUT", find(event.getPlayer().getUniqueId(), "LOG_OUT"), event.getPlayer());
        }
    }

    @EventHandler
    public void onHandlesTimeLordDeath(PlayerDeathEvent event) {
        onEvent(event.getEntity().getUniqueId(), "DEATH");
    }

    private boolean enabled() {
        return TARDIS.plugin.getHandlesConfig().getBoolean("enabled");
    }

    private ResultSetProgramFromEvent find(UUID uuid, String event) {
        ResultSetProgramFromEvent rs = new ResultSetProgramFromEvent(TARDIS.plugin, uuid.toString(), event);
        return rs.resultSet() ? rs : null;
    }

    private void onEvent(UUID uuid, String event) {
        onEvent(uuid, event, uuid);
    }

    /**
     * Queries the database off the main thread, then runs the program back on it.
     *
     * @param uuid    the owner of the program
     * @param visitor whoever caused the event
     */
    private void onEvent(UUID uuid, String event, UUID visitor) {
        if (!enabled()) {
            return;
        }
        // give companions a moment to finish teleporting, so they count as being aboard (or not)
        long delay = uuid.equals(visitor) ? 0L : 20L;
        Bukkit.getScheduler().runTaskAsynchronously(TARDIS.plugin, () -> {
            ResultSetProgramFromEvent found = find(uuid, event);
            if (found != null) {
                Bukkit.getScheduler().runTaskLater(TARDIS.plugin, () -> {
                    Player player = Bukkit.getPlayer(uuid);
                    Player other = Bukkit.getPlayer(visitor);
                    if (player != null && other != null && (player.equals(other) || isCompanion(uuid, visitor))) {
                        run(player, event, found, other);
                    }
                }, delay);
            }
        });
    }

    private boolean isCompanion(UUID owner, UUID visitor) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", owner.toString());
        ResultSetTardis rs = new ResultSetTardis(TARDIS.plugin, where, "", false);
        return rs.resultSet() && HandlesCompanions.includes(rs.getTardis().getCompanions(), visitor);
    }

    private void run(Player player, String event, ResultSetProgramFromEvent found, Player visitor) {
        if (found == null) {
            return;
        }
        long now = System.currentTimeMillis();
        // each visitor has their own cooldown, so everyone gets greeted
        String key = player.getUniqueId() + event + visitor.getUniqueId();
        Long last = lastRun.get(key);
        if (last != null && now - last < COOLDOWN) {
            return;
        }
        lastRun.put(key, now);
        new HandlesProcessor(TARDIS.plugin, found.getProgram(), player, found.getProgram().getProgram_id(), visitor).processEvent();
    }
}
