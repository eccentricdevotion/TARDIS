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
package me.eccentric_nz.TARDIS.database.converters;

import me.eccentric_nz.TARDIS.TARDIS;

public class GrassConverter extends AbstractConverter {

    public GrassConverter(TARDIS plugin) {
        super(plugin);
    }

    public void checkBlockData() {
        Integer count = transaction("blocks short_grass", (connection) ->
                execute(connection, "UPDATE " + prefix + "blocks SET data = 'minecraft:short_grass' WHERE data = 'minecraft:grass'"));
        if (count == null) {
            return;
        }
        if (count > 0) {
            message("Converted " + count + " grass to short_grass");
        }
        plugin.getConfig().set("conversions.short_grass", true);
        plugin.saveConfig();
    }
}
