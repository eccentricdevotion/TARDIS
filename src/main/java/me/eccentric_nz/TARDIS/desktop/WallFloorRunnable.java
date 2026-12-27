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
package me.eccentric_nz.TARDIS.desktop;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.api.event.TARDISDesktopThemeEvent;
import me.eccentric_nz.TARDIS.builders.interior.AbstractInteriorBuildRunnable;
import me.eccentric_nz.TARDIS.builders.interior.SchematicBlocks;
import me.eccentric_nz.TARDIS.builders.interior.TARDISInteriorPositioning;
import me.eccentric_nz.TARDIS.builders.interior.TIPSData;
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.database.data.Tardis;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.floodgate.TARDISFloodgate;
import me.eccentric_nz.TARDIS.utility.TARDISBlockSetters;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

/**
 * Swaps the wall, floor and blue box blocks of the current console.
 *
 * @author eccentric_nz
 */
public class WallFloorRunnable extends AbstractInteriorBuildRunnable implements DesktopThemeRunnable {

    private final UUID uuid;
    private final UpgradeData tud;
    private Tardis tardis;
    private Player player;
    private Material wallType;
    private Material floorType;
    private boolean bedrockPlayer;

    public WallFloorRunnable(TARDIS plugin, UUID uuid, UpgradeData tud) {
        super(plugin, null);
        this.uuid = uuid;
        this.tud = tud;
    }

    @Override
    public void setTaskID(int taskID) {
        setTask(taskID);
    }

    @Override
    protected boolean prepare() {
        player = plugin.getServer().getPlayer(uuid);
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", uuid.toString());
        ResultSetTardis rs = new ResultSetTardis(plugin, where, "", false);
        if (!rs.resultSet()) {
            // abort and return energy
            int amount = plugin.getArtronConfig().getInt("upgrades." + tud.getSchematic().getPermission());
            plugin.getQueryFactory().alterEnergyLevel("tardis", amount, where, player);
            return false;
        }
        tardis = rs.getTardis();
        world = TARDISStaticLocationGetters.getWorldFromSplitString(tardis.getChunk());
        int y = tud.getSchematic().getStartY();
        if (tardis.getTIPS() != -1000001) {
            TIPSData pos = new TARDISInteriorPositioning(plugin).getTIPSData(tardis.getTIPS());
            origin = new Location(world, pos.getCentreX(), y, pos.getCentreZ());
        } else {
            int[] start = plugin.getLocationUtils().getStartLocation(tardis.getTardisId());
            origin = new Location(world, start[0], y, start[2]);
        }
        wallType = Material.valueOf(tud.getWall().split(":")[0]);
        floorType = Material.valueOf(tud.getFloor().split(":")[0]);
        bedrockPlayer = player != null && TARDISFloodgate.isFloodgateEnabled() && TARDISFloodgate.isBedrockPlayer(player);
        return true;
    }

    @Override
    protected SchematicBlocks load() {
        return SchematicBlocks.read(plugin, tud.getSchematic());
    }

    @Override
    protected void ready() {
        plugin.getPM().callEvent(new TARDISDesktopThemeEvent(player, tardis, tud));
        plugin.getTrackerKeeper().getUpgrades().remove(uuid);
    }

    @Override
    protected void process(SchematicBlocks.Cell cell, int level, int x, int y, int z) {
        BlockData data = cell.data();
        Material type = data.getMaterial();
        if (type != Material.ORANGE_WOOL && type != Material.LIGHT_GRAY_WOOL && type != Material.BLUE_WOOL) {
            return;
        }
        Block block = world.getBlockAt(x, y, z);
        if (block.getType() == Material.BARRIER) {
            // remove the old item display
            TARDISDisplayItemUtils.remove(block);
        }
        BlockData replacement = switch (type) {
            case ORANGE_WOOL -> wallType == Material.ORANGE_WOOL
                    ? display(data, TARDISBlockDisplayItem.HEXAGON, x, y, z)
                    : wallType.createBlockData();
            case BLUE_WOOL -> display(data, TARDISBlockDisplayItem.BLUE_BOX, x, y, z);
            default -> floorType.createBlockData();
        };
        TARDISBlockSetters.setBlock(world, x, y, z, replacement);
    }

    private BlockData display(BlockData fallback, TARDISBlockDisplayItem item, int x, int y, int z) {
        if (bedrockPlayer) {
            return fallback;
        }
        TARDISDisplayItemUtils.set(item, world, x, y, z);
        return TARDISConstants.BARRIER;
    }

    @Override
    protected void finish() {
        Player p = plugin.getServer().getPlayer(uuid);
        if (p != null) {
            plugin.getMessenger().send(p, TardisModule.TARDIS, "UPGRADE_FINISHED");
        }
    }
}
