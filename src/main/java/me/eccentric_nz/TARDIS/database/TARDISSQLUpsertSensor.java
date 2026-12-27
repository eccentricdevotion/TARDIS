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

class TARDISSQLUpsertSensor extends DatabaseTask {

    private final int id;
    private final String type;
    private final String location;

    TARDISSQLUpsertSensor(TARDIS plugin, int id, String type, String location) {
        super(plugin);
        this.id = id;
        this.type = type;
        this.location = location;
    }

    @Override
    protected void execute() throws SQLException {
        // type is a column name supplied by the plugin, never by a player
        int sensor = findId("SELECT sensor_id FROM " + prefix + "sensors WHERE tardis_id = ?", id);
        if (sensor == -1) {
            update("INSERT INTO " + prefix + "sensors (tardis_id, " + type + ") VALUES (?, ?)", id, location);
        } else {
            update("UPDATE " + prefix + "sensors SET " + type + " = ? WHERE sensor_id = ?", location, sensor);
        }
    }
}
