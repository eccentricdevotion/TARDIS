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
package me.eccentric_nz.TARDIS.blueprints.trader;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.custommodels.keys.ChameleonVariant;
import me.eccentric_nz.TARDIS.enumeration.Room;
import me.eccentric_nz.TARDIS.skins.CharacterSkins;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class TimeLordTraderSpawner {

    private final TARDIS plugin;
    private final ItemStack type40;

    public TimeLordTraderSpawner(TARDIS plugin) {
        this.plugin = plugin;
        this.type40 = getType40();
    }

    private ItemStack getType40() {
        ItemStack is = ItemStack.of(Material.CLAY_BALL);
        is.editPersistentDataContainer(pdc -> pdc.set(plugin.getTimeLordUuidKey(), PersistentDataType.BOOLEAN, true));
        is.setData(DataComponentTypes.ITEM_MODEL, ChameleonVariant.TYPE_40_OPEN.getKey());
        return is;
    }

    public void spawn(World world) {
        Player player = getRandomPlayer(world);
        if (player != null && TARDISConstants.RANDOM.nextInt(10) == 0) {
            Location loc = player.getLocation();
            BlockPos playerPos = new BlockPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
            ServerLevel level = ((CraftWorld) world).getHandle();
            PoiManager poiManager = level.getPoiManager();
            Optional<BlockPos> poiPos = poiManager.find(p -> p.is(PoiTypes.MEETING.unwrapKey().get()), p -> true, playerPos, 48, PoiManager.Occupancy.ANY);
            BlockPos referencePos = poiPos.orElse(playerPos);
            BlockPos spawnPosition = findSpawnPositionNear(level, referencePos);
            if (spawnPosition != null && hasEnoughSpace(level, spawnPosition)) {
                if (level.getBiome(spawnPosition).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
                    return;
                }
                Location biomeLocation = new Location(world, spawnPosition.getX(), spawnPosition.getY(), spawnPosition.getZ());
                spawn(biomeLocation);
            }
        }
    }

    public void spawn(Location location) {
        Mannequin mannequin = location.getWorld().spawn(location, Mannequin.class);
        // play a sound
        location.getWorld().playSound(location, Sound.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM, 1f, 0.5f);
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
            mannequin.setProfile(ResolvableProfile.resolvableProfile().name("").uuid(UUID.randomUUID())
                    .addProperty(new ProfileProperty("textures", CharacterSkins.RASSILON.value(), CharacterSkins.RASSILON.signature()))
                    .build()
            );
            mannequin.setSilent(true);
            mannequin.setAI(false);
            mannequin.setImmovable(true);
            mannequin.setMainHand(MainHand.RIGHT);
            mannequin.getEquipment().setItemInMainHand(ItemStack.of(Material.TOTEM_OF_UNDYING));
            // equip a type 40 TARDIS
            mannequin.getEquipment().setHelmet(type40);
            // set trades in PDC
            String trades = getTrades(location);
            mannequin.getPersistentDataContainer().set(plugin.getTimeLordUuidKey(), PersistentDataType.STRING, trades);
            mannequin.getPersistentDataContainer().set(plugin.getTradesKey(), PersistentDataType.INTEGER, 0);
            mannequin.getPersistentDataContainer().set(plugin.getDestroyKey(), PersistentDataType.LONG, System.currentTimeMillis());
        }, 5L);
    }

    private BlockPos findSpawnPositionNear(final LevelReader level, final BlockPos referencePosition) {
        BlockPos spawnPosition = null;
        SpawnPlacementType wanderingTraderSpawnType = SpawnPlacements.getPlacementType(EntityTypes.WANDERING_TRADER);
        for (int i = 0; i < 10; i++) {
            int xPosition = referencePosition.getX() + TARDISConstants.RANDOM.nextInt(48 * 2) - 48;
            int zPosition = referencePosition.getZ() + TARDISConstants.RANDOM.nextInt(48 * 2) - 48;
            int yPosition = level.getHeight(SpawnPlacements.getHeightmapType(EntityTypes.WANDERING_TRADER), xPosition, zPosition);
            BlockPos spawnPos = new BlockPos(xPosition, yPosition, zPosition);
            if (wanderingTraderSpawnType.isSpawnPositionOk(level, spawnPos, EntityTypes.WANDERING_TRADER)) {
                spawnPosition = spawnPos;
                break;
            }
        }
        return spawnPosition;
    }

    private boolean hasEnoughSpace(final BlockGetter level, final BlockPos spawnPos) {
        for (BlockPos pos : BlockPos.betweenClosed(spawnPos, spawnPos.offset(1, 2, 1))) {
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private Player getRandomPlayer(World world) {
        List<Player> players = world.getPlayers();
        return players.isEmpty() ? null : players.get(TARDISConstants.RANDOM.nextInt(players.size()));
    }

    public String getTrades(Location location) {
        Biome biome = location.getBlock().getBiome();
        List<Room> rooms = BiomeTrades.CHOICES.get(biome);
        Set<String> trades = new HashSet<>();
        if (rooms != null) {
            for (Room room : rooms) {
                trades.add(room.toString());
            }
        }
        while (trades.size() < 5) {
            Room r = Room.values()[TARDISConstants.RANDOM.nextInt(Room.values().length)];
            trades.add(r.toString());
        }
        return String.join(",", trades);
    }
}

