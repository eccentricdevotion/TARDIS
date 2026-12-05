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
package me.eccentric_nz.TARDIS.brigadier;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.EnvironmentArgument;
import me.eccentric_nz.TARDIS.brigadier.arguments.PlanetArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.WorldTypeArgument;
import me.eccentric_nz.TARDIS.brigadier.suggestions.BlockSuggestions;
import me.eccentric_nz.TARDIS.commands.tardis.SaveIconCommand;
import me.eccentric_nz.TARDIS.commands.utils.WorldUtility;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import net.kyori.adventure.key.Key;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class WorldCommandNode {

    private final TARDIS plugin;

    public WorldCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisworld")
                .requires(ctx -> TARDISPermission.hasPermission(ctx.getSender(), "tardis.admin"))
                .then(Commands.literal("load")
                        // load [world] <WorldType> <Environment> <generator>
                        .then(Commands.argument("world", StringArgumentType.word())
                                .executes(ctx -> {
                                    String world = StringArgumentType.getString(ctx, "world");
                                    if (plugin.getServer().getWorld(Key.key(world)) != null) {
                                        plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "WORLD_LOADED", world);
                                    } else {
                                        WorldUtility.load(plugin, ctx.getSource().getSender(), world, "", "", "");
                                    }
                                    return Command.SINGLE_SUCCESS;
                                }).then(Commands.argument("world_type", new WorldTypeArgument())
                                        .executes(ctx -> {
                                            String world = StringArgumentType.getString(ctx, "world");
                                            String t = ctx.getArgument("world_type", String.class);
                                            if (plugin.getServer().getWorld(Key.key(world)) != null) {
                                                plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "WORLD_LOADED", world);
                                            } else {
                                                WorldUtility.load(plugin, ctx.getSource().getSender(), world, t, "", "");
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        })
                                        .then(Commands.argument("environment", new EnvironmentArgument())
                                                .executes(ctx -> {
                                                    String world = StringArgumentType.getString(ctx, "world");
                                                    String t = ctx.getArgument("world_type", String.class);
                                                    String e = ctx.getArgument("environment", String.class);
                                                    if (plugin.getServer().getWorld(Key.key(world)) != null) {
                                                        plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "WORLD_LOADED", world);
                                                    } else {
                                                        WorldUtility.load(plugin, ctx.getSource().getSender(), world, t, e, "");
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                                .then(Commands.argument("generator", StringArgumentType.greedyString())
                                                        .executes(ctx -> {
                                                            String world = StringArgumentType.getString(ctx, "world");
                                                            String t = ctx.getArgument("world_type", String.class);
                                                            String e = ctx.getArgument("environment", String.class);
                                                            String g = StringArgumentType.getString(ctx, "generator");
                                                            if (plugin.getServer().getWorld(Key.key(world)) != null) {
                                                                plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "WORLD_LOADED", world);
                                                            } else {
                                                                WorldUtility.load(plugin, ctx.getSource().getSender(), world, t, e, g);
                                                            }
                                                            return Command.SINGLE_SUCCESS;
                                                        }))))))
                .then(Commands.literal("unload")
                        .then(Commands.argument("world", ArgumentTypes.world())
                                .executes(ctx -> {
                                    World world = ctx.getArgument("world", World.class);
                                    WorldUtility.unload(plugin, ctx.getSource().getSender(), world);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("enable")
                        .then(Commands.argument("planet", new PlanetArgumentType())
                                .executes(ctx -> {
                                    String world = ctx.getArgument("planet", String.class);
                                    WorldUtility.enable(plugin, ctx.getSource().getSender(), world);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("disable")
                        .then(Commands.argument("planet", new PlanetArgumentType())
                                .executes(ctx -> {
                                    String p = ctx.getArgument("planet", String.class);
                                    World world = plugin.getServer().getWorld(Key.key(p));
                                    if (world != null) {
                                        WorldUtility.disable(plugin, ctx.getSource().getSender(), world);
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("gm")
                        .then(Commands.argument("world", ArgumentTypes.world())
                                .then(Commands.argument("gamemode", ArgumentTypes.gameMode())
                                        .executes(ctx -> {
                                            String w = ctx.getArgument("world", World.class).getKey().getKey();
                                            GameMode gamemode = ctx.getArgument("gamemode", GameMode.class);
                                            WorldUtility.setGameMode(plugin, ctx.getSource().getSender(), w, gamemode);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("rename")
                        .then(Commands.argument("world", ArgumentTypes.world())
                                .then(Commands.argument("new_name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            World world = ctx.getArgument("world", World.class);
                                            String n = StringArgumentType.getString(ctx, "new_name");
                                            WorldUtility.rename(plugin, ctx.getSource().getSender(), world, n);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("info")
                        .executes(ctx -> {
                            if (ctx.getSource().getSender() instanceof Player player) {
                                WorldUtility.sendInfo(plugin, player);
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("dimension_icon")
                        .then(Commands.argument("world", StringArgumentType.word())
                                .then(Commands.argument("material", StringArgumentType.word())
                                        .suggests(BlockSuggestions::get)
                                        .executes(ctx -> {
                                            String w = StringArgumentType.getString(ctx, "world");
                                            String m = StringArgumentType.getString(ctx, "material");
                                            new SaveIconCommand(plugin).changeIcon(ctx.getSource().getSender(), w, m, true);
                                            return Command.SINGLE_SUCCESS;
                                        }))));
        return command.build();
    }
}
