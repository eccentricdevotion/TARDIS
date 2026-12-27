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
import me.eccentric_nz.TARDIS.TARDISBuilderInstanceKeeper;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.rotors.TimeRotor;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;

import java.util.HashMap;

/**
 * A schematic build that belongs to a TARDIS in the database (player owned or abandoned).
 *
 * @author eccentric_nz
 */
public abstract class TardisBuildRunnable extends SchematicBuildRunnable {

    protected int dbID;
    protected ConsoleRecords records;

    protected TardisBuildRunnable(TARDIS plugin, Schematic schematic, World world, int dbID) {
        super(plugin, schematic, world);
        attach(world, dbID);
    }

    /**
     * For builders that only find out which TARDIS they're working on in prepare().
     */
    protected TardisBuildRunnable(TARDIS plugin, Schematic schematic) {
        super(plugin, schematic, null);
    }

    protected void attach(World world, int dbID) {
        this.world = world;
        this.dbID = dbID;
        this.records = new ConsoleRecords(plugin, world, dbID);
    }

    protected void recordDoor(int x, int y, int z) {
        records.door(x, y, z);
    }

    protected void recordHandbrake(int x, int y, int z) {
        // Bone and Rustic have modelled consoles, not a lever handbrake
        if (!permission.equals("rustic") && !permission.equals("bone")) {
            records.control(0, control(x, y, z));
        }
        records.ars(schematic.getSeedMaterial().toString(), schematic.getConsoleSize(), arsOwner());
    }

    @Override
    protected int consoleId() {
        return dbID;
    }

    @Override
    protected boolean spawnsOod() {
        return true;
    }

    /**
     * The owner stored with the ARS record, or null.
     */
    protected String arsOwner() {
        return null;
    }

    protected String control(int x, int y, int z) {
        return TARDISStaticLocationGetters.makeLocationStr(world, x, y, z);
    }

    @Override
    protected void record(Material type, BlockData data, int x, int y, int z) {
        boolean junk = permission.equals("junk");
        switch (type) {
            case SCULK_SHRIEKER -> TimeRotor.updateRotorRecord(dbID, new Location(world, x, y, z).toString());
            case NOTE_BLOCK -> records.control(14, control(x, y, z));
            case SPAWNER -> records.control(33, control(x, y, z));
            case CHEST -> records.control(34, control(x, y, z));
            case JUKEBOX -> records.control(15, control(x, y, z));
            case DAYLIGHT_DETECTOR -> records.control(23, control(x, y, z));
            case LIGHT -> records.lamp(x, y, z);
            case IRON_DOOR -> {
                if (((Bisected) data).getHalf() == Bisected.Half.BOTTOM) {
                    recordDoor(x, y, z);
                }
            }
            case STONE_BUTTON -> {
                if (!junk) {
                    records.control(1, control(x, y, z));
                }
            }
            case CAKE -> {
                if (!junk) {
                    recordHandbrake(x, y, z);
                }
            }
            case BEDROCK -> set.put("beacon", records.location(x, y, z));
            case COMMAND_BLOCK -> set.put("creeper", records.location(x + 0.5, y, z + 0.5));
            case BEACON -> {
                if (permission.equals("bigger") || permission.equals("coral") || permission.equals("deluxe") || permission.equals("twelfth")) {
                    set.put("creeper", records.location(x + 0.5, y, z + 0.5));
                }
            }
            default -> {
            }
        }
        if (Tag.WOODEN_BUTTONS.isTagged(type) && !junk) {
            // Artron Energy Capacitor
            records.control(6, control(x, y, z));
        }
        if (TARDISBuilderInstanceKeeper.getPrecious().contains(type)) {
            String location = control(x, y, z);
            HashMap<String, Object> setp = new HashMap<>();
            setp.put("tardis_id", dbID);
            setp.put("location", location);
            setp.put("data", "minecraft:air");
            setp.put("police_box", 0);
            plugin.getQueryFactory().doInsert("blocks", setp);
            plugin.getGeneralKeeper().getProtectBlockMap().put(location, dbID);
        }
    }

    @Override
    protected void recordRepeater(int control, int x, int y, int z) {
        records.control(control, records.location(x, y, z));
    }
}
