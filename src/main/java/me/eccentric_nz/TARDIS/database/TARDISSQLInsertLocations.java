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
package me.eccentric_nz.TARDIS.database;

import me.eccentric_nz.TARDIS.TARDIS;

import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;

class TARDISSQLInsertLocations extends DatabaseTask {

    private final HashMap<String, Object> data;

    TARDISSQLInsertLocations(TARDIS plugin, HashMap<String, Object> data) {
        super(plugin);
        this.data = data;
    }

    @Override
    protected void execute() throws SQLException {
        String columns = String.join(",", data.keySet());
        String questions = String.join(",", Collections.nCopies(data.size(), "?"));
        for (String table : new String[]{"homes", "current", "next", "back"}) {
            update("INSERT INTO " + prefix + table + " (" + columns + ") VALUES (" + questions + ")", data.values().toArray());
        }
    }
}
