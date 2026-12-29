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

import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * The pets and followers travelling with a player.
 */
public class PetsAndFollowers {

    private final List<Entity> companions;

    PetsAndFollowers(List<Entity> companions) {
        this.companions = companions;
    }

    public void move(Location location, Player player, COMPASS direction, boolean enter) {
        Location destination = location.clone();
        if (enter) {
            destination.add(0, 0, 1);
        } else {
            switch (direction) {
                case NORTH -> destination.add(1, 0, 1);
                case WEST -> destination.add(1, 0, -1);
                case SOUTH -> destination.add(-1, 0, -1);
                default -> destination.add(-1, 0, 1);
            }
        }
        for (Entity entity : companions) {
            if (!entity.isValid()) {
                continue;
            }
            if (entity instanceof LivingEntity living && living.isLeashed()) {
                living.setLeashHolder(null);
                player.getInventory().addItem(ItemStack.of(Material.LEAD));
            }
            entity.eject();
            entity.leaveVehicle();
            entity.teleportAsync(destination);
        }
        companions.clear();
    }
}
