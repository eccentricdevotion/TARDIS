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

import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;

import java.util.Locale;

public interface TARDISDisplayItem {
    default String getId() {
        if (this instanceof Enum<?> e) {
            return e.name();
        }
        return null;
    }

    default String getName() {
        return this.toString().toLowerCase(Locale.ROOT);
    }

    default String getDisplayName() {
        return TARDISStringUtils.capitalise(this.getName());
    }

    NamespacedKey getCustomModel();

    Material getMaterial();

    Material getCraftMaterial();

    boolean isLight();

    boolean isLit();

    boolean isVariable();

    boolean isSeed();

    boolean isDoor();

    boolean isClosedDoor();

    boolean isPipe();
}
