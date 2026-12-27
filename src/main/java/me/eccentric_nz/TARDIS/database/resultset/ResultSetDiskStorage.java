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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

/**
 * Tricky van Baalen was the youngest and the smartest of the van Baalen brothers. Tricky worked for his brothers Gregor
 * and Bram, finding and processing salvaged spaceships. Although made captain by their father, he suffered an accident
 * in which he lost his eyes, his voice, and his memory. He was fitted with synthetic eyes and a partially
 * electronic-sounding voice box; unable to replace his memory, his brothers instead convinced him that he was in fact
 * an android.
 *
 * @author eccentric_nz
 */
public class ResultSetDiskStorage extends AbstractResultSet {

    private final HashMap<String, Object> where;
    private String savesOne;
    private String savesTwo;
    private String areas;
    private String players;
    private String biomesOne;
    private String biomesTwo;
    private String presetsOne;
    private String presetsTwo;
    private String circuits;
    private String console;
    private String versions;

    /**
     * Creates a class instance that can be used to retrieve an SQL ResultSet from the ars table.
     *
     * @param plugin an instance of the main class.
     * @param where  a HashMap&lt;String, Object&gt; of table fields and values to refine the search.
     */
    public ResultSetDiskStorage(TARDIS plugin, HashMap<String, Object> where) {
        super(plugin);
        this.where = where;
    }

    /**
     * Retrieves an SQL ResultSet from the storage table. This method builds an SQL query string from the parameters
     * supplied and then executes the query. Use the getters to retrieve the results.
     *
     * @return true or false depending on whether any data matches the query
     */
    public boolean resultSet() {
        String wheres = whereClause(where);

        String query = "SELECT * FROM " + prefix + "storage" + wheres;
        try (PreparedStatement statement = prepare(query)) {
            bind(statement, where);
            where.clear();
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.isBeforeFirst()) {
                    while (rs.next()) {
                        savesOne = rs.getString("saves_one");
                        if (rs.wasNull()) {
                            savesOne = "";
                        }
                        savesTwo = rs.getString("saves_two");
                        if (rs.wasNull()) {
                            savesTwo = "";
                        }
                        areas = rs.getString("areas");
                        if (rs.wasNull()) {
                            areas = "";
                        }
                        players = rs.getString("players");
                        if (rs.wasNull()) {
                            players = "";
                        }
                        biomesOne = rs.getString("biomes_one");
                        if (rs.wasNull()) {
                            biomesOne = "";
                        }
                        biomesTwo = rs.getString("biomes_two");
                        if (rs.wasNull()) {
                            biomesTwo = "";
                        }
                        presetsOne = rs.getString("presets_one");
                        if (rs.wasNull()) {
                            presetsOne = "";
                        }
                        presetsTwo = rs.getString("presets_two");
                        if (rs.wasNull()) {
                            presetsTwo = "";
                        }
                        circuits = rs.getString("circuits");
                        if (rs.wasNull()) {
                            circuits = "";
                        }
                        console = rs.getString("console");
                        if (rs.wasNull() || console.isEmpty()) {
                            console = "rO0ABXcEAAAAEnBwcHBwcHBwcHBwcHBwcHBwcA==";
                        }
                        versions = rs.getString("versions");
                        if (rs.wasNull()) {
                            versions = "0,0,0,0,0,0,0,0,0";
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            plugin.debug("ResultSet error for storage table! " + e.getMessage());
            return false;
        }
        return true;
    }

    public String getSavesOne() {
        return savesOne;
    }

    public String getSavesTwo() {
        return savesTwo;
    }

    public String getAreas() {
        return areas;
    }

    public String getPlayers() {
        return players;
    }

    public String getBiomesOne() {
        return biomesOne;
    }

    public String getBiomesTwo() {
        return biomesTwo;
    }

    public String getPresetsOne() {
        return presetsOne;
    }

    public String getPresetsTwo() {
        return presetsTwo;
    }

    public String getCircuits() {
        return circuits;
    }

    public String getConsole() {
        return console;
    }

    public String getVersions() {
        return versions;
    }
}
