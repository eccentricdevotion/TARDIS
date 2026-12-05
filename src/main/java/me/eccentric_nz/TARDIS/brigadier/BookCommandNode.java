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
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.BookArgumentType;
import me.eccentric_nz.TARDIS.commands.TARDISCommandHelper;
import me.eccentric_nz.TARDIS.commands.book.BookUtility;
import me.eccentric_nz.TARDIS.commands.book.TARDISBook;
import org.bukkit.entity.Player;

public class BookCommandNode {

    private final TARDIS plugin;

    public BookCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisbook")
                .executes(ctx -> {
                    new TARDISCommandHelper(plugin).getCommand("tardisbook", ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                })
                .requires(ctx -> TARDISPermission.hasPermission(ctx.getSender(), "tardis.book"))
                .then(Commands.literal("list")
                        .executes(ctx -> {
                            BookUtility.list(plugin, ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .requires(ctx -> ctx.getSender() instanceof Player)
                .then(Commands.argument("book_name", new BookArgumentType())
                        .then(Commands.literal("get")
                                .executes(ctx -> {
                                    String b = ctx.getArgument("book_name", String.class);
                                    Player player = (Player) ctx.getSource().getSender();
                                    TARDISBook book = new TARDISBook(plugin);
                                    // title, author, filename, player
                                    book.writeBook("Rassilon", b, player);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("start")
                                .executes(ctx -> {
                                    String b = ctx.getArgument("book_name", String.class);
                                    Player player = (Player) ctx.getSource().getSender();
                                    BookUtility.start(plugin, b, player);
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
