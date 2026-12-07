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
package me.eccentric_nz.TARDIS.planets.dalekanium;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class DarkStarAlloyListener implements Listener {

    private final TARDIS plugin;
    private static final NamespacedKey DAMAGE_TYPE_KEY = new NamespacedKey("tardis", "dark_star_alloy");

    public DarkStarAlloyListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCustomWeaponHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) {
            return;
        }
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        // avoid infinite recursion when re-triggering victim.damage()
        if (event.getDamageSource().getDamageType().getKey().equals(DAMAGE_TYPE_KEY)) {
            return;
        }
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        // is it dark star alloy?
        if (!isDarkStarAlloy(weapon)) {
            return;
        }
        // is the victim wearing Dalekanium armour?
        if (!hasDalekaniumArmour(victim)) {
            return;
        }
        // retrieve the custom DamageType from the registry
        Registry<DamageType> damageTypeRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE);
        DamageType darkStarAlloyType = damageTypeRegistry.getOrThrow(DAMAGE_TYPE_KEY);
        // event.getDamage() already includes base weapon damage, Sharpness, and crit multipliers,
        // BEFORE armour, Protection, and Resistance reductions are applied.
        double rawDamage = event.getDamage();
        event.setCancelled(true);
        DamageSource source = DamageSource.builder(darkStarAlloyType)
                .withCausingEntity(attacker)
                .withDirectEntity(attacker)
                .build();
        victim.damage(rawDamage, source);
    }

    private boolean hasDalekaniumArmour(Player victim) {
        for (ItemStack is : victim.getInventory().getArmorContents()) {
            if (is != null && is.getPersistentDataContainer().has(plugin.getDalekaniumKey(), PersistentDataType.STRING)) {
                return true;
            }
        }
        return false;
    }

    private boolean isDarkStarAlloy(ItemStack item) {
        return item != null && item.getType() == Material.ECHO_SHARD && item.getPersistentDataContainer().has(plugin.getDalekaniumKey(), PersistentDataType.STRING);
    }
}

