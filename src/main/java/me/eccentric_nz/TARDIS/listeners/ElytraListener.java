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
package me.eccentric_nz.TARDIS.listeners;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import me.eccentric_nz.TARDIS.move.DoorListener;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;

import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;

public class ElytraListener implements Listener {

    private final TARDIS plugin;

    public ElytraListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onElytraFlyInVortex(EntityToggleGlideEvent event) {
        if (!event.isGliding()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Player player)) {
            return;
        }
        if (player.isOp()) {
            return;
        }
        // only in TARDIS worlds
        if (!plugin.getUtils().inTARDISWorld(player)) {
            return;
        }
        // flying allowed in separate TARDIS worlds
        if (plugin.getConfig().getBoolean("creation.create_worlds")) {
            return;
        }
        String world = player.getWorld().getKey().getKey();
        // create_worlds_with_perms may be true so check for shared TIPS world
        if (!world.equals(plugin.getConfig().getString("creation.default_world_name", "tardis_timevortex").toLowerCase(Locale.ROOT))) {
            return;
        }
        event.setCancelled(true);
        // get tardis_id
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", player.getUniqueId().toString());
        ResultSetTravellers rs = new ResultSetTravellers(plugin, where, false);
        if (rs.resultSet()) {
            // teleport player to the console of the TARDIS they are in
            Location idl = DoorListener.getDoor(1, rs.getTardis_id()).getLocation();
            player.teleport(idl);
        } else {
            Location respawn = player.getRespawnLocation();
            // if player has respawn location set
            player.teleport(Objects.requireNonNullElseGet(respawn, () -> plugin.getServer().getWorlds().getFirst().getSpawnLocation()));
        }
    }
}
