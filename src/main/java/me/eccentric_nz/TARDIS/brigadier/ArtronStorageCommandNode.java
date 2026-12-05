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
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.commands.artron.ArtronCombine;
import me.eccentric_nz.TARDIS.commands.artron.ArtronTardis;
import me.eccentric_nz.TARDIS.commands.artron.ArtronTimelord;
import org.bukkit.entity.Player;

public class ArtronStorageCommandNode {

    private final TARDIS plugin;

    public ArtronStorageCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisartron")
                // require a player to execute the command
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.store"))
                .then(Commands.literal("tardis")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    new ArtronTardis().transfer(plugin, player, amount);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("timelord")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    new ArtronTimelord().transfer(plugin, player, amount);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("combine")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            new ArtronCombine().meld(plugin, player);
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
