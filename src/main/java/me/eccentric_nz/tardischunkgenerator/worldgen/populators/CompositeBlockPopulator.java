package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.custombiome.BiomeHelper;
import me.eccentric_nz.tardischunkgenerator.custombiome.CustomBiome;
import me.eccentric_nz.tardischunkgenerator.worldgen.*;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.LimitedRegionChunkData;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.generator.CraftLimitedRegion;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class CompositeBlockPopulator extends BlockPopulator {

    private final Map<ChunkGenerator, List<BlockPopulator>> populatorCache = new ConcurrentHashMap<>();
    private final BiFunction<Integer, Integer, ChunkGenerator> generatorLookup;

    public CompositeBlockPopulator(BiFunction<Integer, Integer, ChunkGenerator> generatorLookup) {
        this.generatorLookup = generatorLookup;
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        ChunkGenerator gen = generatorLookup.apply(chunkX, chunkZ);
        // buffer zone (VoidGenerator): wipe all vanilla blocks in this chunk to AIR
        if (gen instanceof VoidGenerator) {
            clearChunk(worldInfo, chunkX, chunkZ, limitedRegion);
            return;
        }
        // caves region (CaveGenerator): wipe vanilla blocks, run CaveGenerator#generateNoise via adapter, then run its populators!
        if (gen instanceof CaveGenerator) {
            clearChunk(worldInfo, chunkX, chunkZ, limitedRegion);
            LimitedRegionChunkData adapter = new LimitedRegionChunkData(worldInfo, chunkX, chunkZ, limitedRegion);
            gen.generateNoise(worldInfo, random, chunkX, chunkZ, adapter);
            adapter.flush();
        }
        // run the region's BlockPopulators (CaveTreePopulator, VanillaOrePopulator, OceanPopulator, etc.)
        List<BlockPopulator> populators = populatorCache.computeIfAbsent(gen, g -> g.getDefaultPopulators(Bukkit.getWorld(worldInfo.getUID())));
        for (BlockPopulator populator : populators) {
            populator.populate(worldInfo, random, chunkX, chunkZ, limitedRegion);
        }
        // set custom biomes
        String customBiomeKey = "";
        if (gen instanceof GallifreyGenerator) {
            customBiomeKey = "gallifrey_badlands";
        }
        if (gen instanceof SkaroGenerator) {
            customBiomeKey = "skaro_desert";
        }
        if (gen instanceof KarnGenerator) {
            customBiomeKey = "karn_wastelands";
        }
        if (!customBiomeKey.isEmpty()) {
            net.minecraft.world.level.biome.Biome nmsBiome = CustomBiome.get(customBiomeKey);
            Registry<Biome> registry = BiomeHelper.getRegistry();
            Holder<Biome> holder = registry.wrapAsHolder(nmsBiome);
            ChunkAccess chunkAccess = ((CraftLimitedRegion) limitedRegion).getHandle().getChunk(chunkX, chunkZ);
            for (LevelChunkSection section : chunkAccess.getSections()) {
                for (int bx = 0; bx < 4; bx++) {
                    for (int bz = 0; bz < 4; bz++) {
                        for (int by = 0; by < 4; by++) {
                            section.setBiome(bx, by, bz, holder);
                        }
                    }
                }
            }
        }
    }

    private void clearChunk(WorldInfo info, int chunkX, int chunkZ, LimitedRegion region) {
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        int minY = info.getMinHeight();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = startX + x;
                int worldZ = startZ + z;
                int maxY = region.getHighestBlockYAt(worldX, worldZ);
                for (int y = minY; y <= maxY; y++) {
                    if (region.getType(worldX, y, worldZ) != Material.AIR) {
                        region.setType(worldX, y, worldZ, Material.AIR);
                    }
                }
            }
        }
    }
}
