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

public class Branch {

    private final Branch parent;
    private final TreeVector originalDirection;
    private final TreeVector position;
    public int count = 0;
    private TreeVector direction;

    public Branch(Branch parent, TreeVector direction, TreeVector position) {
        this.parent = parent;
        this.position = position;
        this.direction = direction;
        this.originalDirection = direction;
    }

    public Branch(Branch anotherBranch) {
        this.parent = anotherBranch;
        this.position = this.parent.next();
        this.direction = this.parent.direction;
        this.originalDirection = this.direction;
    }

    public TreeVector next() {
        TreeVector nextDir = TreeVector.mul(direction, 1);
        return TreeVector.add(position, nextDir);
    }

    public void reset() {
        count = 0;
        direction = originalDirection;
    }

    public Branch getParent() {
        return parent;
    }

    public TreeVector getDirection() {
        return direction;
    }

    public void setDirection(TreeVector d) {
        direction = d;
    }

    public TreeVector getPosition() {
        return position;
    }
}
