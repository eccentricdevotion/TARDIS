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

import com.google.gson.JsonArray;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.api.event.TARDISDesktopThemeEvent;
import me.eccentric_nz.TARDIS.builders.interior.TARDISInteriorPositioning;
import me.eccentric_nz.TARDIS.builders.interior.TIPSData;
import me.eccentric_nz.TARDIS.builders.interior.TardisBuildRunnable;
import me.eccentric_nz.TARDIS.console.ConsoleDestroyer;
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.database.data.Archive;
import me.eccentric_nz.TARDIS.database.data.Tardis;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetScreenInteraction;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.floodgate.TARDISFloodgate;
import me.eccentric_nz.TARDIS.mobfarming.FollowerSpawner;
import me.eccentric_nz.TARDIS.rotors.TimeRotor;
import me.eccentric_nz.TARDIS.schematic.archive.ResultSetArchiveByUse;
import me.eccentric_nz.TARDIS.schematic.setters.ItemDisplaySetter;
import me.eccentric_nz.TARDIS.schematic.setters.ItemFrameSetter;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.TARDIS.utility.protection.TARDISProtectionRemover;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * What a theme change and a repair have in common: rebuilding the console of an existing TARDIS.
 */
abstract class ThemeBuildRunnable extends TardisBuildRunnable implements DesktopThemeRunnable {

    protected final UUID uuid;
    protected final UpgradeData tud;
    protected Player player;
    protected Tardis tardis;
    protected Chunk chunk;
    protected List<Chunk> chunks;
    protected Location entityOrigin;
    protected Material wallType;
    protected Material floorType;
    private boolean bedrockPlayer;

    ThemeBuildRunnable(TARDIS plugin, UUID uuid, UpgradeData tud) {
        super(plugin, tud.getSchematic());
        this.uuid = uuid;
        this.tud = tud;
    }

    @Override
    public void setTaskID(int taskID) {
        setTask(taskID);
    }

    /**
     * @param use 1 for the next console, 2 for the previous one
     * @return the archive, or null if there isn't one
     */
    protected Archive findArchive(int use) {
        ResultSetArchiveByUse rs = new ResultSetArchiveByUse(plugin, uuid.toString(), use);
        return rs.resultSet() ? rs.getArchive() : null;
    }

    protected void sendMessage(String key) {
        Player p = plugin.getServer().getPlayer(uuid);
        if (p != null) {
            plugin.getMessenger().send(p, TardisModule.TARDIS, key);
        }
    }

