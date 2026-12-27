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
package me.eccentric_nz.TARDIS.database.converters;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.TARDISDatabaseConnection;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;

import java.sql.*;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Common parts of the one-off database conversions.
 */
abstract class AbstractConverter {

    private final TARDISDatabaseConnection service = TARDISDatabaseConnection.getINSTANCE();
    protected final TARDIS plugin;
    protected final String prefix;

    AbstractConverter(TARDIS plugin) {
        this.plugin = plugin;
        this.prefix = plugin.getPrefix();
    }

    interface Work<T> {

        T run(Connection connection) throws SQLException;
    }

    protected Connection connection() {
        service.testConnection(service.getConnection());
        return service.getConnection();
    }

    /**
     * Run a conversion so that either all of it is committed, or none of it. The connection is shared, so only use
     * this during startup, when nothing else is writing.
     *
     * @return the result of the work, or null if it failed and was rolled back
     */
    protected <T> T transaction(String what, Work<T> work) {
        Connection connection = connection();
        try {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                // turning auto-commit back on would commit a half finished conversion, so roll back first
                connection.rollback();
                plugin.debug("Conversion error for " + what + "! " + e.getMessage());
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            plugin.debug("Transaction error for " + what + "! " + e.getMessage());
        }
        return null;
    }

    protected void message(String text) {
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, text);
    }

    /**
     * Apply a function to some text columns of a table, updating the rows that change.
     *
     * @param id    the primary key column, which may be a number or a UUID
     * @param where a condition beginning with " WHERE ", or an empty string
     * @return the number of rows changed
     */
    protected int rewrite(Connection connection, String table, String id, List<String> columns, String where, UnaryOperator<String> change) throws SQLException {
        String select = "SELECT " + id + ", " + String.join(", ", columns) + " FROM " + prefix + table + where;
        String update = "UPDATE " + prefix + table + " SET " + String.join(" = ?, ", columns) + " = ? WHERE " + id + " = ?";
        int count = 0;
        try (Statement statement = connection.createStatement();
             PreparedStatement ps = connection.prepareStatement(update);
             ResultSet rs = statement.executeQuery(select)) {
            while (rs.next()) {
                boolean changed = false;
                for (int i = 0; i < columns.size(); i++) {
                    // column 1 is the id
                    String before = rs.getString(i + 2);
                    String after = before == null ? null : change.apply(before);
                    changed |= !Objects.equals(before, after);
                    ps.setString(i + 1, after);
                }
                if (changed) {
                    ps.setObject(columns.size() + 1, rs.getObject(1));
                    ps.addBatch();
                    count++;
                }
            }
            ps.executeBatch();
        }
        return count;
    }

    /**
     * Copy rows between databases. The select must return columns in the order of the insert's parameters.
     */
    protected int copy(Connection from, String select, Connection to, String insert) throws SQLException {
        int count = 0;
        try (Statement statement = from.createStatement();
             ResultSet rs = statement.executeQuery(select);
             PreparedStatement ps = to.prepareStatement(insert)) {
            int columns = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    ps.setObject(i, rs.getObject(i));
                }
                ps.addBatch();
                count++;
            }
            ps.executeBatch();
        }
        return count;
    }

    protected int execute(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            return ps.executeUpdate();
        }
    }
}
