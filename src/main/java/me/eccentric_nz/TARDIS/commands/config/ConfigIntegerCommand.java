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
package me.eccentric_nz.TARDIS.commands.config;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.command.CommandSender;

public class ConfigIntegerCommand {

    public void set(TARDIS plugin, CommandSender sender, String o, int i) {
        if (ConfigUtility.firstsInt.containsKey(o)) {
            String section = ConfigUtility.firstsInt.get(o);
            if (section != null) {
                new SetIntegerCommand(plugin).setConfigInt(sender, o, i, section);
            }
        } else if (ConfigUtility.firstsIntArtron.contains(o)) {
            new SetIntegerCommand(plugin).setConfigInt(sender, o, i);
        }
    }
}
