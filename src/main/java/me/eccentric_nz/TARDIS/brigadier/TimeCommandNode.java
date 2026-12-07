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
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.TimeArgumentType;
import me.eccentric_nz.TARDIS.commands.utils.TimeUtility;
import org.bukkit.entity.Player;

public class TimeCommandNode {

    private final TARDIS plugin;

    public TimeCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardistime")
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.admin"))
                .then(Commands.argument("time", ArgumentTypes.time())
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            int timeInTicks = IntegerArgumentType.getInteger(ctx, "time");
                            TimeUtility.setTime(plugin, timeInTicks, player);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.argument("time_of_day", new TimeArgumentType())
                        .executes(ctx -> {
                            Player player = (Player) ctx.getSource().getSender();
                            String t = ctx.getArgument("time_of_day", String.class);
                            TimeUtility.setTime(plugin, t, player);
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
