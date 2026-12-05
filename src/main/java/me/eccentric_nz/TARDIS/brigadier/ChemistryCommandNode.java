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
import me.eccentric_nz.TARDIS.brigadier.arguments.ChemistryCreativeArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.ChemistryGuiArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.FormulaArgumentType;
import me.eccentric_nz.tardischemistry.ChemistryUtility;
import me.eccentric_nz.tardischemistry.formula.FormulaCommand;
import org.bukkit.entity.Player;

public class ChemistryCommandNode {

    private final TARDIS plugin;

    public ChemistryCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardischemistry")
                .requires(ctx -> ctx.getSender() instanceof Player)
                .then(Commands.literal("gui")
                        .then(Commands.literal("creative")
                                .then(Commands.argument("which", new ChemistryCreativeArgumentType())
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String w = ctx.getArgument("which", String.class);
                                            ChemistryUtility.creative(plugin, player, w);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.argument("which", new ChemistryGuiArgumentType())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String g = ctx.getArgument("which", String.class);
                                    ChemistryUtility.open(plugin, player, g);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("formula")
                        .then(Commands.argument("item", new FormulaArgumentType())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    if (TARDISPermission.hasPermission(player, "tardis.formula.show")) {
                                        String w = ctx.getArgument("item", String.class);
                                        new FormulaCommand(plugin).show(player, w);
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("recipe")
                        .then(Commands.argument("block", new ChemistryGuiArgumentType())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    String b = ctx.getArgument("block", String.class);
                                    ChemistryUtility.recipe(plugin, player, b);
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
