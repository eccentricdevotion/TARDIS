package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.tardischunkgenerator.worldgen.populators.CompositeBlockPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.RegionBounds;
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

    // the library region builds its own terrain, so vanilla generation is switched off there
    private boolean isLibrary(int chunkX, int chunkZ) {
        return getGeneratorOrVoid(chunkX, chunkZ) instanceof LibraryGenerator;
    }

    @Override
    public boolean shouldGenerateNoise(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ) {
        return !isLibrary(chunkX, chunkZ);
    }

    @Override
    public boolean shouldGenerateSurface(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ) {
        return !isLibrary(chunkX, chunkZ);
    }

    @Override
    public boolean shouldGenerateCaves(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ) {
        return !isLibrary(chunkX, chunkZ);
    }

    @Override
    public boolean shouldGenerateDecorations(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ) {
        return !isLibrary(chunkX, chunkZ);
    }

    @Override
    public boolean shouldGenerateStructures(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ) {
        return !isLibrary(chunkX, chunkZ);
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
        if (gen == voidGenerator || gen instanceof CaveGenerator) {
            return;
        }
        if (gen instanceof LibraryGenerator || gen.shouldGenerateSurface()) {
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
        Map<ChunkGenerator, BiomeProvider> providerCache = new IdentityHashMap<>();
        providerCache.put(voidGenerator, voidGenerator.getDefaultBiomeProvider(worldInfo));
        for (RegionBounds region : CompositeGrid.REGIONS) {
            providerCache.put(region.generator(), region.generator().getDefaultBiomeProvider(worldInfo));
        }
        List<Biome> allBiomes = new ArrayList<>(worldInfo.vanillaBiomeProvider().getBiomes(worldInfo));
        for (BiomeProvider bp : providerCache.values()) {
            if (bp != null) {
                for (Biome b : bp.getBiomes(worldInfo)) {
                    if (!allBiomes.contains(b)) {
                        allBiomes.add(b);
                    }
                }
            }
        }

        return new BiomeProvider() {

            @Override
            public @NotNull Biome getBiome(@NotNull WorldInfo info, int x, int y, int z) {
                ChunkGenerator gen = getGeneratorOrVoid(x >> 4, z >> 4);
                if (gen == voidGenerator) {
                    return Biome.THE_VOID;
                }
                BiomeProvider provider = providerCache.get(gen);
                return Objects.requireNonNullElseGet(provider, info::vanillaBiomeProvider).getBiome(info, x, y, z);
            }

            @Override
            public @NotNull List<Biome> getBiomes(@NotNull WorldInfo info) {
                return allBiomes;
            }
        };
    }

    @Override
    public @NotNull List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        return List.of(new CompositeBlockPopulator(this::getGeneratorOrVoid));
    }
}

