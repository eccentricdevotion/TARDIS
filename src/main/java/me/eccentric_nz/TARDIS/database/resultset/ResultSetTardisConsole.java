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

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.Desktops;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import org.bukkit.Material;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Many facts, figures, and formulas are contained within the Matrix, including... the locations of the TARDIS vaults.
 * <p>
 * Control types: 0 = handbrake 1 = random button 2 = x-repeater 3 = z-repeater 4 = multiplier-repeater 5 =
 * environment-repeater 6 = artron button
 *
 * @author eccentric_nz
 */
public class ResultSetTardisConsole extends AbstractResultSet {

    private Schematic schematic = Desktops.schematicFor(Material.IRON_BLOCK);

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the vaults table.
     *
     * @param plugin an instance of the main class.
     */
    public ResultSetTardisConsole(TARDIS plugin) {
        super(plugin);
    }

    /**
     * Attempts to get the TARDIS schematic from the size stored in the tardis table. This method builds an SQL query string
     * from the parameters supplied and then executes the query.
     *
     * @param uuid the Time Lord uuid to check
     * @return the schematic of the console
     */
    public boolean fromUUID(String uuid) {
        String query = "SELECT size FROM " + prefix + "tardis WHERE uuid = ? AND abandoned = 0";
        try (PreparedStatement statement = prepare(query)) {
            statement.setString(1, uuid);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    rs.next();
                    schematic = Desktops.getBY_NAMES().get(rs.getString("size"));
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for tardis [tardis schematic fromUUID] table! " + e.getMessage());
            return false;
        }
    }

    public Schematic getSchematic() {
        return schematic;
    }
}
