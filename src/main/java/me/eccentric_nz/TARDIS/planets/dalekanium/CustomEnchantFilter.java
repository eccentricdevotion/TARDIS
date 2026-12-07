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

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CustomEnchantFilter {

    // shared universal durability enchantments
    private static final Set<Enchantment> DURABILITY = Set.of(
            Enchantment.UNBREAKING,
            Enchantment.MENDING
    );

    // define allowed enchantments per custom item category
    private static final Map<String, Set<Enchantment>> ALLOWED_BY_TYPE = Map.of(
            "sword", merge(DURABILITY, Set.of(
                    Enchantment.SHARPNESS, Enchantment.SMITE, Enchantment.BANE_OF_ARTHROPODS,
                    Enchantment.KNOCKBACK, Enchantment.FIRE_ASPECT, Enchantment.LOOTING,
                    Enchantment.SWEEPING_EDGE
            )),
            "spear", merge(DURABILITY, Set.of(
                    Enchantment.SHARPNESS, Enchantment.SMITE, Enchantment.BANE_OF_ARTHROPODS,
                    Enchantment.IMPALING, Enchantment.KNOCKBACK, Enchantment.FIRE_ASPECT,
                    Enchantment.LOOTING, Enchantment.LUNGE
            )),
            "pickaxe", merge(DURABILITY, Set.of(
                    Enchantment.EFFICIENCY, Enchantment.SILK_TOUCH, Enchantment.FORTUNE
            )),
            "axe", merge(DURABILITY, Set.of(
                    Enchantment.EFFICIENCY, Enchantment.SILK_TOUCH, Enchantment.FORTUNE,
                    Enchantment.SHARPNESS, Enchantment.SMITE, Enchantment.BANE_OF_ARTHROPODS
            )),
            "helmet", merge(DURABILITY, Set.of(
                    Enchantment.PROTECTION, Enchantment.FIRE_PROTECTION,
                    Enchantment.BLAST_PROTECTION, Enchantment.PROJECTILE_PROTECTION,
                    Enchantment.RESPIRATION, Enchantment.AQUA_AFFINITY, Enchantment.THORNS
            )),
            "chestplate", merge(DURABILITY, Set.of(
                    Enchantment.PROTECTION, Enchantment.FIRE_PROTECTION,
                    Enchantment.BLAST_PROTECTION, Enchantment.PROJECTILE_PROTECTION,
                    Enchantment.THORNS
            )),
            "leggings", merge(DURABILITY, Set.of(
                    Enchantment.PROTECTION, Enchantment.FIRE_PROTECTION,
                    Enchantment.BLAST_PROTECTION, Enchantment.PROJECTILE_PROTECTION,
                    Enchantment.SWIFT_SNEAK, Enchantment.THORNS
            )),
            "boots", merge(DURABILITY, Set.of(
                    Enchantment.PROTECTION, Enchantment.FIRE_PROTECTION,
                    Enchantment.BLAST_PROTECTION, Enchantment.PROJECTILE_PROTECTION,
                    Enchantment.FEATHER_FALLING, Enchantment.DEPTH_STRIDER,
                    Enchantment.FROST_WALKER, Enchantment.SOUL_SPEED, Enchantment.THORNS
            )),
            "hoe", merge(DURABILITY, Set.of(
                    Enchantment.EFFICIENCY, Enchantment.FORTUNE, Enchantment.SILK_TOUCH
            )),
            "shovel", merge(DURABILITY, Set.of(
                    Enchantment.EFFICIENCY, Enchantment.FORTUNE, Enchantment.SILK_TOUCH
            ))
    );

    public static boolean isAllowedForCustomItem(ItemStack item, Enchantment enchant) {
        String typeId = item.getPersistentDataContainer().get(TARDIS.plugin.getDalekaniumKey(), PersistentDataType.STRING);
        if (typeId == null) {
            return false;
        }
        Set<Enchantment> allowed = ALLOWED_BY_TYPE.get(typeId);
        return allowed != null && allowed.contains(enchant);
    }

    @SafeVarargs
    private static Set<Enchantment> merge(Set<Enchantment>... sets) {
        Set<Enchantment> result = new HashSet<>();
        for (Set<Enchantment> set : sets) {
            result.addAll(set);
        }
        return Set.copyOf(result);
    }
}