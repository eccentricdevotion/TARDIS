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
package me.eccentric_nz.TARDIS.update;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.commands.sudo.TARDISSudoTracker;
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.database.QueryFactory;
import me.eccentric_nz.TARDIS.database.data.Current;
import me.eccentric_nz.TARDIS.database.data.Tardis;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetControls;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetCurrentFromId;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTardis;
import me.eccentric_nz.TARDIS.enumeration.Control;
import me.eccentric_nz.TARDIS.enumeration.SmelterChest;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.enumeration.Updateable;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Bisected.Half;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Repeater;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;

/**
 * The TARDIS interior goes through occasional metamorphoses, sometimes by choice, sometimes for other reasons, such as
 * the Doctor's own regeneration. Some of these changes were physical in nature (involving secondary control rooms,
 * etc.), but it was also possible to re-arrange the interior design of the TARDIS with ease, using the Architectural
 * Configuration system.
 *
 * @author eccentric_nz
 */
public class TARDISUpdateListener implements Listener {

    private final TARDIS plugin;

    public TARDISUpdateListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    /**
     * Listens for player interaction with the TARDIS console and other specific items. If the block is clicked and
     * players name is contained in the appropriate HashMap, then the block's position is recorded in the database.
     *
     * @param event a player clicking on a block
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onUpdateInteract(PlayerInteractEvent event) {
        if (event.getHand() == null || event.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        Updateable updateable;
        boolean secondary = false;
        if (plugin.getTrackerKeeper().getUpdatePlayers().containsKey(playerUUID)) {
            updateable = Updateable.valueOf(TARDISStringUtils.toScoredUppercase(plugin.getTrackerKeeper().getUpdatePlayers().get(playerUUID)));
        } else if (plugin.getTrackerKeeper().getSecondary().containsKey(playerUUID)) {
            updateable = plugin.getTrackerKeeper().getSecondary().get(playerUUID);
            secondary = true;
        } else if (player.isSneaking() && plugin.getTrackerKeeper().getSecondaryRemovers().containsKey(playerUUID)) {
            Block block = event.getClickedBlock();
            // attempt to remove secondary control record
            HashMap<String, Object> wherec = new HashMap<>();
            wherec.put("tardis_id", plugin.getTrackerKeeper().getSecondaryRemovers().get(playerUUID));
            String location = (block.getType().equals(Material.REPEATER)) ? TARDISStaticLocationGetters.makeLocationStr(block.getLocation()) : block.getLocation().toString();
            wherec.put("location", location);
            wherec.put("secondary", 1);
            ResultSetControls rsc = new ResultSetControls(plugin, wherec, false);
            if (rsc.resultSet()) {
                HashMap<String, Object> whered = new HashMap<>();
                whered.put("c_id", rsc.getC_id());
                new QueryFactory(plugin).doDelete("controls", whered);
                plugin.getMessenger().send(player, TardisModule.TARDIS, "SEC_REMOVED");
            } else {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "SEC_REMOVE_NO_MATCH");
            }
            plugin.getTrackerKeeper().getSecondaryRemovers().remove(playerUUID);
            return;
        } else {
            return;
        }
        // check they are still in the TARDIS world
        if (!updateable.equals(Updateable.BACKDOOR) && !plugin.getUtils().inTARDISWorld(player)) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "UPDATE_IN_WORLD");
            plugin.getTrackerKeeper().getUpdatePlayers().remove(playerUUID);
            return;
        }
        String uuid = TARDISSudoTracker.SUDOERS.containsKey(playerUUID) ? TARDISSudoTracker.SUDOERS.get(playerUUID).toString() : playerUUID.toString();
        Block block = event.getClickedBlock();
        if (block != null) {
            Material blockType = block.getType();
            Location block_loc = block.getLocation();
            World bw = block_loc.getWorld();
            int bx = block_loc.getBlockX();
            int by = block_loc.getBlockY();
            int bz = block_loc.getBlockZ();
            BlockData data = block.getBlockData();
            if (blockType.equals(Material.IRON_DOOR)) {
                Bisected bisected = (Bisected) data;
                if (bisected.getHalf().equals(Half.TOP)) {
                    by = (by - 1);
                    block = block.getRelative(BlockFace.DOWN);
                }
            }
            HashMap<String, Object> where = new HashMap<>();
            where.put("uuid", uuid);
            ResultSetTardis rs = new ResultSetTardis(plugin, where, "", false);
            if (!rs.resultSet()) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_TARDIS");
                plugin.getTrackerKeeper().getUpdatePlayers().remove(playerUUID);
                return;
            }
            Tardis tardis = rs.getTardis();
            int id = tardis.getTardisId();
            HashMap<String, Object> tid = new HashMap<>();
            HashMap<String, Object> set = new HashMap<>();
            tid.put("tardis_id", id);
            String blockLocStr = (updateable.isControl()) ? block_loc.toString() : bw.getKey().asString() + ":" + bx + ":" + by + ":" + bz;
            if (secondary) {
                plugin.getTrackerKeeper().getSecondary().remove(playerUUID);
            } else {
                plugin.getTrackerKeeper().getUpdatePlayers().remove(playerUUID);
            }
            if (!updateable.isAnyBlock() && !updateable.getMaterialChoices().contains(blockType)) {
                plugin.debug(player.getName() + " tried to update a " + updateable + "... the type of block clicked was " + blockType);
                plugin.getMessenger().send(player, TardisModule.TARDIS, "UPDATE_BAD_CLICK", updateable.getName());
                return;
            }
            switch (updateable) {
                case BACKDOOR, DOOR -> new UpdateDoor(plugin).process(updateable, block, secondary, id, player);
                case TELEPATHIC -> {
                    plugin.getTrackerKeeper().getTelepathicPlacements().remove(playerUUID);
                    plugin.getQueryFactory().insertControl(id, 23, blockLocStr, secondary ? 1 : 0);
                    Block detector = block;
                    plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> detector.setBlockData(TARDISConstants.DAYLIGHT), 3L);
                }
                case BEACON -> {
                    set.put("beacon", blockLocStr);
                    plugin.getQueryFactory().doUpdate("tardis", set, tid);
                }
                case ALLAY, BAMBOO, BIRDCAGE, FARM, IGLOO, IISTUBIL, HUTCH, LAVA, PEN, STABLE, STALL, SULPHUR, VILLAGE -> {
                    set.put(updateable.getName(), blockLocStr);
                    plugin.getQueryFactory().doUpdate("farming", set, tid);
                }
                case CHARGING_SENSOR, FLIGHT_SENSOR, HANDBRAKE_SENSOR, MALFUNCTION_SENSOR, POWER_SENSOR -> {
                    String tmp = updateable.toString().toLowerCase(Locale.ROOT);
                    String type = tmp.substring(0, tmp.length() - 7);
                    plugin.getQueryFactory().upsertSensor(tardis.getTardisId(), type, blockLocStr);
                    // set default state of sensor - OFF
                    if ((updateable == Updateable.HANDBRAKE_SENSOR && !tardis.isHandbrakeOn()) || (updateable == Updateable.POWER_SENSOR && tardis.isPoweredOn())) {
                        block.setType(Material.REDSTONE_BLOCK);
                    } else {
                        block.setType(Material.STONE);
                    }
                }
                case CREEPER -> {
                    blockLocStr = bw.getKey().asString() + ":" + bx + ".5:" + by + ":" + bz + ".5";
                    set.put("creeper", blockLocStr);
                    plugin.getQueryFactory().doUpdate("tardis", set, tid);
                }
                case EPS -> {
                    blockLocStr = bw.getKey().asString() + ":" + bx + ".5:" + (by + 1) + ":" + bz + ".5";
                    set.put("eps", blockLocStr);
                    plugin.getQueryFactory().doUpdate("tardis", set, tid);
                }
                case RAIL -> {
                    set.put("rail", blockLocStr);
                    plugin.getQueryFactory().doUpdate("tardis", set, tid);
                }
                case CHAMELEON -> {
                    plugin.getQueryFactory().insertControl(id, 31, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign cs = (Sign) block.getState();
                    SignSide front = cs.getSide(Side.FRONT);
                    front.line(0, Component.text(plugin.getSigns().getStringList("chameleon").getFirst()));
                    front.line(1, Component.text(plugin.getSigns().getStringList("chameleon").get(1)));
                    front.line(2, Component.empty());
                    front.line(3, Component.text(tardis.getPreset().toString()));
                    cs.update();
                }
                case KEYBOARD -> {
                    plugin.getQueryFactory().insertControl(id, 7, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign ks = (Sign) block.getState();
                    ks.setWaxed(false);
                    SignSide front = ks.getSide(Side.FRONT);
                    front.line(0, Component.text(plugin.getSigns().getStringList("keyboard").getFirst()));
                    for (int i = 1; i < 4; i++) {
                        front.line(i, Component.empty());
                    }
                    ks.update();
                }
                case SAVE_SIGN -> {
                    plugin.getQueryFactory().insertControl(id, 32, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign ss = (Sign) block.getState();
                    SignSide front = ss.getSide(Side.FRONT);
                    front.line(0, Component.text("TARDIS"));
                    front.line(1, Component.text(plugin.getSigns().getStringList("saves").getFirst()));
                    front.line(2, Component.text(plugin.getSigns().getStringList("saves").get(1)));
                    front.line(3, Component.empty());
                    ss.update();
                }
                case TERMINAL -> {
                    plugin.getQueryFactory().insertControl(id, 9, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign ts = (Sign) block.getState();
                    SignSide front = ts.getSide(Side.FRONT);
                    front.line(0, Component.empty());
                    front.line(1, Component.text(plugin.getSigns().getStringList("terminal").getFirst()));
                    front.line(2, Component.text(plugin.getSigns().getStringList("terminal").get(1)));
                    front.line(3, Component.empty());
                    ts.update();
                }
                case CONTROL -> {
                    plugin.getQueryFactory().insertControl(id, 22, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign os = (Sign) block.getState();
                    SignSide front = os.getSide(Side.FRONT);
                    front.line(0, Component.empty());
                    front.line(1, Component.text(plugin.getSigns().getStringList("control").getFirst()));
                    front.line(2, Component.text(plugin.getSigns().getStringList("control").get(1)));
                    front.line(3, Component.empty());
                    os.update();
                }
                case ARS -> new UpdateARS(plugin).process(block, tardis.getSchematic(), id, uuid);
                case BACK -> {
                    plugin.getQueryFactory().insertControl(id, 8, blockLocStr, secondary ? 1 : 0);
                    // insert current into back
                    ResultSetCurrentFromId rsc = new ResultSetCurrentFromId(plugin, id);
                    if (rsc.resultSet()) {
                        Current current = rsc.getCurrent();
                        HashMap<String, Object> setb = new HashMap<>();
                        setb.put("world", current.location().getWorld().getKey().asString());
                        setb.put("x", current.location().getBlockX());
                        setb.put("y", current.location().getBlockY());
                        setb.put("z", current.location().getBlockZ());
                        setb.put("direction", current.direction().toString());
                        setb.put("submarine", (current.submarine()) ? 1 : 0);
                        HashMap<String, Object> whereb = new HashMap<>();
                        whereb.put("tardis_id", id);
                        plugin.getQueryFactory().doUpdate("back", setb, whereb);
                    }
                }
                case TEMPORAL -> {
                    plugin.getQueryFactory().insertControl(id, 11, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign es = (Sign) block.getState();
                    SignSide front = es.getSide(Side.FRONT);
                    front.line(0, Component.empty());
                    front.line(1, Component.text(plugin.getSigns().getStringList("temporal").getFirst()));
                    front.line(2, Component.text(plugin.getSigns().getStringList("temporal").get(1)));
                    front.line(3, Component.empty());
                    es.update();
                }
                case ADVANCED, STORAGE -> {
                    plugin.getQueryFactory().insertControl(id, Control.getUPDATE_CONTROLS().get(updateable.getName()), blockLocStr, secondary ? 1 : 0);
                    // check if player has storage record, and update the tardis_id field
                    plugin.getUtils().updateStorageId(uuid, id);
                    // always set the block type
                    block.setBlockData(TARDISConstants.BARRIER);
                    TARDISDisplayItem tdi = (updateable.equals(Updateable.ADVANCED)) ? TARDISBlockDisplayItem.ADVANCED_CONSOLE : TARDISBlockDisplayItem.DISK_STORAGE;
                    TARDISDisplayItemUtils.remove(block);
                    TARDISDisplayItemUtils.set(tdi, block, id);
                }
                case INFO -> {
                    plugin.getQueryFactory().insertControl(id, 13, blockLocStr, secondary ? 1 : 0);
                    // add text to sign
                    Sign s = (Sign) block.getState();
                    SignSide front = s.getSide(Side.FRONT);
                    front.line(0, Component.text("-----"));
                    front.line(1, Component.text("TARDIS"));
                    front.line(2, Component.text(plugin.getSigns().getStringList("info").getFirst()));
                    front.line(3, Component.text(plugin.getSigns().getStringList("info").get(1)));
                    s.update();
                }
                case THROTTLE -> {
                    plugin.getQueryFactory().insertControl(id, 39, blockLocStr, secondary ? 1 : 0);
                    Block rblock = block;
                    plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                        Repeater repeater = (Repeater) rblock.getBlockData();
                        repeater.setLocked(true);
                        repeater.setDelay(4);
                        rblock.setBlockData(repeater);
                    }, 2L);
                }
                case SMELT, FUEL -> new TARDISSmelterCommand(plugin).addDropChest(player, updateable, id, block);
                case UNSORTED -> new TARDISVaultCommand(plugin).addDropChest(player, id, block, SmelterChest.UNSORTED);
                case KITCHEN -> new TARDISVaultCommand(plugin).addDropChest(player, id, block, SmelterChest.KITCHEN);
                case SURGERY -> new TARDISVaultCommand(plugin).addDropChest(player, id, block, SmelterChest.SURGERY);
                case VAULT -> new TARDISVaultCommand(plugin).addDropChest(player, id, block, SmelterChest.DROP);
                // GENERATOR, DISPENSER, HANDBRAKE, ZERO, RELATIVITY_DIFFERENTIATOR
                default -> plugin.getQueryFactory().insertControl(id, Control.getUPDATE_CONTROLS().get(updateable.getName()), blockLocStr, secondary ? 1 : 0);
            }
            // wax any signs, except the keyboard!
            if (Tag.SIGNS.isTagged(blockType) && !updateable.equals(Updateable.KEYBOARD)) {
                Sign s = (Sign) block.getState();
                s.setWaxed(true);
                s.update();
            }
            if (!updateable.equals(Updateable.FUEL) && !updateable.equals(Updateable.SMELT)) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "UPDATE_SET", updateable.getName());
            }
            TARDISSudoTracker.SUDOERS.remove(playerUUID);
        }
    }
}
