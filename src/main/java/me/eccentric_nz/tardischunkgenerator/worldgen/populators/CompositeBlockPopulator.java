package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.RegionBounds;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.*;
import java.util.function.BiFunction;

public class CompositeBlockPopulator extends BlockPopulator {

    private final Map<ChunkGenerator, List<BlockPopulator>> populatorCache = new HashMap<>();
    private final BiFunction<Integer, Integer, Optional<ChunkGenerator>> generatorLookup;

    public CompositeBlockPopulator(
            World world,
            BiFunction<Integer, Integer, Optional<ChunkGenerator>> generatorLookup
    ) {
        this.generatorLookup = generatorLookup;
        // pre-fetch each generator's populator list once at world load
        for (RegionBounds regionBounds : CompositeGrid.REGIONS) {
            ChunkGenerator gen = regionBounds.generator();
            populatorCache.put(gen, gen.getDefaultPopulators(world));
        }
    }

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion limitedRegion) {
        generatorLookup.apply(chunkX, chunkZ).ifPresent(gen -> {
            List<BlockPopulator> populators = populatorCache.get(gen);
            if (populators != null) {
                for (BlockPopulator populator : populators) {
                    populator.populate(worldInfo, random, chunkX, chunkZ, limitedRegion);
                }
            }
        });
    }
}
