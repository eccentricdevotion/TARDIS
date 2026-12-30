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

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.advanced.CircuitChecker;
import me.eccentric_nz.TARDIS.advanced.DamageUtility;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.builders.exterior.BuildData;
import me.eccentric_nz.TARDIS.database.data.Current;
import me.eccentric_nz.TARDIS.database.data.Tardis;
import me.eccentric_nz.TARDIS.database.resultset.*;
import me.eccentric_nz.TARDIS.destroyers.DestroyData;
import me.eccentric_nz.TARDIS.enumeration.*;
import me.eccentric_nz.TARDIS.planets.TARDISWorldResolver;
import me.eccentric_nz.TARDIS.travel.TARDISTimeTravel;
import me.eccentric_nz.TARDIS.travel.TravelCostAndType;
import me.eccentric_nz.TARDIS.travel.random.TARDISRandomiserCircuit;
import me.eccentric_nz.TARDIS.utility.TARDISNumberParsers;
import me.eccentric_nz.TARDIS.utility.TARDISSounds;
import me.eccentric_nz.TARDIS.utility.protection.Parameters;
import me.eccentric_nz.tardischunkgenerator.custombiome.BiomeUtilities;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;

/**
 * Moves the TARDIS on behalf of a Handles program. Single use.
 */
class HandlesTravel {

    private final TARDIS plugin;
    private final Player player;
    private final UUID uuid;
    private final int id;
    private final Tardis tardis;

    HandlesTravel(TARDIS plugin, Player player, int id, Tardis tardis) {
        this.plugin = plugin;
        this.player = player;
        this.uuid = player.getUniqueId();
        this.id = id;
        this.tardis = tardis;
    }

