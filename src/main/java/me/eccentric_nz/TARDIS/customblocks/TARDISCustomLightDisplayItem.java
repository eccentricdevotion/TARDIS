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
package me.eccentric_nz.TARDIS.customblocks;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;

public class TARDISCustomLightDisplayItem implements TARDISDisplayItem {
    private final Material material;
    private final boolean on;

    public TARDISCustomLightDisplayItem(Material material, boolean on) {
        this.material = material;
        this.on = on;
    }

    @Override
    public NamespacedKey getCustomModel() {
        return null;
    }

    @Override
    public Material getMaterial() {
        return this.material;
    }

    @Override
    public Material getCraftMaterial() {
        return null;
    }

    @Override
    public boolean isLight() {
        return true;
    }

    @Override
    public boolean isLit() {
        return this.on;
    }

    @Override
    public boolean isVariable() {
        return false;
    }

    @Override
    public boolean isSeed() {
        return false;
    }

    @Override
    public boolean isDoor() {
        return false;
    }

    @Override
    public boolean isClosedDoor() {
        return false;
    }

    @Override
    public boolean isPipe() {
        return false;
    }
}
