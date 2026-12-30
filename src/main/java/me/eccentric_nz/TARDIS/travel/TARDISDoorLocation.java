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
package me.eccentric_nz.TARDIS.travel;

import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * A Tele-door was a teleport system that allowed an individual to travel vast spaces by merely walking through a door.
 *
 * @author eccentric_nz
 */
public class TARDISDoorLocation {

    private Location location;
    private World world;
    private COMPASS direction;

    /**
     * @return the Location of the door
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Set the location of the door
     *
     * @param location the location of the door
     */
    public void setLocation(Location location) {
        this.location = location;
    }

    /**
     * @return the World the door is in
     */
    public World getWorld() {
        return world;
    }

    /**
     * Set the world the door is in.
     *
     * @param world the world
     */
    public void setWorld(World world) {
        this.world = world;
    }

    /**
     * @return the direction of the door
     */
    public COMPASS getDirection() {
        return direction;
    }

    /**
     * Set the door direction.
     *
     * @param direction the direction (one of NORTH, SOUTH, EAST, WEST)
     */
    public void setDirection(COMPASS direction) {
        this.direction = direction;
    }
}
