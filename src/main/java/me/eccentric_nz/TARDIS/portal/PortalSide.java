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
package me.eccentric_nz.TARDIS.portal;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;

/**
 * One side of a doorway.
 *
 * @param world the world the door is in
 * @param x     door (lower block) x
 * @param y     door (lower block) y
 * @param z     door (lower block) z
 * @param into  the direction you walk to go through this door
 */
public record PortalSide(World world, int x, int y, int z, BlockFace into) {

    public static PortalSide of(Location door, BlockFace into) {
        return new PortalSide(door.getWorld(), door.getBlockX(), door.getBlockY(), door.getBlockZ(), into);
    }

    /**
     * The direction to the right of someone looking along f
     */
    static BlockFace rightOf(BlockFace f) {
        return switch (f) {
            case NORTH -> BlockFace.EAST;
            case EAST -> BlockFace.SOUTH;
            case SOUTH -> BlockFace.WEST;
            default -> BlockFace.NORTH;
        };
    }
}
