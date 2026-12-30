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
package me.eccentric_nz.TARDIS.handles;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.commands.handles.TeleportCommand;
import me.eccentric_nz.TARDIS.control.TARDISPowerButton;
import me.eccentric_nz.TARDIS.control.actions.LightSwitchAction;
import me.eccentric_nz.TARDIS.database.data.Program;
import me.eccentric_nz.TARDIS.database.data.Tardis;
import me.eccentric_nz.TARDIS.database.resultset.*;
import me.eccentric_nz.TARDIS.siegemode.SiegeMode;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.TARDIS.utility.TARDISStaticUtils;
import org.bukkit.block.Block;
import org.bukkit.block.data.Powerable;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Programming is a process used by Cybermen to control humans. To program a
 * human, the person has to be dead. A control is installed in the person,
 * powered by electricity, turning the person into an agent of the Cybermen.
 * Control over programmed humans can be shorted out by another signal, but that
 * kills whatever might be left of the person.
 * <p>
 * Runs a program disk for a player. Must be called on the main server thread.
 *
 * @author eccentric_nz
 */
public class HandlesProcessor implements HandlesHost {

    private final TARDIS plugin;
    private final Program program;
    private final Player player;
    private final int pid;
    private final Player visitor;
    private int id = -1;

    public HandlesProcessor(TARDIS plugin, Program program, Player player, int pid) {
        this(plugin, program, player, pid, player);
    }

    /**
     * @param visitor whoever caused the event, which may be a companion
     */
    HandlesProcessor(TARDIS plugin, Program program, Player player, int pid, Player visitor) {
        this.visitor = visitor;
        this.plugin = plugin;
        this.program = program;
        this.player = player;
        this.pid = pid;
    }

    /**
     * Run by the player: event programs are armed, other programs are executed immediately.
     */
    public void processDisk() {
        HandlesScript script = compile();
        if (script == null) {
            return;
        }
        if (script.trigger() != null) {
            arm(plugin, player.getUniqueId(), pid, script.trigger());
            plugin.getMessenger().handlesSend(player, "HANDLES_RUNNING");
        } else {
            plugin.getMessenger().handlesSend(player, "HANDLES_EXECUTE");
            run(script);
        }
    }

    /**
     * Records which event a program waits for, so that {@link HandlesEventListener} can find it. A null trigger disarms
     * the program. Only one program per event can be armed for each player.
     */
    static void arm(TARDIS plugin, UUID uuid, int pid, String trigger) {
        String event = trigger == null ? "" : trigger;
        if (trigger != null) {
            HashMap<String, Object> none = new HashMap<>();
            none.put("parsed", "");
            HashMap<String, Object> same = new HashMap<>();
            same.put("uuid", uuid.toString());
            same.put("parsed", event);
            plugin.getQueryFactory().doSyncUpdate("programs", none, same);
        }
        HashMap<String, Object> set = new HashMap<>();
        set.put("parsed", event);
        HashMap<String, Object> where = new HashMap<>();
        where.put("program_id", pid);
        plugin.getQueryFactory().doSyncUpdate("programs", set, where);
    }

    /**
     * Run because the program's event happened.
     */
    void processEvent() {
        HandlesScript script = compile();
        if (script != null) {
            run(script);
        }
    }

    private HandlesScript compile() {
        try {
            return new HandlesCompiler(HandlesItems.tokenise(program.getInventory())).compile();
        } catch (HandlesProgramException e) {
            plugin.getMessenger().handlesMessage(player, e.getMessage());
            return null;
        }
    }

    private void run(HandlesScript script) {
        ResultSetTardisID rs = new ResultSetTardisID(plugin);
        if (!rs.fromUUID(player.getUniqueId().toString())) {
            return;
        }
        id = rs.getTardisId();
        try {
            new HandlesInterpreter(this, TARDISConstants.RANDOM).run(script);
        } catch (HandlesProgramException e) {
            plugin.getMessenger().handlesMessage(player, e.getMessage());
        }
    }

    private Tardis getTardis() {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        ResultSetTardis rs = new ResultSetTardis(plugin, where, "", false);
        if (!rs.resultSet()) {
            throw new HandlesProgramException("I can't find your TARDIS!");
        }
        return rs.getTardis();
    }

    @Override
    public int read(HandlesBlock sensor) {
        return switch (sensor) {
            case ARTRON -> {
                ResultSetTardisArtron rs = new ResultSetTardisArtron(plugin);
                yield rs.fromID(id) ? rs.getArtronLevel() : 0;
            }
            case X, Y, Z -> {
                ResultSetCurrentFromId rs = new ResultSetCurrentFromId(plugin, id);
                if (!rs.resultSet()) {
                    throw new HandlesProgramException("I don't know where the TARDIS is!");
                }
                var location = rs.getCurrent().location();
                yield sensor == HandlesBlock.X ? location.getBlockX() : sensor == HandlesBlock.Y ? location.getBlockY() : location.getBlockZ();
            }
            case DOOR -> {
                HashMap<String, Object> where = new HashMap<>();
                where.put("tardis_id", id);
                where.put("door_type", 0);
                ResultSetDoors rs = new ResultSetDoors(plugin, where, false);
                yield rs.resultSet() && rs.isLocked() ? 1 : 0;
            }
            case OPEN -> isDoorOpen() ? 1 : 0;
            case TIME_LORD -> isAboard(player.getUniqueId()) ? 1 : 0;
            case COMPANIONS -> companionsAboard().size();
            // the handbrake is off while the TARDIS is in the Time Vortex
            case FLYING -> getTardis().isHandbrakeOn() ? 0 : 1;
            case LANDED -> getTardis().isHandbrakeOn() ? 1 : 0;
            case HIDDEN -> getTardis().isHidden() ? 1 : 0;
            case LIGHTS -> getTardis().isLightsOn() ? 1 : 0;
            case POWER -> getTardis().isPoweredOn() ? 1 : 0;
            case SIEGE -> getTardis().isSiegeOn() ? 1 : 0;
            default -> throw new HandlesProgramException("I can't read " + sensor.name() + "!");
        };
    }

