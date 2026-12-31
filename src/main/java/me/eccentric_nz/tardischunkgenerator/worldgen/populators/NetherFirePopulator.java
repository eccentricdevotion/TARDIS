package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import org.bukkit.Material;

import java.util.Random;

public class NetherFirePopulator extends NetherPatchPopulator {

    public NetherFirePopulator() {
        super(1, 2, Material.FIRE);
    }

    @Override
    protected Material ground(Random random) {
        return Material.NETHERRACK;
    }
}
