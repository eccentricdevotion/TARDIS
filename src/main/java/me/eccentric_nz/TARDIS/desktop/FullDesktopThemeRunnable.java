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

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.eccentric_nz.TARDIS.ARS.ARSMethods;
import me.eccentric_nz.TARDIS.ARS.JettisonSlot;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.builders.interior.ConsoleRecords;
import me.eccentric_nz.TARDIS.builders.interior.SchematicBlocks;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.database.data.Archive;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetARS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import me.eccentric_nz.TARDIS.enumeration.ConsoleSize;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.schematic.SchematicGZip;
import me.eccentric_nz.TARDIS.schematic.archive.ArchiveReset;
import me.eccentric_nz.TARDIS.sensor.SensorTracker;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * There was also a safety mechanism for when TARDIS rooms were deleted, automatically relocating any living beings in
 * the deleted room, depositing them in the control room.
 *
 * @author eccentric_nz
 */
public class FullDesktopThemeRunnable extends ThemeBuildRunnable {

    private final boolean nextIsArchive;
    private final boolean previousIsArchive;
    private Archive next;
    private Archive previous;
    private ConsoleSize nextSize;
    private ConsoleSize previousSize;
    private int previousHeight;
    private int previousWidth;
    private boolean downgrade;
    private List<Chunk> previousChunks;

    FullDesktopThemeRunnable(TARDIS plugin, UUID uuid, UpgradeData tud) {
        super(plugin, uuid, tud);
        this.nextIsArchive = permission.equals("archive");
        this.previousIsArchive = tud.getPrevious().getPermission().equals("archive");
    }

    @Override
    protected boolean prepare() {
        if (nextIsArchive) {
            next = findArchive(1);
            if (next == null) {
                sendMessage("ARCHIVE_NOT_FOUND");
                resetArchives();
                return false;
            }
        }
        if (previousIsArchive) {
            previous = findArchive(2);
            if (previous == null) {
                sendMessage("ARCHIVE_NOT_FOUND");
                resetArchives();
                return false;
            }
        }
        nextSize = nextIsArchive ? next.getConsoleSize() : schematic.getConsoleSize();
        previousSize = previousIsArchive ? previous.getConsoleSize() : tud.getPrevious().getConsoleSize();
        if (!locate(nextIsArchive ? next.getY() : schematic.getStartY())) {
            // abort and return energy
            HashMap<String, Object> where = new HashMap<>();
            where.put("uuid", uuid.toString());
            int amount = plugin.getArtronConfig().getInt("upgrades." + permission);
            plugin.getQueryFactory().alterEnergyLevel("tardis", amount, where, plugin.getServer().getPlayer(uuid));
            resetArchives();
            return false;
        }
        return true;
    }

    private void resetArchives() {
        if (nextIsArchive) {
            new ArchiveReset(plugin, uuid.toString(), 1, 0).resetUse();
        }
        if (previousIsArchive) {
            new ArchiveReset(plugin, uuid.toString(), 2, 1).resetUse();
        }
    }

    @Override
    protected SchematicBlocks load() {
        if (!previousIsArchive && tud.getPrevious().getPermission().equals("fade")) {
            previousHeight = 16;
            previousWidth = 32;
        } else {
            JsonObject old = previousIsArchive
                    ? previous.getJSON()
                    : SchematicGZip.getObject(plugin, "consoles", tud.getPrevious().getPermission(), tud.getPrevious().isCustom());
            if (old == null) {
                return null;
            }
            JsonObject dimensions = old.getAsJsonObject("dimensions");
            previousHeight = dimensions.get("height").getAsInt();
            previousWidth = dimensions.get("width").getAsInt();
        }
        return nextIsArchive ? SchematicBlocks.parse(plugin, next.getJSON()) : super.load();
    }

    @Override
    protected void ready() {
        super.ready();
        downgrade = blocks.height() < previousHeight || blocks.width() < previousWidth;
        chunks = ChunkUtils.getConsoleChunks(chunk, schematic);
        previousChunks = ChunkUtils.getConsoleChunks(chunk, tud.getPrevious());
        // remove the relativity differentiator
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        where.put("type", 47);
        plugin.getQueryFactory().doDelete("controls", where);
        removeOldConsole();
        if (tud.getPrevious().getPermission().equals("cave")) {
            // remove water source blocks
            int[][] sources = {{1, 9, 10}, {8, 14, 8}, {8, 14, 5}, {8, 13, 5}};
            for (int[] s : sources) {
                origin.clone().add(s[0], s[1], s[2]).getBlock().setType(Material.AIR);
            }
        }
        clearRecords();
        SensorTracker.removeAllSensors(plugin, dbID);
        evacuate();
        previousChunks.forEach((c) -> TARDISDisplayItemUtils.removeEntitiesInChunk(c, 62, 64 + previousHeight));
        callEvent();
    }

    private void evacuate() {
        Location safe;
        if (permission.equals("twelfth") || tud.getPrevious().getPermission().equals("twelfth")) {
            safe = chunk.getBlock(9, 69, 3).getLocation();
        } else {
            safe = chunk.getBlock(8, permission.equals("bigger") ? 70 : 69, 4).getLocation();
        }
        safe.getBlock().getRelative(BlockFace.DOWN).setType(Material.BARRIER);
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        ResultSetTravellers travellers = new ResultSetTravellers(plugin, where, true);
        if (travellers.resultSet()) {
            travellers.getData().forEach((u) -> {
                Player traveller = plugin.getServer().getPlayer(u);
                if (traveller != null) { // may have gone offline!
                    traveller.teleport(safe);
                    plugin.getMessenger().send(traveller, TardisModule.TARDIS, "UPGRADE_TELEPORT");
                }
            });
        }
    }