    private boolean isAboard(UUID uuid) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        where.put("uuid", uuid.toString());
        return new ResultSetTravellers(plugin, where, false).resultSet();
    }

    private List<Player> companionsAboard() {
        Tardis tardis = getTardis();
        List<Player> aboard = new ArrayList<>();
        for (Player other : plugin.getServer().getOnlinePlayers()) {
            if (!other.equals(player) && HandlesCompanions.includes(tardis.getCompanions(), other.getUniqueId()) && isAboard(other.getUniqueId())) {
                aboard.add(other);
            }
        }
        return aboard;
    }

    @Override
    public void say(HandlesBlock target, String message) {
        if (target == HandlesBlock.COMPANIONS) {
            companionsAboard().forEach(companion -> plugin.getMessenger().handlesMessage(companion, message));
        } else {
            plugin.getMessenger().handlesMessage(player, message);
        }
    }

    @Override
    public String visitorName() {
        return visitor.getName();
    }

    private boolean isDoorOpen() {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        where.put("door_type", 1);
        ResultSetDoors rs = new ResultSetDoors(plugin, where, false);
        if (rs.resultSet()) {
            Block door = TARDISStaticLocationGetters.getLocationFromDB(rs.getDoor_location()).getBlock();
            return TARDISStaticUtils.isDoorOpen(door);
        }
        return false;
    }

    @Override
    public void action(HandlesBlock selector, HandlesBlock action) {
        UUID uuid = player.getUniqueId();
        switch (selector) {
            case DOOR -> {
                switch (action) {
                    case OPEN -> player.performCommand("tardis door OPEN");
                    case CLOSE -> player.performCommand("tardis door CLOSE");
                    case LOCK -> console("handles lock " + uuid + " " + id + " true");
                    case UNLOCK -> console("handles unlock " + uuid + " " + id + " false");
                    default -> {
                    }
                }
            }
            case LIGHTS -> {
                Tardis tardis = getTardis();
                if ((action == HandlesBlock.ON) != tardis.isLightsOn()) {
                    new LightSwitchAction(plugin, id, tardis.isLightsOn(), player, tardis.getSchematic().getLights()).flickSwitch();
                }
            }
            case POWER -> power(action);
            case SIEGE -> {
                if ((action == HandlesBlock.ON) != getTardis().isSiegeOn()) {
                    new SiegeMode(plugin).toggleViaSwitch(id, player);
                }
            }
            default -> {
            }
        }
    }

    private void power(HandlesBlock action) {
        switch (action) {
            case ON, OFF -> {
                Tardis tardis = getTardis();
                if ((action == HandlesBlock.ON) != tardis.isPoweredOn() && plugin.getConfig().getBoolean("allow.power_down")) {
                    new TARDISPowerButton(plugin, id, player, tardis.getPreset(), tardis.isPoweredOn(), tardis.isHidden(), tardis.isLightsOn(), player.getLocation(), tardis.getArtronLevel(), tardis.getSchematic().getLights()).clickButton();
                }
            }
            case SHOW -> plugin.getMessenger().sendArtron(player, id, 0);
            case REDSTONE -> pulse();
            default -> {
            }
        }
    }

    /**
     * Gives a one second redstone pulse from the Handles button.
     */
    private void pulse() {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        where.put("type", 26);
        ResultSetControls rs = new ResultSetControls(plugin, where, false);
        if (!rs.resultSet()) {
            return;
        }
        Block block = TARDISStaticLocationGetters.getLocationFromBukkitString(rs.getLocation()).getBlock();
        if (block.getBlockData() instanceof Powerable button) {
            button.setPowered(true);
            block.setBlockData(button, true);
            plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                if (block.getBlockData() instanceof Powerable pressed) {
                    pressed.setPowered(false);
                    block.setBlockData(pressed, true);
                }
            }, 20L);
        }
    }

    @Override
    public void command(HandlesBlock command) {
        UUID uuid = player.getUniqueId();
        switch (command) {
            case HIDE -> player.performCommand("tardis hide");
            case REBUILD -> player.performCommand("tardis rebuild");
            case SCAN -> console("handles scan " + uuid + " " + id);
            case COME_HERE -> new TeleportCommand(plugin).beamMeUp(player);
            case TAKE_OFF -> {
                // player must be in TARDIS
                if (plugin.getUtils().inTARDISWorld(player.getLocation())) {
                    console("handles takeoff " + uuid + " " + id);
                }
            }
            case LAND -> console("handles land " + uuid + " " + id);
            default -> {
            }
        }
    }

    @Override
    public void travel(HandlesBlock kind, HandlesToken disk, Integer x, Integer y, Integer z) {
        new HandlesTravel(plugin, player, id, getTardis()).go(kind, disk, x, y, z);
    }

    private void console(String command) {
        plugin.getServer().dispatchCommand(plugin.getConsole(), command);
    }
}
