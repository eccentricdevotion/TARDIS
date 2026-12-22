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

import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;

import java.util.*;

/**
 * Per-player undo stack of blaster cuts. Main-thread only.
 * Newest cut is at the head of each deque. Memory is the working copy;
 * the {@link BlasterStore} mirrors it so history survives restarts.
 *
 * @author eccentric_nz
 */
public class BlasterHistory {

    public record BlockSnapshot(int x, int y, int z, BlockData data) {
    }

    public record Cut(UUID id, UUID world, List<BlockSnapshot> blocks, long time) {
    }

    private final Map<UUID, Deque<Cut>> cuts = new HashMap<>();
    private final int maxPerPlayer;
    private final long expiry;
    private BlasterStore store = BlasterStore.NONE;

    public BlasterHistory(int maxPerPlayer, long expiry) {
        this.maxPerPlayer = Math.max(1, maxPerPlayer);
        this.expiry = expiry;
    }

    public void setStore(BlasterStore store) {
        this.store = store;
    }

    public void push(UUID player, Cut cut) {
        Deque<Cut> deque = cuts.computeIfAbsent(player, k -> new ArrayDeque<>());
        deque.addFirst(cut);
        store.save(player, cut);
        trim(deque);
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
        if (isExpired(cut)) {
            // everything older than the newest is older still
            List<UUID> ids = new ArrayList<>();
            for (Cut old : deque) {
                ids.add(old.id());
            }
            deque.clear();
            store.delete(ids);
            return null;
        }
        return cut;
    }

    public void pop(UUID player) {
        Deque<Cut> deque = cuts.get(player);
        if (deque != null) {
            Cut cut = deque.pollFirst();
            if (cut != null) {
                store.delete(List.of(cut.id()));
            }
        }
    }

    /**
     * Drop the in-memory copy only (player quit). Persisted rows are kept.
     */
    public void unload(UUID player) {
        cuts.remove(player);
    }

    /**
     * Asynchronously load a player's saved cuts and merge them in behind any newer ones.
     */
    public void load(UUID player) {
        store.load(player, loaded -> {
            if (Bukkit.getPlayer(player) == null) {
                return; // left again before the load finished
            }
            Deque<Cut> deque = cuts.computeIfAbsent(player, k -> new ArrayDeque<>());
            Set<UUID> known = new HashSet<>();
            for (Cut cut : deque) {
                known.add(cut.id());
            }
            List<UUID> discard = new ArrayList<>();
            for (Cut cut : loaded) { // newest first
                if (known.contains(cut.id())) {
                    continue;
                }
                if (isExpired(cut)) {
                    discard.add(cut.id());
                } else {
                    deque.addLast(cut);
                }
            }
            if (!discard.isEmpty()) {
                store.delete(discard);
            }
            trim(deque);
        });
    }

    private void trim(Deque<Cut> deque) {
        List<UUID> removed = new ArrayList<>();
        while (deque.size() > maxPerPlayer) {
            removed.add(deque.removeLast().id());
        }
        if (!removed.isEmpty()) {
            store.delete(removed);
        }
    }

    private boolean isExpired(Cut cut) {
        return expiry > 0 && System.currentTimeMillis() > cut.time() + expiry;
    }
}
