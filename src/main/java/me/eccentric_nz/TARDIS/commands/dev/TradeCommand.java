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
package me.eccentric_nz.TARDIS.commands.dev;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.blueprints.trader.TimeLordTraderSpawner;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TradeCommand {

    private final TARDIS plugin;

    public TradeCommand(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void spawn(CommandSender sender) {
        Player player = (Player) sender;
        Location location = player.getLocation().add(2.5d, 0, 2.5d);
        location.setPitch(0.0f);
        new TimeLordTraderSpawner(plugin).spawn(location);
    }
}
