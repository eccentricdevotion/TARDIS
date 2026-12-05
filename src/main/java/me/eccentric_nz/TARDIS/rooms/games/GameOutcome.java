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
package me.eccentric_nz.TARDIS.rooms.games;

import me.eccentric_nz.TARDIS.rooms.games.rockpaperscissors.Letters;
import org.bukkit.DyeColor;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;

public enum GameOutcome {
    
    DRAW(
        new ItemStack[]{
            null,
            null,
            Letters.D(DyeColor.CYAN, DyeColor.WHITE),
            Letters.R(DyeColor.CYAN, DyeColor.WHITE),
            Letters.A(DyeColor.CYAN, DyeColor.WHITE),
            Letters.W(DyeColor.CYAN, DyeColor.WHITE),
            Letters.exclamation(DyeColor.CYAN, DyeColor.WHITE),
            null,
            null
        },
        Sound.ENTITY_VINDICATOR_CELEBRATE
    ),
    WIN(
        new ItemStack[]{
            Letters.Y(DyeColor.LIME, DyeColor.WHITE),
            Letters.O(DyeColor.LIME, DyeColor.WHITE),
            Letters.U(DyeColor.LIME, DyeColor.WHITE),
            null,
            Letters.W(DyeColor.LIME, DyeColor.WHITE),
            Letters.I(DyeColor.LIME, DyeColor.WHITE),
            Letters.N(DyeColor.LIME, DyeColor.WHITE),
            Letters.exclamation(DyeColor.LIME, DyeColor.WHITE),
            null
        },
        Sound.ITEM_GOAT_HORN_SOUND_0
    ),
    LOSE(
        new ItemStack[]{
            Letters.Y(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.O(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.U(DyeColor.MAGENTA, DyeColor.WHITE),
            null,
            Letters.L(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.O(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.S(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.E(DyeColor.MAGENTA, DyeColor.WHITE),
            Letters.exclamation(DyeColor.MAGENTA, DyeColor.WHITE)
        },
        Sound.ENTITY_RAVAGER_CELEBRATE
    );

    private final ItemStack[] banners;
    private final Sound sound;

    GameOutcome(ItemStack[] banners, Sound sound) {
        this.banners = banners;
        this.sound = sound;
    }

    public ItemStack[] getBanners() {
        return banners;
    }

    public Sound getSound() {
        return sound;
    }
}
