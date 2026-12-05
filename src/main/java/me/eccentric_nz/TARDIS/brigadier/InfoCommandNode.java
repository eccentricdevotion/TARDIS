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
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.info.TARDISIndexFileInventory;
import me.eccentric_nz.TARDIS.info.TARDISInformationSystemListener;
import org.bukkit.entity.Player;

public class InfoCommandNode {

    private final TARDIS plugin;

    public InfoCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisinfo")
                .requires(ctx -> ctx.getSender() instanceof Player)
                .executes(ctx -> {
                    Player player = (Player) ctx.getSource().getSender();
                    if (plugin.getTrackerKeeper().getInfoMenu().containsKey(player.getUniqueId())) {
                        plugin.getMessenger().send(player, TardisModule.TARDIS, "TIS_EXIT");
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("e")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            if (plugin.getTrackerKeeper().getInfoMenu().containsKey(player.getUniqueId())) {
                                TARDISInformationSystemListener.exit(player, plugin);
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("E")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            if (plugin.getTrackerKeeper().getInfoMenu().containsKey(player.getUniqueId())) {
                                TARDISInformationSystemListener.exit(player, plugin);
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("gui")
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> player.openInventory(new TARDISIndexFileInventory(plugin).getInventory()), 2L);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.argument("i", StringArgumentType.word())
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            if (plugin.getTrackerKeeper().getInfoMenu().containsKey(player.getUniqueId())) {
                                String i = StringArgumentType.getString(ctx, "i");
                                TARDISInformationSystemListener.processInput(player, i, plugin);
                            }
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
