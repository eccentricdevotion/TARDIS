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
import java.util.HashMap;

class TARDISSQLDelete extends DatabaseTask {

    private final String table;
    private final HashMap<String, Object> where;

    TARDISSQLDelete(TARDIS plugin, String table, HashMap<String, Object> where) {
        super(plugin);
        this.table = table;
        this.where = where;
    }

    @Override
    protected void execute() throws SQLException {
        update("DELETE FROM " + prefix + table + " WHERE " + SQLBuilder.conditions(where), where.values().toArray());
    }
}
