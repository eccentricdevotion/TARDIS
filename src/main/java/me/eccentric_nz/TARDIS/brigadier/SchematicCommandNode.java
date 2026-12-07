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
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.DirectoryArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.LightArgumentType;
import me.eccentric_nz.TARDIS.brigadier.suggestions.BlockSuggestions;
import me.eccentric_nz.TARDIS.brigadier.suggestions.SchematicLoadSuggestions;
import me.eccentric_nz.TARDIS.schematic.actions.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class SchematicCommandNode {

    private final TARDIS plugin;

    public SchematicCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisschematic")
                // require a player to execute the command
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.admin"))
                .then(Commands.literal("load")
                        .then(Commands.argument("directory", new DirectoryArgumentType())
                                .then(Commands.argument("schematic", StringArgumentType.word())
                                        .suggests(SchematicLoadSuggestions::get)
                                        .executes(ctx -> {
                                            String d = StringArgumentType.getString(ctx, "directory");
                                            String s = StringArgumentType.getString(ctx, "schematic");
                                            Player player = (Player) ctx.getSource().getSender();
                                            new SchematicLoad().act(plugin, player, d, s);
                                            return Command.SINGLE_SUCCESS;
                                        }))
                        ))
                .then(Commands.literal("paste")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            SchematicPaster paster = new SchematicPaster(plugin, player, false);
                            int task = Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, paster, 1L, 3L);
                            paster.setTask(task);
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.literal("no_air")
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    SchematicPaster paster = new SchematicPaster(plugin, player, true);
                                    int task = Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, paster, 1L, 3L);
                                    paster.setTask(task);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("save")
                        .then(Commands.argument("filename", StringArgumentType.word())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String n = StringArgumentType.getString(ctx, "filename");
                                    new SchematicSave().act(plugin, player, n);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("clear").executes(ctx -> {
                    Player player = (Player) ctx.getSource().getSender();
                    new SchematicClear().act(plugin, player);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("replace")
                        .then(Commands.argument("from_block", StringArgumentType.word())
                                .suggests(BlockSuggestions::get)
                                .then(Commands.argument("to_block", StringArgumentType.word())
                                        .suggests(BlockSuggestions::get)
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String from = StringArgumentType.getString(ctx, "from_block");
                                            String to = StringArgumentType.getString(ctx, "to_block");
                                            new SchematicReplace().act(plugin, player, from, to);
                                            return Command.SINGLE_SUCCESS;
                                        }))
                        ))
                .then(Commands.literal("randomise")
                        .then(Commands.argument("from_block", StringArgumentType.word())
                                .suggests(BlockSuggestions::get)
                                .then(Commands.argument("to_block", StringArgumentType.word())
                                        .suggests(BlockSuggestions::get)
                                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0, 1.0f))
                                                .executes(ctx -> {
                                                    Player player = (Player) ctx.getSource().getSender();
                                                    String from = StringArgumentType.getString(ctx, "from_block");
                                                    String to = StringArgumentType.getString(ctx, "to_block");
                                                    float amount = FloatArgumentType.getFloat(ctx, "amount");
                                                    new SchematicRamdomise().act(plugin, player, from, to, amount);
                                                    return Command.SINGLE_SUCCESS;
                                                })))
                        ))
                .then(Commands.literal("convert")
                        .then(Commands.argument("from_light", new LightArgumentType())
                                .then(Commands.argument("to_block", StringArgumentType.word())
                                        .suggests(BlockSuggestions::get)
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String from = ctx.getArgument("from_light", String.class);
                                            String to = StringArgumentType.getString(ctx, "to_block");
                                            new SchematicConvert().act(plugin, player, from, to);
                                            return Command.SINGLE_SUCCESS;
                                        })
                                )))
                .then(Commands.literal("remove").
                        then(Commands.argument("what", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("lights");
                                    builder.suggest("models");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String what = StringArgumentType.getString(ctx, "what");
                                    new SchematicRemove().act(plugin, player, what);
                                    return Command.SINGLE_SUCCESS;
                                })
                        ))
                .then(Commands.literal("flowers").executes(ctx -> {
                    Player player = (Player) ctx.getSource().getSender();
                    new SchematicFlowers().act(plugin, player);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("fix_liquid")
                        .then(Commands.argument("type", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("lava");
                                    builder.suggest("water");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    boolean lava = StringArgumentType.getString(ctx, "type").equalsIgnoreCase("lava");
                                    new SchematicLavaAndWater().act(plugin, player, lava);
                                    return Command.SINGLE_SUCCESS;
                                })
                        ))
                .then(Commands.literal("position").executes(ctx -> {
                    Player player = (Player) ctx.getSource().getSender();
                    new SchematicPosition().teleport(plugin, player);
                    return Command.SINGLE_SUCCESS;
                }));
        return command.build();
    }
}
