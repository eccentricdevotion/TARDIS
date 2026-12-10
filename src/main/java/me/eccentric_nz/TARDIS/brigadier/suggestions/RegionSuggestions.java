package me.eccentric_nz.TARDIS.brigadier.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.CompositeGrid;
import me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse.PlayableRegion;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class RegionSuggestions {

    public static CompletableFuture<Suggestions> get(final CommandContext<CommandSourceStack> ctx, final SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            String id = region.id().toLowerCase(Locale.ROOT);
            if (id.startsWith(remaining)) {
                builder.suggest(id);
            }
        }
        return builder.buildFuture();
    }
}
