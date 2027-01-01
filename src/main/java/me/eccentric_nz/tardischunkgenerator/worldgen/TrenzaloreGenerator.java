package me.eccentric_nz.tardischunkgenerator.worldgen;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardischunkgenerator.worldgen.biomeproviders.TrenzaloreBiomeProvider;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.CustomBiomeSetter;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.TrenzaloreGraveyardPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.TrenzaloreLavaRiverPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.populators.TrenzaloreTombPopulator;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.TrenzaloreTomb;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Trenzalore is a Level 2 human colony planet, where the village of Christmas is located. Christmas contains the last
 * remaining crack in space-time, through which the Time Lords broadcast the Question and triggered the Siege of
 * Trenzalore. In the original timeline, the Siege ended with the death of the Eleventh Doctor and the transformation of
 * his TARDIS into his tomb.
 */
public class TrenzaloreGenerator extends ChunkGenerator {

    private final TARDIS plugin;

    public TrenzaloreGenerator(TARDIS plugin) {
        this.plugin = plugin;
    }

    /**
     * Generates a Trenzalore world!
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
     * @return the Trenzalore biome provider
     */
    @Override
    public BiomeProvider getDefaultBiomeProvider(@NotNull WorldInfo worldInfo) {
        return new TrenzaloreBiomeProvider();
    }

    @Override
    public @NotNull List<BlockPopulator> getDefaultPopulators(@NotNull World world) {
        TrenzaloreTomb tomb = world.getKey().getKey().contains("whoniverse") ? TrenzaloreTomb.region(world) : TrenzaloreTomb.standalone(world);
        List<BlockPopulator> populators = super.getDefaultPopulators(world);
        populators.add(new TrenzaloreLavaRiverPopulator(tomb));
        populators.add(new TrenzaloreGraveyardPopulator(plugin, tomb));
        populators.add(new TrenzaloreTombPopulator(plugin, tomb));
        populators.add(new CustomBiomeSetter("trenzalore_graveyard"));
        return populators;
    }
}
