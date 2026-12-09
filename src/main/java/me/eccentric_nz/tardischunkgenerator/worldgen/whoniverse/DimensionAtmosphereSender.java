package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.Optional;

public class DimensionAtmosphereSender {

    /**
     * Fakes the client's DimensionType (skybox, fog, ambient light) while keeping them in the same server World.
     *
     * @param player           The player
     * @param dimensionTypeKey The custom datapack DimensionType key (e.g. "tardis:gallifrey")
     * @param fakeDimensionId  A unique ResourceLocation per region (e.g. "tardis:region_gallifrey") so the client
     *                         recognizes a dimension switch and reloads sky/fog shaders cleanly
     */
    public static void fakeDimensionEffects(
            Player player,
            ResourceKey<DimensionType> dimensionTypeKey,
            Identifier fakeDimensionId
    ) {
        ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
        try (ServerLevel level = nmsPlayer.level()) {
            // look up the desired DimensionType Holder from the server's registry
            Registry<DimensionType> dimRegistry = level.registryAccess().lookup(Registries.DIMENSION_TYPE).get();
            Holder<DimensionType> targetTypeHolder = dimRegistry.getOrThrow(dimensionTypeKey);
            // create a fake Level ResourceKey so the client triggers a renderer/skybox swap
            ResourceKey<Level> fakeLevelKey = ResourceKey.create(Registries.DIMENSION, fakeDimensionId);
            // build CommonPlayerSpawnInfo with the faked DimensionType & fake Level key
            CommonPlayerSpawnInfo spawnInfo = new CommonPlayerSpawnInfo(
                    targetTypeHolder,
                    fakeLevelKey,
                    nmsPlayer.gameMode.getGameModeForPlayer(),
                    nmsPlayer.gameMode.getPreviousGameModeForPlayer() != null ? Optional.of(nmsPlayer.gameMode.getPreviousGameModeForPlayer()) : Optional.empty(),
                    level.isFlat(),
                    nmsPlayer.getLastDeathLocation(),
                    nmsPlayer.getPortalCooldown(),
                    level.getSeaLevel()
            );
            // send the respawn packet (KEEP_ALL_DATA preserves inventory, XP, health, and attributes)
            ClientboundRespawnPacket respawnPacket = new ClientboundRespawnPacket(
                    spawnInfo,
                    ClientboundRespawnPacket.KEEP_ALL_DATA
            );
            nmsPlayer.connection.send(respawnPacket);
            // resync player state & resend chunks around the player (since client clears chunks on dimension swap)
            nmsPlayer.onUpdateAbilities();
            player.updateInventory();
            nmsPlayer.connection.teleport(
                    player.getLocation().getX(),
                    player.getLocation().getY(),
                    player.getLocation().getZ(),
                    player.getLocation().getYaw(),
                    player.getLocation().getPitch()
            );
            level.getChunkSource().move(nmsPlayer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
