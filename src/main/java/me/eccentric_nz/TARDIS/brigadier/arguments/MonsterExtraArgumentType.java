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
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.bukkit.DyeColor;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class MonsterExtraArgumentType implements CustomArgumentType<String, String> {

    private static final SimpleCommandExceptionType ERROR_INVALID_OPT = new SimpleCommandExceptionType(
            MessageComponentSerializer.message().serialize(Component.text("Invalid mannequin equipment specified!"))
    );
    private final Set<String> EXTRAS = new HashSet<>();

    public MonsterExtraArgumentType() {
        for (DyeColor dye : DyeColor.values()) {
            EXTRAS.add(dye.toString());
        }
        EXTRAS.add("alternate");
        EXTRAS.add("flying");
        EXTRAS.add("flaming");
        EXTRAS.add("CYBERMAN_RISE");
        EXTRAS.add("CYBER_LORD");
        EXTRAS.add("BLACK_CYBERMAN");
        EXTRAS.add("CYBERMAN_EARTHSHOCK");
        EXTRAS.add("CYBERMAN_INVASION");
        EXTRAS.add("CYBERMAN_MOONBASE");
        EXTRAS.add("CYBERMAN_TENTH_PLANET");
        EXTRAS.add("WOOD_CYBERMAN");
    }

    @Override
    public @NotNull String parse(@NotNull StringReader reader) {
        return "";
    }

    @Override
    public <S> @NotNull String parse(StringReader reader, @NotNull S source) throws CommandSyntaxException {
        String input = reader.readUnquotedString();
        if (!EXTRAS.contains(input)) {
            throw ERROR_INVALID_OPT.create();
        }
        return input;
    }

    @Override
    public @NotNull ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public @NotNull <S> CompletableFuture<Suggestions> listSuggestions(@NotNull CommandContext<S> context, SuggestionsBuilder builder) {
        EXTRAS.stream()
                .filter(e -> e.toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase()))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }
}
