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
package me.eccentric_nz.TARDIS.autonomous;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.GUIAutonomous;
import me.eccentric_nz.TARDIS.custommodels.keys.SwitchVariant;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetAutonomousSave;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetPlayerPrefs;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardisID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AutonomousInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final UUID uuid;
    private final ItemStack off;
    private final Inventory inventory;

    public AutonomousInventory(TARDIS plugin, UUID uuid) {
        this.plugin = plugin;
        this.uuid = uuid;
        off = ItemStack.of(Material.LIGHT_GRAY_CARPET, 1);
        off.setData(DataComponentTypes.CUSTOM_NAME, Component.text(plugin.getLanguage().getString("SET_OFF", "OFF"), NamedTextColor.RED));
        this.inventory = plugin.getServer().createInventory(this, 36, Component.text("TARDIS Autonomous Menu", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Constructs an inventory for the Autonomous GUI
     *
     * @return an array of ItemStacks (an inventory)
     */
    private ItemStack[] getItemStack() {

        ItemStack[] stack = new ItemStack[36];
        // set unselected
        stack[12] = off;
        stack[13] = off;
        stack[14] = off;
        stack[15] = off;
        stack[16] = off;
        stack[30] = off;
        stack[31] = off;
        // set GUI buttons
        for (GUIAutonomous a : GUIAutonomous.values()) {
            ItemStack is = ItemStack.of(a.getMaterial(), 1);
            is.setData(DataComponentTypes.CUSTOM_NAME, a.getName().contains("Selected") ? Component.text(plugin.getLanguage().getString("SET_ON", "ON"), NamedTextColor.GREEN) : Component.text(a.getName()));
            if (a == GUIAutonomous.AUTONOMOUS_TYPE) {
                is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                        .addFloats(SwitchVariant.AUTO_TYPE.getFloats())
                        .build());
            }
            if (a == GUIAutonomous.FALLBACK) {
                is.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                        .addFloats(SwitchVariant.AUTO_DEFAULT.getFloats())
                        .build());
            }
            if (a == GUIAutonomous.SAVE_SELECTOR) {
                List<Component> lore = new ArrayList<>(a.getLore());
                // get tardis id
                ResultSetTardisID rst = new ResultSetTardisID(plugin);
                if (rst.fromUUID(uuid.toString())) {
                    // get autonomous save
                    ResultSetAutonomousSave rsd = new ResultSetAutonomousSave(plugin);
                    if (rsd.fromID(rst.getTardisId())) {
                        lore.add(Component.text(rsd.getAutonomous(), NamedTextColor.GREEN));
                    }
                }
                is.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
            } else if (a.getLore() != null) {
                is.setData(DataComponentTypes.LORE, ItemLore.lore(a.getLore()));
            }
            int slot = (a.getSlot() == -1) ? findSlot(a) : a.getSlot();
            stack[slot] = is;
        }
        return stack;
    }

    private int findSlot(GUIAutonomous a) {
        ResultSetPlayerPrefs rsp = new ResultSetPlayerPrefs(plugin, uuid.toString());
        if (rsp.resultSet()) {
            return (a.equals(GUIAutonomous.SELECTED_TYPE)) ? rsp.getAutoType().getSlot() : rsp.getAutoDefault().getSlot();
        }
        // couldn't get preference so return close slot which will be overwritten
        return 35;
    }
}
