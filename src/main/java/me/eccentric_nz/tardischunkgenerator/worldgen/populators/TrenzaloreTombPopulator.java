package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreLayout;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreSchematic;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreTomb;
import org.bukkit.Material;
import org.bukkit.block.Banner;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Random;
import java.util.logging.Level;

/**
 * Places the giant TARDIS. It is at most 31 blocks square and centred on a chunk, so that chunk's LimitedRegion (which
 * reaches 16 blocks further in each direction) can build the whole thing in one go.
 */
public class TrenzaloreTombPopulator extends BlockPopulator {

    private static final String path = "schematics/trenzalore_tardis.tschm";

    private final TrenzaloreTomb tomb;
    private TrenzaloreSchematic schematic;

    public TrenzaloreTombPopulator(TARDIS plugin, TrenzaloreTomb tomb) {
        this.tomb = tomb;
        try (InputStream stream = plugin.getResource(path)) {
            if (stream == null) {
                plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "Schematic not found in jar: " + path);
                return;
            }
            schematic = TrenzaloreSchematic.load(stream);
        } catch (IOException | RuntimeException e) {
            plugin.getLogger().log(Level.WARNING, "Could not load " + path, e);
        }
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        if (schematic == null || chunkX != tomb.chunkX() || chunkZ != tomb.chunkZ()) {
            return;
        }
        int startX = tomb.centreX() - schematic.width() / 2;
        int startZ = tomb.centreZ() - schematic.length() / 2;
        int[][] ground = new int[schematic.width()][schematic.length()];
        for (int x = 0; x < schematic.width(); x++) {
            for (int z = 0; z < schematic.length(); z++) {
                ground[x][z] = TrenzaloreLayout.ground(region, startX + x, startZ + z);
            }
        }
        int[] sorted = Arrays.stream(ground).flatMapToInt(Arrays::stream).sorted().toArray();
        int base = sorted[sorted.length / 2];
        for (int x = 0; x < schematic.width(); x++) {
            for (int z = 0; z < schematic.length(); z++) {
                int wx = startX + x;
                int wz = startZ + z;
                for (int y = ground[x][z] + 1; y < base; y++) {
                    region.setType(wx, y, wz, Material.COBBLED_DEEPSLATE);
                }
                TrenzaloreLayout.clearAbove(region, wx, base, wz, schematic.height());
                for (int level = 0; level < schematic.height(); level++) {
                    BlockData data = schematic.blocks()[level][x][z];
                    // structure void means "leave whatever is there"
                    if (data.getMaterial() != Material.STRUCTURE_VOID) {
                        region.setBlockData(wx, base + level, wz, data);
                    }
                }
            }
        }
        // banner patterns can only be set once the banner blocks exist
        for (TrenzaloreSchematic.BannerBlock b : schematic.banners()) {
            if (region.getBlockState(startX + b.x(), base + b.level(), startZ + b.z()) instanceof Banner banner) {
                banner.setPatterns(b.patterns());
                banner.update(true, false);
            }
        }
    }
}
