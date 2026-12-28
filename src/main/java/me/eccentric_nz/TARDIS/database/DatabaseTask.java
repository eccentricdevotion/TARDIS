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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Common parts of a database write.
 */
abstract class DatabaseTask implements Runnable {

    protected final TARDIS plugin;
    protected final String prefix;
    private final TARDISDatabaseConnection service = TARDISDatabaseConnection.getINSTANCE();

    DatabaseTask(TARDIS plugin) {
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

    protected int update(String query, Object... values) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement(query)) {
            SQLBuilder.bind(statement, 1, Arrays.asList(values));
            return statement.executeUpdate();
        }
    }

    /**
     * @return the first column of the first row, or -1 if there are no rows
     */
    protected int findId(String query, Object... values) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement(query)) {
            SQLBuilder.bind(statement, 1, Arrays.asList(values));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    @Override
    public void run() {
        try {
            execute();
        } catch (SQLException e) {
            plugin.debug(getClass().getSimpleName() + " error! " + e.getMessage());
        }
    }

    protected abstract void execute() throws SQLException;
}
