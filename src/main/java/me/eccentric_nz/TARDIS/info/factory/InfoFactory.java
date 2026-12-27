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
package me.eccentric_nz.TARDIS.info.factory;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.floodgate.TARDISFloodgate;
import me.eccentric_nz.TARDIS.info.TARDISInfoMenu;
import me.eccentric_nz.TARDIS.info.TISCategory;
import org.bukkit.entity.Player;

/**
 * Entry point to the TARDIS Information System for one player.
 */
public interface InfoFactory {

    static InfoFactory of(TARDIS plugin, Player player) {
        return TARDISFloodgate.isFloodgateEnabled() && TARDISFloodgate.isBedrockPlayer(player.getUniqueId())
                ? new FormInfoFactory(plugin, player)
                : new DialogInfoFactory(plugin, player);
    }

    void showCategories();

    void showSection(TISCategory category);

    /**
     * Shows whatever suits the entry: a sub menu, an article or a recipe.
     */
    void show(TARDISInfoMenu entry);
}
