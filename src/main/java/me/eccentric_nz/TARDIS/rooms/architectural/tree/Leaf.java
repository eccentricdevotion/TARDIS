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
package me.eccentric_nz.TARDIS.rooms.architectural.tree;

public class Leaf {

    private final TreeVector position;
    public boolean reached = false;

    public Leaf(TreeVector position) {
        this.position = position;
    }

    public TreeVector getPosition() {
        return position;
    }

    public int getX() {
        return (int) position.x();
    }

    public int getY() {
        return (int) position.y();
    }

    public int getZ() {
        return (int) position.z();
    }
}