    void go(HandlesBlock kind, HandlesToken disk, Integer x, Integer y, Integer z) {
        if (!TARDISPermission.hasPermission(player, "tardis.timetravel")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PERMS");
            return;
        }
        if (tardis.isSiegeOn()) {
            plugin.getMessenger().handlesMessage(player, "I can't travel while Siege Mode is on.");
            return;
        }
        if (plugin.getConfig().getBoolean("allow.power_down") && !tardis.isPoweredOn()) {
            plugin.getMessenger().handlesMessage(player, "I can't travel while the power is off.");
            return;
        }
        if (!plugin.getTrackerKeeper().getDestinationVortex().containsKey(id)
                && (plugin.getTrackerKeeper().getDematerialising().contains(id) || plugin.getTrackerKeeper().getInVortex().contains(id))) {
            plugin.getMessenger().handlesMessage(player, "The TARDIS is already travelling.");
            return;
        }
        // storage disks need a materialisation circuit, just like they do in the Advanced Console
        if (disk != null && plugin.getConfig().getBoolean("difficulty.circuits")) {
            CircuitChecker tcc = new CircuitChecker(plugin, id);
            tcc.getCircuits();
            if (!tcc.hasMaterialisation()) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "MAT_MISSING");
                return;
            }
        }
        ResultSetTardisArtron rsArtron = new ResultSetTardisArtron(plugin);
        if (!rsArtron.fromID(id)) {
            return;
        }
        int travel = plugin.getArtronConfig().getInt("travel");
        if (rsArtron.getArtronLevel() < travel) {
            plugin.getMessenger().handlesSend(player, "NOT_ENOUGH_ENERGY");
            return;
        }
        ResultSetCurrentFromId rsc = new ResultSetCurrentFromId(plugin, id);
        if (!rsc.resultSet()) {
            return;
        }
        Current current = rsc.getCurrent();
        COMPASS direction = current.direction();
        COMPASS nextDirection = current.direction();
        Location goto_loc = null;
        boolean sub = false;
        TravelType travelType = TravelType.SAVE;
        // the first line of lore on a storage disk names what is stored
        String first = "";
        if (disk != null) {
            if (disk.data().isEmpty()) {
                plugin.getMessenger().handlesMessage(player, "That disk is blank.");
                return;
            }
            first = disk.data().getFirst();
        }
        if (kind == null) {
            goto_loc = coordinates(current, x, y, z);
            if (goto_loc == null) {
                return;
            }
            travelType = x != null ? TravelType.COORDINATES : TravelType.RELATIVE_COORDINATES;
        } else {
            switch (kind) {
                case RANDOM -> {
                    Location random = new TARDISRandomiserCircuit(plugin).getRandomlocation(player, direction);
                    if (random != null) {
                        plugin.getTrackerKeeper().getHasRandomised().add(id);
                        plugin.getMessenger().handlesSend(player, "RANDOMISER");
                        goto_loc = random;
                        sub = plugin.getTrackerKeeper().getSubmarine().contains(id);
                    }
                    travelType = TravelType.RANDOM;
                }
                case HOME -> {
                    // get home location
                    HashMap<String, Object> wherehl = new HashMap<>();
                    wherehl.put("tardis_id", id);
                    ResultSetHomeLocation rsh = new ResultSetHomeLocation(plugin, wherehl);
                    if (!rsh.resultSet()) {
                        plugin.getMessenger().handlesSend(player, "HOME_NOT_FOUND");
                        return;
                    }
                    plugin.getMessenger().handlesSend(player, "TRAVEL_LOADED", "Home");
                    goto_loc = new Location(rsh.getWorld(), rsh.getX(), rsh.getY(), rsh.getZ());
                    nextDirection = rsh.getDirection();
                    sub = rsh.isSubmarine();
                    if (!rsh.getPreset().isEmpty()) {
                        // set the chameleon preset
                        HashMap<String, Object> wherep = new HashMap<>();
                        wherep.put("tardis_id", id);
                        HashMap<String, Object> setp = new HashMap<>();
                        setp.put("chameleon_preset", rsh.getPreset());
                        // set chameleon adaption to OFF
                        setp.put("adapti_on", 0);
                        plugin.getQueryFactory().doSyncUpdate("tardis", setp, wherep);
                    }
                    travelType = TravelType.HOME;
                }
                case RECHARGER -> {
                    Location recharger = getRecharger(current.location().getWorld(), player);
                    if (recharger != null) {
                        plugin.getMessenger().handlesSend(player, "RECHARGER_FOUND");
                        goto_loc = recharger;
                    } else {
                        plugin.getMessenger().handlesSend(player, "NO_MORE_SPOTS");
                        return;
                    }
                    travelType = TravelType.RECHARGER;
                }
                case AREA_DISK -> {
                    // check the current location is not in this area already
                    if (!plugin.getTardisArea().areaCheckInExile(first, current.location())) {
                        return;
                    }
                    // get a parking spot in this area
                    HashMap<String, Object> wherea = new HashMap<>();
                    wherea.put("area_name", first);
                    ResultSetAreas rsa = new ResultSetAreas(plugin, wherea, false, false);
                    if (!rsa.resultSet()) {
                        plugin.getMessenger().sendColouredCommand(player, "AREA_NOT_FOUND", "/tardis list areas", plugin);
                        return;
                    }
                    if ((!TARDISPermission.hasPermission(player, "tardis.area." + first) && !TARDISPermission.hasPermission(player, "tardis.area.*")) || (!player.isPermissionSet("tardis.area." + first) && !player.isPermissionSet("tardis.area.*"))) {
                        plugin.getMessenger().handlesSend(player, "TRAVEL_NO_AREA_PERM", first);
                        return;
                    }
                    Location l;
                    if (rsa.getArea().grid()) {
                        l = plugin.getTardisArea().getNextSpot(rsa.getArea().areaName());
                    } else {
                        l = plugin.getTardisArea().getSemiRandomLocation(rsa.getArea().areaId());
                    }
                    if (l == null) {
                        plugin.getMessenger().handlesSend(player, "NO_MORE_SPOTS");
                        return;
                    }
                    plugin.getMessenger().handlesSend(player, "TRAVEL_APPROVED", first);
                    goto_loc = l;
                    if (!rsa.getArea().direction().isEmpty()) {
                        nextDirection = COMPASS.valueOf(rsa.getArea().direction());
                    }
                    travelType = TravelType.AREA;
                }
                case BIOME_DISK -> {
                    // find a biome location
                    if (!TARDISPermission.hasPermission(player, "tardis.timetravel.biome")) {
                        plugin.getMessenger().handlesSend(player, "TRAVEL_NO_PERM_BIOME");
                        return;
                    }
                    if (current.location().getBlock().getBiome().getKey().value().toUpperCase(Locale.ROOT).equals(first)) {
                        return;
                    }
                    String upper = first.toUpperCase(Locale.ROOT);
                    NamespacedKey biomeKey = NamespacedKey.fromString(first.toLowerCase(Locale.ROOT));
                    Biome biome = biomeKey == null ? null : RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(biomeKey);
                    if (biome == null) {
                        // may have a pre-1.9 biome disk, do old biome lookup...
                        biome = OldBiomeLookup.OLD_BIOME_LOOKUP.get(upper);
                    }
                    if (biome == null) {
                        plugin.getMessenger().handlesSend(player, "BIOME_NOT_VALID");
                        return;
                    }
                    plugin.getMessenger().handlesSend(player, "BIOME_SEARCH");
                    Location nsob = BiomeUtilities.searchBiome(current.location().getWorld(), biome, current.location());
                    if (nsob == null) {
                        plugin.getMessenger().handlesSend(player, "BIOME_NOT_FOUND");
                        return;
                    } else {
                        if (!plugin.getPluginRespect().getRespect(nsob, new Parameters(player, Flag.getDefaultFlags()))) {
                            return;
                        }
                        World bw = nsob.getWorld();
                        // check location
                        while (!bw.getChunkAt(nsob).isLoaded()) {
                            bw.getChunkAt(nsob).load();
                        }
                        int[] start_loc = TARDISTimeTravel.getStartLocation(nsob, direction);
                        int tmp_y = nsob.getBlockY();
                        for (int up = 0; up < 10; up++) {
                            int count = TARDISTimeTravel.safeLocation(start_loc[0], tmp_y + up, start_loc[2], start_loc[1], start_loc[3], nsob.getWorld(), direction);
                            if (count == 0) {
                                nsob.setY(tmp_y + up);
                                break;
                            }
                        }
                        plugin.getMessenger().handlesSend(player, "BIOME_SET");
                        goto_loc = nsob;
                    }
                    travelType = TravelType.BIOME;
                }
                case PLAYER_DISK -> {
                    // get the player's location
                    if (TARDISPermission.hasPermission(player, "tardis.timetravel.player")) {
                        if (player.getName().equalsIgnoreCase(first)) {
                            plugin.getMessenger().handlesSend(player, "TRAVEL_NO_SELF");
                            return;
                        }
                        // get the player
                        Player to = plugin.getServer().getPlayer(first);
                        if (to == null) {
                            plugin.getMessenger().handlesSend(player, "NOT_ONLINE");
                            return;
                        }
                        UUID toUUID = to.getUniqueId();
                        // check the request to player's DND status
                        ResultSetPlayerPrefs rspp = new ResultSetPlayerPrefs(plugin, toUUID.toString());
                        if (rspp.resultSet() && rspp.isDND()) {
                            plugin.getMessenger().handlesSend(player, "DND", first);
                            return;
                        }
                        Location player_loc = to.getLocation();
                        if (plugin.getTardisArea().isInExistingArea(player_loc)) {
                            plugin.getMessenger().sendColouredCommand(player, "PLAYER_IN_AREA", "/tardistravel area [area name]", plugin);
                            return;
                        }
                        if (!plugin.getPluginRespect().getRespect(player_loc, new Parameters(player, Flag.getDefaultFlags()))) {
                            return;
                        }
                        if (!plugin.getPlanetsConfig().getBoolean("planets." + player_loc.getWorld().getKey().getKey() + ".time_travel")) {
                            plugin.getMessenger().handlesSend(player, "NO_WORLD_TRAVEL");
                            return;
                        }
                        World w = player_loc.getWorld();
                        int[] start_loc = TARDISTimeTravel.getStartLocation(player_loc, direction);
                        int count = TARDISTimeTravel.safeLocation(start_loc[0] - 3, player_loc.getBlockY(), start_loc[2], start_loc[1] - 3, start_loc[3], w, direction);
                        if (count > 0) {
                            plugin.getMessenger().handlesSend(player, "RESCUE_NOT_SAFE");
                            return;
                        }
                        goto_loc = player_loc;
                    } else {
                        plugin.getMessenger().handlesSend(player, "NO_PERM_PLAYER");
                        return;
                    }
                    travelType = TravelType.PLAYER;
                }
                case SAVE_DISK -> {
                    if (!TARDISPermission.hasPermission(player, "tardis.save")) {
                        plugin.getMessenger().handlesSend(player, "TRAVEL_NO_PERM_SAVE");
                        return;
                    }
                    if (disk.data().size() < 8) {
                        plugin.getMessenger().handlesMessage(player, "That disk has no saved location.");
                        return;
                    }
                    int sx = TARDISNumberParsers.parseInt(disk.data().get(2));
                    int sy = TARDISNumberParsers.parseInt(disk.data().get(3));
                    int sz = TARDISNumberParsers.parseInt(disk.data().get(4));
                    World world = TARDISWorldResolver.getFromString(disk.data().get(1).toLowerCase(Locale.ROOT));
                    if (world == null) {
                        plugin.getMessenger().handlesSend(player, "NO_WORLD_TRAVEL");
                        return;
                    }
                    if (current.location().getWorld().equals(world) && current.location().getBlockX() == sx && current.location().getBlockZ() == sz) {
                        return;
                    }
                    plugin.getMessenger().handlesSend(player, "LOC_SET");
                    goto_loc = new Location(world, sx, sy, sz);
                    nextDirection = COMPASS.valueOf(disk.data().get(6));
                    sub = Boolean.parseBoolean(disk.data().get(7));
                    applyPreset(disk.data().get(5));
                }
                default -> {
                }
            }
        }
        if (goto_loc != null) {
            fly(current, goto_loc, direction, nextDirection, sub, travel, travelType);
        }
    }

    /**
     * Sets the chameleon preset recorded on a save disk.
     */
    private void applyPreset(String preset) {
        boolean valid;
        if (preset.startsWith("ITEM")) {
            String[] split = preset.split(":");
            valid = split.length > 1 && plugin.getCustomModelConfig().getConfigurationSection("models").getKeys(false).contains(split[1]);
        } else {
            try {
                ChameleonPreset.valueOf(preset);
                valid = true;
            } catch (IllegalArgumentException e) {
                valid = false;
            }
        }
        if (!valid) {
            plugin.debug("Invalid PRESET value: " + preset);
            return;
        }
        HashMap<String, Object> set = new HashMap<>();
        set.put("chameleon_preset", preset);
        // set chameleon adaption to OFF
        set.put("adapti_on", 0);
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        plugin.getQueryFactory().doSyncUpdate("tardis", set, where);
    }

    /**
     * Checks that player chosen coordinates are somewhere the TARDIS may go.
     */
    private Location coordinates(Current current, Integer x, Integer y, Integer z) {
        if (!TARDISPermission.hasPermission(player, "tardis.timetravel.location")) {
            plugin.getMessenger().send(player, TardisModule.TARDIS, "NO_PERMS");
            return null;
        }
        World world = current.location().getWorld();
        Location location = new Location(world,
                x != null ? x : current.location().getBlockX(),
                y != null ? y : current.location().getBlockY(),
                z != null ? z : current.location().getBlockZ());
        if (!plugin.getPlanetsConfig().getBoolean("planets." + world.getKey().getKey() + ".time_travel")) {
            plugin.getMessenger().handlesSend(player, "NO_WORLD_TRAVEL");
            return null;
        }
        if (location.getBlockY() <= world.getMinHeight() || location.getBlockY() >= world.getMaxHeight() - 4 || !world.getWorldBorder().isInside(location)) {
            plugin.getMessenger().handlesMessage(player, "Those coordinates are outside the world.");
            return null;
        }
        if (!plugin.getPluginRespect().getRespect(location, new Parameters(player, Flag.getDefaultFlags()))) {
            return null;
        }
        world.getChunkAt(location).load();
        int[] start = TARDISTimeTravel.getStartLocation(location, current.direction());
        if (TARDISTimeTravel.safeLocation(start[0], location.getBlockY(), start[2], start[1], start[3], world, current.direction()) > 0) {
            plugin.getMessenger().handlesMessage(player, "It is not safe to land there.");
            return null;
        }
        return location;
    }

    private void fly(Current current, Location goto_loc, COMPASS direction, COMPASS nextDirection, boolean sub, int travel, TravelType travelType) {
        plugin.getTrackerKeeper().getHasDestination().put(id, new TravelCostAndType(travel, travelType));
        plugin.getTrackerKeeper().getRescue().remove(id);
        if (!plugin.getTrackerKeeper().getHasNotClickedHandbrake().contains(id)) {
            plugin.getTrackerKeeper().getHasNotClickedHandbrake().add(id);
            DamageUtility.run(plugin, DiskCircuit.MEMORY, id, player);
        }
        if (!plugin.getTrackerKeeper().getDestinationVortex().containsKey(id)) {
            // destroy police box
            DestroyData dd = new DestroyData();
            dd.setDirection(direction);
            dd.setLocation(current.location());
            dd.setPlayer(player);
            dd.setHide(false);
            dd.setOutside(false);
            dd.setSubmarine(current.submarine());
            dd.setTardisID(id);
            dd.setThrottle(SpaceTimeThrottle.NORMAL);
            // set handbrake off
            HashMap<String, Object> set = new HashMap<>();
            set.put("handbrake_on", 0);
            HashMap<String, Object> tid = new HashMap<>();
            tid.put("tardis_id", id);
            if (!tardis.isHidden()) {
                plugin.getPresetDestroyer().destroyPreset(dd);
                plugin.getTrackerKeeper().getDematerialising().add(dd.getTardisID());
                plugin.getTrackerKeeper().getInVortex().add(id);
                // play tardis_takeoff sfx
                TARDISSounds.playTARDISSound(current.location(), "tardis_takeoff");
            } else {
                plugin.getPresetDestroyer().removeBlockProtection(id);
                set.put("hidden", 0);
            }
            plugin.getQueryFactory().doUpdate("tardis", set, tid);
        }
        BuildData bd = new BuildData(uuid.toString());
        bd.setDirection(nextDirection);
        bd.setLocation(goto_loc);
        bd.setMalfunction(false);
        bd.setPlayer(player);
        bd.setRebuild(false);
        bd.setOutside(false);
        bd.setSubmarine(sub);
        bd.setTardisID(id);
        bd.setThrottle(SpaceTimeThrottle.NORMAL);
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
            // rebuild police box - needs to be a delay
            plugin.getPresetBuilder().buildPreset(bd);
            plugin.getTrackerKeeper().getInVortex().add(id);
            // play tardis_land sfx
            TARDISSounds.playTARDISSound(bd.getLocation(), "tardis_land");
            // set handbrake on
            HashMap<String, Object> seth = new HashMap<>();
            seth.put("handbrake_on", 1);
            HashMap<String, Object> wheret = new HashMap<>();
            wheret.put("tardis_id", id);
            plugin.getQueryFactory().doUpdate("tardis", seth, wheret);
        }, 500L);
        // set current
        HashMap<String, Object> setc = new HashMap<>();
        setc.put("world", goto_loc.getWorld().getKey().asString());
        setc.put("x", goto_loc.getBlockX());
        setc.put("y", goto_loc.getBlockY());
        setc.put("z", goto_loc.getBlockZ());
        setc.put("direction", nextDirection.toString());
        setc.put("submarine", (sub) ? 1 : 0);
        HashMap<String, Object> wherec = new HashMap<>();
        wherec.put("tardis_id", id);
        plugin.getQueryFactory().doUpdate("current", setc, wherec);
        // set back
        HashMap<String, Object> setb = new HashMap<>();
        setb.put("world", current.location().getWorld().getKey().asString());
        setb.put("x", current.location().getBlockX());
        setb.put("y", current.location().getBlockY());
        setb.put("z", current.location().getBlockZ());
        setb.put("direction", direction.toString());
        setb.put("submarine", (current.submarine()) ? 1 : 0);
        HashMap<String, Object> whereb = new HashMap<>();
        whereb.put("tardis_id", id);
        plugin.getQueryFactory().doUpdate("back", setb, whereb);
        // take energy
        HashMap<String, Object> wherea = new HashMap<>();
        wherea.put("tardis_id", id);
        plugin.getQueryFactory().alterEnergyLevel("tardis", -travel, wherea, player);
    }

    private Location getRecharger(World world, Player player) {
        Location l = null;
        HashMap<String, Object> wherea = new HashMap<>();
        wherea.put("world", world.getKey().asString());
        ResultSetAreas rsa = new ResultSetAreas(plugin, wherea, false, false);
        if (rsa.resultSet()) {
            String area = rsa.getArea().areaName();
            if (!TARDISPermission.hasPermission(player, "tardis.area." + area) || !player.isPermissionSet("tardis.area." + area)) {
                return null;
            }
            if (rsa.getArea().grid()) {
                l = plugin.getTardisArea().getNextSpot(area);
            } else {
                l = plugin.getTardisArea().getSemiRandomLocation(rsa.getArea().areaId());
            }
        }
        return l;
    }
}
