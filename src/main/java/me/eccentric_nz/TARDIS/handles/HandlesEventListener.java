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
import me.eccentric_nz.TARDIS.api.event.*;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetProgramFromEvent;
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
        onEvent(event.getPlayer().getUniqueId(), "ENTER");
    }

    @EventHandler
    public void onHandlesExit(TARDISExitEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "EXIT");
    }

    @EventHandler
    public void onHandlesHADS(TARDISHADSEvent event) {
        onEvent(event.getPlayer().getUniqueId(), "HADS");
    }

    @EventHandler
    public void onHandlesLogout(PlayerQuitEvent event) {
        // the player will be gone next tick, so this one can't wait
        if (enabled()) {
            run(event.getPlayer(), "LOG_OUT", find(event.getPlayer().getUniqueId(), "LOG_OUT"));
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

    /**
     * Queries the database off the main thread, then runs the program back on it.
     */
    private void onEvent(UUID uuid, String event) {
        if (!enabled()) {
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(TARDIS.plugin, () -> {
            ResultSetProgramFromEvent found = find(uuid, event);
            if (found != null) {
                Bukkit.getScheduler().runTask(TARDIS.plugin, () -> {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null) {
                        run(player, event, found);
                    }
                });
            }
        });
    }

    private void run(Player player, String event, ResultSetProgramFromEvent found) {
        if (found == null) {
            return;
        }
        long now = System.currentTimeMillis();
        String key = player.getUniqueId() + event;
        Long last = lastRun.get(key);
        if (last != null && now - last < COOLDOWN) {
            return;
        }
        lastRun.put(key, now);
        new HandlesProcessor(TARDIS.plugin, found.getProgram(), player, found.getProgram().getProgram_id()).processEvent();
    }
}
