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
package me.eccentric_nz.TARDIS.commands.dev;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.Art;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

public class PaintingCommand {

    private final TARDIS plugin;

    public PaintingCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void getLocation(Player player) {
        Location observerPos = player.getEyeLocation();
        RayTraceResult result = observerPos.getWorld().rayTraceEntities(observerPos, observerPos.getDirection(), 16.0d, (s) -> s.getType() == EntityType.PAINTING);
        if (result == null) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "WA_STAND");
            return;
        }
        Painting painting = (Painting) result.getHitEntity();
        if (painting != null) {
            Location sponge = new Location(painting.getWorld(), 60, 3, 103);
            Art art = painting.getArt();
            plugin.debug("Art: " + art.assetId().asString());
            Location location = painting.getLocation();
            plugin.debug(String.format("Location: %s, %s, %s", location.getBlockX(), location.getBlockY(), location.getBlockZ()));
            plugin.debug(String.format("Sponge: %s, %s, %s", sponge.getBlockX() - location.getBlockX(), sponge.getBlockY() - location.getBlockY(), sponge.getBlockZ() - location.getBlockZ()));
            plugin.debug(String.format("Relative: %s, %s, %s", location.getBlockX() - sponge.getBlockX(), location.getBlockY() - sponge.getBlockY(), location.getBlockZ() - sponge.getBlockZ()));
            BlockFace face = painting.getFacing();
            plugin.debug("Facing: " + face);
        }
    }
}
