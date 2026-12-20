package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class RegionBorderManager implements Listener {

    private final World targetWorld;
    private final Map<PlayableRegion, WorldBorder> cachedBorders = new HashMap<>();

    public RegionBorderManager(World targetWorld) {
        this.targetWorld = targetWorld;
        // pre-create one virtual WorldBorder per region (zero allocation on move/teleport)
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            WorldBorder border = Bukkit.createWorldBorder();
            border.setCenter(region.centerX(), region.centerZ());
            border.setSize(region.size());
            border.setWarningDistance(5);
            border.setDamageBuffer(0.0);
            border.setDamageAmount(0.0); // handled safely via clamping below
            cachedBorders.put(region, border);
        }
    }

    public Optional<PlayableRegion> getRegionAt(Location loc) {
        if (loc == null || !targetWorld.equals(loc.getWorld())) return Optional.empty();
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            if (region.contains(loc)) {
                return Optional.of(region);
            }
        }
        return Optional.empty();
    }

    public void updateBorderFor(Player player, Location targetLocation) {
        if (!targetWorld.equals(targetLocation.getWorld())) {
            // revert to default world border in other worlds
            player.setWorldBorder(null);
            return;
        }
        getRegionAt(targetLocation).ifPresentOrElse(
                region -> player.setWorldBorder(cachedBorders.get(region)),
                () -> player.setWorldBorder(null)
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        updateBorderFor(event.getPlayer(), event.getPlayer().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        updateBorderFor(event.getPlayer(), event.getPlayer().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        updateBorderFor(event.getPlayer(), event.getRespawnLocation());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (!targetWorld.equals(to.getWorld())) {
            return;
        }
        PlayerTeleportEvent.TeleportCause cause = event.getCause();
        // block players from throwing Ender Pearls or eating Chorus Fruit out of their current region
        if (cause == PlayerTeleportEvent.TeleportCause.ENDER_PEARL || cause == PlayerTeleportEvent.TeleportCause.CONSUMABLE_EFFECT) {
            Optional<PlayableRegion> currentRegion = getRegionAt(from);
            if (currentRegion.isPresent() && !currentRegion.get().contains(to)) {
                event.setCancelled(true);
                return;
            }
        }
        // for plugin/command teleports between regions, swap the player's WorldBorder to the destination
        updateBorderFor(event.getPlayer(), to);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        // ignore pure head rotation or sub-block movement for performance
        if (!event.hasChangedBlock()) {
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (!targetWorld.equals(to.getWorld())) {
            return;
        }
        // Bypass check for admins in Spectator/Creative if desired
        if (TARDISPermission.hasPermission(event.getPlayer(), "tardis.admin")) {
            return;
        }
        getRegionAt(from).ifPresent(region -> {
            if (!region.contains(to)) {
                event.setTo(region.clamp(to));
            }
        });
    }
}
