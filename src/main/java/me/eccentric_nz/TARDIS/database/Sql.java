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

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Builds parameterised SQL, so that values are never concatenated into statements.
 */
public final class Sql {

    private Sql() {
    }

    /**
     * @return "a = ? AND b = ?", in the map's iteration order
     */
    public static String conditions(Map<String, Object> where) {
        if (where.isEmpty()) {
            // never let an empty map turn into an unconditional update or delete
            throw new IllegalArgumentException("No WHERE conditions supplied");
        }
        return where.keySet().stream().map((key) -> key + " = ?").collect(Collectors.joining(" AND "));
    }

    /**
     * @return the index of the next unbound parameter
     */
    public static int bind(PreparedStatement statement, int index, Collection<?> values) throws SQLException {
        for (Object value : values) {
            if (value instanceof UUID || value instanceof Enum<?>) {
                statement.setString(index++, value.toString());
            } else {
                statement.setObject(index++, value);
            }
        }
        return index;
    }

    public static void clear(Map<String, Object> map) {
        if (map != null) {
            map.clear();
        }
    }
}
