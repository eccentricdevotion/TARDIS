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

import me.eccentric_nz.tardischunkgenerator.worldgen.feature.CustomTree;
import me.eccentric_nz.tardischunkgenerator.worldgen.feature.TARDISTree;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class TARDISTreeBlockPopulator extends BlockPopulator {

    private final TARDISTree TREE;
    private final int chance;
    private int attempts = 1;

    public TARDISTreeBlockPopulator(TARDISTree TREE, int chance) {
        this.TREE = TREE;
        this.chance = chance;
    }

    public TARDISTreeBlockPopulator(TARDISTree tree, int chance, int attempts) {
        this(tree, chance);
        this.attempts = attempts;
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int x, int z, @NotNull LimitedRegion limitedRegion) {
        for (int i = 0; i < attempts; i++) {
            tryTree(worldInfo, random, x, z, limitedRegion);
        }
    }

    private void tryTree(WorldInfo worldInfo, Random random, int x, int z, LimitedRegion limitedRegion) {
        if (chance > 0 && random.nextInt(10) > chance) {
            return;
        }
        int treeX = x * 16 + random.nextInt(16);
        int treeZ = z * 16 + random.nextInt(16);
        int treeY = limitedRegion.getHighestBlockYAt(treeX, treeZ, HeightMap.MOTION_BLOCKING_NO_LEAVES);
        if (treeY > 60 && limitedRegion.isInRegion(treeX, treeY, treeZ)
                && limitedRegion.getType(treeX, treeY - 1, treeZ) != Material.WATER) {
            CustomTree.grow(TREE, treeX, treeY, treeZ, limitedRegion);
        }
    }
}
