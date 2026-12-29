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
package me.eccentric_nz.TARDIS.lazarus.disguise;

import com.mojang.datafixers.util.Pair;
import me.eccentric_nz.TARDIS.TARDIS;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shows a disguised player their own disguise (visible in third person).
 * <p>
 * The player's own entity is made invisible on their client only, and a second, client-side only mob with its own entity
 * id follows them around. The mob is never added to the world.
 */
public class TARDISSelfDisguise {

    private static final int SHARED_FLAGS = 0;
    private static final byte INVISIBLE = 0x20;
    private static final double PLAYER_HALF_WIDTH = 0.3d;
    // extra space behind the player, larger values are safer when walking backwards, smaller values look better
    private static final double GAP = 0.05d;
    // also read from the netty thread
    private static final Map<UUID, TARDISSelfDisguise> ACTIVE = new ConcurrentHashMap<>();

    private final UUID uuid;
    private final TARDISDisguise disguise;
    private Entity mob;
    private World world;
    private BukkitTask task;

    private TARDISSelfDisguise(UUID uuid, TARDISDisguise disguise) {
        this.uuid = uuid;
        this.disguise = disguise;
    }

    public static void start(Player player, TARDISDisguise disguise) {
        stop(player);
        TARDISSelfDisguise self = new TARDISSelfDisguise(player.getUniqueId(), disguise);
        ACTIVE.put(self.uuid, self);
        self.task = Bukkit.getScheduler().runTaskTimer(TARDIS.plugin, self::tick, 1L, 1L);
    }

    public static void stop(Player player) {
        TARDISSelfDisguise self = ACTIVE.remove(player.getUniqueId());
        if (self == null) {
            return;
        }
        self.task.cancel();
        if (player.isOnline()) {
            ServerPlayer sp = ((CraftPlayer) player).getHandle();
            if (self.mob != null) {
                sp.connection.send(new ClientboundRemoveEntitiesPacket(self.mob.getId()));
            }
            // restore the real flags
            sp.connection.send(new ClientboundSetEntityDataPacket(sp.getId(), List.of(flags(serverFlags(sp)))));
        }
    }

    public static void stopAll() {
        for (UUID uuid : new ArrayList<>(ACTIVE.keySet())) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                stop(player);
            }
        }
    }

    /**
     * Stop the server from making a self-disguised player visible to themselves again when their flags change (sneaking,
     * sprinting, catching fire etc). Called from the netty thread.
     */
    static Object filter(UUID viewer, int viewerEntityId, Object packet) {
        if (!ACTIVE.containsKey(viewer) || !(packet instanceof ClientboundSetEntityDataPacket data) || data.id() != viewerEntityId) {
            return packet;
        }
        List<SynchedEntityData.DataValue<?>> values = new ArrayList<>(data.packedItems());
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i).id() == SHARED_FLAGS) {
                values.set(i, flags((byte) ((Byte) values.get(i).value() | INVISIBLE)));
                return new ClientboundSetEntityDataPacket(data.id(), values);
            }
        }
        return packet;
    }

    private static SynchedEntityData.DataValue<Byte> flags(byte value) {
        return new SynchedEntityData.DataValue<>(SHARED_FLAGS, EntityDataSerializers.BYTE, value);
    }

    private static byte serverFlags(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> values = player.getEntityData().getNonDefaultValues();
        if (values != null) {
            for (SynchedEntityData.DataValue<?> value : values) {
                if (value.id() == SHARED_FLAGS) {
                    return (Byte) value.value();
                }
            }
        }
        return 0;
    }

    private void tick() {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            ACTIVE.remove(uuid);
            task.cancel();
            return;
        }
        if (player.isDead()) {
            // the client discards its entities on respawn
            mob = null;
            return;
        }
        ServerPlayer sp = ((CraftPlayer) player).getHandle();
        if (mob == null || world != player.getWorld()) {
            spawn(player, sp);
        } else {
            move(player.getLocation());
            sp.connection.send(ClientboundEntityPositionSyncPacket.of(mob));
            sp.connection.send(new ClientboundRotateHeadPacket(mob, angle(mob.getYHeadRot())));
        }
    }

    private void spawn(Player player, ServerPlayer sp) {
        world = player.getWorld();
        mob = TARDISDisguise.createMobDisguise(disguise, world);
        if (mob == null) {
            stop(player);
            return;
        }
        if (mob instanceof Mob m) {
            m.setNoAi(true);
        }
        move(player.getLocation());
        sp.connection.send(new ClientboundAddEntityPacket(mob, 0, mob.blockPosition()));
        List<SynchedEntityData.DataValue<?>> values = mob.getEntityData().getNonDefaultValues();
        if (values != null) {
            sp.connection.send(new ClientboundSetEntityDataPacket(mob.getId(), values));
        }
        if (mob instanceof LivingEntity living) {
            List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack item = living.getItemBySlot(slot);
                if (!item.isEmpty()) {
                    equipment.add(Pair.of(slot, item));
                }
            }
            if (!equipment.isEmpty()) {
                sp.connection.send(new ClientboundSetEquipmentPacket(mob.getId(), equipment));
            }
        }
        sp.connection.send(new ClientboundSetEntityDataPacket(sp.getId(), List.of(flags((byte) (serverFlags(sp) | INVISIBLE)))));
    }

    /**
     * Place the mob just behind the player. This keeps its hit box out of the player's line of sight (otherwise it would
     * swallow every click) and stops the client from pushing the player out of it.
     */
    private void move(Location location) {
        double radians = Math.toRadians(location.getYaw());
        double dx = -Math.sin(radians);
        double dz = Math.cos(radians);
        double distance = (mob.getBbWidth() / 2.0d + PLAYER_HALF_WIDTH + GAP) / Math.max(Math.abs(dx), Math.abs(dz));
        mob.setPos(location.getX() - dx * distance, location.getY(), location.getZ() - dz * distance);
        float yaw = location.getYaw();
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setXRot(location.getPitch());
    }

    private static byte angle(float degrees) {
        return (byte) Math.floor(degrees * 256.0F / 360.0F);
    }
}
