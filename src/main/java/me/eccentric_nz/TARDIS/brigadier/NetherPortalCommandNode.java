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
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.math.BlockPosition;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.commands.utils.NetherPortalUtility;
import org.bukkit.entity.Player;

public class NetherPortalCommandNode {

    private final TARDIS plugin;

    public NetherPortalCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisnetherportal")
                .requires(ctx -> TARDISPermission.hasPermission(ctx.getSender(), "tardis.help"))
                .executes(ctx -> {
                    if (ctx.getSource().getSender() instanceof Player player) {
                        NetherPortalUtility.o2n(plugin, player);
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.argument("coords", ArgumentTypes.blockPosition())
                        .then(Commands.argument("environment", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("overworld");
                                    builder.suggest("nether");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    BlockPositionResolver resolver = ctx.getArgument("coords", BlockPositionResolver.class);
                                    BlockPosition pos = resolver.resolve(ctx.getSource());
                                    String e = StringArgumentType.getString(ctx, "environment");
                                    NetherPortalUtility.o2n(plugin, ctx.getSource().getSender(), pos.blockX(), pos.blockY(), pos.blockZ(), e.equalsIgnoreCase("overworld"));
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
