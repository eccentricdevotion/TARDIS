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
package me.eccentric_nz.TARDIS.rooms.games.tetris;

import org.bukkit.Sound;

public enum GameSound {
	MOVE(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
	DROP(Sound.BLOCK_NOTE_BLOCK_BASS),
	ROTATE(Sound.BLOCK_NOTE_BLOCK_SNARE),
	LINE_CLEAR(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
	TETRIS(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
	LEVEL_UP(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
	GAME_OVER(Sound.ENTITY_BLAZE_DEATH),
	PADDLE(Sound.BLOCK_NOTE_BLOCK_HAT),
	POINT(Sound.BLOCK_NOTE_BLOCK_BELL),
	BOUNCE(Sound.BLOCK_NOTE_BLOCK_BASS);

	private final Sound sound;

	GameSound(Sound sound) {
		this.sound = sound;
	}

	public Sound getSound() {
		return sound;
	}
}
