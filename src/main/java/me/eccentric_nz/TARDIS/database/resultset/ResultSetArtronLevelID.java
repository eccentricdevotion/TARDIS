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
 * along with plugin program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.TARDIS.database.resultset;

import me.eccentric_nz.TARDIS.TARDIS;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResultSetArtronLevelID extends AbstractResultSet {

    private int artronLevel;
    private boolean powered;

    public ResultSetArtronLevelID(TARDIS plugin) {
        super(plugin);
    }

    public boolean fromId(int id) {
        String query = "SELECT artron_level, powered_on FROM " + prefix + "tardis WHERE tardis_id = ?";
        try (PreparedStatement statement = prepare(query)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    artronLevel = rs.getInt("artron_level");
                    powered = rs.getBoolean("powered_on");
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for tardis (artron level from ID) table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public int getArtronLevel() {
        return artronLevel;
    }

    public boolean isPowered() {
        return powered;
    }
}
