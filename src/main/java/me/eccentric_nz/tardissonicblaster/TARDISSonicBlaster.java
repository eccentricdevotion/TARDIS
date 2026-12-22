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

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardissonicblaster.database.BlasterCutStore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class TARDISSonicBlaster {

    private final TARDIS plugin;
    private BlasterCutStore store;

    public TARDISSonicBlaster(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void enable() {
        // order matters: keys -> settings -> store -> recipes (they mark items) -> listener
        TARDISSonicBlasterUtils.init(plugin);
        BlasterSettings settings = new BlasterSettings(plugin.getBlasterConfig());
        plugin.setBlasterSettings(settings);
        plugin.setBlaster(this);
        if (settings.isPersistHistory()) {
            store = new BlasterCutStore(plugin);
            store.createTable();
            store.purgeOlderThan(settings.getUndoExpiry());
            settings.getHistory().setStore(store);
            // covers /reload: players already online won't fire a join event
            for (Player player : Bukkit.getOnlinePlayers()) {
                settings.getHistory().load(player.getUniqueId());
            }
        }
        new TARDISSonicBlasterRecipe(plugin).addShapedRecipes();
        plugin.getPM().registerEvents(new TARDISSonicBlasterListener(plugin, settings), plugin);
    }

    /**
     * Call from TARDIS#onDisable so queued database writes are flushed.
     */
    public void disable() {
        if (store != null) {
            store.close();
        }
    }
}
