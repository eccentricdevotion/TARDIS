package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.RegionBounds;
import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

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

    // return true globally so Gallifrey, Karn, Siluria, Skaro & Telos generators work normally
    @Override
    public boolean shouldGenerateNoise() {
        return true;
    }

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
    public void generateNoise(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        getGenerator(chunkX, chunkZ).ifPresent(gen -> {
            // Only run generateNoise now if this generator actually uses vanilla terrain stages
            if (gen.shouldGenerateNoise()) {
                gen.generateNoise(info, random, chunkX, chunkZ, data);
            }
        });
    }

    @Override
    public void generateSurface(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        getGenerator(chunkX, chunkZ).ifPresent(gen -> {
            if (gen.shouldGenerateSurface()) {
                gen.generateSurface(info, random, chunkX, chunkZ, data);
            }
        });
    }

    @Override
    public void generateCaves(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        Optional<ChunkGenerator> optGen = getGenerator(chunkX, chunkZ);
        // wipe vanilla noise/surface/bedrock/caves completely in the buffer zone between regions
        if (optGen.isEmpty()) {
            clearChunk(data);
            return;
        }
        ChunkGenerator gen = optGen.get();
        // caves region -> wipe vanilla passes, then run generateNoise()
        if (!gen.shouldGenerateNoise()) {
            clearChunk(data);
            gen.generateNoise(info, random, chunkX, chunkZ, data);
            return;
        }
        // everything else
        if (gen.shouldGenerateCaves()) {
            gen.generateCaves(info, random, chunkX, chunkZ, data);
        }
    }

    private void clearChunk(ChunkData data) {
        data.setRegion(0, data.getMinHeight(), 0, 16, data.getMaxHeight(), 16, Material.AIR);
    }
}

