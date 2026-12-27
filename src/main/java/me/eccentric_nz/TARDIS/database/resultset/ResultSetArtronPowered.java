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
package me.eccentric_nz.TARDIS.database.resultset;

import com.mojang.datafixers.util.Pair;
import me.eccentric_nz.TARDIS.TARDIS;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResultSetArtronPowered extends AbstractResultSet {

    public ResultSetArtronPowered(TARDIS plugin) {
        super(plugin);
    }

    public Pair<Boolean, Integer> fromLocation(String location) {
        String query = "SELECT tardis_id FROM " + prefix + "artron_powered WHERE location = ?";
        try (PreparedStatement statement = prepare(query)) {
            statement.setString(1, location);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    return new Pair<>(true, rs.getInt("tardis_id"));
                }
                return new Pair<>(false, -1);
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for artron_powered table! " + e.getMessage());
            return new Pair<>(false, -1);
        }
    }
}
