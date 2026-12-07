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
package me.eccentric_nz.TARDIS.blueprints.trader;

import io.papermc.paper.event.player.PlayerPurchaseEvent;
import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataType;

public class MerchantListener implements Listener {

    private final TARDIS plugin;

    public MerchantListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerTrade(PlayerPurchaseEvent event) {
        Player player = event.getPlayer();
        // find the mannequin - entity interaction range is maximum 5 blocks
        for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
            if (entity instanceof Mannequin mannequin) {
                if (mannequin.getPersistentDataContainer().has(plugin.getTradesKey(), PersistentDataType.INTEGER)) {
                    int count = mannequin.getPersistentDataContainer().getOrDefault(plugin.getTradesKey(), PersistentDataType.INTEGER, 0);
                    mannequin.getPersistentDataContainer().set(plugin.getTradesKey(), PersistentDataType.INTEGER, count + 1);
                    mannequin.getPersistentDataContainer().set(plugin.getDestroyKey(), PersistentDataType.LONG, System.currentTimeMillis());
                }
            }
        }
    }
}
