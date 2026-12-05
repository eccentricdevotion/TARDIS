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
package me.eccentric_nz.TARDIS.brigadier.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTransmatList;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetTravellers;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class TransmatSuggestions {

    public static CompletableFuture<Suggestions> get(final CommandContext<CommandSourceStack> ctx, final SuggestionsBuilder builder) {
        Player player = (Player) ctx.getSource().getExecutor();
        HashMap<String, Object> where = new HashMap<>();
        where.put("uuid", player.getUniqueId().toString());
        ResultSetTravellers rst = new ResultSetTravellers(TARDIS.plugin, where, false);
        if (rst.resultSet()) {
            ResultSetTransmatList rs = new ResultSetTransmatList(TARDIS.plugin, rst.getTardis_id());
            if (rs.resultSet()) {
                rs.getData().stream()
                        .filter(t -> t.name().toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase()))
                        .forEach(t -> builder.suggest(t.name()));
            }
        }
        return builder.buildFuture();
    }
}
