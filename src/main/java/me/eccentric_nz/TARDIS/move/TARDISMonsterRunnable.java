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
package me.eccentric_nz.TARDIS.move;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.ARS.ARSMethods;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.builders.interior.TARDISInteriorPositioning;
import me.eccentric_nz.TARDIS.builders.interior.TIPSData;
import me.eccentric_nz.TARDIS.database.resultset.*;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.lazarus.LazarusVariants;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISSounds;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import me.eccentric_nz.tardisweepingangels.TARDISWeepingAngels;
import me.eccentric_nz.tardisweepingangels.equip.Equipper;
import me.eccentric_nz.tardisweepingangels.monsters.daleks.DalekEquipment;
import me.eccentric_nz.tardisweepingangels.monsters.silent.SilentEquipment;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.entity.*;
import org.bukkit.entity.Villager.Profession;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * @author eccentric_nz
 */
public class TARDISMonsterRunnable implements Runnable {

    private final TARDIS plugin;
    private final List<EntityType> monsters = new ArrayList<>();

    public TARDISMonsterRunnable(TARDIS plugin) {
        this.plugin = plugin;
        monsters.add(EntityType.BOGGED);
        monsters.add(EntityType.CAVE_SPIDER);
        monsters.add(EntityType.CREEPER);
        monsters.add(EntityType.ENDERMAN);
        monsters.add(EntityType.ENDERMITE);
        monsters.add(EntityType.FROSTBITE);
        monsters.add(EntityType.HOGLIN);
        monsters.add(EntityType.HUSK);
        monsters.add(EntityType.PARCHED);
        monsters.add(EntityType.PIGLIN);
        monsters.add(EntityType.PILLAGER);
        monsters.add(EntityType.SILVERFISH);
        monsters.add(EntityType.SLIME);
        monsters.add(EntityType.SKELETON);
        monsters.add(EntityType.SPIDER);
        monsters.add(EntityType.STRAY);
        monsters.add(EntityType.VEX);
        monsters.add(EntityType.VINDICATOR);
        monsters.add(EntityType.WITCH);
        monsters.add(EntityType.WITHER_SKELETON);
        monsters.add(EntityType.ZOGLIN);
        monsters.add(EntityType.ZOMBIE);
        monsters.add(EntityType.ZOMBIE_VILLAGER);
        monsters.add(EntityType.ZOMBIFIED_PIGLIN);
        if (this.plugin.getConfig().getBoolean("allow.guardians")) {
            monsters.add(EntityType.GUARDIAN);
        }
    }

    @Override
    public void run() {
        // get open portals
        for (Map.Entry<Location, TARDISTeleportLocation> map : plugin.getTrackerKeeper().getPortals().entrySet()) {
            // only portals in police box worlds
            if (map.getKey().getWorld().getKey().getKey().contains("tardis")) {
                continue;
            }
            if (map.getValue().isAbandoned()) {
                continue;
            }
            // only police boxes that are not hidden
            ResultSetForceFieldCheck hidden = new ResultSetForceFieldCheck(plugin, map.getValue().getTardisId());
            if (hidden.isHidden()) {
                continue;
            }
            // skip if the forcefield is on
            if (plugin.getConfig().getInt("allow.force_field") > 0 && plugin.getTrackerKeeper().getActiveForceFields().containsKey(hidden.getUuid())) {
                continue;
            }
            Collection<Entity> entities = map.getKey().getWorld().getNearbyEntities(map.getKey(), 16, 16, 16);
            boolean found = false;
            if (entities.isEmpty()) {
                continue;
            }
            // check if a Time Lord or companion is near
            boolean take_action = true;
            for (Entity e : entities) {
                if (e instanceof Player player && isTimelord(map.getValue().getTardisId(), player)) {
                    take_action = false;
                    break;
                }
            }
            // nobody there so continue
            if (!take_action) {
                continue;
            }
            // decide what moves before changing anything - a monster riding a monster travels with its vehicle
            List<Entity> movers = entities.stream()
                    .filter(e -> monsters.contains(e.getType()))
                    .filter(e -> e.getVehicle() == null || !monsters.contains(e.getVehicle().getType()))
                    .toList();
            for (Entity e : movers) {
                found = true;
                moveMonster(map.getValue(), (LivingEntity) e);
            }
            if (!found && plugin.getConfig().getBoolean("preferences.spawn_random_monsters")) {
                // spawn a random mob inside TARDIS?
                // 25% chance + must not be peaceful, a Mooshroom biome or WG mob-spawning: deny
                if (TARDISConstants.RANDOM.nextInt(4) == 0 && canSpawn(map.getKey(), TARDISConstants.RANDOM.nextInt(4))) {
                    HashMap<String, Object> wheret = new HashMap<>();
                    wheret.put("tardis_id", map.getValue().getTardisId());
                    ResultSetTardis rs = new ResultSetTardis(plugin, wheret, "", false);
                    if (rs.resultSet() && rs.getTardis().getMonsters() < plugin.getConfig().getInt("preferences.spawn_limit")) {
                        // choose a random monster
                        EntityType type = monsters.get(TARDISConstants.RANDOM.nextInt(monsters.size()));
                        spawnMonster(map.getValue(), type);
                    }
                }
            }
        }
    }

