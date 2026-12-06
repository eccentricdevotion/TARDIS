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
 * along with plugin program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.TARDIS.rotors;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.keys.RotorVariant;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * The time rotor, sometimes called the time column is a component in the central column of the TARDIS console. While
 * the TARDIS is in flight, the rotor rises and falls, stopping when the TARDIS handbrake is engaged. It is associated
 * with the 'whooshing' noise heard when the TARDIS is in flight.
 */
public class TimeRotor {

    public static final HashMap<UUID, Integer> ANIMATED_ROTORS = new HashMap<>();

    public static void updateRotorRecord(int id, String uuid) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        HashMap<String, Object> set = new HashMap<>();
        set.put("rotor", uuid);
        TARDIS.plugin.getQueryFactory().doUpdate("tardis", set, where);
    }

    public static void setRotor(NamespacedKey key, ItemFrame itemFrame) {
        ItemStack is = ItemStack.of(Material.LIGHT_GRAY_DYE, 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Time Rotor"));
        is.setData(DataComponentTypes.ITEM_MODEL, key);
        itemFrame.setItem(is, false);
        itemFrame.setFixed(true);
        itemFrame.setVisible(false);
        itemFrame.getPersistentDataContainer().set(TARDIS.plugin.getCustomBlockKey(), PersistentDataType.STRING, key.getKey());
    }

    public static void setRotor(Rotor which, ItemFrame itemFrame) {
        ItemStack is = ItemStack.of(which.material(), 1);
        is.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Time Rotor"));
        is.setData(DataComponentTypes.ITEM_MODEL, which.offModel());
        itemFrame.setItem(is, false);
        itemFrame.setFixed(true);
        itemFrame.setVisible(false);
        itemFrame.getPersistentDataContainer().set(TARDIS.plugin.getCustomBlockKey(), PersistentDataType.STRING, which.offModel().getKey());
        if (!which.name().equals("twelfth")) {
            // start repeating animation task
            int task = Bukkit.getScheduler().scheduleSyncRepeatingTask(TARDIS.plugin, new TimeRotorAnimation(itemFrame, which.frames(), which.name()), which.frameTick(), which.frameTick());
            // add item frame uuid and task id to map for tracking
            ANIMATED_ROTORS.put(itemFrame.getUniqueId(), task);
        }
    }

    public static void unlockItemFrame(ItemFrame itemFrame) {
        itemFrame.setFixed(false);
        itemFrame.setVisible(true);
    }

    public static ItemFrame getItemFrame(UUID uuid) {
        return (ItemFrame) Bukkit.getEntity(uuid);
    }

    public static NamespacedKey getRotorModel(ItemFrame itemFrame) {
        ItemStack is = itemFrame.getItem();
        if (ComponentUtils.isModelled(is)) {
            Key key = is.getData(DataComponentTypes.ITEM_MODEL);
            return new NamespacedKey(key.namespace(), key.value());
        } else {
            CustomModelData component = is.getData(DataComponentTypes.CUSTOM_MODEL_DATA);
            List<Float> floats = component.floats();
            if (!floats.isEmpty()) {
                int cmd = floats.getFirst().intValue();
                switch (cmd) {
                    case 10000002 -> { return RotorVariant.TIME_ROTOR_EARLY_OFF.getKey(); }
                    case 10000003 -> { return RotorVariant.TIME_ROTOR_TENNANT_OFF.getKey(); }
                    case 10000004 -> { return RotorVariant.TIME_ROTOR_ELEVENTH_OFF.getKey(); }
                    case 10000005 -> { return RotorVariant.TIME_ROTOR_TWELFTH_OFF.getKey(); }
                    case 10000006 -> { return RotorVariant.TIME_ROTOR_DELTA_OFF.getKey(); }
                    case 10000007 -> { return RotorVariant.ENGINE_OFF.getKey(); }
                    case 10000008 -> { return RotorVariant.ENGINE_ROTOR_OFF.getKey(); }
                    case 10000009 -> { return RotorVariant.HOSPITAL_OFF.getKey(); }
                    case 10000100 -> { return RotorVariant.TIME_ROTOR_CONSOLE_OFF.getKey(); }
                    case 10000101 -> { return RotorVariant.TIME_ROTOR_RUSTIC_OFF.getKey(); }
                }
            }
        }
        return RotorVariant.TIME_ROTOR_EARLY_OFF.getKey();
    }

    public static NamespacedKey getRotorOffModel(ItemFrame itemFrame) {
        ItemStack is = itemFrame.getItem();
        Material material = is.getType();
        if (material.isAir()) {
            return RotorVariant.TIME_ROTOR_EARLY_OFF.getKey();
        }
        Rotor rotor = Rotor.getByMaterial(material);

        if (rotor == null) {
            return RotorVariant.TIME_ROTOR_EARLY_OFF.getKey();
        }
        return rotor.offModel();
    }
}
