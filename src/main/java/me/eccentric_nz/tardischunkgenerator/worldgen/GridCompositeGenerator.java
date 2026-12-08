package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.tardischunkgenerator.worldgen.populators.CompositeBlockPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.RegionBounds;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GridCompositeGenerator extends ChunkGenerator {

    private Optional<ChunkGenerator> getGenerator(int chunkX, int chunkZ) {
        for (RegionBounds region : CompositeGrid.REGIONS) {
            if (region.contains(chunkX, chunkZ)) {
                return Optional.of(region.generator());
            }
        }
        return Optional.empty(); // buffer zone -> leave empty (void)
    }

    @Override
    public void generateNoise(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        getGenerator(chunkX, chunkZ).ifPresent(gen -> gen.generateNoise(info, random, chunkX, chunkZ, data));
    }

    // Forward generateSurface, generateBedrock, generateCaves, and populators the same way
    @Override
    public boolean shouldGenerateSurface() {
        return true;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return true;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return true;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return true;
    }


    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        return List.of(new CompositeBlockPopulator(world, this::getGenerator));
    }

    // TODO Spoofing dimension sky/fog effects per region using packets (nms)
    // TODO
}

