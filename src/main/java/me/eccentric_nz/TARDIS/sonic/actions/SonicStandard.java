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
package me.eccentric_nz.TARDIS.sonic.actions;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetControls;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetDoors;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.type.Gate;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SonicStandard {

    private static final List<Material> distance = new ArrayList<>();

    static {
        distance.addAll(Tag.BUTTONS.getValues());
        distance.addAll(Tag.DOORS.getValues());
        distance.addAll(Tag.FENCE_GATES.getValues());
        distance.add(Material.LEVER);
    }

    public static void action(TARDIS plugin, Player player, long now) {
        Block targetBlock = player.getTargetBlock(plugin.getGeneralKeeper().getTransparent(), 50).getLocation().getBlock();
        Material blockType = targetBlock.getType();
        if (distance.contains(blockType)) {
            SonicSound.playSonicSound(plugin, player, now, 600L, "sonic_short", 1.0f);
            // not protected doors - WorldGuard / GriefPrevention  / Towny
            if (SonicRespect.checkBlock(plugin, player, targetBlock)) {
                if (Tag.DOORS.isTagged(blockType)) {
                    Block lowerdoor;
                    Bisected bisected = (Bisected) targetBlock.getBlockData();
                    if (bisected.getHalf().equals(Bisected.Half.TOP)) {
                        lowerdoor = targetBlock.getRelative(BlockFace.DOWN);
                    } else {
                        lowerdoor = targetBlock;
                    }
                    // is it a TARDIS door?
                    HashMap<String, Object> where = new HashMap<>();
                    String doorloc = lowerdoor.getLocation().getWorld().getKey().asString() + ":" + lowerdoor.getLocation().getBlockX() + ":" + lowerdoor.getLocation().getBlockY() + ":" + lowerdoor.getLocation().getBlockZ();
                    where.put("door_location", doorloc);
                    ResultSetDoors rs = new ResultSetDoors(plugin, where, false);
                    if (rs.resultSet()) {
                        return;
                    }
                    if (!plugin.getTrackerKeeper().getSonicDoors().contains(player.getUniqueId())) {
                        Openable openable = (Openable) lowerdoor.getBlockData();
                        boolean open = !openable.isOpen();
                        openable.setOpen(open);
                        lowerdoor.setBlockData(openable, true);
                        if (blockType.equals(Material.IRON_DOOR)) {
                            plugin.getTrackerKeeper().getSonicDoors().add(player.getUniqueId());
                            // return the door to its previous state after 3 seconds
                            plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                                openable.setOpen(!open);
                                lowerdoor.setBlockData(openable, true);
                                plugin.getTrackerKeeper().getSonicDoors().remove(player.getUniqueId());
                            }, 60L);
                        }
                    }
                }
                if (Tag.BUTTONS.isTagged(blockType) || blockType == Material.LEVER) {
                    if (blockType == Material.LEVER) {
                        // check if it's a handbrake
                        HashMap<String, Object> whereh = new HashMap<>();
                        whereh.put("type", 0);
                        whereh.put("location", targetBlock.getLocation().toString());
                        ResultSetControls rsc = new ResultSetControls(plugin, whereh, false);
                        if (rsc.resultSet()) {
                            new SonicHandbrake(plugin).process(rsc.getTardis_id(), player, targetBlock);
                        } else {
                            powerSurroundingBlock(targetBlock, player);
                        }
                    } else {
                        powerSurroundingBlock(targetBlock, player);
                    }
                }
                if (Tag.FENCE_GATES.isTagged(blockType)) {
                    Gate gate = (Gate) targetBlock.getBlockData();
                    gate.setOpen(!gate.isOpen());
                    targetBlock.setBlockData(gate, true);
                }
            }
        } else {
            SonicSound.playSonicSound(plugin, player, now, 3050L, "sonic_screwdriver", 1.0f);
        }
    }

    private static void powerSurroundingBlock(Block block, Player player) {
        TARDIS.plugin.getTardisHelper().setPowerableBlockInteract(block, player);
    }
}
