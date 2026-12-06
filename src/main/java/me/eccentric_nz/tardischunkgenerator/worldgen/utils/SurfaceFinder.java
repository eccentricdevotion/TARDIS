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
package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.Material;
import org.bukkit.generator.LimitedRegion;

public class SurfaceFinder {

    public static int getY(LimitedRegion region, int x, int z, int minY, int maxY) {
        for (int y = maxY - 1; y >= minY; y--) {
            Material type = region.getType(x, y, z);
            if (type.isSolid() && !type.isAir()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }
}
