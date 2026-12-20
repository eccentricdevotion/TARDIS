/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.tardischunkgenerator.custombiome;

import me.eccentric_nz.TARDIS.TARDIS;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.craftbukkit.CraftChunk;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;

import java.util.List;
import java.util.Locale;

public class BiomeHelper {

    public static Registry<Biome> getRegistry() {
        return ((CraftServer) Bukkit.getServer()).getServer()
                .registryAccess()
                .lookupOrThrow(Registries.BIOME);
    }

    public static void refreshChunk(Chunk chunk) {
        CraftChunk craftChunk = (CraftChunk) chunk;
        ServerLevel level = craftChunk.getCraftWorld().getHandle();
        level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(craftChunk.getHandle(ChunkStatus.BIOMES)));
    }

    /**
     * Set a cube to a custom biome - the bounds or the cube are the chunk borders and 16 blocks from startY.
     *
     * @param newBiomeName the name of the custom biome to set (such as tardis:skaro_lakes)
     * @param chunk        the chunk to set the biome for
     */
    public void setCustomBiome(String newBiomeName, Chunk chunk, int startY) {
        WritableRegistry<Biome> registryWritable = (WritableRegistry<Biome>) getRegistry();
        ResourceKey<Biome> biomeKey = ResourceKey.create(
                Registries.BIOME,
                Identifier.fromNamespaceAndPath("tardis", newBiomeName.toLowerCase(Locale.ROOT))
        );
        Holder<Biome> biomeHolder = registryWritable.getOrThrow(biomeKey);
        Level w = ((CraftWorld) chunk.getWorld()).getHandle();
        int cx = chunk.getX() * 16;
        int cz = chunk.getZ() * 16;
        for (int x = 0; x <= 15; x++) {
            for (int z = 0; z <= 15; z++) {
                for (int y = startY; y < startY + 16; y++) {
                    setCustomBiome(cx + x, y, cz + z, w, biomeHolder);
                }
            }
        }
        refreshChunk(chunk);
    }

    /**
     * Set a cube to a custom biome - the bounds or the cube are the chunk borders and 16 blocks from startY.
     *
     * @param newBiomeName the name of the custom biome to set (such as tardis:skaro_lakes)
     * @param chunk        the chunk to set the biome for
     */
    public void setCustomBiome(String newBiomeName, Chunk chunk) {
        TARDIS.plugin.debug("Setting custom biome to " + newBiomeName);
        WritableRegistry<Biome> registryWritable = (WritableRegistry<Biome>) getRegistry();
        ResourceKey<Biome> biomeKey = ResourceKey.create(
                Registries.BIOME,
                Identifier.fromNamespaceAndPath("tardis", newBiomeName.toLowerCase(Locale.ROOT))
        );
        Holder<Biome> biomeHolder = registryWritable.getOrThrow(biomeKey);
        Level w = ((CraftWorld) chunk.getWorld()).getHandle();
        int cx = chunk.getX() * 16;
        int cz = chunk.getZ() * 16;
        for (int x = 0; x <= 15; x++) {
            for (int z = 0; z <= 15; z++) {
                for (int y = w.getMinY(); y < w.getMaxY(); y++) {
                    setCustomBiome(cx + x, y, cz + z, w, biomeHolder);
                }
            }
        }
        refreshChunk(chunk);
    }

    private void setCustomBiome(int x, int y, int z, Level w, Holder<Biome> biome) {
        BlockPos pos = new BlockPos(x, 0, z);
        if (w.isLoaded(pos)) {
            ChunkAccess chunk = w.getChunk(pos);
            chunk.setBiome(x >> 2, y >> 2, z >> 2, biome);
        }
    }
}
