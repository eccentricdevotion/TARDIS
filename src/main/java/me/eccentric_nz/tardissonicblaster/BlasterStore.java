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

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Where undo history is persisted. Implementations must not block the main thread;
 * {@link #load} must invoke its callback on the main thread.
 */
public interface BlasterStore {

    void save(UUID player, BlasterHistory.Cut cut);

    void delete(Collection<UUID> cutIds);

    void load(UUID player, Consumer<List<BlasterHistory.Cut>> callback);

    /**
     * Does nothing: used when persistence is switched off.
     */
    BlasterStore NONE = new BlasterStore() {
        @Override
        public void save(UUID player, BlasterHistory.Cut cut) {
        }

        @Override
        public void delete(Collection<UUID> cutIds) {
        }

        @Override
        public void load(UUID player, Consumer<List<BlasterHistory.Cut>> callback) {
        }
    };
}
