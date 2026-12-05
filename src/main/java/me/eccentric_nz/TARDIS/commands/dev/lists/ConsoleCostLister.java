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
package me.eccentric_nz.TARDIS.commands.dev.lists;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.artron.costs.ArtronValues;
import me.eccentric_nz.TARDIS.artron.costs.Calculator;
import me.eccentric_nz.TARDIS.artron.costs.CostData;
import me.eccentric_nz.TARDIS.artron.costs.Processor;

public class ConsoleCostLister {

    private final TARDIS plugin;

    public ConsoleCostLister(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void actualArtron() {
        ArtronValues artronValues = new Processor(plugin).getValues();
        plugin.debug("| Desktop | Condensed Artron | Old cost     | Updated cost | Mapped cost | Size |");
        plugin.debug("| ------- | ---------------- | ------------ | ------------ | ----------- | ---- |");
        for (CostData data : artronValues.calculated()) {
            int cost = Calculator.getMapped(data, artronValues.highest());
            plugin.debug("| `" + data.name() + "` | " + data.artron() + " | " + data.current() + " | " + data.updated() + " | " + cost + " | " + data.size() + " |");
        }
    }
}
