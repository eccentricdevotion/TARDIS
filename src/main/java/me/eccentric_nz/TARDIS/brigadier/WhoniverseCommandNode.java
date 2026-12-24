package me.eccentric_nz.TARDIS.brigadier;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.brigadier.arguments.RegionTypeArgument;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.RegionPreGenerator;
import net.kyori.adventure.key.Key;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Optional;

public final class WhoniverseCommandNode {

    private final TARDIS plugin;
    private final World world;
    private final RegionPreGenerator regionPreGenerator;

    public WhoniverseCommandNode(TARDIS plugin) {
        this.plugin = plugin;
        world = plugin.getServer().getWorld(Key.key("whoniverse"));
        regionPreGenerator = new RegionPreGenerator(plugin, world, 16);
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("whoniverse")
                .requires(source -> source.getSender().hasPermission("tardis.admin"))
                .then(Commands.literal("pregen")
                        .then(Commands.literal("all")
                                .executes(ctx -> startAll(ctx, regionPreGenerator)))
                        .then(Commands.literal("stop")
                                .executes(ctx -> stop(ctx, regionPreGenerator)))
                        .then(Commands.argument("region", new RegionTypeArgument())
                                .executes(ctx -> startRegion(ctx, regionPreGenerator)))
                )
                .then(Commands.literal("reset")
                        .then(Commands.argument("region", new RegionTypeArgument())
                                .executes(ctx -> resetRegion(ctx, regionPreGenerator)))
                )
                .then(Commands.literal("tp")
                        .requires(source -> source.getSender() instanceof Player)
                        .then(Commands.argument("region", new RegionTypeArgument())
                                .executes(ctx -> teleportToRegion(ctx, world)))
                )
                .build();
    }

    private int teleportToRegion(CommandContext<CommandSourceStack> ctx, World world) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            return 0;
        }
        if (world == null) {
            plugin.getMessenger().message(player, TardisModule.TARDIS, "Whoniverse world is not loaded!");
            return 0;
        }
        String name = ctx.getArgument("region", String.class);
        Optional<PlayableRegion> regionOpt = RegionPreGenerator.findRegion(name);
        if (regionOpt.isEmpty()) {
            plugin.getMessenger().message(player, TardisModule.TARDIS, "Unknown region: " + name);
            return 0;
        }
        PlayableRegion region = regionOpt.get();
        int centerX = (int) Math.floor(region.centerX());
        int centerZ = (int) Math.floor(region.centerZ());
        // load the target chunk asynchronously so teleporting never stalls the main thread
        world.getChunkAtAsync(centerX >> 4, centerZ >> 4, true).thenAccept(chunk -> {
            int safeY = findSafeY(world, centerX, centerZ, region.id().equalsIgnoreCase("Caves"));
            Location dest = new Location(world, centerX + 0.5, safeY, centerZ + 0.5, player.getYaw(), player.getPitch());
            player.teleportAsync(dest).thenAccept(success -> {
                if (success) {
                    plugin.getMessenger().message(player, TardisModule.TARDIS, "Teleported to " + region.id() + ".");
                } else {
                    plugin.getMessenger().message(player, TardisModule.TARDIS, "Teleport to " + region.id() + " was cancelled.");
                }
            });
        });
        return Command.SINGLE_SUCCESS;
    }

    private int findSafeY(World world, int x, int z, boolean isCaves) {
        if (isCaves) {
            // scan upward from above the floor (Y=24) below the Y=120 ceiling to find a 2-block air pocket
            for (int y = 24; y < 115; y++) {
                if (world.getBlockAt(x, y - 1, z).isSolid()
                        && world.getBlockAt(x, y, z).isPassable()
                        && world.getBlockAt(x, y + 1, z).isPassable()) {
                    return y;
                }
            }
            return 64;
        }
        return world.getHighestBlockYAt(x, z) + 1;
    }

    private int startAll(CommandContext<CommandSourceStack> ctx, RegionPreGenerator preGenerator) {
        CommandSender sender = ctx.getSource().getSender();
        if (!plugin.getPlanetsConfig().getBoolean("planets.whoniverse.enabled")) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Whoniverse world is not loaded!");
            return 0;
        }
        if (preGenerator.isRunning()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Pre-generation is already running. Use '/whoniverse pregen stop' first.");
            return 0;
        }
        preGenerator.queueAllRegions();
        preGenerator.start();
        plugin.getMessenger().message(sender, TardisModule.TARDIS, "Started pre-generation for all regions.");
        return Command.SINGLE_SUCCESS;
    }

    private int startRegion(CommandContext<CommandSourceStack> ctx, RegionPreGenerator preGenerator) {
        CommandSender sender = ctx.getSource().getSender();
        if (!plugin.getPlanetsConfig().getBoolean("planets.whoniverse.enabled")) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Whoniverse world is not loaded!");
            return 0;
        }
        if (preGenerator.isRunning()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Pre-generation is already running. Use '/whoniverse pregen stop' first.");
            return 0;
        }
        String name = ctx.getArgument("region", String.class);
        Optional<PlayableRegion> regionOpt = RegionPreGenerator.findRegion(name);
        if (regionOpt.isEmpty()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Unknown region: " + name);
            return 0;
        }
        PlayableRegion region = regionOpt.get();
        preGenerator.queueSingleRegion(region);
        preGenerator.start();
        plugin.getMessenger().message(sender, TardisModule.TARDIS, "Started pre-generation for " + region.id() + ".");
        return Command.SINGLE_SUCCESS;
    }

    private int stop(CommandContext<CommandSourceStack> ctx, RegionPreGenerator preGenerator) {
        CommandSender sender = ctx.getSource().getSender();
        if (!preGenerator.isRunning()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Pre-generation is not currently running.");
            return 0;
        }
        preGenerator.stop();
        plugin.getMessenger().message(sender, TardisModule.TARDIS, "Stopped pre-generation.");
        return Command.SINGLE_SUCCESS;
    }

    private int resetRegion(CommandContext<CommandSourceStack> ctx, RegionPreGenerator preGenerator) {
        CommandSender sender = ctx.getSource().getSender();
        if (preGenerator.isRunning()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Cannot reset while pre-generation is running. Use '/whoniverse pregen stop' first.");
            return 0;
        }
        String name = ctx.getArgument("region", String.class);
        Optional<PlayableRegion> regionOpt = RegionPreGenerator.findRegion(name);
        if (regionOpt.isEmpty()) {
            plugin.getMessenger().message(sender, TardisModule.TARDIS, "Unknown region: " + name);
            return 0;
        }
        PlayableRegion region = regionOpt.get();
        plugin.getMessenger().message(sender, TardisModule.TARDIS, "Unloading and resetting " + region.id() + "...");
        preGenerator.resetRegion(region, () -> plugin.getMessenger().message(sender, TardisModule.TARDIS, "Region " + region.id()
                + " wiped cleanly. Run '/whoniverse pregen "
                + region.id().toLowerCase(Locale.ROOT) + "' to regenerate."));
        return Command.SINGLE_SUCCESS;
    }
}
