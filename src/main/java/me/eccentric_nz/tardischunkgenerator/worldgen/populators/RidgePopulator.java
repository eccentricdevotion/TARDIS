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
package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.RidgeMath;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.Random;

public class RidgePopulator extends BlockPopulator {

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion limitedRegion) {
        long seed = worldInfo.getSeed();
        // primary ridge shape noise
        SimplexOctaveGenerator ridgeNoise = new SimplexOctaveGenerator(seed, 3);
        ridgeNoise.setScale(0.004);
        // domain warp noise (bends and twists the ridges organically)
        SimplexOctaveGenerator warpNoise = new SimplexOctaveGenerator(seed + 10, 2);
        warpNoise.setScale(0.015);
        // height & roughness variation
        SimplexOctaveGenerator heightNoise = new SimplexOctaveGenerator(seed + 20, 3);
        heightNoise.setScale(0.035);
        // 3D noise for wind-carved tunnels, arches, and overhangs
        SimplexOctaveGenerator archNoise = new SimplexOctaveGenerator(seed + 30, 2);
        archNoise.setScale(0.055);
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        int maxY = worldInfo.getMaxHeight();
        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                // warp coordinates by up to ±18 blocks for organic S-curves
                double warpX = x + warpNoise.noise(x, z, 0.5, 0.5, true) * 18.0;
                double warpZ = z + warpNoise.noise(z + 500, x - 500, 0.5, 0.5, true) * 18.0;

                double n = ridgeNoise.noise(warpX, warpZ, 0.5, 0.5, true);
                double ridgeFactor = 1.0 - Math.abs(n);
                double screeThreshold = 0.75; // outer debris zone
                double ridgeThreshold = 0.80; // solid rock ridge zone
                if (ridgeFactor > screeThreshold) {
                    int surfaceY = getSurfaceY(limitedRegion, x, z, maxY);
                    if (surfaceY < 62) continue; // skip underwater
                    if (ridgeFactor <= ridgeThreshold) {
                        // outer foothill: scatter eroded rock debris on the sand
                        scatterScree(limitedRegion, random, x, surfaceY, z, ridgeFactor, screeThreshold, ridgeThreshold);
                    } else {
                        // main ridge body
                        double strength = (ridgeFactor - ridgeThreshold) / (1.0 - ridgeThreshold);
                        double hMod = (heightNoise.noise(x, z, 0.5, 0.5, true) + 1.0) * 0.5;
                        // steep spine with jagged height peaks
                        int ridgeHeight = RidgeMath.getRidgeHeightAt(seed, x, z);
                        if (ridgeHeight > 0) {
                            buildWeatheredRidgeColumn(limitedRegion, archNoise, random, x, z, surfaceY, ridgeHeight, strength, maxY);
                        }
                    }
                }
            }
        }
    }

    private void buildWeatheredRidgeColumn(LimitedRegion region, SimplexOctaveGenerator archNoise, Random random, int x, int z, int surfaceY, int height, double strength, int maxY) {
        int startY = surfaceY - 3;
        int endY = Math.min(maxY - 1, surfaceY + height);
        int topPlacedY = -1;
        for (int y = startY; y <= endY; y++) {
            // carve wind-eroded arches/tunnels in the middle section of thick ridges
            if (y > surfaceY + 3 && y < endY - 3 && strength > 0.35) {
                double caveVal = archNoise.noise(x, y * 1.4, z, 0.5, 0.5, true);
                if (caveVal > 0.48) {
                    continue; // leave air to form an arch or cave
                }
            }
            Material block = getStrataBlock(y, x, z, random);
            region.setType(x, y, z, block);
            topPlacedY = y;
        }
        // add surface details on the top block of the column
        if (topPlacedY > surfaceY && topPlacedY < maxY - 2) {
            double detailRoll = random.nextDouble();
            if (detailRoll < 0.04) {
                // dead bush clinging to the rock
                region.setType(x, topPlacedY + 1, z, Material.DEAD_BUSH);
            } else if (detailRoll < 0.07) {
                // weathered rock slab/step for smoother vertical transitions
                region.setType(x, topPlacedY + 1, z, Material.RED_SANDSTONE_SLAB);
            } else if (detailRoll < 0.085 && strength < 0.5) {
                // small granite boulder on gentler slopes
                region.setType(x, topPlacedY + 1, z, Material.GRANITE);
            }
        }
    }

    private void scatterScree(LimitedRegion region, Random random, int x, int surfaceY, int z, double factor, double min, double max) {
        // Higher chance of debris closer to the ridge base
        double proximity = (factor - min) / (max - min);
        if (random.nextDouble() < proximity * 0.45) {
            Material scree = switch (random.nextInt(4)) {
                case 0 -> Material.GRANITE;
                case 1 -> Material.TERRACOTTA;
                case 2 -> Material.RED_TERRACOTTA;
                default -> Material.RED_SANDSTONE;
            };
            region.setType(x, surfaceY, z, scree);
        }
    }

    private Material getStrataBlock(int y, int x, int z, Random random) {
        // warped horizontal bands + subtle 1-block noise jitter so layers look rough
        int wave = (int) (Math.sin(x * 0.08) * 1.5 + Math.cos(z * 0.08) * 1.5);
        int jitter = random.nextInt(5) == 0 ? 1 : 0;
        int band = Math.floorMod((y + wave + jitter) / 2, 8);
        return switch (band) {
            case 2 -> Material.ORANGE_TERRACOTTA;
            case 3, 6 -> Material.RED_TERRACOTTA;
            case 4 -> Material.GRANITE;
            case 5 -> Material.BROWN_TERRACOTTA;
            default -> Material.TERRACOTTA;
        };
    }

    private int getSurfaceY(LimitedRegion region, int x, int z, int maxY) {
        int y = maxY - 1;
        while (y > 0 && !region.getType(x, y, z).isSolid()) {
            y--;
        }
        return y;
    }
}
