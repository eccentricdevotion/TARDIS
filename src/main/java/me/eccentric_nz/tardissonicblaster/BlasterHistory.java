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
package me.eccentric_nz.tardissonicblaster;

import org.bukkit.block.data.BlockData;

import java.util.*;

/**
 * Per-player undo stack of blaster cuts. Main-thread only.
 * Newest cut is at the head of each deque.
 *
 * @author eccentric_nz
 */
public class BlasterHistory {

    public record BlockSnapshot(int x, int y, int z, BlockData data) {
    }

    public record Cut(UUID world, List<BlockSnapshot> blocks, long time) {
    }

    private final Map<UUID, Deque<Cut>> cuts = new HashMap<>();
    private final int maxPerPlayer;
    private final long expiry;

    public BlasterHistory(int maxPerPlayer, long expiry) {
        this.maxPerPlayer = Math.max(1, maxPerPlayer);
        this.expiry = expiry;
    }

    public void push(UUID player, Cut cut) {
        Deque<Cut> deque = cuts.computeIfAbsent(player, k -> new ArrayDeque<>());
        deque.addFirst(cut);
        while (deque.size() > maxPerPlayer) {
            deque.removeLast();
        }
    }

    /**
     * Newest cut, or null if there is none / it has expired.
     */
    public Cut peek(UUID player) {
        Deque<Cut> deque = cuts.get(player);
        if (deque == null || deque.isEmpty()) {
            return null;
        }
        Cut cut = deque.peekFirst();
        if (expiry > 0 && System.currentTimeMillis() > cut.time() + expiry) {
            // everything older than the newest is older still
            deque.clear();
            return null;
        }
        return cut;
    }

    public void pop(UUID player) {
        Deque<Cut> deque = cuts.get(player);
        if (deque != null) {
            deque.pollFirst();
        }
    }

    public void clear(UUID player) {
        cuts.remove(player);
    }
}
