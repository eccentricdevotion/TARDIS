package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import org.bukkit.generator.ChunkGenerator;

public record RegionBounds(int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ, ChunkGenerator generator) {

    public boolean contains(int chunkX, int chunkZ) {
        return chunkX >= minChunkX && chunkX <= maxChunkX && chunkZ >= minChunkZ && chunkZ <= maxChunkZ;
    }
}
