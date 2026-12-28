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
 * Opens and closes the two way views between TARDIS exteriors and interiors.
 */
public class PortalManager implements Listener {

    private final TARDIS plugin;
    private final Map<Integer, PortalView> inward = new HashMap<>();
    private final Map<Integer, PortalView> outward = new HashMap<>();
    private int runs;

    public PortalManager(TARDIS plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            boolean refresh = ++runs % 10 == 0; // once a second
            inward.values().forEach(v -> v.tick(refresh));
            outward.values().forEach(v -> v.tick(refresh));
        }, 1L, 2L);
    }

    /**
     * Call when the exterior door is opened: players outside can see in
     */
    public void openInward(int id, CastData data) {
        int depth = plugin.getConfig().getBoolean("police_box.view_interior.use_console_size") ? data.consoleSize().getCastDistance() : 16;
        replace(inward, id, new PortalView(plugin, exterior(data), interior(data), depth, 8, -2, 7, Material.BLACK_CONCRETE, data.rotor()));
    }

    /**
     * Call when the interior door is opened: players inside can see out
     */
    public void openOutward(int id, CastData data) {
        String world = data.exterior().getWorld().getKey().getKey();
        // set the sky colour based on the dimension
        Material sky = switch (world) {
            case "karn" -> Material.RED_CONCRETE;
            case "skaro" -> Material.PURPLE_CONCRETE;
            case "gallifrey" -> Material.ORANGE_CONCRETE;
            default -> Material.LIGHT_BLUE_CONCRETE;
        };
        int depth = Math.clamp(plugin.getConfig().getInt("police_box.view_interior.outward_distance", 48), 8, 96);
        replace(outward, id, new PortalView(plugin, interior(data), beyondDoor(exterior(data)), depth, depth / 2, -depth / 4, depth / 3, sky, null));
    }

    public void closeInward(int id) {
        replace(inward, id, null);
    }

    public void closeOutward(int id) {
        replace(outward, id, null);
    }

    /**
     * Close both views, e.g. when the TARDIS dematerialises
     */
    public void close(int id) {
        closeInward(id);
        closeOutward(id);
    }

    private void replace(Map<Integer, PortalView> views, int id, PortalView view) {
        PortalView old = view == null ? views.remove(id) : views.put(id, view);
        if (old != null) {
            old.close();
        }
    }

    private PortalSide exterior(CastData data) {
        BlockFace into = switch (data.direction()) {
            case NORTH -> BlockFace.NORTH;
            case EAST -> BlockFace.EAST;
            case WEST -> BlockFace.WEST;
            default -> BlockFace.SOUTH;
        };
        return PortalSide.of(data.exterior(), into);
    }

    /** Start the view one block further out, so the exterior door isn't included */
    private PortalSide beyondDoor(PortalSide side) {
        BlockFace into = side.into();
        return new PortalSide(side.world(), side.x() - into.getModX(), side.y(), side.z() - into.getModZ(), into);
    }

    private PortalSide interior(CastData data) {
        // interiors are entered heading south, so you leave heading north
        return PortalSide.of(data.interior(), BlockFace.NORTH);
    }

    /**
     * Call from onDisable()
     */
    public void shutdown() {
        List.copyOf(inward.keySet()).forEach(this::closeInward);
        List.copyOf(outward.keySet()).forEach(this::closeOutward);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        inward.values().forEach(v -> v.forget(event.getPlayer().getUniqueId()));
        outward.values().forEach(v -> v.forget(event.getPlayer().getUniqueId()));
    }
}
