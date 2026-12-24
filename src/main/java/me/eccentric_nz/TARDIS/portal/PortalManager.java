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
package me.eccentric_nz.TARDIS.portal;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Opens and closes the two-way views between TARDIS exteriors and interiors.
 */
public class PortalManager implements Listener {

    private final TARDIS plugin;
    private final Map<Integer, List<PortalView>> open = new HashMap<>();
    private int runs;

    public PortalManager(TARDIS plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            boolean refresh = ++runs % 10 == 0; // once a second
            open.values().forEach(views -> views.forEach(v -> v.tick(refresh)));
        }, 1L, 2L);
    }

    /**
     * Call when the TARDIS door is opened
     */
    public void open(int id, CastData data) {
        close(id);
        BlockFace exteriorInto = switch (data.direction()) {
            case NORTH -> BlockFace.NORTH;
            case EAST -> BlockFace.EAST;
            case WEST -> BlockFace.WEST;
            default -> BlockFace.SOUTH;
        };
        PortalSide exterior = PortalSide.of(data.exterior(), exteriorInto);
        // interiors are entered heading south, so you leave heading north
        PortalSide interior = PortalSide.of(data.interior(), BlockFace.NORTH);
        int depth = plugin.getConfig().getBoolean("policebox.view_interior.use_console_size")
                ? data.consoleSize().getCastDistance() : 16;
        open.put(id, List.of(
                new PortalView(plugin, exterior, interior, depth, Material.BLACK_CONCRETE, data.rotor()),
                new PortalView(plugin, interior, exterior, depth, Material.LIGHT_BLUE_CONCRETE, null)
        ));
    }

    /**
     * Call when the door is closed, or the TARDIS dematerialises
     */
    public void close(int id) {
        List<PortalView> views = open.remove(id);
        if (views != null) {
            views.forEach(PortalView::close);
        }
    }

    /**
     * Call from onDisable()
     */
    public void shutdown() {
        List.copyOf(open.keySet()).forEach(this::close);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        open.values().forEach(views -> views.forEach(v -> v.forget(event.getPlayer().getUniqueId())));
    }
}
