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
package me.eccentric_nz.TARDIS.mobfarming;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.GUIFarming;
import me.eccentric_nz.TARDIS.database.data.FarmPrefs;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetFarmingPrefs;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.UUID;

public class FarmingInventory implements InventoryHolder {

    private final TARDIS plugin;
    private final UUID uuid;
    private final ItemStack on;
    private final ItemStack off;
    private final Inventory inventory;

    public FarmingInventory(TARDIS plugin, UUID uuid) {
        this.plugin = plugin;
        this.uuid = uuid;
        off = ItemStack.of(GUIFarming.OFF.getMaterial(), 1);
        off.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Disabled"));
        on = ItemStack.of(GUIFarming.ON.getMaterial(), 1);
        on.setData(DataComponentTypes.CUSTOM_NAME, Component.text("Enabled"));
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("TARDIS Farming Menu", NamedTextColor.DARK_RED));
        this.inventory.setContents(getItemStack());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Constructs an inventory for the Farming GUI
     *
     * @return an array of ItemStacks (an inventory)
     */
    private ItemStack[] getItemStack() {

        ItemStack[] stack = new ItemStack[54];
        // allay, apiary, aquarium, bamboo, birdcage, farm, geode, hutch, igloo, iistubil, lava, mangrove, nautilus, pen, stable, stall, village
        ResultSetFarmingPrefs rs = new ResultSetFarmingPrefs(plugin, uuid.toString());
        // set farming status
        if (rs.resultSet()) {
            FarmPrefs farmPrefs = rs.getData();
            stack[9] = farmPrefs.shouldFarmAllay() ? on : off;
            stack[10] = farmPrefs.shouldFarmBees() ? on : off;
            stack[11] = farmPrefs.shouldFarmFish() ? on : off;
            stack[12] = farmPrefs.shouldFarmPandas() ? on : off;
            stack[13] = farmPrefs.shouldFarmParrots() ? on : off;
            stack[14] = farmPrefs.shouldFarmLivestock() ? on : off;
            stack[15] = farmPrefs.shouldFarmAxolotls() ? on : off;
            stack[16] = farmPrefs.shouldFarmHappyGhasts() ? on : off;
            stack[17] = farmPrefs.shouldFarmRabbits() ? on : off;
            stack[27] = farmPrefs.shouldFarmPolarBears() ? on : off;
            stack[28] = farmPrefs.shouldFarmCamels() ? on : off;
            stack[29] = farmPrefs.shouldFarmStriders() ? on : off;
            stack[30] = farmPrefs.shouldFarmFrogs() ? on : off;
            stack[31] = farmPrefs.shouldFarmNautili() ? on : off;
            stack[32] = farmPrefs.shouldFarmSniffers() ? on : off;
            stack[33] = farmPrefs.shouldFarmHorses() ? on : off;
            stack[34] = farmPrefs.shouldFarmLlamas() ? on : off;
            stack[35] = farmPrefs.shouldFarmSulphurCubes() ? on : off;
            stack[45] = farmPrefs.shouldFarmVillagers() ? on : off;
        } else {
            // insert a new record
            HashMap<String, Object> set = new HashMap<>();
            set.put("uuid", uuid.toString());
            plugin.getQueryFactory().doSyncInsert("farming_prefs", set);
            // set all to on (the default)
            stack[9] = on;
            stack[10] = on;
            stack[11] = on;
            stack[12] = on;
            stack[13] = on;
            stack[14] = on;
            stack[15] = on;
            stack[16] = on;
            stack[17] = on;
            stack[27] = on;
            stack[28] = on;
            stack[29] = on;
            stack[30] = on;
            stack[31] = on;
            stack[32] = on;
            stack[33] = on;
            stack[34] = on;
            stack[35] = on;
            stack[45] = on;
        }
        // set GUI buttons
        for (GUIFarming f : GUIFarming.values()) {
            if (f != GUIFarming.ON && f != GUIFarming.OFF) {
                ItemStack is = ItemStack.of(f.getMaterial(), 1);
                is.setData(DataComponentTypes.CUSTOM_NAME, Component.text(f.getMob()));
                if (f == GUIFarming.APIARY) {
                    DataComponentType beesComponent = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.DATA_COMPONENT_TYPE)
                            .get(NamespacedKey.minecraft("bees"));
                    is.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                            .addHiddenComponents(beesComponent, DataComponentTypes.BLOCK_DATA)
                            .build());
                }
                if (f != GUIFarming.CLOSE) {
                    is.setData(DataComponentTypes.LORE, ItemLore.lore().addLine(Component.text(f.getRoomName())).build());
                }
                stack[f.getSlot()] = is;
            }
        }
        return stack;
    }
}
