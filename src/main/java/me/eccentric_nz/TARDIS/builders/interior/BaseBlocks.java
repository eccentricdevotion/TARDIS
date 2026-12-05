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
package me.eccentric_nz.TARDIS.builders.interior;

import me.eccentric_nz.TARDIS.discovery.StructureVariant;
import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;

public class BaseBlocks {

    public static BlockData[][][] set(String[][][] array, StructureVariant variant) {
        BlockData[][][] data = new BlockData[array.length][array[0].length][array[0][0].length];
        BlockData base = variant.base().createBlockData();
        BlockData wall = variant.wall().createBlockData();
        BlockData seed = variant.seed().createBlockData();
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                for (int k = 0; k < array[i][j].length; k++) {
                    String s = array[i][j][k];
                    if (s.contains("tuff_wall")) {
                        data[i][j][k] = wall;
                    } else if (s.contains("tuff")) {
                        data[i][j][k] = base;
                    } else if (s.contains("muddy_mangrove_roots")) {
                        data[i][j][k] = seed;
                    } else {
                        data[i][j][k] = Bukkit.createBlockData(s);
                    }
                }
            }
        }
        return data;
    }
}