    @Override
    protected void process(SchematicBlocks.Cell cell, int level, int x, int y, int z) {
        Block block = world.getBlockAt(x, y, z);
        if (block.getType() == Material.BARRIER || block.getType() == Material.LIGHT) {
            TARDISDisplayItemUtils.remove(block);
        }
        super.process(cell, level, x, y, z);
    }

    @Override
    protected void recordHandbrake(int x, int y, int z) {
        // the ARS grid is updated at the end, so only the control needs changing here
        if (permission.equals("rustic") || permission.equals("diner") || permission.equals("hell_bent") || permission.equals("bone")) {
            // modelled consoles have no lever handbrake
            HashMap<String, Object> where = new HashMap<>();
            where.put("tardis_id", dbID);
            where.put("type", 0);
            where.put("secondary", 0);
            plugin.getQueryFactory().doDelete("controls", where);
        } else {
            records.control(0, control(x, y, z));
        }
    }

    @Override
    protected void finish() {
        updateArs();
        removeItems(previousChunks);
        placeFinishingTouches();
        addWorldGuard();
        saveTardis();
        if (previousIsArchive && !nextIsArchive) {
            new ArchiveReset(plugin, uuid.toString(), 1, 0).resetUse();
        }
        if (downgrade) {
            jettison();
            refund();
        } else if (permission.equals("coral") && tud.getPrevious().getConsoleSize() == ConsoleSize.TALL) {
            // clean up space above coral console
            int tidy = origin.getBlockY() + blocks.height();
            chunks.forEach((c) -> setAir(c.getBlock(0, 64, 0).getX(), tidy, c.getBlock(0, 64, 0).getZ(), c.getWorld(), 0, 32 - blocks.height()));
        }
        rewriteChunks();
        sendMessage("UPGRADE_FINISHED");
    }

    private void updateArs() {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        ResultSetARS rs = new ResultSetARS(plugin, where);
        if (!rs.resultSet()) {
            return;
        }
        String[][][] grid = ARSMethods.getGridFromJSON(rs.getJson());
        if (downgrade) {
            ConsoleRecords.fillSlots(grid, previousSize, "STONE");
        }
        ConsoleRecords.fillSlots(grid, nextSize, schematic.getSeedMaterial().toString());
        HashMap<String, Object> seta = new HashMap<>();
        seta.put("json", new Gson().toJson(grid));
        HashMap<String, Object> wheres = new HashMap<>();
        wheres.put("tardis_id", dbID);
        plugin.getQueryFactory().doUpdate("ars", seta, wheres);
    }

    private void jettison() {
        String old = tud.getPrevious().getPermission();
        if (old.equals("mechanical") || old.equals("cursed")) {
            // remove the lower console blocks
            for (Chunk c : previousChunks) {
                int cx = c.getX() * 16;
                int cz = c.getZ() * 16;
                for (int y = 63; y > 61; y--) {
                    for (int x = cx; x < cx + 16; x++) {
                        for (int z = cz; z < cz + 16; z++) {
                            c.getWorld().getBlockAt(x, y, z).setBlockData(TARDISConstants.AIR);
                        }
                    }
                }
            }
        }
        int minusY = old.equals("mechanical") ? 2 : 0;
        // remove the ARS slots that the old console used and the new one doesn't
        for (int level = 1; level < 3; level++) {
            for (int x = 4; x < 7; x++) {
                for (int z = 4; z < 7; z++) {
                    if (ConsoleRecords.occupies(previousSize, level, x, z) && !ConsoleRecords.occupies(nextSize, level, x, z)) {
                        JettisonSlot slot = new JettisonSlot(chunk, level, x, z);
                        setAir(slot.getX(), slot.getY(), slot.getZ(), slot.getChunk().getWorld(), minusY, 16);
                    }
                }
            }
        }
        // tidy up the space directly above the ARS centre slot
        setAir(chunk.getBlock(0, 64, 0).getX(), origin.getBlockY() + blocks.height(), chunk.getBlock(0, 64, 0).getZ(), chunk.getWorld(), 0, 16 - blocks.height());
        removeItems(List.of(chunk));
    }

    private void refund() {
        int big = plugin.getArtronConfig().getInt("upgrades." + tud.getPrevious().getPermission());
        int small = plugin.getArtronConfig().getInt("upgrades." + permission);
        int refund = Math.round((plugin.getArtronConfig().getInt("jettison") / 100F) * (big - small));
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        plugin.getQueryFactory().alterEnergyLevel("tardis", refund, where, null);
        Player p = plugin.getServer().getPlayer(uuid);
        if (p != null) {
            plugin.getMessenger().send(p, TardisModule.TARDIS, "ENERGY_RECOVERED", String.format("%d", refund));
        }
    }

    private void setAir(int jx, int jy, int jz, World jw, int minusY, int plusY) {
        for (int y = jy - minusY; y < jy + plusY; y++) {
            for (int x = jx; x < jx + 16; x++) {
                for (int z = jz; z < jz + 16; z++) {
                    Block b = jw.getBlockAt(x, y, z);
                    // reset the biome in case it was an EYE room
                    jw.setBiome(x, y, z, Biome.THE_VOID);
                    plugin.getTardisHelper().removeTileEntity(b.getState());
                    b.setBlockData(TARDISConstants.AIR);
                }
            }
        }
    }
}
