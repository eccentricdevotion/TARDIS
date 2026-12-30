/*
 *  Copyright 2014 eccentric_nz.
 */
package me.eccentric_nz.tardisvortexmanipulator.listeners;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.enumeration.Flag;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.travel.random.TARDISRandomiserCircuit;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.protection.Parameters;
import me.eccentric_nz.tardisvortexmanipulator.TVMUtils;
import me.eccentric_nz.tardisvortexmanipulator.database.TVMQueryFactory;
import me.eccentric_nz.tardisvortexmanipulator.database.TVMResultSetManipulator;
import me.eccentric_nz.tardisvortexmanipulator.gui.TVMGUI;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author eccentric_nz
 */
public class TVMEquipListener implements Listener {

    private final TARDIS plugin;

    public TVMEquipListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!action.equals(Action.RIGHT_CLICK_AIR) && !action.equals(Action.LEFT_CLICK_AIR)) {
            return;
        }
        Player player = event.getPlayer();
        if (!TARDISPermission.hasPermission(player, "vm.teleport")) {
            return;
        }
        ItemStack is = player.getInventory().getItemInMainHand();
        if (ComponentUtils.isNamed(is, "Vortex Manipulator")) {
            // get tachyon level
            TVMResultSetManipulator rs = new TVMResultSetManipulator(plugin, player.getUniqueId().toString());
            if (rs.resultSet()) {
                if (action.equals(Action.RIGHT_CLICK_AIR)) {
                    // open gui
                    player.openInventory(new TVMGUI(plugin, rs.getTachyonLevel()).getInventory());
                } else if (plugin.getVortexConfig().getBoolean("allow.look_at_block") && TARDISPermission.hasPermission(player, "vm.lookatblock")) {
                    UUID uuid = player.getUniqueId();
                    int maxDistance = plugin.getVortexConfig().getInt("max_look_at_distance");
                    Location bl = player.getTargetBlock(plugin.getGeneralKeeper().getTransparent(), maxDistance).getLocation();
                    bl.add(0.0d, 1.0d, 0.0d);
                    List<Player> players = new ArrayList<>();
                    players.add(player);
                    if (plugin.getVortexConfig().getBoolean("allow.multiple")) {
                        player.getNearbyEntities(0.5d, 0.5d, 0.5d).forEach((e) -> {
                            if (e instanceof Player && !e.getUniqueId().equals(uuid)) {
                                players.add((Player) e);
                            }
                        });
                    }
                    int required = plugin.getVortexConfig().getInt("tachyon_use.travel.to_block");
                    int actual = required * players.size();
                    if (!TVMUtils.checkTachyonLevel(uuid.toString(), actual)) {
                        plugin.getMessenger().send(player, TardisModule.VORTEX_MANIPULATOR, "VM_NEED_TACHYON", actual);
                        return;
                    }
                    plugin.getMessenger().send(player, TardisModule.VORTEX_MANIPULATOR, "VM_STANDBY");
                    // Random malfunction
                    if (TARDISConstants.RANDOM.nextInt(100) < plugin.getVortexConfig().getInt("block_travel_malfunction_chance")) {
                        plugin.debug(player.displayName() + " has malfunctioned");
                        Parameters params = new Parameters(player, Flag.getAPIFlags());
                        Location location = null;
                        // since the TARDIS api is a little funky at times, retry up to ten times if a location isn't found
                        // this will exponentially increase the accuracy of the configured chance
                        int retries = 0;
                        while (location == null) {
                            location = new TARDISRandomiserCircuit(plugin).getRandomLocation(plugin.getUtils().getWorlds(), null, params);
                            retries++;
                            if (retries >= 10) {
                                break;
                            }
                        }
                        // check to ensure we have a valid alternate location before triggering the malfunction
                        // for this reason the actual malfunction rate may be lower than configured
                        if (location != null) {
                            plugin.getMessenger().send(player, TardisModule.VORTEX_MANIPULATOR, "VM_MALFUNCTION");
                            bl = location;
                        }
                    }
                    TVMUtils.movePlayers(players, bl, player.getLocation().getWorld());
                    // remove tachyons
                    new TVMQueryFactory(plugin).alterTachyons(uuid.toString(), -actual);
                }
            }
        }
    }
}
