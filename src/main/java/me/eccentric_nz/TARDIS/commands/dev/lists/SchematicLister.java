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
import me.eccentric_nz.TARDIS.blueprints.BlueprintConsole;
import me.eccentric_nz.TARDIS.enumeration.Desktops;
import me.eccentric_nz.TARDIS.enumeration.Schematic;

public class SchematicLister {

    private final TARDIS plugin;

    public SchematicLister(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void list() {
        for (BlueprintConsole bpc : BlueprintConsole.values()) {
            String perm = bpc.getPermission().split("\\.")[1];
            Schematic console = Desktops.getBY_PERMS().get(perm);
            if (console == null) {
                plugin.debug("Schematic by perm {" + perm + "} was null");
            } else {
                plugin.debug("Schematic by perm {" + perm + "} has material " + console.getSeedMaterial());
            }
        }
    }
}
