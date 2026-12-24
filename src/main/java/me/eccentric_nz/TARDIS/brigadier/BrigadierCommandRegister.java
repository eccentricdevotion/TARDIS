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

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import me.eccentric_nz.TARDIS.TARDIS;

import java.util.List;

public class BrigadierCommandRegister {

    private final ReloadableRegistrarEvent<Commands> commands;
    private final TARDIS plugin;

    public BrigadierCommandRegister(ReloadableRegistrarEvent<Commands> commands, TARDIS plugin) {
        this.commands = commands;
        this.plugin = plugin;
    }

    public void addAll() {
        commands.registrar().register(new AdminCommandNode(plugin).build(), List.of("tadmin"));
        commands.registrar().register(new AreasCommandNode(plugin).build(), List.of("tarea"));
        commands.registrar().register(new ArtronStorageCommandNode(plugin).build(), List.of("tartron"));
        commands.registrar().register(new BindCommandNode(plugin).build(), List.of("tbind"));
        commands.registrar().register(new BookCommandNode(plugin).build(), List.of("tbook"));
        commands.registrar().register(new CallCommandNode(plugin).build(), List.of("tcall"));
        commands.registrar().register(new ConfigCommandNode(plugin).build(), List.of("tconfig"));
        commands.registrar().register(new DevCommandNode(plugin).build(), List.of("tdev"));
        commands.registrar().register(new DisplayCommandNode(plugin).build(), List.of("tdisplay"));
        commands.registrar().register(new GamemodeCommandNode().build(), List.of("tgm"));
        commands.registrar().register(new SurvivalCommandNode().build(), List.of());
        commands.registrar().register(new CreativeCommandNode().build(), List.of());
        commands.registrar().register(new AdventureCommandNode().build(), List.of());
        commands.registrar().register(new SpectatorCommandNode().build(), List.of());
        commands.registrar().register(new GiveCommandNode(plugin).build(), List.of("tgive"));
        commands.registrar().register(new GravityCommandNode(plugin).build(), List.of("tgravity"));
        commands.registrar().register(new HandlesCommandNode(plugin).build(), List.of("tardishandles", "thandles"));
        commands.registrar().register(new InfoCommandNode(plugin).build(), List.of());
        commands.registrar().register(new JunkCommandNode(plugin).build(), List.of("tjunk"));
        commands.registrar().register(new NetherPortalCommandNode(plugin).build(), List.of("tnetherportal", "tnp"));
        commands.registrar().register(new PlotCommandNode(plugin).build(), List.of("tplot"));
        commands.registrar().register(new RecipeCommandNode(plugin).build(), List.of("trecipe"));
        commands.registrar().register(new PreferencesCommandNode(plugin).build(), List.of("tprefs"));
        commands.registrar().register(new RemoteCommandNode(plugin).build(), List.of("tremote"));
        commands.registrar().register(new SayCommandNode(plugin).build(), List.of("tsay"));
        commands.registrar().register(new SchematicCommandNode(plugin).build(), List.of("ts", "tschematic"));
        commands.registrar().register(new SudoCommandNode(plugin).build(), List.of("tsudo"));
        commands.registrar().register(new TardisCommandNode(plugin).build(), List.of("tt"));
        commands.registrar().register(new TeleportCommandNode().build(), List.of("tardistp", "ttp"));
        commands.registrar().register(new TimeCommandNode(plugin).build(), List.of("ttime"));
        commands.registrar().register(new TravelCommandNode(plugin).build(), List.of("ttravel"));
        commands.registrar().register(new WorldCommandNode(plugin).build(), List.of("tworld"));
        commands.registrar().register(new QuestionCommandNode(plugin).build(), List.of("t?", "tardishelp"));
        commands.registrar().register(new RoomCommandNode(plugin).build(), List.of("tardisroom", "troom"));
        commands.registrar().register(new WhoniverseCommandNode(plugin).build(), List.of());
    }
}
