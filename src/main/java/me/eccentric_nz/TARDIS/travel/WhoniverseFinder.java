package me.eccentric_nz.TARDIS.travel;

import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import org.bukkit.util.Vector;


public class WhoniverseFinder {

    public static Vector getRandom(PlayableRegion region) {
        int x = TARDISConstants.RANDOM.nextInt((region.minChunkX() >> 4) + 3, (region.maxChunkX() >> 4) - 2);
        int z = TARDISConstants.RANDOM.nextInt((region.minChunkZ() >> 4) + 3, (region.maxChunkZ() >> 4) - 2);
        int y = 
        return null;
    }
}
