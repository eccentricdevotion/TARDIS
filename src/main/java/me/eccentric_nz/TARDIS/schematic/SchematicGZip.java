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
package me.eccentric_nz.TARDIS.schematic;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.eccentric_nz.TARDIS.TARDIS;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * @author eccentric_nz
 */
public class SchematicGZip {

    public static void zip(String instr, String outstr) {
        try (FileInputStream fis = new FileInputStream(instr);
             GZIPOutputStream gzos = new GZIPOutputStream(new FileOutputStream(outstr))) {
            fis.transferTo(gzos);
        } catch (IOException e) {
            TARDIS.plugin.debug("Could not GZip schematic file!" + e.getMessage());
        }
    }

    public static JsonObject unzip(String instr) {
        try (InputStream stream = new FileInputStream(instr)) {
            return unzip(stream);
        } catch (IOException ex) {
            TARDIS.plugin.debug("Could not read GZip schematic file! " + ex.getMessage());
            return null;
        }
    }

    public static JsonObject unzip(InputStream stream) {
        try (stream; GZIPInputStream gzis = new GZIPInputStream(stream)) {
            String s = new String(gzis.readAllBytes(), StandardCharsets.UTF_8);
            return (s.startsWith("{")) ? JsonParser.parseString(s).getAsJsonObject() : null;
        } catch (IOException ex) {
            TARDIS.plugin.debug("Could not read GZip schematic file! " + ex.getMessage());
            return null;
        }
    }

    public static JsonObject getObject(TARDIS plugin, String folder, String which, boolean user) {
        JsonObject obj = null;
        String path;
        if (user) {
            // get the schematic from the plugin folder
            path = plugin.getDataFolder() + File.separator + "user_schematics" + File.separator + which + ".tschm";
            File file = new File(path);
            if (!file.exists()) {
                plugin.debug("Could not find a schematic with that name!");
                return null;
            }
            obj = SchematicGZip.unzip(path);
        } else {
            // just get the schematic from the plugin JAR
            path = folder + "/" + which + ".tschm";
            InputStream stream = plugin.getResource(path);
            if (stream != null) {
                obj = SchematicGZip.unzip(stream);
            }
        }
        return obj;
    }
}
