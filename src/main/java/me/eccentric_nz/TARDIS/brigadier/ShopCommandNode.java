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
import me.eccentric_nz.TARDIS.brigadier.arguments.ShopItemArgumentType;
import me.eccentric_nz.tardisshop.ShopUtility;
import org.bukkit.entity.Player;

public class ShopCommandNode {

    private final TARDIS plugin;

    public ShopCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisshop")
                .requires(ctx -> ctx.getSender() instanceof Player)
                .then(Commands.literal("add")
                        .then(Commands.argument("item", new ShopItemArgumentType(plugin))
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String i = ctx.getArgument("item", String.class);
                                    ShopUtility.add(plugin, player, i);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("remove")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            ShopUtility.remove(plugin, player);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("update")
                        .executes(ctx -> {
                            ShopUtility.update(plugin);
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
