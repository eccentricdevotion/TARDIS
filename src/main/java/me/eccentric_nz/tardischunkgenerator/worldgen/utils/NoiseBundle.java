package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import org.bukkit.util.noise.SimplexOctaveGenerator;

public record NoiseBundle(long seed,
                          SimplexOctaveGenerator ridgeNoise,
                          SimplexOctaveGenerator warpNoise,
                          SimplexOctaveGenerator heightNoise) {
}
