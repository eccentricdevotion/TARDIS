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
package me.eccentric_nz.TARDIS.sonic.actions;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.persistence.PersistentDataContainerView;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetArtronLevelID;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.TARDISSounds;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.UUID;

public class SonicRecharge implements Runnable {

    private final TARDIS plugin;
    private final UUID display_uuid;
    private final ItemFrame frame;
    private final int id;
    private final Player player;
    private final int full;
    private final int amount;
    private int task;

    public SonicRecharge(TARDIS plugin, UUID display_uuid, ItemFrame frame, int id, Player player) {
        this.plugin = plugin;
        this.display_uuid = display_uuid;
        this.frame = frame;
        this.id = id;
        this.player = player;
        full = this.plugin.getConfig().getInt("sonic.charge_level");
        amount = (int) Math.ceil(this.plugin.getConfig().getDouble("sonic.charge_level") / this.plugin.getConfig().getDouble("sonic.charge_interval"));
    }

    @Override
    public void run() {
        Entity entity = plugin.getServer().getEntity(display_uuid);
        if (entity instanceof ItemDisplay display) {
            ItemStack is = display.getItemStack();
            if (is.isEmpty()) {
                cancel();
            }
            // check TARDIS has energy to recharge
            ResultSetArtronLevelID rsa = new ResultSetArtronLevelID(plugin);
            if (!rsa.fromId(id) || rsa.getArtronLevel() < amount || !rsa.isPowered()) {
                TARDISSounds.playTARDISSound(frame.getLocation(), "charge_fail");
                plugin.getMessenger().send(player, TardisModule.TARDIS, "DOCK_ENERGY");
                cancel();
            } else {
                // take some energy
                HashMap<String, Object> where = new HashMap<>();
                where.put("tardis_id", id);
                plugin.getQueryFactory().alterEnergyLevel("tardis", -amount, where, null);
            }
            PersistentDataContainerView pdcv = is.getPersistentDataContainer();
            if (!pdcv.has(plugin.getSonicChargeKey(), PersistentDataType.INTEGER)) {
                is.editPersistentDataContainer(pdc -> pdc.set(plugin.getSonicChargeKey(), PersistentDataType.INTEGER, amount));
                display.setItemStack(is);
                setFrameDisplay(frame, amount);
            } else {
                int current = pdcv.get(plugin.getSonicChargeKey(), PersistentDataType.INTEGER);
                if (current < full - amount) {
                    int charge = current + amount;
                    is.editPersistentDataContainer(pdc -> pdc.set(plugin.getSonicChargeKey(), PersistentDataType.INTEGER, charge));
                    display.setItemStack(is);
                    setFrameDisplay(frame, charge);
                } else {
                    is.editPersistentDataContainer(pdc -> pdc.set(plugin.getSonicChargeKey(), PersistentDataType.INTEGER, full));
                    display.setItemStack(is);
                    setFrameDisplay(frame, full);
                    // play charge done sound
                    TARDISSounds.playTARDISSound(frame.getLocation(), "charge_done");
                    cancel();
                }
            }
        } else {
            cancel();
        }
    }

    public void setTask(int task) {
        this.task = task;
    }

    private void cancel() {
        plugin.getServer().getScheduler().cancelTask(task);
        task = 0;
    }

    private void setFrameDisplay(ItemFrame frame, int amount) {
        if (frame.isValid()) {
            ItemStack dock = frame.getItem();
            String name = (amount > 0) ? "Sonic Dock: " + amount : "Sonic Dock";
            dock.setData(DataComponentTypes.CUSTOM_NAME, Component.text(name));
            frame.setItem(dock);
        }
    }
}
