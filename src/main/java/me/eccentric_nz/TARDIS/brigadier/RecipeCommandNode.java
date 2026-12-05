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
import me.eccentric_nz.TARDIS.brigadier.arguments.RecipeArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.SeedArgumentType;
import me.eccentric_nz.TARDIS.commands.RecipeUtility;
import me.eccentric_nz.TARDIS.messaging.TARDISRecipeLister;
import me.eccentric_nz.TARDIS.recipes.TARDISRecipeCategoryInventory;
import org.bukkit.entity.Player;

public class RecipeCommandNode {

    private final TARDIS plugin;

    public RecipeCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisrecipe")
                .requires(ctx -> TARDISPermission.hasPermission(ctx.getSender(), "tardis.help"))
                .executes(ctx -> {
                    if (ctx.getSource().getSender() instanceof Player player) {
                        player.openInventory(new TARDISRecipeCategoryInventory(plugin).getInventory());
                    } else {
                        new TARDISRecipeLister(plugin, ctx.getSource().getSender()).list();
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .requires(ctx -> ctx.getSender() instanceof Player)
                .then(Commands.literal("seed")
                        .then(Commands.argument("type", new SeedArgumentType())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String t = ctx.getArgument("type", String.class);
                                    RecipeUtility.showTARDISRecipe(plugin, player, t);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("tardis")
                        .then(Commands.argument("type", new SeedArgumentType())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String t = ctx.getArgument("type", String.class);
                                    RecipeUtility.showTARDISRecipe(plugin, player, t);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.argument("item", new RecipeArgumentType(plugin))
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            String item = ctx.getArgument("item", String.class);
                            RecipeUtility.showItemRecipe(plugin, player, item);
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
