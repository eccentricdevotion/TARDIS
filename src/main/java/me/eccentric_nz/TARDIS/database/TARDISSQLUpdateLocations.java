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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

class TARDISSQLUpdateLocations extends DatabaseTask {

    private final HashMap<String, Object> data;
    private final int id;

    TARDISSQLUpdateLocations(TARDIS plugin, HashMap<String, Object> data, int id) {
        super(plugin);
        this.data = data;
        this.id = id;
    }

    @Override
    protected void execute() throws SQLException {
        String updates = data.keySet().stream().map((key) -> key + " = ?").collect(Collectors.joining(","));
        List<Object> values = new ArrayList<>(data.values());
        values.add(id);
        for (String table : new String[]{"current", "next", "back"}) {
            update("UPDATE " + prefix + table + " SET " + updates + " WHERE tardis_id = ?", values.toArray());
        }
    }
}
