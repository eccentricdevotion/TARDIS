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
package me.eccentric_nz.TARDIS.builders.interior;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.eccentric_nz.TARDIS.TARDIS;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Template {

    public String[][][] load(TARDIS plugin) {
        try {
            // get JSON
            InputStream stream = plugin.getResource("fade.json");
            if (stream != null) {
                String s = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject obj = JsonParser.parseString(s).getAsJsonObject();
                JsonArray array = obj.get("input").getAsJsonArray();
                return new Gson().fromJson(array, String[][][].class);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
