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
package me.eccentric_nz.TARDIS.rooms.games.pong;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;

public class GameDisplay {

    public static String create(Location location) {
        StringBuilder builder = new StringBuilder();
        for (char[] line : Lines.newCanvas()) {
            String joined = new String(line); // char[] line = joined.toCharArray()
            location.add(0, -0.125d, 0);
            TextDisplay display = spawn(location, Component.text(joined));
            builder.append(display.getUniqueId()).append(":");
        }
        location.add(0, -0.125d, 0);
        TextDisplay display = spawn(location, Component.text("Score", NamedTextColor.GOLD));
        builder.append(display.getUniqueId());
        return builder.toString();
    }

    private static TextDisplay spawn(Location location, Component component) {
        TextDisplay display = (TextDisplay) location.getWorld().spawnEntity(location, EntityType.TEXT_DISPLAY);
        display.setBackgroundColor(Color.BLACK);
        display.setLineWidth(300);
        display.setAlignment(TextDisplay.TextAlignment.CENTER);
        display.text(component);
        display.setPersistent(true);
        return display;
    }
}
