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

class TARDISSQLUpsertCustomPreset extends DatabaseTask {

    private final int id;
    private final String preset;

    TARDISSQLUpsertCustomPreset(TARDIS plugin, int id, String preset) {
        super(plugin);
        this.id = id;
        this.preset = preset;
    }

    @Override
    protected void execute() throws SQLException {
        int custom = findId("SELECT custom_id FROM " + prefix + "custom_preset WHERE tardis_id = ?", id);
        if (custom == -1) {
            update("INSERT INTO " + prefix + "custom_preset (tardis_id, preset) VALUES (?, ?)", id, preset);
        } else {
            update("UPDATE " + prefix + "custom_preset SET preset = ? WHERE custom_id = ?", preset, custom);
        }
    }
}
