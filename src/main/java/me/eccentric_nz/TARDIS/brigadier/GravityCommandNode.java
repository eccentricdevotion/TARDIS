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
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.DirectionArgumentType;
import me.eccentric_nz.TARDIS.commands.GravityUtility;
import me.eccentric_nz.TARDIS.commands.TARDISCommandHelper;
import org.bukkit.entity.Player;

public class GravityCommandNode {

    private final TARDIS plugin;

    public GravityCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisgravity")
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.gravity"))
                .executes(ctx -> {
                    new TARDISCommandHelper(plugin).getCommand("tardisgravity", ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("remove")
                        .executes(ctx->{
                            Player player = (Player) ctx.getSource().getSender();
                            new GravityUtility(plugin).remove(player);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("down")
                        .executes(ctx->{
                            Player player = (Player) ctx.getSource().getSender();
                            new GravityUtility(plugin).make(player, "down", 0d, 0.5d);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.argument("direction", new DirectionArgumentType())
                        .then(Commands.argument("distance", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String direction = ctx.getArgument("direction", String.class);
                                    double distance = DoubleArgumentType.getDouble(ctx, "distance");
                                    new GravityUtility(plugin).make(player, direction, distance, 0.5d);
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.argument("velocity", DoubleArgumentType.doubleArg(0))
                                        .executes(ctx->{
                                            Player player = (Player) ctx.getSource().getSender();
                                            String direction = ctx.getArgument("direction", String.class);
                                            double distance = DoubleArgumentType.getDouble(ctx, "distance");
                                            double velocity = DoubleArgumentType.getDouble(ctx, "velocity");
                                            new GravityUtility(plugin).make(player, direction, distance, velocity);
                                            return Command.SINGLE_SUCCESS;
                                }))));
        return command.build();
    }
}
