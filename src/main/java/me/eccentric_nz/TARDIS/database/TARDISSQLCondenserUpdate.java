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

class TARDISSQLCondenserUpdate extends DatabaseTask {

    private final int amount;
    private final HashMap<String, Object> where;

    TARDISSQLCondenserUpdate(TARDIS plugin, int amount, HashMap<String, Object> where) {
        super(plugin);
        this.amount = amount;
        this.where = where;
    }

    @Override
    protected void execute() throws SQLException {
        List<Object> values = new ArrayList<>();
        values.add(amount);
        values.addAll(where.values());
        update("UPDATE " + prefix + "condenser SET block_count = block_count - ? WHERE " + SQLBuilder.conditions(where), values.toArray());
    }
}