    private boolean canSpawn(Location l, int r) {
        // get biome
        Biome biome = l.getBlock().getRelative(plugin.getGeneralKeeper().getFaces().get(r), 6).getBiome();
        if (biome.equals(Biome.MUSHROOM_FIELDS)) {
            return false;
        }
        // worldguard
        if (plugin.isWorldGuardOnServer() && !plugin.getWorldGuardUtils().mobsCanSpawnAtLocation(l)) {
            return false;
        }
        // difficulty
        return !l.getWorld().getDifficulty().equals(Difficulty.PEACEFUL);
    }

    /**
     * Teleports an existing monster (and anything riding it) into the TARDIS.
     */
    private void moveMonster(TARDISTeleportLocation tpl, LivingEntity monster) {
        Location destination = getDestination(tpl, monster.getType());
        if (destination == null) {
            return;
        }
        // work out the name while it is still wearing its passengers
        String displayName = getDisplayName(monster);
        boolean silent = displayName.equals("Silent");
        List<Entity> passengers = monster.getPassengers();
        monster.eject();
        monster.leaveVehicle();
        monster.teleportAsync(destination).thenAccept(success -> {
            if (!success) {
                passengers.forEach(monster::addPassenger);
                return;
            }
            for (Entity passenger : passengers) {
                if (silent && passenger.getType() == EntityType.GUARDIAN) {
                    passenger.remove();
                    new Equipper(Monster.SILENT, monster, false).setHelmetAndInvisibility();
                    SilentEquipment.setGuardian(monster);
                } else {
                    passenger.teleportAsync(destination).thenAccept(moved -> {
                        if (moved) {
                            monster.addPassenger(passenger);
                        }
                    });
                }
            }
            // disguises need to be applied again in the new world
            if (monster instanceof Skeleton skeleton && plugin.getConfig().getBoolean("modules.weeping_angels") && isDalek(skeleton)) {
                DalekEquipment.set(skeleton, false);
            }
            announce(tpl, destination, displayName);
        });
    }

    /**
     * Spawns a new random monster inside the TARDIS.
     */
    private void spawnMonster(TARDISTeleportLocation tpl, EntityType type) {
        Location destination = getDestination(tpl, type);
        if (destination == null) {
            return;
        }
        // load the chunk
        destination.getChunk().load();
        plugin.setTardisSpawn(true);
        Entity entity = destination.getWorld().spawnEntity(destination, type);
        String displayName = TARDISStringUtils.uppercaseFirst(type.toString().toLowerCase(Locale.ROOT));
        if (entity instanceof Zombie zombie && !(entity instanceof PigZombie)) {
            zombie.setAdult();
        }
        if (entity instanceof ZombieVillager zombieVillager) {
            Profession profession = LazarusVariants.VILLAGER_PROFESSIONS.get(TARDISConstants.RANDOM.nextInt(LazarusVariants.VILLAGER_PROFESSIONS.size()));
            zombieVillager.setVillagerProfession(profession);
            displayName = "Zombie " + TARDISStringUtils.uppercaseFirst(profession.toString().toLowerCase(Locale.ROOT));
        }
        announce(tpl, destination, displayName);
    }

    /**
     * Guardians go to a pool (or nowhere), others to the door, or the repeater if the TARDIS is empty.
     */
    private Location getDestination(TARDISTeleportLocation tpl, EntityType type) {
        if (type == EntityType.GUARDIAN) {
            return getPool(tpl);
        }
        if (!isOccupied(tpl.getTardisId())) {
            HashMap<String, Object> where = new HashMap<>();
            where.put("tardis_id", tpl.getTardisId());
            where.put("type", 5);
            where.put("secondary", 0);
            ResultSetControls rsc = new ResultSetControls(plugin, where, false);
            if (rsc.resultSet()) {
                return TARDISStaticLocationGetters.getLocationFromDB(rsc.getLocation()).add(0.5d, 0.125d, 0.5d);
            }
        }
        return tpl.getLocation().clone();
    }

