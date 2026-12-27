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
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton class to get the database connection.
 * <p>
 * Many facts, figures, and formulas are contained within the Matrix - a supercomputer and micro-universe used by the
 * High Council of the Time Lords as a storehouse of knowledge to predict future events.
 *
 * @author eccentric_nz
 */
public class TARDISDatabaseConnection {

    private static final TARDISDatabaseConnection INSTANCE = new TARDISDatabaseConnection();
    public Connection connection = null;
    private boolean isMySQL;

    public static synchronized TARDISDatabaseConnection getINSTANCE() {
        return INSTANCE;
    }

    void setIsMySQL(boolean isMySQL) {
        this.isMySQL = isMySQL;
    }

    public boolean isMySQL() {
        return isMySQL;
    }

    public void setConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Cannot find the driver in the classpath!", e);
        }
        String jdbc = "jdbc:mysql://" + TARDIS.plugin.getConfig().getString("storage.mysql.host") + ":" + TARDIS.plugin.getConfig().getString("storage.mysql.port") + "/" + TARDIS.plugin.getConfig().getString("storage.mysql.database") + "?autoReconnect=true";
        if (!TARDIS.plugin.getConfig().getBoolean("storage.mysql.useSSL")) {
            jdbc += "&useSSL=false";
        }
        String user = TARDIS.plugin.getConfig().getString("storage.mysql.user");
        String pass = TARDIS.plugin.getConfig().getString("storage.mysql.password");
        try {
            connection = DriverManager.getConnection(jdbc, user, pass);
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot connect the database! ", e);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(String path) throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        connection.setAutoCommit(true);
        final Statement statement = connection.createStatement();
        statement.execute("PRAGMA auto_vacuum = FULL;");
        statement.close();
    }

    /**
     * @return an exception
     * @throws CloneNotSupportedException No cloning allowed
     */
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Clone is not allowed.");
    }

    /**
     * Test the database connection
     *
     * @param connection the database connection to test
     */
    public synchronized void testConnection(Connection ignored) {
        // test the live connection: callers may still hold one that has already been replaced
        try {
            if (isMySQL && (connection == null || !connection.isValid(1))) {
                setConnection();
            }
        } catch (SQLException ex) {
            TARDIS.plugin.debug("Could not re-connect to database! " + ex.getMessage());
        }
    }
}
