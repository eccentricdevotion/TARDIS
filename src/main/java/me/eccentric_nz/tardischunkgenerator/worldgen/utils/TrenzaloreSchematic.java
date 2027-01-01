package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.block.data.BlockData;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/**
 * A .tschm file, parsed once; blocks are indexed [level][x][z]
 */
public record TrenzaloreSchematic(int width, int height, int length, BlockData[][][] blocks,
                                  List<BannerBlock> banners) {

    /**
     * A banner's position within the schematic, and its patterns
     */
    public record BannerBlock(int x, int level, int z, List<Pattern> patterns) {
    }

    public static TrenzaloreSchematic load(InputStream stream) throws IOException {
        try (Reader reader = new InputStreamReader(new GZIPInputStream(stream), StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject size = json.getAsJsonObject("dimensions");
            int width = size.get("width").getAsInt();
            int height = size.get("height").getAsInt();
            int length = size.get("length").getAsInt();
            BlockData[][][] blocks = new BlockData[height][width][length];
            JsonArray input = json.getAsJsonArray("input");
            List<BannerBlock> banners = new ArrayList<>();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    for (int z = 0; z < length; z++) {
                        JsonObject cell = input.get(y).getAsJsonArray().get(x).getAsJsonArray().get(z).getAsJsonObject();
                        blocks[y][x][z] = Bukkit.createBlockData(cell.get("data").getAsString());
                        if (cell.has("banner")) {
                            banners.add(new BannerBlock(x, y, z, patterns(cell.getAsJsonObject("banner"))));
                        }
                    }
                }
            }
            return new TrenzaloreSchematic(width, height, length, blocks, banners);
        }
    }

    /**
     * Reads the same format that BannerGetter writes
     */
    private static List<Pattern> patterns(JsonObject state) {
        Registry<PatternType> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BANNER_PATTERN);
        List<Pattern> list = new ArrayList<>();
        for (JsonElement element : state.getAsJsonArray("patterns")) {
            JsonObject json = element.getAsJsonObject();
            PatternType type = registry.get(NamespacedKey.minecraft(json.get("pattern").getAsString().toLowerCase(Locale.ROOT)));
            if (type != null) {
                list.add(new Pattern(DyeColor.valueOf(json.get("pattern_colour").getAsString()), type));
            }
        }
        return list;
    }
}
