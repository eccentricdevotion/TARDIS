package me.eccentric_nz.TARDIS.travel;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.api.event.TARDISTravelEvent;
import me.eccentric_nz.TARDIS.commands.travel.cave.AsyncCaveFinder;
import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.enumeration.TravelType;
import me.eccentric_nz.TARDIS.flight.TARDISLand;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashMap;

public class WhoniverseFinder {

    private static final int MAX_ATTEMPTS = 15;

    public static Vector getRandom(PlayableRegion region, COMPASS direction) {
        World whoniverse = Bukkit.getWorld(Key.key("whoniverse"));
        if (whoniverse == null) {
            return null;
        }
        if (region.id().equals("Caves")) {
            // scan random chunks synchronously within the Caves region
            for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                int cx = TARDISConstants.RANDOM.nextInt(region.minChunkX(), region.maxChunkX());
                int cz = TARDISConstants.RANDOM.nextInt(region.minChunkZ(), region.maxChunkZ());
                ChunkSnapshot snapshot = whoniverse.getChunkAt(cx, cz).getChunkSnapshot(true, false, false);
                Location cave = AsyncCaveFinder.scanSnapshotForCave(whoniverse, snapshot, direction);
                if (cave != null) {
                    return new Vector(cave.blockX(), cave.blockY(), cave.blockZ());
                }
            }
            return null;
        } else {
            // get a surface location
            int sx = TARDISConstants.RANDOM.nextInt((region.minChunkX() << 4) + 3, (region.maxChunkX() << 4) - 2);
            int sz = TARDISConstants.RANDOM.nextInt((region.minChunkZ() << 4) + 3, (region.maxChunkZ() << 4) - 2);
            int sy = TARDISStaticLocationGetters.getHighestYin3x3(whoniverse, sx, sz);
            return new Vector(sx, sy, sz);
        }
    }

    public static void setTravelLocation(TARDIS plugin, Player player, PlayableRegion region, int id) {
        Vector vector = getRandom(region, COMPASS.EAST);
        if (vector == null) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "PROTECTED");
            return;
        }
        HashMap<String, Object> set = new HashMap<>();
        set.put("world", "minecraft:whoniverse");
        set.put("x", vector.getBlockX());
        set.put("y", vector.getBlockY());
        set.put("z", vector.getBlockZ());
        set.put("submarine", 0);
        HashMap<String, Object> tid = new HashMap<>();
        tid.put("tardis_id", id);
        plugin.getQueryFactory().doSyncUpdate("next", set, tid);
        plugin.getMessenger().send(player, "LOC_SAVED", true);
        plugin.getTrackerKeeper().getHasDestination().put(id, new TravelCostAndType(plugin.getArtronConfig().getInt("travel"), TravelType.RANDOM));
        plugin.getTrackerKeeper().getRescue().remove(id);
        if (plugin.getTrackerKeeper().getDestinationVortex().containsKey(id)) {
            new TARDISLand(plugin, id, player).exitVortex();
            plugin.getPM().callEvent(new TARDISTravelEvent(player, null, TravelType.RANDOM, id));
        }
    }
}
