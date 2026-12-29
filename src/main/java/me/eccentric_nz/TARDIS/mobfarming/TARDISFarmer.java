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
package me.eccentric_nz.TARDIS.mobfarming;

import com.destroystokyo.paper.MaterialTags;
import com.mojang.datafixers.util.Pair;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.entity.Leashable;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.achievement.TARDISAchievementFactory;
import me.eccentric_nz.TARDIS.database.data.Farm;
import me.eccentric_nz.TARDIS.database.data.FarmPrefs;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetFarming;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetFarmingPrefs;
import me.eccentric_nz.TARDIS.enumeration.Advancement;
import me.eccentric_nz.TARDIS.enumeration.COMPASS;
import me.eccentric_nz.TARDIS.enumeration.InventoryManager;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.rooms.happy.HappyLocations;
import me.eccentric_nz.TARDIS.utility.TARDISMaterials;
import me.eccentric_nz.TARDIS.utility.TARDISMultiverseInventoriesChecker;
import me.eccentric_nz.TARDIS.utility.TARDISStaticLocationGetters;
import me.eccentric_nz.tardisweepingangels.utils.FollowerChecker;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.function.Consumer;

/**
 * Moves mobs near the Police Box into their TARDIS rooms. Mobs are teleported, so they keep their UUID, inventory,
 * trades, gossip, variant and so on without any of it being copied.
 *
 * @author eccentric_nz
 */
public class TARDISFarmer {

    private final TARDIS plugin;

    public TARDISFarmer(TARDIS plugin) {
        this.plugin = plugin;
    }