    /**
     * Look up the TARDIS and work out where its console is.
     *
     * @return false if the player has no TARDIS
     */
    protected boolean locate(int startY) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", uuid.toString());
        ResultSetTardis rs = new ResultSetTardis(plugin, where, "", false);
        if (!rs.resultSet()) {
            return false;
        }
        tardis = rs.getTardis();
        attach(TARDISStaticLocationGetters.getWorldFromSplitString(tardis.getChunk()), tardis.getTardisId());
        chunk = TARDISStaticLocationGetters.getChunk(tardis.getChunk());
        if (tardis.getTIPS() != -1000001) {
            // default world - use TIPS
            TIPSData pos = new TARDISInteriorPositioning(plugin).getTIPSData(tardis.getTIPS());
            origin = new Location(world, pos.getCentreX(), startY, pos.getCentreZ());
            entityOrigin = origin;
        } else {
            int[] start = plugin.getLocationUtils().getStartLocation(dbID);
            origin = new Location(world, start[0], startY, start[2]);
            entityOrigin = new Location(world, start[1], startY, start[3]);
        }
        player = plugin.getServer().getPlayer(uuid);
        bedrockPlayer = player != null && TARDISFloodgate.isFloodgateEnabled() && TARDISFloodgate.isBedrockPlayer(player);
        wallType = Material.valueOf(tud.getWall().split(":")[0]);
        floorType = Material.valueOf(tud.getFloor().split(":")[0]);
        return true;
    }

    /**
     * Take out the parts of the old console that aren't simply overwritten.
     */
    protected void removeOldConsole() {
        String previous = tud.getPrevious().getPermission();
        if (previous.equals("ender")) {
            for (Entity entity : chunk.getEntities()) {
                if (entity.getType() == EntityType.END_CRYSTAL) {
                    entity.remove();
                }
            }
        }
        if (tardis.getRotor() != null) {
            ItemFrame frame = TimeRotor.getItemFrame(tardis.getRotor());
            if (frame != null) {
                if (previous.equals("mechanical")) {
                    ItemFrame engine = ItemFrameSetter.getItemFrameFromLocation(frame.getLocation().add(0, -4, 0));
                    if (engine != null) {
                        engine.setItem(null, false);
                        engine.remove();
                    }
                }
                frame.setItem(null, false);
                frame.remove();
            }
            TimeRotor.updateRotorRecord(dbID, "");
            plugin.getGeneralKeeper().getTimeRotors().add(tardis.getRotor());
        }
        ResultSetScreenInteraction rssi = new ResultSetScreenInteraction(plugin, dbID);
        if (rssi.resultSet() && rssi.getUuid() != null) {
            Entity screen = plugin.getServer().getEntity(rssi.getUuid());
            if (screen != null) {
                String uuids = screen.getPersistentDataContainer().get(plugin.getUnaryKey(), PersistentDataType.STRING);
                if (uuids != null) {
                    new ConsoleDestroyer(plugin).returnStack(uuids, dbID);
                }
            }
        }
        if (!tardis.getCreeper().isEmpty()) {
            Location creeper = TARDISStaticLocationGetters.getLocationFromDB(tardis.getCreeper());
            if (previous.equals("division") || previous.equals("hospital")) {
                new FollowerSpawner(plugin).removeDivisionOod(creeper);
            }
            Entity egg = creeper.getWorld().spawnEntity(creeper, EntityType.EGG);
            egg.getNearbyEntities(1.5d, 1.5d, 1.5d).forEach((e) -> {
                if (e instanceof Creeper) {
                    e.remove();
                }
            });
            egg.remove();
        }
    }

    /**
     * Clear the records that will be written again as blocks are placed.
     */
    protected void clearRecords() {
        new TARDISProtectionRemover(plugin).cleanInteriorBlocks(dbID);
        plugin.getTrackerKeeper().getUpgrades().remove(uuid);
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        plugin.getQueryFactory().doDelete("lamps", where);
    }

    protected void callEvent() {
        plugin.getPM().callEvent(new TARDISDesktopThemeEvent(player, tardis, tud));
    }

    @Override
    protected String consoleOwner() {
        return uuid.toString();
    }

    @Override
    protected boolean useDisplays() {
        return !bedrockPlayer;
    }

    @Override
    protected Material emptyBlock() {
        return Material.AIR;
    }

    @Override
    protected BlockData bedrockData() {
        return TARDISConstants.GLASS;
    }

    /**
     * Theme changes always use the player's wall and floor choice, and don't apply the use_clay setting.
     */
    @Override
    protected BlockData wool(Material type, BlockData data, int x, int y, int z) {
        return switch (type) {
            case ORANGE_WOOL -> wallType == Material.ORANGE_WOOL
                    ? displayBlock(data, TARDISBlockDisplayItem.HEXAGON, x, y, z)
                    : wallType.createBlockData();
            case LIGHT_GRAY_WOOL -> floorType.createBlockData();
            case BLUE_WOOL -> displayBlock(data, TARDISBlockDisplayItem.BLUE_BOX, x, y, z);
            default -> data;
        };
    }

    @Override
    protected void recordDoor(int x, int y, int z) {
        // the TARDIS already has a door record, so update it
        HashMap<String, Object> set = new HashMap<>();
        set.put("door_location", records.location(x, y, z));
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        where.put("door_type", 1);
        plugin.getQueryFactory().doUpdate("doors", set, where);
        if (plugin.getConfig().getBoolean("creation.create_worlds")) {
            world.setSpawnLocation(x, y, z + 1);
        }
    }

    @Override
    protected void setPlain(Block block, BlockData data) {
        BlockState state = block.getState();
        plugin.getTardisHelper().removeTileEntity(state);
        super.setPlain(block, data);
    }

    @Override
    protected void afterRow() {
        removeItems(chunks);
    }

    protected void removeItems(List<Chunk> where) {
        where.forEach((c) -> {
            for (Entity e : c.getEntities()) {
                if (e instanceof Item) {
                    e.remove();
                }
            }
        });
    }

    @Override
    protected Location entityOrigin() {
        return entityOrigin;
    }

    @Override
    protected void itemDisplays(JsonArray displays) {
        if (player != null) {
            ItemDisplaySetter.process(displays, player, origin, dbID);
        } else {
            displays.forEach((display) -> ItemDisplaySetter.fakeBlock(display.getAsJsonObject(), origin, dbID));
        }
    }

    protected void addWorldGuard() {
        if (tardis.getTIPS() == -1 && player != null && plugin.isWorldGuardOnServer()
                && plugin.getConfig().getBoolean("preferences.use_worldguard")) {
            Location far = origin.clone().add(blocks.width() - 1, blocks.height() - 1, blocks.length() - 1);
            plugin.getWorldGuardUtils().addWGProtection(player, origin, far);
        }
    }

    protected void saveTardis() {
        if (!set.isEmpty()) {
            updateTardis(dbID);
        }
    }

    /**
     * Replace the chunk records with the chunks the new console covers.
     */
    protected void rewriteChunks() {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        plugin.getQueryFactory().doDelete("chunks", where);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> chunks.forEach((c) -> {
            HashMap<String, Object> setc = new HashMap<>();
            setc.put("tardis_id", dbID);
            setc.put("world", world.getKey().asString());
            setc.put("x", c.getX());
            setc.put("z", c.getZ());
            plugin.getQueryFactory().doInsert("chunks", setc);
        }), 20L);
    }
}
