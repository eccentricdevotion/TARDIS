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
package me.eccentric_nz.TARDIS.info.processors;

import io.papermc.paper.dialog.Dialog;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.info.TARDISInfoMenu;
import me.eccentric_nz.TARDIS.info.TISCategory;
import me.eccentric_nz.TARDIS.info.TISRecipe;
import me.eccentric_nz.TARDIS.info.dialog.EntryDialog;
import me.eccentric_nz.TARDIS.info.dialog.InfoDialog;
import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;

public class EntryProcessor {

    private final TARDIS plugin;
    private final Player player;

    public EntryProcessor(TARDIS plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void showInfoOrRecipe(String entry) {
        try {
            TARDISInfoMenu tardisInfoMenu = TARDISInfoMenu.valueOf(entry);
            if (tardisInfoMenu == TARDISInfoMenu.SONIC_TYPES) {
                TISCategory category = plugin.getTrackerKeeper().getInfoGUI().get(player.getUniqueId());
                Dialog dialog = new EntryDialog().create(tardisInfoMenu, category);
                Audience.audience(player).showDialog(dialog);
            } else if (entry.endsWith("RECIPE")
                    && tardisInfoMenu != TARDISInfoMenu.SIEGE_CUBE_RECIPE
                    && tardisInfoMenu != TARDISInfoMenu.RUST_BUCKET_RECIPE
                    && tardisInfoMenu != TARDISInfoMenu.ACID_BUCKET_RECIPE
            ) {
                new TISRecipe(plugin).show(player, tardisInfoMenu);
            } else {
                Dialog dialog = new InfoDialog().create(plugin, tardisInfoMenu);
                if (dialog != null) {
                    Audience.audience(player).showDialog(dialog);
                }
            }
        } catch (IllegalArgumentException e) {
            plugin.debug("[showInfoOrRecipe] '" + entry + "' is not a valid TARDISInfoMenu!");
        }
    }
}
