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
import me.eccentric_nz.TARDIS.database.SQLBuilder;
import me.eccentric_nz.TARDIS.database.TARDISDatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

/**
 * Common parts of the database queries.
 */
public abstract class AbstractResultSet {

    private final TARDISDatabaseConnection service = TARDISDatabaseConnection.getINSTANCE();
    protected final TARDIS plugin;
    protected final String prefix;

    protected AbstractResultSet(TARDIS plugin) {
        this.plugin = plugin;
        this.prefix = plugin.getPrefix();
    }

    /**
     * Always ask for the connection, as it is replaced after a reconnect.
     */
    protected Connection connection() {
        service.testConnection(service.getConnection());
        return service.getConnection();
    }

    protected PreparedStatement prepare(String query) throws SQLException {
        return connection().prepareStatement(query);
    }

    /**
     * @return " WHERE a = ? AND b = ?", or an empty string if there are no conditions
     */
    protected static String whereClause(Map<String, Object> where) {
        return where == null || where.isEmpty() ? "" : " WHERE " + SQLBuilder.conditions(where);
    }

    protected static void bind(PreparedStatement statement, Map<String, Object> where) throws SQLException {
        if (where != null) {
            SQLBuilder.bind(statement, 1, where.values());
        }
    }

    protected static void clear(Map<String, Object> map) {
        if (map != null) {
            map.clear();
        }
    }
}
