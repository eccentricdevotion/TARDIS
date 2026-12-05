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
package me.eccentric_nz.TARDIS.artron.costs;

import me.eccentric_nz.TARDIS.TARDIS;

public class Calculator {

    public static int getMapped(CostData data, Highest highest) {
        double scale = TARDIS.plugin.getArtronConfig().getDouble("upgrades.cost_factor");
        double max = TARDIS.plugin.getArtronConfig().getDouble("full_charge");
        double mediumMax = 2.0f * max;
        double tallMax = 3.0f * max;
        double wideMax = 4.0f * max;
        double massiveMax = 5.0f * max;
        // (artron_cost / most_expensive_for_size) * size_cap -> remapped to between (full * size_scale / 2), (full * size_scale * scale)
        double formula_cost = switch (data.size()) {
            case SMALL -> map((((double) data.artron() / (double) highest.getSmall()) * max), max, max * 0.5f, max * scale);
            case MEDIUM -> map((((double) data.artron() / (double) highest.getMedium()) * mediumMax), mediumMax, mediumMax * 0.5f, mediumMax * scale);
            case TALL -> map((((double) data.artron() / (double) highest.getTall()) * tallMax), tallMax, tallMax * 0.5f, tallMax * scale);
            case WIDE -> map((((double) data.artron() / (double) highest.getWide()) * wideMax), wideMax, wideMax * 0.5f, wideMax * scale);
            default -> map((((double) data.artron() / (double) highest.getMassive()) * massiveMax), massiveMax, massiveMax * 0.5f, massiveMax * scale);
        };
        // round to the nearest 25
        return ((int) formula_cost / 25) * 25;
    }

    private static double map(double value, double maxStart, double minEnd, double maxEnd) {
        return minEnd + (maxEnd - minEnd) * (value / maxStart);
    }
}
