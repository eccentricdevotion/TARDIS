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
import me.eccentric_nz.TARDIS.builders.interior.SchematicBlocks;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.database.data.Archive;
import me.eccentric_nz.TARDIS.enumeration.ConsoleSize;
import me.eccentric_nz.TARDIS.rooms.CondenserData;
import org.bukkit.Chunk;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Rebuilds the current console.
 *
 * @author eccentric_nz
 */
public class RepairDesktopRunnable extends ThemeBuildRunnable {

    private final boolean clean;
    private Archive archive;

    RepairDesktopRunnable(TARDIS plugin, UUID uuid, UpgradeData tud, boolean clean) {
        super(plugin, uuid, tud);
        this.clean = clean;
    }

    @Override
    protected boolean prepare() {
        if (permission.equals("archive")) {
            archive = findArchive(1);
            if (archive == null) {
                sendMessage("ARCHIVE_NOT_FOUND");
                return false;
            }
        }
        return locate(archive != null ? archive.getY() : schematic.getStartY());
    }

    @Override
    protected SchematicBlocks load() {
        return archive != null ? SchematicBlocks.parse(plugin, archive.getJSON()) : super.load();
    }

    @Override
    protected void ready() {
        super.ready();
        chunks = ChunkUtils.getConsoleChunks(chunk, schematic);
        removeOldConsole();
        clearRecords();
        int y = origin.getBlockY();
        chunks.forEach((c) -> TARDISDisplayItemUtils.removeEntitiesInChunk(c, y, y + blocks.height()));
        callEvent();
    }

    @Override
    protected void finish() {
        removeItems(chunks);
        placeFinishingTouches();
        addWorldGuard();
        saveTardis();
        if (permission.equals("coral") && tud.getPrevious().getConsoleSize() == ConsoleSize.TALL) {
            clearAboveCoral();
        }
        rewriteChunks();
        if (!clean) {
            chargeForCondensed();
        }
        sendMessage(clean ? "REPAIR_CLEAN" : "REPAIR_DONE");
    }

    private void clearAboveCoral() {
        int bottom = origin.getBlockY() + blocks.height();
        for (Chunk c : chunks) {
            for (int y = bottom; y < bottom + 32 - blocks.height(); y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        Block b = c.getWorld().getBlockAt((c.getX() * 16) + x, y, (c.getZ() * 16) + z);
                        b.setBlockData(TARDISConstants.AIR);
                    }
                }
            }
        }
    }

    private void chargeForCondensed() {
        CondenserData data = plugin.getGeneralKeeper().getRoomCondenserData().remove(uuid);
        if (data == null) {
            return;
        }
        int amount = 0;
        for (Map.Entry<String, Integer> entry : data.getBlockIDCount().entrySet()) {
            HashMap<String, Object> where = new HashMap<>();
            where.put("tardis_id", data.getTardis_id());
            where.put("block_data", entry.getKey());
            plugin.getQueryFactory().alterCondenserBlockCount(entry.getValue(), where);
            amount += entry.getValue() * plugin.getCondensables().get(entry.getKey());
        }
        if (amount > 0) {
            HashMap<String, Object> where = new HashMap<>();
            where.put("tardis_id", dbID);
            plugin.getQueryFactory().alterEnergyLevel("tardis", -amount, where, player);
        }
    }
}
