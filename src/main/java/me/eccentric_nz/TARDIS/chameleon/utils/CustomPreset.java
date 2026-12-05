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
package me.eccentric_nz.TARDIS.chameleon.utils;

import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import org.bukkit.Material;

import java.util.EnumMap;
import java.util.List;

public record CustomPreset(EnumMap<COMPASS, ChameleonColumn> blueprint,
                           EnumMap<COMPASS, ChameleonColumn> stained,
                           EnumMap<COMPASS, ChameleonColumn> glass,
                           List<String> lines,
                           Material icon) {
}
