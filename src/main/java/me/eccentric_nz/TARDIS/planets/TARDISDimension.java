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
package me.eccentric_nz.TARDIS.planets;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;

public class TARDISDimension {

    public WorldCreator getWorldCreator(TARDIS plugin, String world) {
        String e = plugin.getPlanetsConfig().getString("planets." + world + ".environment");
        World.Environment environment = World.Environment.valueOf(e);
        WorldCreator worldCreator = WorldCreator.name(world).environment(environment);
        try {
            WorldType worldType = WorldType.valueOf(plugin.getPlanetsConfig().getString("planets." + world + ".world_type"));
            worldCreator.type(worldType);
            worldCreator.seed(TARDISConstants.RANDOM.nextLong());
        } catch (IllegalArgumentException iae) {
            plugin.getMessenger().sendWithColour(plugin.getConsole(), TardisModule.DEBUG, "Invalid World Type specified for '" + world + "'! " + iae.getMessage(), "#FF5555");
        }
        String g = plugin.getPlanetsConfig().getString("planets." + world + ".generator");
        if (g != null && !g.equalsIgnoreCase("DEFAULT")) {
            worldCreator.generator(g);
        }
        boolean structures = true; // true if not specified
        if (plugin.getPlanetsConfig().contains("planets." + world + ".generate_structures")) {
            structures = plugin.getPlanetsConfig().getBoolean("planets." + world + ".generate_structures");
        }
        worldCreator.generateStructures(structures);
        boolean hardcore = plugin.getPlanetsConfig().getBoolean("planets." + world + ".hardcore");
        if (hardcore) {
            worldCreator.hardcore(true);
        }
        return worldCreator;
    }
}
