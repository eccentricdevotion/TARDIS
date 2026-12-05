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
package me.eccentric_nz.TARDIS.rooms.games.rockpaperscissors;

import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.rooms.games.GameOutcome;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ShowHand {

    private final Material MAGMA = Material.MAGMA_BLOCK;
    private final Material ICE = Material.ICE;
    private final Material STONE = Material.STONE;
    private final List<ItemStack> choices = List.of(
        ItemStack.of(STONE),
        ItemStack.of(MAGMA),
        ItemStack.of(ICE)
    );

    public ItemStack getTARDISChoice() {
        return choices.get(TARDISConstants.RANDOM.nextInt(3));
    }

    public Sound revealResults(InventoryView view) {
        Material playerBlock = view.getItem(3).getType();
        Material agentBlock = view.getItem(5).getType();
        GameOutcome state;
        if (playerBlock == agentBlock) {
            state = GameOutcome.DRAW;
        } else if (playerBlock == STONE) {
            if (agentBlock == MAGMA) {
                state = GameOutcome.LOSE;
            } else {
                state = GameOutcome.WIN;
            }
        } else if (playerBlock == ICE) {
            if (agentBlock == STONE) {
                state = GameOutcome.LOSE;
            } else {
                state = GameOutcome.WIN;
            }
        } else {
            if (agentBlock == ICE) {
                state = GameOutcome.LOSE;
            } else {
                state = GameOutcome.WIN;
            }
        }
        setBannerSlots(state, view);
        return state.getSound();
    }

    private void setBannerSlots(GameOutcome state, InventoryView view) {
        for (int i = 18; i < 27; i++) {
            view.setItem(i, state.getBanners()[i - 18]);
        }
    }
}
