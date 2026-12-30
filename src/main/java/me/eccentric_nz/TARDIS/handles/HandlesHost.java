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
package me.eccentric_nz.TARDIS.handles;

/**
 * Everything a running program can see and do. The interpreter has no other access to the server.
 */
public interface HandlesHost {

    /**
     * @param sensor ARTRON, X, Y, Z, DOOR (1 = locked), OPEN (1 = door open), LIGHTS, POWER or SIEGE (1 = on),
     *               TIME_LORD (1 = aboard), COMPANIONS (number aboard), FLYING, LANDED or HIDDEN (1 = true)
     * @return the current value
     */
    int read(HandlesBlock sensor);

    void action(HandlesBlock selector, HandlesBlock action);

    void command(HandlesBlock command);

    /**
     * @param target  TIME_LORD or COMPANIONS
     * @param message what to say
     */
    void say(HandlesBlock target, String message);

    /**
     * @return the name of whoever caused the event
     */
    String visitorName();

    /**
     * @param kind RANDOM, HOME, RECHARGER, a disk block, or null for coordinates
     * @param disk the storage disk, if kind is a disk block
     * @param x    the X coordinate, or null to keep the current one
     * @param y    the Y coordinate, or null to keep the current one
     * @param z    the Z coordinate, or null to keep the current one
     */
    void travel(HandlesBlock kind, HandlesToken disk, Integer x, Integer y, Integer z);
}
