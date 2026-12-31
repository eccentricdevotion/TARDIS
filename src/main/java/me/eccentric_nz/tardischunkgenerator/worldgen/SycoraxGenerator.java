package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardischunkgenerator.worldgen.biomeproviders.SycoraxBiomeProvider;
import me.eccentric_nz.tardischunkgenerator.worldgen.feature.TARDISTree;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.*;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Sycorax is the home planet of the species of the same name, located in the JX82 system. An inhospitable rock world,
 * it lies in the wastelands of the galaxy, many light years from Earth.
 */
public class SycoraxGenerator extends ChunkGenerator {

    private final TARDIS plugin;

    public SycoraxGenerator(TARDIS plugin) {
        this.plugin = plugin;
    }

    /**
     * Generates a Sycoraxian world!
     */
    @Override
    public boolean shouldGenerateNoise() {
        return true;
    }

    @Override
    public boolean shouldGenerateSurface() {
        return true;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return true;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return true;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return true;
    }

    /**
     * Sets the entire world to the DESERT biome
     *
     * @param worldInfo the information about this world
     * @return the Sycoraxian biome provider
     */
    @Override
    public BiomeProvider getDefaultBiomeProvider(@NotNull WorldInfo worldInfo) {
        return new SycoraxBiomeProvider();
    }

    @Override
    public @NotNull List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        List<BlockPopulator> populators = super.getDefaultPopulators(world);
        populators.add(new TARDISTreeBlockPopulator(TARDISTree.SYCORAX, 4));
        populators.add(new SycoraxStructurePopulator(plugin));
        populators.add(new SurfaceInfiniburnFirePopulator());
        populators.add(new SoulFirePopulator());
        populators.add(new CustomBiomeSetter("sycorax_fire_lands"));
        return populators;
    }
}
