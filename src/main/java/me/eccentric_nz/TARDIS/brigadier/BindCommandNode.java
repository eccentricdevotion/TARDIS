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
import io.papermc.paper.command.brigadier.argument.RegistryArgumentExtractor;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.AreasArgumentType;
import me.eccentric_nz.TARDIS.brigadier.arguments.BindTypeArgument;
import me.eccentric_nz.TARDIS.brigadier.arguments.PresetArgumentType;
import me.eccentric_nz.TARDIS.brigadier.suggestions.SaveSuggestions;
import me.eccentric_nz.TARDIS.brigadier.suggestions.TransmatSuggestions;
import me.eccentric_nz.TARDIS.commands.bind.*;
import me.eccentric_nz.TARDIS.enumeration.Bind;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

public class BindCommandNode {

    private final TARDIS plugin;

    public BindCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisbind")
                // require a player to execute the command
                .requires(ctx -> ctx.getSender() instanceof Player p && TARDISPermission.hasPermission(p, "tardis.update"))
                .then(Commands.literal("add")
                        .then(Commands.literal("SAVE")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(SaveSuggestions::get)
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            new BindSave().click(plugin, player, name);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("AREA")
                                .then(Commands.argument("area", new AreasArgumentType())
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String area = ctx.getArgument("area", String.class);
                                            new BindArea().click(plugin, player, area);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("BIOME")
                                .then(Commands.argument("biome", ArgumentTypes.resourceKey(RegistryKey.BIOME))
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            TypedKey<Biome> key = RegistryArgumentExtractor.getTypedKey(ctx, RegistryKey.BIOME, "biome");
                                            Biome biome = RegistryAccess.registryAccess().getRegistry(key.registryKey()).get(key.key());
                                            new BindBiome().click(plugin, player, biome);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("CHAMELEON")
                                .then(Commands.argument("preset", new PresetArgumentType(2))
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String p = ctx.getArgument("preset", String.class);
                                            new BindPreset().click(plugin, player, p);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("PLAYER")
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                                            Player target = targetResolver.resolve(ctx.getSource()).getFirst();
                                            new BindPlayer().click(plugin, player, target);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("TRANSMAT")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(TransmatSuggestions::get)
                                        .executes(ctx -> {
                                            Player player = (Player) ctx.getSource().getSender();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            new BindTransmat().click(plugin, player, name);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.argument("bind_type", new BindTypeArgument(true))
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getSender();
                                    Bind bind = Bind.valueOf(ctx.getArgument("bind_type", String.class));
                                    new BindButton().click(plugin, player, bind);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("remove")
                        .then(Commands.argument("bind_type", new BindTypeArgument(false))
                                .executes(ctx -> {
                                    Bind bind = Bind.valueOf(StringArgumentType.getString(ctx, "bind_type"));
                                    Player player = (Player) ctx.getSource().getSender();
                                    new BindRemove(plugin).setClick(bind, player);
                                    return Command.SINGLE_SUCCESS;
                                })));
        return command.build();
    }
}
