package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.material.MaterialData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

import java.util.Arrays;

public class LimitedRegionChunkData implements ChunkGenerator.ChunkData {

    private final WorldInfo worldInfo;
    private final int originX;
    private final int originZ;
    private final int minY;
    private final int maxY;
    private final LimitedRegion region;
    private final Material[] blocks;

    public LimitedRegionChunkData(WorldInfo worldInfo, int chunkX, int chunkZ, LimitedRegion region) {
        this.worldInfo = worldInfo;
        this.originX = chunkX << 4;
        this.originZ = chunkZ << 4;
        this.minY = worldInfo.getMinHeight();
        this.maxY = worldInfo.getMaxHeight();
        int height = maxY - minY;
        this.region = region;
        this.blocks = new Material[16 * height * 16];
        Arrays.fill(this.blocks, Material.AIR);
    }

    private int index(int x, int y, int z) {
        return ((y - minY) << 8) | (z << 4) | x;
    }

    @Override
    public void setBlock(int x, int y, int z, @NotNull Material material) {
        if (x < 0 || x >= 16 || z < 0 || z >= 16 || y < minY || y >= maxY) {
            return;
        }
        blocks[index(x, y, z)] = material;
    }

    @Override
    public @NotNull Material getType(int x, int y, int z) {
        if (x < 0 || x >= 16 || z < 0 || z >= 16 || y < minY || y >= maxY) {
            return Material.AIR;
        }
        return blocks[index(x, y, z)];
    }

    /**
     * Call once after CaveGenerator#generateNoise finishes to write the entire chunk to LimitedRegion.
     */
    public void flush() {
        for (int x = 0; x < 16; x++) {
            int wx = originX + x;
            for (int z = 0; z < 16; z++) {
                int wz = originZ + z;
                int vanillaTop = region.getHighestBlockYAt(wx, wz);
                int topY = Math.clamp(vanillaTop, 130, maxY - 1); // CaveGenerator builds up to Y=128
                for (int y = minY; y <= topY; y++) {
                    Material target = blocks[index(x, y, z)];
                    if (region.getType(wx, y, wz) != target) {
                        region.setType(wx, y, wz, target);
                    }
                }
            }
        }
    }

    @Override
    public int getMinHeight() {
        return worldInfo.getMinHeight();
    }

    @Override
    public int getMaxHeight() {
        return worldInfo.getMaxHeight();
    }

    @Override
    public @NotNull Biome getBiome(int x, int y, int z) {
        return region.getBiome(originX + x, y, originZ + z);
    }

    @Override
    public void setBlock(int x, int y, int z, @NotNull BlockData blockData) {
        region.setBlockData(originX + x, y, originZ + z, blockData);
    }

    @Override
    public void setRegion(int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, @NotNull Material material) {
        for (int x = xMin; x < xMax; x++) {
            for (int y = yMin; y < yMax; y++) {
                for (int z = zMin; z < zMax; z++) {
                    setBlock(x, y, z, material);
                }
            }
        }
    }

    @Override
    public void setRegion(int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, @NotNull BlockData blockData) {
        for (int x = xMin; x < xMax; x++) {
            for (int y = yMin; y < yMax; y++) {
                for (int z = zMin; z < zMax; z++) {
                    setBlock(x, y, z, blockData);
                }
            }
        }
    }

    @Override
    public @NotNull BlockData getBlockData(int x, int y, int z) {
        return region.getBlockData(originX + x, y, originZ + z);
    }

    // deprecated legacy methods required by ChunkData interface
    @SuppressWarnings("removal")
    @Override
    @Deprecated
    public void setBlock(int x, int y, int z, @NotNull MaterialData material) {
        setBlock(x, y, z, material.getItemType());
    }

    @SuppressWarnings("removal")
    @Override
    @Deprecated
    public void setRegion(int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, @NotNull MaterialData material) {
        setRegion(xMin, yMin, zMin, xMax, yMax, zMax, material.getItemType());
    }

    @SuppressWarnings("removal")
    @Override
    @Deprecated
    public @NotNull MaterialData getTypeAndData(int x, int y, int z) {
        return getType(x, y, z).getNewData((byte) 0);
    }

    @Override
    @Deprecated
    public byte getData(int x, int y, int z) {
        return 0;
    }

    @Override
    public int getHeight(@NotNull HeightMap heightMap, @Range(from = 0L, to = 15L) int x, @Range(from = 0L, to = 15L) int z) {
        int worldX = originX + x;
        int worldZ = originZ + z;
        int minY = getMinHeight();
        for (int y = getMaxHeight() - 1; y >= minY; y--) {
            Material mat = region.getType(worldX, y, worldZ);
            if (mat == Material.AIR) {
                continue;
            }
            boolean matches = switch (heightMap) {
                case WORLD_SURFACE, WORLD_SURFACE_WG -> true;
                case OCEAN_FLOOR, OCEAN_FLOOR_WG -> mat.isSolid();
                case MOTION_BLOCKING -> mat.isSolid() || mat == Material.WATER || mat == Material.LAVA;
                case MOTION_BLOCKING_NO_LEAVES -> (mat.isSolid() && !Tag.LEAVES.isTagged(mat)) || mat == Material.WATER || mat == Material.LAVA;
            };
            if (matches) {
                return y + 1; // HeightMap returns the Y coordinate directly above the highest matching block
            }
        }
        return minY;
    }

}
