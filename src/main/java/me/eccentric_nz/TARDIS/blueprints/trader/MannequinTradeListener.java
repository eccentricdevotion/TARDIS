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

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.BlueprintRoom;
import me.eccentric_nz.TARDIS.discovery.LocatorMap;
import me.eccentric_nz.TARDIS.planets.GallifreyBlueprintTrade;
import me.eccentric_nz.TARDIS.utility.TARDISSounds;
import me.eccentric_nz.tardisregeneration.ElixirOfLife;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class MannequinTradeListener implements Listener {

    private final TARDIS plugin;

    public MannequinTradeListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked() instanceof Mannequin mannequin
                && mannequin.getPersistentDataContainer().has(plugin.getTimeLordUuidKey(), PersistentDataType.STRING)) {
            // get the stored recipes
            String t = mannequin.getPersistentDataContainer().get(plugin.getTimeLordUuidKey(), PersistentDataType.STRING);
            if (t == null) {
                return;
            }
            boolean sister = t.equals("elixir");
            int count = mannequin.getPersistentDataContainer().getOrDefault(plugin.getTradesKey(), PersistentDataType.INTEGER, 0);
            if (count > 4 && !sister) {
                // remove this time lord
                Dematerialise runnable = new Dematerialise(plugin, mannequin);
                int task = plugin.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, runnable, 2L, 20L);
                runnable.setTask(task);
                TARDISSounds.playTARDISSound(mannequin.getLocation(), "tardis_takeoff_fast");
                return;
            }
            String who = sister ? "Sisterhood Of Karn Trade" : "Time Lord Trade";
            List<MerchantRecipe> recipes = new ArrayList<>();
            if (sister) {
                MerchantRecipe e = new MerchantRecipe(ElixirOfLife.create(), 3);
                e.addIngredient(ItemStack.of(Material.GOLD_NUGGET, 9));
                recipes.add(e);
            } else {
                // convert to merchant recipes
                for (String r : t.split(",")) {
                    recipes.add(getRoom(r, event.getPlayer()));
                }
                // if enabled add a TARDIS map trade
                if (plugin.getConfig().getBoolean("creation.discovery.enabled")) {
                    LocatorMap lm = new LocatorMap(plugin);
                    Player player = event.getPlayer();
                    Chunk chunk = player.getLocation().getChunk();
                    Location location = lm.getLocation(player.getWorld(), chunk.getX(), chunk.getZ());
                    if (location != null) {
                        recipes.add(lm.fromMap(lm.create(location)));
                    }
                }
            }
            // create a merchant
            Merchant merchant = plugin.getServer().createMerchant();
            merchant.setRecipes(recipes);
            // open trade gui
            MerchantInventoryViewBuilder<MerchantView> menuBuilder = MenuType.MERCHANT.builder();
            menuBuilder.title(Component.text(who, NamedTextColor.RED));
            menuBuilder.merchant(merchant);
            Player player = event.getPlayer();
            InventoryView inventoryView = menuBuilder.build(player);
            player.openInventory(inventoryView);
            mannequin.getPersistentDataContainer().set(plugin.getDestroyKey(), PersistentDataType.LONG, System.currentTimeMillis());
        }
    }

    private MerchantRecipe getRoom(String room, Player player) {
        BlueprintRoom bpr = BlueprintRoom.valueOf(room);
        // get the blueprint item stack
        ItemStack ris = GallifreyBlueprintTrade.buildResult(plugin, bpr.getPermission(), bpr.toString());
        List<Component> lines = ris.getData(DataComponentTypes.LORE).lines();
        ris.editPersistentDataContainer(pdc -> pdc.set(plugin.getTimeLordUuidKey(), plugin.getPersistentDataTypeUUID(), player.getUniqueId()));
        List<Component> lore = new ArrayList<>(lines);
        lore.set(2, Component.text(player.getName()));
        ris.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        ItemStack is = ris.clone();
        is.copyDataFrom(ris, dataComponentType -> true);
        return GallifreyBlueprintTrade.getRoomRecipe(plugin, room, is, 1);
    }
}
