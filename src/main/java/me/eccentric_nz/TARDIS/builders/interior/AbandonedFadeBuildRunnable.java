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

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.discovery.StructureVariant;
import me.eccentric_nz.TARDIS.enumeration.ConsoleSize;
import me.eccentric_nz.TARDIS.enumeration.UseClay;
import me.eccentric_nz.TARDIS.utility.TARDISBlockSetters;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Builds the Fade interior of an abandoned TARDIS.
 *
 * @author eccentric_nz
 */
class AbandonedFadeBuildRunnable extends AbstractInteriorBuildRunnable {

    private static final BlockFace[] REPEATER_FACES = {BlockFace.WEST, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST};
    private static final int[] REPEATER_CONTROLS = {3, 2, 5, 4};

    private final StructureVariant variant;
    private final int dbID;
    private final Player player;
    private final ConsoleRecords records;
    private TIPSData pos;
    private UseClay useClay;
    private int repeaters = 0;

    AbandonedFadeBuildRunnable(TARDIS plugin, StructureVariant variant, World world, int dbID, Player player) {
        super(plugin, world);
        this.variant = variant;
        this.dbID = dbID;
        this.player = player;
        this.records = new ConsoleRecords(plugin, world, dbID);
    }

    @Override
    protected boolean prepare() {
        TARDISInteriorPositioning positioning = new TARDISInteriorPositioning(plugin);
        int slot = positioning.getFreeSlot();
        pos = positioning.getTIPSData(slot);
        set.put("tips", slot);
        origin = new Location(world, pos.getCentreX(), 64, pos.getCentreZ());
        return true;
    }

    @Override
    protected SchematicBlocks load() {
        BlockData[][][] base = BaseBlocks.set(new Template().load(plugin), variant);
        return SchematicBlocks.of(new FadeMutator(TARDISConstants.RANDOM.nextLong(), 7, variant).applyGradient(base, variant.gradient()));
    }

    @Override
    protected void ready() {
        useClay = useClay();
        recordChunks(dbID);
    }

    @Override
    protected Player viewer() {
        return player;
    }

    private BlockData display(TARDISBlockDisplayItem item, int x, int y, int z) {
        TARDISDisplayItemUtils.set(item, world, x, y, z);
        return TARDISConstants.BARRIER;
    }

    private void control(int type, int x, int y, int z) {
        records.control(type, TARDISStaticLocationGetters.makeLocationStr(world, x, y, z));
    }

    @Override
    protected void process(SchematicBlocks.Cell cell, int level, int x, int y, int z) {
        BlockData data = cell.data();
        switch (data.getMaterial()) {
            case NOTE_BLOCK -> {
                control(14, x, y, z);
                data = display(TARDISBlockDisplayItem.DISK_STORAGE, x, y, z);
            }
            case BLUE_WOOL -> data = switch (useClay) {
                case TERRACOTTA -> Material.BLUE_TERRACOTTA.createBlockData();
                case CONCRETE -> Material.BLUE_CONCRETE.createBlockData();
                default -> display(TARDISBlockDisplayItem.BLUE_BOX, x, y, z);
            };
            case CHEST -> control(34, x, y, z);
            case IRON_DOOR -> {
                if (((Bisected) data).getHalf() == Bisected.Half.BOTTOM) {
                    records.door(x, y, z);
                }
            }
            case STONE_BUTTON -> control(1, x, y, z);
            case JUKEBOX -> {
                control(15, x, y, z);
                data = display(TARDISBlockDisplayItem.ADVANCED_CONSOLE, x, y, z);
            }
            case LEVER -> {
                control(0, x, y, z);
                records.ars("ORANGE_POPLAR_LEAVES", ConsoleSize.MEDIUM, null);
            }
            case COMMAND_BLOCK -> {
                set.put("creeper", records.location(x + 0.5, y, z + 0.5));
                data = Material.TUFF.createBlockData();
            }
            case OAK_BUTTON -> control(6, x, y, z);
            case RED_MUSHROOM_BLOCK -> {
                if (repeaters < REPEATER_FACES.length) {
                    Directional repeater = (Directional) Material.REPEATER.createBlockData();
                    repeater.setFacing(REPEATER_FACES[repeaters]);
                    records.control(REPEATER_CONTROLS[repeaters], records.location(x, y, z));
                    repeaters++;
                    data = repeater;
                }
            }
            default -> {
            }
        }
        TARDISBlockSetters.setBlock(world, x, y, z, data);
    }

    @Override
    protected void finish() {
        if (plugin.isWorldGuardOnServer() && plugin.getConfig().getBoolean("preferences.use_worldguard")) {
            UUID uuid = UUID.randomUUID();
            plugin.getWorldGuardUtils().addWGProtection(uuid, uuid.toString(), pos, world);
        }
        updateTardis(dbID);
    }
}
