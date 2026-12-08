package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

public record RegionAtmosphereConfig(
        ResourceKey<DimensionType> dimensionTypeKey,
        Identifier fakeDimensionId
) {
}