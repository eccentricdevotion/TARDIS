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
package me.eccentric_nz.TARDIS.builders.interior;

import com.google.gson.JsonArray;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetAchievements;
import me.eccentric_nz.TARDIS.desktop.ChunkUtils;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.floodgate.TARDISFloodgate;
import me.eccentric_nz.TARDIS.schematic.setters.ItemDisplaySetter;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

import java.util.HashMap;

/**
 * Builds the inside of a player's TARDIS.
 *
 * @author eccentric_nz
 */
public class InteriorBuildRunnable extends TardisBuildRunnable {

    private final Player player;
    private final Material wallType;
    private final Material floorType;
    private final int tips;
    private TIPSData pos;
    private Location entityOrigin;
    private boolean bedrockPlayer;

    public InteriorBuildRunnable(TARDIS plugin, Schematic schm, World world, int dbID, Player player, Material wall_type, Material floor_type, int tips) {
        super(plugin, schm, world, dbID);
        this.player = player;
        this.wallType = wall_type;
        this.floorType = floor_type;
        this.tips = tips;
    }

    @Override
    protected boolean prepare() {
        if (!plugin.getConfig().getBoolean("creation.create_worlds") && !plugin.getConfig().getBoolean("creation.default_world")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "CONFIG_CREATION_WORLD");
            return false;
        }
        bedrockPlayer = TARDISFloodgate.isFloodgateEnabled() && TARDISFloodgate.isBedrockPlayer(player);
        int y = schematic.getStartY();
        if (tips > -1000001) {
            // default world - use TIPS
            pos = new TARDISInteriorPositioning(plugin).getTIPSData(tips);
            origin = new Location(world, pos.getCentreX(), y, pos.getCentreZ());
            entityOrigin = origin;
        } else {
            int[] start = plugin.getLocationUtils().getStartLocation(dbID);
            origin = new Location(world, start[0], y, start[2]);
            entityOrigin = new Location(world, start[1], y, start[3]);
        }
        return true;
    }

    @Override
    protected void ready() {
        super.ready();
        recordChunks(dbID);
        if (pos == null) {
            // only the TIPS path stores the chunk on the tardis record
            set.remove("chunk");
        } else if (permission.equals("junk")) {
            set.put("creeper", origin.toString());
        }
    }

    @Override
    protected Player viewer() {
        return player;
    }

    @Override
    protected String consoleOwner() {
        return player.getUniqueId().toString();
    }

    @Override
    protected String arsOwner() {
        return consoleOwner();
    }

    @Override
    protected boolean useDisplays() {
        return !bedrockPlayer;
    }

    @Override
    protected BlockData wool(Material type, BlockData data, int x, int y, int z) {
        return themedWool(type, data, x, y, z, wallType, Material.ORANGE_WOOL, floorType, Material.LIGHT_GRAY_WOOL);
    }

    @Override
    protected void record(Material type, BlockData data, int x, int y, int z) {
        super.record(type, data, x, y, z);
        if (type == Material.JUKEBOX) {
            plugin.getUtils().updateStorageId(consoleOwner(), dbID);
        }
        if (type == Material.IRON_DOOR && ((Bisected) data).getHalf() == Bisected.Half.BOTTOM
                && plugin.getConfig().getBoolean("creation.create_worlds")) {
            world.setSpawnLocation(x, y, z + 1);
        }
    }

    @Override
    protected Location entityOrigin() {
        return entityOrigin;
    }

    @Override
    protected void itemDisplays(JsonArray displays) {
        ItemDisplaySetter.process(displays, player, origin, dbID);
    }

    @Override
    protected void finish() {
        placeFinishingTouches();
        if (plugin.isWorldGuardOnServer() && plugin.getConfig().getBoolean("preferences.use_worldguard")) {
            if (pos != null) {
                plugin.getWorldGuardUtils().addWGProtection(player, pos, world, permission.equals("junk"));
            } else {
                Location far = origin.clone().add(blocks.width() - 1, blocks.height() - 2, blocks.length() - 2);
                plugin.getWorldGuardUtils().addWGProtection(player, origin, far);
            }
        }
        // remove dropped items
        Chunk console = world.getChunkAt(origin);
        ChunkUtils.getConsoleChunks(world, console.getX(), console.getZ(), blocks.width(), blocks.length() - 1).forEach((chunk) -> {
            for (Entity e : chunk.getEntities()) {
                if (e instanceof Item) {
                    e.remove();
                }
            }
        });
        updateTardis(dbID);
        giveCreateKit();
    }

    private void giveCreateKit() {
        if (!plugin.getKitsConfig().getBoolean("give.create.enabled") || !TARDISPermission.hasPermission(player, "tardis.kit.create")) {
            return;
        }
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", consoleOwner());
        where.put("name", "createkit");
        if (!new ResultSetAchievements(plugin, where).resultSet()) {
            plugin.getQueryFactory().doInsert("achievements", new HashMap<>(where));
            String kit = plugin.getKitsConfig().getString("give.create.kit");
            plugin.getServer().dispatchCommand(plugin.getConsole(), "tardisgive " + player.getName() + " kit " + kit);
        }
    }
}
