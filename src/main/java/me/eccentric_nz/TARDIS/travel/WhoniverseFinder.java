package me.eccentric_nz.TARDIS.travel;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.commands.travel.cave.AsyncCaveFinder;
import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicReference;


public class WhoniverseFinder {

    public static Vector getRandom(PlayableRegion region, COMPASS direction) {
        AtomicReference<Vector> vector = new AtomicReference<>();
        World whoniverse = Bukkit.getWorld(Key.key("whoniverse"));
        if (whoniverse == null) {
            return null;
        }
        int cx = TARDISConstants.RANDOM.nextInt(region.minChunkX(), region.maxChunkX());
        int cz = TARDISConstants.RANDOM.nextInt(region.minChunkZ(), region.maxChunkZ());
        if (region.id().equals("Caves")) {
            // get a cave location
            AsyncCaveFinder.getSafeCave(cx, cz, direction)
                    .thenAccept(cave -> {
                        if (cave == null) {
                            return;
                        }
                        vector.set(new Vector(cave.blockX(), cave.blockY(), cave.blockZ()));
                    });
        } else {
            // get a surface location
            int sx = TARDISConstants.RANDOM.nextInt((region.minChunkX() << 4) + 3, (region.maxChunkX() << 4) - 2);
            int sz = TARDISConstants.RANDOM.nextInt((region.minChunkZ() << 4) + 3, (region.maxChunkZ() << 4) - 2);
            int sy = TARDISStaticLocationGetters.getHighestYin3x3(whoniverse, sx, sz);
            vector.set(new Vector(sx, sy, sz));
        }
        return vector.get();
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
    }
}
