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
package me.eccentric_nz.TARDIS.commands.utils;

import io.papermc.paper.math.BlockPosition;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardischunkgenerator.worldgen.RoomGenerator;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

public class TeleportUtility {

    public static void notForPlayers(Player player, World world, BlockPosition pos) {
        Location spawn = new Location(world, pos.blockX(), pos.blockY(), pos.blockZ());
        teleport(player, spawn);
    }

    public static void teleport(Player player, World world) {
        Location spawn;
        if (world.getGenerator() instanceof RoomGenerator) {
            spawn = new Location(world, 8, 68, 8);
        } else {
            spawn = world.getSpawnLocation();
        }
        if (TARDIS.plugin.getPlanetsConfig().getBoolean("planets." + world.key().value() + ".false_nether")) {
            spawn.setY(64);
        }
        teleport(player, spawn);
    }

    private static void teleport(Player player, Location spawn) {
        while (!spawn.getWorld().getChunkAt(spawn).isLoaded()) {
            spawn.getWorld().getChunkAt(spawn).load();
        }
        int highest = spawn.getBlockY();
        // check if there is room for a player
        if (!spawn.getBlock().getType().isAir() || !spawn.getBlock().getRelative(BlockFace.UP).getType().isAir()) {
            highest = (spawn.getWorld().getEnvironment() == World.Environment.NETHER) ? spawn.getBlockY() : spawn.getWorld().getHighestBlockYAt(spawn) + 1;
        }
        float yaw = player.getLocation().getYaw();
        float pitch = player.getLocation().getPitch();
        spawn.setYaw(yaw);
        spawn.setPitch(pitch);
        spawn.setY(highest);
        player.teleport(spawn);
    }
}
