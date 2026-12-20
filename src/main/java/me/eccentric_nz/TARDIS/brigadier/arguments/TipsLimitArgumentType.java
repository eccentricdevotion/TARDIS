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
package me.eccentric_nz.TARDIS.brigadier.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class TipsLimitArgumentType implements CustomArgumentType<Integer, Integer> {

    private static final SimpleCommandExceptionType ERROR_INVALID_LIMIT = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(Component.text("Invalid TIPS limit specified!"))
    );
    private final Set<Integer> LIMIT_SUBS = Set.of(400, 800, 1200, 1600);

    @Override
    public Integer parse(StringReader reader) {
        return 0;
    }

    @Override
    public <S> Integer parse(StringReader reader, S source) throws CommandSyntaxException {
        int input = reader.readInt();
        if (!LIMIT_SUBS.contains(input)) {
            throw ERROR_INVALID_LIMIT.create();
        }
        return input;
    }

    @Override
    public ArgumentType<Integer> getNativeType() {
        return IntegerArgumentType.integer(400, 1600);
    }

    @Override
    public @NotNull <S> CompletableFuture<Suggestions> listSuggestions(@NotNull CommandContext<S> context, SuggestionsBuilder builder) {
        for (Integer i : LIMIT_SUBS) {
            builder.suggest(i);
        }
        return builder.buildFuture();
    }
}
