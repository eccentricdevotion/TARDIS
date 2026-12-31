package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.Material;

import java.util.Random;

public class SoulFirePopulator extends NetherPatchPopulator {

    public SoulFirePopulator() {
        super(0, 2, Material.SOUL_FIRE);
    }

    @Override
    protected Material ground(Random random) {
        return random.nextInt(4) == 0 ? Material.SOUL_SOIL : Material.SOUL_SAND;
    }
}