    /**
     * Moves farm mobs near the Police Box into the TARDIS, or swaps them for spawn eggs if there is no room for them.
     * Pets and followers are returned, to travel with the player.
     *
     * @return the pets and followers, or null if the worlds cannot share inventories
     */
    public PetsAndFollowers farmAnimals(Location l, COMPASS d, int id, Player p, String to, String from) {
        switch (d) {
            case NORTH -> l.add(0, 1, -1);
            case WEST -> l.add(-1, 1, 0);
            case SOUTH -> l.add(0, 1, 1);
            default -> l.add(1, 1, 0);
        }
        UUID uuid = p.getUniqueId();
        List<Entity> companions = new ArrayList<>();
        ResultSetFarming rs = new ResultSetFarming(plugin, id);
        if (rs.resultSet()) {
            Farm farm = rs.getFarming();
            ResultSetFarmingPrefs rsfp = new ResultSetFarmingPrefs(plugin, uuid.toString());
            FarmPrefs prefs = rsfp.resultSet() ? rsfp.getData() : new FarmPrefs(uuid, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true);
            boolean spawnEggs = plugin.getConfig().getBoolean("allow.spawn_eggs");
            int vacant = (!farm.happy().isEmpty() && prefs.shouldFarmHappyGhasts()) ? HappyGhastUtils.getFreeSlotCount(plugin, id) : 0;

            // 1. decide what goes where - nothing is changed yet
            Map<Entity, FarmMob> mobs = new LinkedHashMap<>();
            for (Entity entity : l.getWorld().getNearbyEntities(l, 4.5d, 4.5d, 4.5d)) {
                if (isOwnPet(entity, uuid)) {
                    // own parrots follow the parrot preference, cats and wolves always travel
                    if (!(entity instanceof Parrot) || prefs.shouldFarmParrots()) {
                        companions.add(entity);
                    }
                    continue;
                }
                if (isFollower(entity, uuid)) {
                    companions.add(entity);
                    continue;
                }
                FarmMob mob = FarmMob.of(entity.getType());
                if (mob == null || !mob.farmRoom.wanted.test(prefs)) {
                    continue;
                }
                // leave other people's tamed horses, llamas and parrots alone
                if ((entity instanceof AbstractHorse || entity instanceof Parrot) && entity instanceof Tameable t && t.isTamed()
                        && t.getOwner() != null && !t.getOwner().getUniqueId().equals(uuid)) {
                    continue;
                }
                if (mob.farmRoom.location.apply(farm).isEmpty() && !spawnEggs) {
                    plugin.getMessenger().send(p, TardisModule.TARDIS, mob.farmRoom.missing);
                    continue;
                }
                if (mob == FarmMob.HAPPY_GHAST && vacant-- <= 0) {
                    continue;
                }
                mobs.put(entity, mob);
            }
            ItemStack bucket = p.getInventory().getItemInOffHand();
            boolean hasFish = prefs.shouldFarmFish() && !farm.aquarium().isEmpty() && MaterialTags.FISH_BUCKETS.isTagged(bucket.getType());

            // 2. check the worlds can share inventories BEFORE touching anything
            if ((!mobs.isEmpty() || !companions.isEmpty() || hasFish)
                    && plugin.getInvManager() == InventoryManager.MULTIVERSE
                    && !TARDISMultiverseInventoriesChecker.checkWorldsCanShare(from, to)) {
                plugin.getMessenger().send(p, TardisModule.TARDIS, "WORLD_NO_FARM");
                plugin.getTrackerKeeper().getFarming().remove(uuid);
                return null;
            }

            // 3. move them
            TARDISAchievementFactory taf = plugin.getAchievementConfig().getBoolean("farm.enabled")
                    ? new TARDISAchievementFactory(plugin, p, Advancement.FARM, 19) : null;
            boolean dockFree = !farm.happy().isEmpty() && HappyGhastUtils.isDockFree(TARDISStaticLocationGetters.getLocationFromDB(farm.happy()));
            for (Map.Entry<Entity, FarmMob> entry : mobs.entrySet()) {
                Entity entity = entry.getKey();
                FarmMob mob = entry.getValue();
                String room = mob.farmRoom.location.apply(farm);
                Consumer<Entity> done = _ -> {
                    if (taf != null && mob.achievement() != null) {
                        taf.doAchievement(mob.achievement());
                    }
                };
                if (room.isEmpty()) {
                    // no room, give a spawn egg instead
                    p.getInventory().addItem(ItemStack.of(Material.valueOf(mob.name() + "_SPAWN_EGG")));
                    entity.remove();
                    done.accept(entity);
                } else if (entity instanceof HappyGhast ghast) {
                    if (dockFree) {
                        dockFree = false;
                        dockGhast(ghast, TARDISStaticLocationGetters.getLocationFromDB(room), p, done);
                    } else {
                        if (leashExtraGhast(ghast, TARDISStaticLocationGetters.getLocationFromDB(room), id)) {
                            done.accept(ghast);
                        }
                    }
                } else {
                    Location destination = TARDISStaticLocationGetters.getSpawnLocationFromDB(room).add(mob.x, 0, mob.z);
                    teleport(entity, destination, p, done);
                }
            }
            if (hasFish) {
                releaseFish(bucket, TARDISStaticLocationGetters.getSpawnLocationFromDB(farm.aquarium()), p);
            }
        }
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> plugin.getTrackerKeeper().getFarming().remove(uuid), 20L);
        return new PetsAndFollowers(companions);
    }

    public PetsAndFollowers exitPets(Player player) {
        UUID uuid = player.getUniqueId();
        List<Entity> companions = new ArrayList<>(player.getNearbyEntities(3.5D, 3.5D, 3.5D));
        companions.removeIf(entity -> !isOwnPet(entity, uuid) && !isFollower(entity, uuid));
        return new PetsAndFollowers(companions);
    }

    /**
     * Releases leads and riders, then teleports. Chunk loading is handled by teleportAsync.
     */
    private void teleport(Entity entity, Location destination, Player p, Consumer<Entity> after) {
        if (entity instanceof Leashable leashable && leashable.isLeashed()) {
            Entity holder = leashable.getLeashHolder();
            leashable.setLeashHolder(null);
            if (holder instanceof LeashHitch) {
                holder.remove();
            }
            p.getInventory().addItem(ItemStack.of(Material.LEAD));
        }
        entity.eject();
        entity.leaveVehicle();
        entity.teleportAsync(destination).thenAccept(success -> {
            if (!success) {
                return; // e.g. cancelled by another plugin - the mob stays where it was
            }
            if (entity instanceof Mob mob) {
                mob.setPersistenceRequired(true);
                mob.setPersistent(true);
            }
            if (entity instanceof Parrot parrot) {
                parrot.setSitting(false); // let them fly in the cage
            }
            after.accept(entity);
        });
    }

    private void dockGhast(HappyGhast ghast, Location dock, Player p, Consumer<Entity> after) {
        Boat boat = HappyGhastUtils.getLeashed(ghast) instanceof Boat b ? b : null;
        if (HappyGhastUtils.getLeashed(ghast) instanceof Leashable leashed) {
            leashed.setLeashHolder(null);
        }
        teleport(ghast, dock.clone().add(0, 1.75d, 0), p, e -> {
            after.accept(e);
            if (boat != null) {
                teleport(boat, dock, p, _ -> plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> boat.setLeashHolder(ghast), 2L));
            }
        });
    }

    /**
     * No dock free: the ghast is stored in a "dried ghast" on a lead.
     */
    private boolean leashExtraGhast(HappyGhast ghast, Location dock, int id) {
        int slot = HappyGhastUtils.nextFreeSlot(plugin, id);
        if (slot == -1) {
            return false;
        }
        Pair<Vector, BlockFace> pair = HappyLocations.VECTORS.get(slot);
        if (!HappyGhastUtils.setLeashed(dock.clone().add(pair.getFirst()), ghast, id, slot, pair.getSecond())) {
            return false;
        }
        HappyGhastUtils.setSlotOccupied(plugin, slot, id);
        return true;
    }

    private void releaseFish(ItemStack bucket, Location tank, Player p) {
        EntityType type = TARDISMaterials.fishMap.get(bucket.getType());
        switch (type) {
            case COD -> tank.add(3.0d, 1.5d, 3.0d);
            case PUFFERFISH -> tank.add(-3.0d, 1.5d, 3.0d);
            case SALMON -> tank.add(3.0d, 1.5d, -3.0d);
            default -> tank.add(-3.0d, 1.5d, -3.0d); // TROPICAL_FISH
        }
        tank.getChunk().load();
        plugin.setTardisSpawn(true);
        Entity fish = tank.getWorld().spawnEntity(tank, type);
        if (fish instanceof TropicalFish tropical) {
            tropical.setBodyColor(bucket.getData(DataComponentTypes.TROPICAL_FISH_BASE_COLOR));
            tropical.setPattern(bucket.getData(DataComponentTypes.TROPICAL_FISH_PATTERN));
            tropical.setPatternColor(bucket.getData(DataComponentTypes.TROPICAL_FISH_PATTERN_COLOR));
        }
        p.getInventory().setItemInOffHand(ItemStack.of(Material.BUCKET));
    }

    private boolean isOwnPet(Entity entity, UUID uuid) {
        return (entity instanceof Wolf || entity instanceof Cat || entity instanceof Parrot)
                && entity instanceof Tameable t && t.isTamed() && t.getOwner() != null && t.getOwner().getUniqueId().equals(uuid);
    }

    private boolean isFollower(Entity entity, UUID uuid) {
        if (entity.getType() != EntityType.HUSK || !plugin.getConfig().getBoolean("modules.weeping_angels")) {
            return false;
        }
        FollowerChecker fc = new FollowerChecker();
        fc.checkEntity(entity, uuid);
        return fc.isValid();
    }
}
