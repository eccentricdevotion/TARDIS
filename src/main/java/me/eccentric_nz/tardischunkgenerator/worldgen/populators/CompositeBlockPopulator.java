package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.RegionBounds;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;

public class CompositeBlockPopulator extends BlockPopulator {

    private final Map<ChunkGenerator, List<BlockPopulator>> populatorCache = new HashMap<>();
    private final BiFunction<Integer, Integer, ChunkGenerator> generatorLookup;

    public CompositeBlockPopulator(
            World world,
            BiFunction<Integer, Integer, ChunkGenerator> generatorLookup
    ) {
        this.generatorLookup = generatorLookup;
        // pre-fetch each generator's populator list once at world load
        for (RegionBounds regionBounds : CompositeGrid.REGIONS) {
            ChunkGenerator gen = regionBounds.generator();
            populatorCache.put(gen, gen.getDefaultPopulators(world));
        }
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        List<BlockPopulator> populators = populatorCache.get(generatorLookup.apply(chunkX, chunkZ));
        if (populators != null) {
            for (BlockPopulator populator : populators) {
                populator.populate(worldInfo, random, chunkX, chunkZ, limitedRegion);
            }
        }
    }
}
