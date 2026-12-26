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
package me.eccentric_nz.TARDIS.info;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.floodgate.TARDISFloodgate;
import me.eccentric_nz.TARDIS.handles.wiki.WikiLink;
import org.bukkit.entity.Player;

public class TISInfo {

    private final TARDIS plugin;

    public TISInfo(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void show(Player p, TARDISInfoMenu item) {
        TARDISDescription description = TARDISDescription.valueOf(item.toString());
        plugin.getMessenger().message(p, "---");
        plugin.getMessenger().message(p, "[" + item.getCrumbs() + "]");
        plugin.getMessenger().messageWithColour(p, description.getDesc(), "#FFAA00");
        if (TARDISFloodgate.isBedrockPlayer(p.getUniqueId())) {
            plugin.getMessenger().message(p, "Visit: https://tardis.pages.dev/" + description.getUrl());
        } else {
            plugin.getMessenger().sendWikiLink(p, new WikiLink("View on the TARDIS wiki", description.getUrl()));
        }
    }
}
