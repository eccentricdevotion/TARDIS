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
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.math.BlockPosition;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.arch.TARDISArchCommand;
import me.eccentric_nz.TARDIS.blueprints.TARDISPermission;
import me.eccentric_nz.TARDIS.brigadier.arguments.*;
import me.eccentric_nz.TARDIS.brigadier.suggestions.PermissionSuggestions;
import me.eccentric_nz.TARDIS.brigadier.suggestions.SeedSuggestions;
import me.eccentric_nz.TARDIS.commands.admin.*;
import me.eccentric_nz.TARDIS.commands.dev.AddRegionsCommand;
import me.eccentric_nz.TARDIS.database.tool.Converter;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.geyser.GeyserMappings;
import me.eccentric_nz.TARDIS.maze.MazeBuilder;
import me.eccentric_nz.TARDIS.maze.MazeGenerator;
import me.eccentric_nz.TARDIS.utility.update.UpdateTARDISPlugins;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminCommandNode {

    private final TARDIS plugin;

    public AdminCommandNode(TARDIS plugin) {
        this.plugin = plugin;
    }

    LiteralCommandNode<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("tardisadmin")
                .requires(ctx -> TARDISPermission.hasPermission(ctx.getSender(), "tardis.admin"))
                .then(Commands.literal("add_regions")
                        .executes(ctx -> {
                            new AddRegionsCommand(plugin).doCheck(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("arch")
                        .then(Commands.literal("whois")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            new TARDISArchCommand(plugin).whois(ctx.getSource().getSender(), name);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("undisguise")
                                .then(Commands.argument("player", ArgumentTypes.player())
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            new TARDISArchCommand(plugin).force(player);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("assemble")
                        .then(Commands.argument("action", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("clear");
                                    builder.suggest("list");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    new DispersedCommand(plugin).assemble(ctx.getSource().getSender(), StringArgumentType.getString(ctx, "action"));
                                    return Command.SINGLE_SUCCESS;
                                })
                        ))
                .then(Commands.literal("clean")
                        .executes(ctx -> {
                            new CleanEntitiesCommand(plugin).checkAndRemove(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("condenser")
                        .executes(ctx -> {
                            new CondenserCommand(plugin).set(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("convert_database")
                        .executes(ctx -> {
                            try {
                                Bukkit.getServer().getScheduler().runTaskAsynchronously(plugin, new Converter(plugin, ctx.getSource().getSender()));
                            } catch (Exception e) {
                                plugin.getMessenger().message(ctx.getSource().getSender(), "Database conversion failed! " + e.getMessage());
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("create")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("seed", new SeedArgumentType())
                                        .suggests(SeedSuggestions::get)
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player target = targetResolver.resolve(ctx.getSource()).getFirst();
                                            String seed = StringArgumentType.getString(ctx, "seed");
                                            new CreateTARDISCommand(plugin, "ORANGE_WOOL", "LIGHT_GRAY_WOOL").buildTARDIS(ctx.getSource().getSender(), target, seed);
                                            return Command.SINGLE_SUCCESS;
                                        })
                                        .then(Commands.argument("wall", new WallFloorArgumentType())
                                                .then(Commands.argument("floor", new WallFloorArgumentType())
                                                        .executes(ctx -> {
                                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                                            Player target = targetResolver.resolve(ctx.getSource()).getFirst();
                                                            String seed = StringArgumentType.getString(ctx, "seed");
                                                            String wall = StringArgumentType.getString(ctx, "wall");
                                                            String floor = StringArgumentType.getString(ctx, "floor");
                                                            new CreateTARDISCommand(plugin, wall, floor).buildTARDIS(ctx.getSource().getSender(), target, seed);
                                                            return Command.SINGLE_SUCCESS;
                                                        })
                                                )))))
                .then(Commands.literal("decharge")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    new DechargeCommand(plugin).removeChargerStatus(ctx.getSource().getSender(), n);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("delete")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    CommandSender executor = ctx.getSource().getSender();
                                    if (!(executor instanceof Player)) {
                                        ctx.getSource().getSender().sendPlainMessage("Only players can enter TARDISes!");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                    Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                    new DeleteTARDISCommand(plugin).deleteTARDIS(ctx.getSource().getSender(), player, 0);
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.literal("abandoned")
                                        .executes(ctx -> {
                                            CommandSender executor = ctx.getSource().getSender();
                                            if (!(executor instanceof Player)) {
                                                ctx.getSource().getSender().sendPlainMessage("Only players can enter TARDISes!");
                                                return Command.SINGLE_SUCCESS;
                                            }
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            new DeleteTARDISCommand(plugin).deleteTARDIS(ctx.getSource().getSender(), player, 1);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.argument("id", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    CommandSender executor = ctx.getSource().getSender();
                                    if (!(executor instanceof Player)) {
                                        ctx.getSource().getSender().sendPlainMessage("Only players can delete TARDISes!");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    int id = IntegerArgumentType.getInteger(ctx, "id");
                                    new DeleteTARDISCommand(plugin).deleteTARDIS(ctx.getSource().getSender(), id, 0);
                                    return Command.SINGLE_SUCCESS;
                                })).then(Commands.literal("abandoned")).executes(ctx -> {
                            CommandSender executor = ctx.getSource().getSender();
                            if (!(executor instanceof Player)) {
                                ctx.getSource().getSender().sendPlainMessage("Only players can delete TARDISes!");
                                return Command.SINGLE_SUCCESS;
                            }
                            int id = IntegerArgumentType.getInteger(ctx, "id");
                            new DeleteTARDISCommand(plugin).deleteTARDIS(ctx.getSource().getSender(), id, 1);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("disguise")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("entity_type", new CreatureArgumentType())
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            String type = ctx.getArgument("entity_type", String.class);
                                            new DisguiseCommand(plugin).disguise(ctx.getSource().getSender(), player, type);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("dispersed")
                        .then(Commands.argument("action", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("clear");
                                    builder.suggest("list");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    String action = StringArgumentType.getString(ctx, "action");
                                    new DispersedCommand(plugin).assemble(ctx.getSource().getSender(), action);
                                    return Command.SINGLE_SUCCESS;
                                })
                        ))
                .then(Commands.literal("enter")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    CommandSender executor = ctx.getSource().getSender();
                                    if (!(executor instanceof Player)) {
                                        ctx.getSource().getSender().sendPlainMessage("Only players can enter TARDISes!");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                    Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                    new EnterCommand(plugin).enterTARDIS(ctx.getSource().getSender(), player);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.argument("id", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    CommandSender executor = ctx.getSource().getSender();
                                    if (!(executor instanceof Player)) {
                                        ctx.getSource().getSender().sendPlainMessage("Only players can enter TARDISes!");
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    int id = IntegerArgumentType.getInteger(ctx, "id");
                                    new EnterCommand(plugin).enterTARDIS(ctx.getSource().getSender(), id);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("find")
                        .executes(ctx -> {
                            new FindHiddenCommand().search(plugin, ctx.getSource().getSender(), 16);
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 32))
                                .executes(ctx -> {
                                    int radius = IntegerArgumentType.getInteger(ctx, "radius");
                                    new FindHiddenCommand().search(plugin, ctx.getSource().getSender(), radius);
                                    return Command.SINGLE_SUCCESS;
                                }))
                )
                .then(Commands.literal("install_geyser")
                        .executes(ctx -> {
                            if (!plugin.getServer().getPluginManager().isPluginEnabled("Geyser-Spigot")) {
                                plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "GEYSER_ENABLED");
                                return Command.SINGLE_SUCCESS;
                            }
                            new GeyserMappings(plugin).install(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("list")
                        .then(Commands.literal("blueprints")
                                .then(Commands.argument("blueprint", new BlueprintTypeArgumentType())
                                        .executes(ctx -> {
                                            String b = ctx.getArgument("blueprint", String.class);
                                            new BlueprintLister(plugin).list(ctx.getSource().getSender(), b);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("tardises")
                                .executes(ctx -> {
                                    new TardisPagedLister(plugin, ctx.getSource().getSender()).send(1);
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            int page = IntegerArgumentType.getInteger(ctx, "page");
                                            new TardisPagedLister(plugin, ctx.getSource().getSender()).send(page);
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.argument("what", new AdminListArgumentType())
                                .executes(ctx -> {
                                    String what = ctx.getArgument("what", String.class);
                                    new ListCommand(plugin).listStuff(ctx.getSource().getSender(), what);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("make_preset")
                        .requires(ctx -> ctx.getSender() instanceof Player)
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    new MakePresetCommand(plugin).scanBlocks(ctx.getSource().getSender(), name);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("maze")
                        .executes(ctx -> {
                            CommandSender executor = ctx.getSource().getSender();
                            if (!(executor instanceof Player player)) {
                                ctx.getSource().getSender().sendPlainMessage("Only players can create mazes!");
                                return Command.SINGLE_SUCCESS;
                            }
                            Location l = player.getTargetBlock(plugin.getGeneralKeeper().getTransparent(), 16).getRelative(BlockFace.UP).getLocation();
                            MazeGenerator generator = new MazeGenerator();
                            generator.makeMaze();
                            MazeBuilder builder = new MazeBuilder(generator.getMaze(), l);
                            builder.build(false);
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("mv_import")
                        .executes(ctx -> {
                            if (!plugin.getServer().getPluginManager().isPluginEnabled("Multiverse-Core")) {
                                plugin.getMessenger().send(ctx.getSource().getSender(), TardisModule.TARDIS, "MULTIVERSE_ENABLED");
                                return Command.SINGLE_SUCCESS;
                            }
                            plugin.getMVHelper().importWorlds(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("player_count")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                    Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                    new PlayerCountCommand(plugin).countPlayers(ctx.getSource().getSender(), player, -1);
                                    return Command.SINGLE_SUCCESS;
                                }).then(Commands.argument("count", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            int count = IntegerArgumentType.getInteger(ctx, "count");
                                            new PlayerCountCommand(plugin).countPlayers(ctx.getSource().getSender(), player, count);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("prune")
                        .then(Commands.argument("days", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int days = IntegerArgumentType.getInteger(ctx, "days");
                                    new PruneCommand(plugin).startPruning(ctx.getSource().getSender(), days);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("prune_list")
                        .then(Commands.argument("days", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int days = IntegerArgumentType.getInteger(ctx, "days");
                                    new PruneCommand(plugin).listPrunes(ctx.getSource().getSender(), days);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("purge")
                        .then(Commands.literal("junk")
                                .executes(ctx -> {
                                    new PurgeCommand(plugin).clearAll(ctx.getSource().getSender(), "junk", "00000000-aaaa-bbbb-cccc-000000000000");
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                    Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                    new PurgeCommand(plugin).clearAll(ctx.getSource().getSender(), player.getName(), player.getUniqueId().toString());
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("purge_portals")
                        .executes(ctx -> {
                            new PortalCommand(plugin).clearAll(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("recharger")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    new RechargerCommand(plugin).setRecharger(ctx.getSource().getSender(), n);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("region_flag")
                        .then(Commands.argument("flag", new FlagArgumentType())
                                .executes(ctx -> {
                                    String f = StringArgumentType.getString(ctx, "flag");
                                    new RegionFlagCommand(plugin).toggleEntryExit(ctx.getSource().getSender(), f);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("remove_protection")
                        .then(Commands.argument("block_id", IntegerArgumentType.integer(1))
                                .then(Commands.argument("location", StringArgumentType.string())
                                        .executes(ctx -> {
                                            int id = IntegerArgumentType.getInteger(ctx, "block_id");
                                            String location = StringArgumentType.getString(ctx, "location");
                                            new RemoveProtectionCommand(plugin).remove(id, location);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("repair")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("count", IntegerArgumentType.integer(0))
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            int count = IntegerArgumentType.getInteger(ctx, "count");
                                            new RepairCommand(plugin).setFreeCount(ctx.getSource().getSender(), player, count);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("revoke")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("permission", StringArgumentType.word())
                                        .suggests(PermissionSuggestions::get)
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            String perm = StringArgumentType.getString(ctx, "permission");
                                            new RevokeCommand(plugin).removePermission(ctx.getSource().getSender(), player, perm);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("has")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("permission", StringArgumentType.word())
                                        .suggests(PermissionSuggestions::get)
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            String perm = StringArgumentType.getString(ctx, "permission");
                                            new BlueprintCommand(plugin).hasPermission(ctx.getSource().getSender(), player, perm);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("set_size")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("desktop", new SeedArgumentType())
                                        .executes(ctx -> {
                                            PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                            Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                            String desktop = ctx.getArgument("desktop", String.class);
                                            new SetSizeCommand(plugin).overwrite(ctx.getSource().getSender(), player, desktop);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("spawn_abandoned")
                        .then(Commands.argument("schematic", new SeedArgumentType())
                                .then(Commands.argument("preset", new PresetArgumentType(0))
                                        .then(Commands.argument("direction", new CompassArgumentType())
                                                .executes(ctx -> {
                                                    CommandSender executor = ctx.getSource().getSender();
                                                    if (!(executor instanceof Player player)) {
                                                        ctx.getSource().getSender().sendPlainMessage("Only players can create abandoned TARDISes!");
                                                        return Command.SINGLE_SUCCESS;
                                                    }
                                                    String s = ctx.getArgument("schematic", String.class);
                                                    String p = ctx.getArgument("preset", String.class);
                                                    String d = ctx.getArgument("direction", String.class);
                                                    Location location = player.getTargetBlock(plugin.getGeneralKeeper().getTransparent(), 16).getRelative(BlockFace.UP).getLocation();
                                                    new CreateAbandonedCommand(plugin).spawn(ctx.getSource().getSender(), s, p, d, location.getWorld(), location.blockX(), location.blockY(), location.blockZ());
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                                .then(Commands.argument("world", ArgumentTypes.world())
                                                        .then(Commands.argument("position", ArgumentTypes.blockPosition())
                                                                .executes(ctx -> {
                                                                    String s = ctx.getArgument("schematic", String.class);
                                                                    String p = ctx.getArgument("preset", String.class);
                                                                    String d = ctx.getArgument("direction", String.class);
                                                                    World world = ctx.getArgument("world", World.class);
                                                                    BlockPositionResolver blockPositionResolver = ctx.getArgument("arg", BlockPositionResolver.class);
                                                                    BlockPosition pos = blockPositionResolver.resolve(ctx.getSource());
                                                                    new CreateAbandonedCommand(plugin).spawn(ctx.getSource().getSender(), s, p, d, world, pos.blockX(), pos.blockY(), pos.blockZ());
                                                                    return Command.SINGLE_SUCCESS;
                                                                })))))))
                .then(Commands.literal("undisguise").executes(ctx -> {
                            CommandSender executor = ctx.getSource().getSender();
                            if (!(executor instanceof Player player)) {
                                ctx.getSource().getSender().sendPlainMessage("Only players can undisguise!");
                                return Command.SINGLE_SUCCESS;
                            }
                            plugin.getTardisHelper().undisguise(player);
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
                                    Player player = targetResolver.resolve(ctx.getSource()).getFirst();
                                    plugin.getTardisHelper().undisguise(player);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("update_plugin")
                        .executes(ctx -> {
                            if (!ctx.getSource().getSender().isOp()) {
                                plugin.getMessenger().message(ctx.getSource().getSender(), "You must be a server operator to run this command!");
                                return Command.SINGLE_SUCCESS;
                            }
                            new UpdateTARDISPlugins(plugin).fetchFromGitHub(ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }));
        return command.build();
    }
}
