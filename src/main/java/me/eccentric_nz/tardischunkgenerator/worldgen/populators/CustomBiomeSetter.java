package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.key.Key;
import org.bukkit.block.Biome;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class CustomBiomeSetter extends BlockPopulator {

    private final TARDIS plugin;
    private final Biome customBiome;

    public CustomBiomeSetter(TARDIS plugin, String customBiomeKey) {
        this.plugin = plugin;
        this.customBiome = RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.BIOME)
                .get(Key.key("tardis", customBiomeKey));
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        if (customBiome == null) {
            return;
        }
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;
        int minY = worldInfo.getMinHeight();
        int maxY = worldInfo.getMaxHeight();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    limitedRegion.setBiome(originX + x, y, originZ + z, customBiome);
                }
            }
        }
    }
}
