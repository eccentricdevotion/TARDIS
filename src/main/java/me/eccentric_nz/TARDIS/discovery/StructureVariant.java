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
package me.eccentric_nz.TARDIS.discovery;

import me.eccentric_nz.TARDIS.utility.WeightedChoice;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

public record StructureVariant(
        Material[] gradient,
        // variant blocks
        Material base, Material seed, Material wall,
        // water features
        WeightedChoice<Material> floor, WeightedChoice<BlockData[]> column,
        // hanging features
        BlockData hanging, BlockData hanging_light, BlockData hanging_end, BlockData decor,
        // floor carpet
        BlockData carpet
) {
}
