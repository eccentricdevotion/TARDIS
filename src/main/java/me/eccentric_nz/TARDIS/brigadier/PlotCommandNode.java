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
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.PlotGenerator;
import org.bukkit.entity.Player;

public class PlotCommandNode {

    private final TARDIS plugin;

    public PlotCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisplot")
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.plot"))
                .then(Commands.literal("name")
                        .then(Commands.argument("string", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    // are they in a plot world?
                                    if (!(player.getWorld().getGenerator() instanceof PlotGenerator)) {
                                        plugin.getMessenger().send(player, TardisModule.TARDIS, "PLOT_WORLD");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    String name = StringArgumentType.getString(ctx, "string");
                                    if (name.length() < 2 || name.length() > 16) {
                                        plugin.getMessenger().send(player, TardisModule.TARDIS, "PLOT_BAD_NAME");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    plugin.getTrackerKeeper().getPlotters().put(player.getUniqueId(), name);
                                    plugin.getMessenger().send(player, TardisModule.TARDIS, "PLOT_CLICK");
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
