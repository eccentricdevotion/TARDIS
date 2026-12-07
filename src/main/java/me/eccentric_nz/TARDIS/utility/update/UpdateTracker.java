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
package me.eccentric_nz.TARDIS.utility.update;

public class UpdateTracker {

    private static boolean updateFound;
    private static String currentCommit;
    private static String latestCommit;

    public static void setUpdateFound(boolean found) {
        updateFound = found;
    }

    public static boolean isUpdateFound() {
        return updateFound;
    }

    public static void setCurrentCommit(String commit) {
        currentCommit = commit;
    }

    public static String getCurrentCommit() {
        return currentCommit;
    }

    public static void setLatestCommit(String commit) {
        latestCommit = commit;
    }

    public static String getLatestCommit() {
        return latestCommit;
    }
}
