package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class DimensionPacketInterceptor extends ChannelDuplexHandler {

    private final CraftWorld whoniverse;

    public DimensionPacketInterceptor(TARDIS plugin) {
        this.whoniverse = ((CraftWorld) plugin.getServer().getWorld(Key.key("whoniverse")));
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof ClientboundLoginPacket loginPacket) {
            msg = rewriteLoginPacket(ctx, loginPacket);
        } else if (msg instanceof ClientboundRespawnPacket respawnPacket) {
            msg = rewriteRespawnPacket(ctx, respawnPacket);
        }
        super.write(ctx, msg, promise);
    }

    private ServerPlayer getServerPlayer(ChannelHandlerContext ctx) {
        if (ctx.pipeline().get("packet_handler") instanceof Connection connection) {
            PacketListener listener = connection.getPacketListener();
            if (listener instanceof ServerGamePacketListenerImpl gameListener) {
                return gameListener.player;
            }
        }
        return null;
    }

    private ClientboundLoginPacket rewriteLoginPacket(ChannelHandlerContext ctx, ClientboundLoginPacket original) {
        ServerPlayer player = getServerPlayer(ctx);
        if (player == null) {
            return original;
        }
        CommonPlayerSpawnInfo modifiedInfo = fakeSpawnInfo(player, original.commonPlayerSpawnInfo());
        if (modifiedInfo == original.commonPlayerSpawnInfo()) {
            return original;
        }
        return new ClientboundLoginPacket(
                original.playerId(),
                original.hardcore(),
                original.levels(),
                original.maxPlayers(),
                original.chunkRadius(),
                original.simulationDistance(),
                original.reducedDebugInfo(),
                original.showDeathScreen(),
                original.doLimitedCrafting(),
                modifiedInfo,
                original.onlineMode(),
                original.enforcesSecureChat()
        );
    }

    private ClientboundRespawnPacket rewriteRespawnPacket(ChannelHandlerContext ctx, ClientboundRespawnPacket original) {
        ServerPlayer player = getServerPlayer(ctx);
        if (player == null) {
            return original;
        }
        CommonPlayerSpawnInfo modifiedInfo = fakeSpawnInfo(player, original.commonPlayerSpawnInfo());
        if (modifiedInfo == original.commonPlayerSpawnInfo()) {
            return original;
        }
        return new ClientboundRespawnPacket(modifiedInfo, original.dataToKeep());
    }

    private CommonPlayerSpawnInfo fakeSpawnInfo(ServerPlayer player, CommonPlayerSpawnInfo originalInfo) {
        try (ServerLevel level = player.level()) {
            // check if the player is in our multi-region world
            if (!level.getWorld().equals(whoniverse)) {
                return originalInfo;
            }
            // look up which of the 6 regions the player's current/spawn coordinates are in
            Location loc = new Location(level.getWorld(), player.getX(), player.getY(), player.getZ());
            Optional<RegionAtmosphereConfig> atmosphereOpt = getRegionAtmosphereAt(loc);
            if (atmosphereOpt.isEmpty()) {
                return originalInfo; // not in a faked region; send untouched packet
            }
            RegionAtmosphereConfig atmosphere = atmosphereOpt.get();
            // fetch the custom DimensionType Holder from the server's registry
            Registry<DimensionType> dimRegistry = level.registryAccess().lookup(Registries.DIMENSION_TYPE).get();
            Holder<DimensionType> customDimHolder = dimRegistry.getOrThrow(atmosphere.dimensionTypeKey());
            ResourceKey<Level> fakeLevelKey = ResourceKey.create(Registries.DIMENSION, atmosphere.fakeDimensionId());
            return new CommonPlayerSpawnInfo(
                    customDimHolder,
                    fakeLevelKey,
                    originalInfo.gameType(),
                    originalInfo.previousGameType(),
                    originalInfo.isFlat(),
                    originalInfo.lastDeathLocation(),
                    originalInfo.portalCooldown(),
                    originalInfo.seaLevel()
            );
        } catch (IOException e) {
            return originalInfo;
        }
    }

    private Optional<RegionAtmosphereConfig> getRegionAtmosphereAt(Location location) {
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            if (region.contains(location)) {
                String path = region.id().toLowerCase(Locale.ROOT);
                Identifier typeLocation = Identifier.fromNamespaceAndPath("tardis", path);
                ResourceKey<DimensionType> dimensionTypeKey = ResourceKey.create(Registries.DIMENSION_TYPE, typeLocation);
                Identifier fakeDimensionId = Identifier.fromNamespaceAndPath("tardis", "region_" + path);
                return Optional.of(new RegionAtmosphereConfig(dimensionTypeKey, fakeDimensionId));
            }
        }
        return Optional.empty();
    }
}
