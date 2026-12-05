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
package me.eccentric_nz.TARDIS.advanced;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.DiskCircuit;
import org.bukkit.entity.Player;

import java.util.Locale;

public class DamageUtility {

    public static void run(TARDIS plugin, DiskCircuit circuit, int id, Player player) {
        if (!plugin.getConfig().getBoolean("circuits.damage")) {
            return;
        }
        if (plugin.getConfig().getInt("circuits.uses." + circuit.toString().toLowerCase(Locale.ROOT)) == 0) {
            return;
        }
        CircuitChecker tcc = new CircuitChecker(plugin, id);
        tcc.getCircuits();
        // decrement uses
        int uses_left = tcc.getUses(circuit);
        new CircuitDamager(plugin, circuit, uses_left, id, player).damage();
    }
}
