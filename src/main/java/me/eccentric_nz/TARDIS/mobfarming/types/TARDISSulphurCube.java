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
package me.eccentric_nz.TARDIS.mobfarming.types;

import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class TARDISSulphurCube extends TARDISMob {

    private ItemStack swallowed;
    private int size;
    private boolean wander;

    public TARDISSulphurCube() {
        super.setType(EntityType.SULFUR_CUBE);
    }

    public ItemStack getSwallowed() {
        return swallowed;
    }

    public void setSwallowed(ItemStack swallowed) {
        this.swallowed = swallowed;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public boolean canWander() {
        return wander;
    }

    public void setWander(boolean wander) {
        this.wander = wander;
    }
}