    private Location getPool(TARDISTeleportLocation tpl) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", tpl.getTardisId());
        ResultSetARS rsa = new ResultSetARS(plugin, where);
        if (!rsa.resultSet()) {
            return null;
        }
        // check there is a pool
        String[][][] grid = ARSMethods.getGridFromJSON(rsa.getJson());
        for (int l = 0; l < grid.length; l++) {
            for (int r = 0; r < grid[l].length; r++) {
                for (int c = 0; c < grid[l][r].length; c++) {
                    if (!grid[l][r][c].equals("SNOW_BLOCK")) {
                        continue;
                    }
                    // need to get the console location - will be different for non-TIPS TARDISes
                    HashMap<String, Object> wheret = new HashMap<>();
                    wheret.put("tardis_id", tpl.getTardisId());
                    ResultSetTardis rs = new ResultSetTardis(plugin, wheret, "", false);
                    if (!rs.resultSet()) {
                        return null;
                    }
                    int pos = rs.getTardis().getTIPS();
                    int tx = 0, tz = 0;
                    if (pos != -1) {
                        // tips slot
                        TIPSData coords = new TARDISInteriorPositioning(plugin).getTIPSData(pos);
                        tx = coords.getCentreX();
                        tz = coords.getCentreZ();
                    }
                    return new Location(tpl.getLocation().getWorld(), tx + ((r - 4) * 16) + 8, 51 + (l * 16), tz + ((c - 4) * 16) + 8);
                }
            }
        }
        return null;
    }

    private boolean isOccupied(int id) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", id);
        return new ResultSetTravellers(plugin, where, false).resultSet();
    }

    /**
     * Rings the cloister bell, or messages the Time Lord, and counts the monster.
     */
    private void announce(TARDISTeleportLocation tpl, Location location, String displayName) {
        // update monsters count in database
        plugin.getQueryFactory().doMonsterIncrement(tpl.getTardisId());
        if (isOccupied(tpl.getTardisId())) {
            TARDISSounds.playTARDISSound(location, "tardis_cloister_bell", 10.0f);
            return;
        }
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", tpl.getTardisId());
        ResultSetTardis rs = new ResultSetTardis(plugin, where, "", false);
        if (rs.resultSet()) {
            Player player = plugin.getServer().getPlayer(rs.getTardis().getUuid());
            if (player != null) {
                plugin.getMessenger().send(player, TardisModule.TARDIS, "MONSTER", displayName);
            }
        }
    }

    private String getDisplayName(LivingEntity monster) {
        boolean twa = plugin.getConfig().getBoolean("modules.weeping_angels");
        EntityType type = monster.getType();
        String name = TARDISStringUtils.uppercaseFirst(type.toString().toLowerCase(Locale.ROOT));
        return switch (type) {
            case CREEPER -> ((Creeper) monster).isPowered() ? "Charged Creeper" : "Creeper";
            case ENDERMAN -> twa && !monster.getPassengers().isEmpty() && monster.getPassengers().getFirst().getType() == EntityType.GUARDIAN ? "Silent" : name;
            case ZOMBIFIED_PIGLIN -> getAlienName(monster, twa, "Zombified Piglin", "Ice Warrior", "Strax");
            case SKELETON, STRAY -> getAlienName(monster, twa, name, "Dalek", "Silurian", "Weeping Angel");
            case WITHER_SKELETON -> "Wither Skeleton";
            case HUSK, ZOMBIE -> getAlienName(monster, twa, name, "Cyberman", "Empty Child", "Sontaran", "Vashta Nerada", "Zygon");
            case ZOMBIE_VILLAGER -> "Zombie Villager";
            case PILLAGER, PIGLIN, VINDICATOR -> TARDISStringUtils.uppercaseFirst(type.toString());
            default -> name;
        };
    }

    /**
     * The name of the alien whose head the monster is wearing, if any.
     */
    private String getAlienName(LivingEntity monster, boolean twa, String fallback, String... aliens) {
        if (twa && monster.getEquipment() != null && monster.getEquipment().getHelmet().hasData(DataComponentTypes.CUSTOM_NAME)) {
            String helmet = ComponentUtils.stripColour(monster.getEquipment().getHelmet().getData(DataComponentTypes.CUSTOM_NAME));
            for (String alien : aliens) {
                if (helmet.equals(alien + " Head")) {
                    return alien;
                }
            }
        }
        return fallback;
    }

    private boolean isTimelord(int id, Player player) {
        ResultSetCompanions rsc = new ResultSetCompanions(plugin, id);
        return (rsc.getCompanions().contains(player.getUniqueId()));
    }

    private boolean isDalek(Skeleton skeleton) {
        return skeleton.getPersistentDataContainer().has(TARDISWeepingAngels.DALEK, PersistentDataType.INTEGER);
    }
}
