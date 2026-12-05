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
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.brigadier.arguments.HelpCommandArgumentType;
import me.eccentric_nz.TARDIS.brigadier.suggestions.HelpSuggestions;
import me.eccentric_nz.TARDIS.commands.TARDISCommandHelper;

public class QuestionCommandNode {

    private final TARDIS plugin;

    public QuestionCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardis?")
                .executes(ctx -> {
                    new TARDISCommandHelper(plugin).getCommand("", ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.argument("command", new HelpCommandArgumentType())
                        .executes(ctx -> {
                            String s = StringArgumentType.getString(ctx, "command");
                            new TARDISCommandHelper(plugin).getCommand(s, ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("argument", StringArgumentType.word())
                                .suggests((ctx, builder) -> new HelpSuggestions(plugin, ctx).get(ctx, builder))
                                .executes(ctx -> {
                                    String s = StringArgumentType.getString(ctx, "command");
                                    String a = StringArgumentType.getString(ctx, "argument");
                                    new TARDISCommandHelper(plugin).getCommand(s + " " + a, ctx.getSource().getSender());
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
