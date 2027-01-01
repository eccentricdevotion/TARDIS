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
package me.eccentric_nz.tardischunkgenerator.worldgen.biomeproviders;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Random;

public class TrenzaloreBiomeProvider extends BiomeProvider {

    // created on first use, as the world seed isn't known before then
    private volatile SimplexOctaveGenerator generator;

    @Override
    public @NotNull Biome getBiome(@NotNull WorldInfo worldInfo, int x, int y, int z) {
        // get noise value between -1 and 1
        double noise = getGenerator(worldInfo).noise(x, z, 1, 1, true);
        // [-1.0, -0.6667], [-0.6667, -0.3333], [-0.3333, 0.0], [0.0, 0.3333], [0.3333, 0.6667], [0.6667, 1.0]
        if (noise < -0.66) {
            return Biome.ICE_CAVES;
        } else if (noise < -0.33) {
            return Biome.SNOWY_BEACH;
        } else if (noise < 0) {
            return Biome.SNOWY_PLAINS;
        } else if (noise < 0.33) {
            return Biome.SNOWY_SLOPES;
        } else if (noise < 0.66) {
            return Biome.SNOWY_TAIGA;
        } else {
            return Biome.GROVE;
        }
    }

    private SimplexOctaveGenerator getGenerator(WorldInfo worldInfo) {
        SimplexOctaveGenerator result = generator;
        if (result == null) {
            // if two threads get here at once they build identical generators, so no lock is needed
            result = new SimplexOctaveGenerator(new Random(worldInfo.getSeed()), 6);
            result.setScale(0.01);
            // publish only once it is fully configured
            generator = result;
        }
        return result;
    }

    @Override
    public @NotNull List<Biome> getBiomes(@NotNull WorldInfo worldInfo) {
        return List.of(Biome.ICE_CAVES, Biome.SNOWY_BEACH, Biome.SNOWY_PLAINS, Biome.SNOWY_SLOPES, Biome.SNOWY_TAIGA, Biome.GROVE);
    }
}
