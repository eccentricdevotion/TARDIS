package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.tardischunkgenerator.worldgen.populators.CompositeBlockPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.RegionBounds;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class WhoniverseGenerator extends ChunkGenerator {

    private final VoidGenerator voidGenerator = new VoidGenerator();

    private ChunkGenerator getGeneratorOrVoid(int chunkX, int chunkZ) {
        for (RegionBounds region : CompositeGrid.REGIONS) {
            if (region.contains(chunkX, chunkZ)) {
                return region.generator();
            }
        }
        return voidGenerator; // buffer zone -> leave empty (void)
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
    public void generateNoise(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData data) {
        ChunkGenerator gen = getGeneratorOrVoid(chunkX, chunkZ);
        if (gen != voidGenerator && !(gen instanceof CaveGenerator) && gen.shouldGenerateNoise()) {
            gen.generateNoise(info, random, chunkX, chunkZ, data);
        }
    }

    @Override
    public void generateSurface(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData data) {
        ChunkGenerator gen = getGeneratorOrVoid(chunkX, chunkZ);
        // Wipe vanilla noise, surface, and bedrock for the void buffer and Caves region
        if (gen == voidGenerator || gen instanceof CaveGenerator) {
            clearChunk(data);
            gen.generateNoise(info, random, chunkX, chunkZ, data);
            return;
        }
        if (gen.shouldGenerateSurface()) {
            gen.generateSurface(info, random, chunkX, chunkZ, data);
        }
    }

    @Override
    public void generateCaves(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData data) {
        ChunkGenerator gen = getGeneratorOrVoid(chunkX, chunkZ);
        if (gen == voidGenerator || gen instanceof CaveGenerator) {
            return;
        }
        if (gen.shouldGenerateCaves()) {
            gen.generateCaves(info, random, chunkX, chunkZ, data);
        }
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(@NotNull WorldInfo worldInfo) {
        Map<ChunkGenerator, BiomeProvider> providerCache = new HashMap<>();
        for (RegionBounds region : CompositeGrid.REGIONS) {
            providerCache.computeIfAbsent(region.generator(), gen -> gen.getDefaultBiomeProvider(worldInfo));
        }
        return new BiomeProvider() {
            @Override
            public @NotNull Biome getBiome(@NotNull WorldInfo info, int x, int y, int z) {
                int chunkX = x >> 4;
                int chunkZ = z >> 4;
                BiomeProvider provider = getGeneratorOrVoid(chunkX, chunkZ).getDefaultBiomeProvider(worldInfo);
                if (provider != null) {
                    return provider.getBiome(info, x, y, z);
                }
                return worldInfo.vanillaBiomeProvider().getBiome(worldInfo, x, y, z);
            }

            @Override
            public @NotNull List<Biome> getBiomes(@NotNull WorldInfo info) {
                return providerCache.values().stream()
                        .filter(Objects::nonNull)
                        .flatMap(bp -> bp.getBiomes(info).stream())
                        .distinct()
                        .toList();
            }
        };
    }

    @Override
    public @NotNull List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        return List.of(new CompositeBlockPopulator(world, this::getGeneratorOrVoid));
    }

    private void clearChunk(ChunkData data) {
        data.setRegion(0, data.getMinHeight(), 0, 16, data.getMaxHeight(), 16, Material.AIR);
    }
}

