/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.tardissonicblaster;

import me.eccentric_nz.tardissonicblaster.BlasterHistory.BlockSnapshot;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

/**
 * Sounds and particles. Each distance tier has its own look and sound: the narrow
 * precision drill is a high, pale-white "ping"; the wide 5x5 blast is a deep red sonic boom.
 * Every cut also gets a beam from the gun and a wireframe outline of the hole it made.
 *
 * @author eccentric_nz
 */
public final class BlasterEffects {

    private record TierEffect(Sound fire, float fireVolume, float firePitch,
                              Sound impact, float impactVolume, float impactPitch,
                              Color colour, float dustSize,
                              Particle burst, int burstCount, double spread) {
    }

    private static final TierEffect[] TIERS = {
            // tier 1: 1x2x13 precision drill
            new TierEffect(Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.0f, 2.0f,
                    Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1.0f, 1.8f,
                    Color.WHITE, 0.6f, Particle.ELECTRIC_SPARK, 12, 0.3),
            // tier 2: 2x2x6
            new TierEffect(Sound.BLOCK_BEACON_POWER_SELECT, 0.8f, 1.8f,
                    Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1.0f, 1.2f,
                    Color.AQUA, 0.7f, Particle.ELECTRIC_SPARK, 20, 0.4),
            // tier 3: 3x3x3
            new TierEffect(Sound.BLOCK_BEACON_DEACTIVATE, 0.8f, 1.5f,
                    Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 0.8f, 1.6f,
                    Color.LIME, 0.8f, Particle.END_ROD, 15, 0.5),
            // tier 4: 4x4 + 3x3
            new TierEffect(Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 0.8f, 1.4f,
                    Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 1.0f,
                    Color.ORANGE, 0.9f, Particle.SOUL_FIRE_FLAME, 25, 0.6),
            // tier 5: 5x5x1 wide blast
            new TierEffect(Sound.ENTITY_WARDEN_SONIC_BOOM, 0.5f, 1.8f,
                    Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 0.6f,
                    Color.RED, 1.1f, Particle.SONIC_BOOM, 1, 0.0)
    };

    private static final Color RESTORE_COLOUR = Color.fromRGB(170, 85, 255);
    private static final double STEP = 0.5d;

    /**
     * @param debris block data of a removed block (taken BEFORE removal; air would be invalid)
     */
    public static void blast(Player player, int tier, Vector hitPosition, BlockData debris, List<Block> removed) {
        TierEffect effect = TIERS[Math.clamp(tier, 1, TIERS.length) - 1];
        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Location impact = hitPosition.toLocation(world);
        // sounds
        world.playSound(eye, effect.fire(), effect.fireVolume(), effect.firePitch());
        world.playSound(impact, effect.impact(), effect.impactVolume(), effect.impactPitch());
        // beam from just in front of the player's hand to the impact point
        Vector start = eye.toVector().add(eye.getDirection().multiply(0.7d)).add(new Vector(0, -0.2d, 0));
        line(world, start, hitPosition, new Particle.DustOptions(effect.colour(), effect.dustSize()));
        // impact: per-tier burst plus the target material crumbling
        double spread = effect.spread();
        world.spawnParticle(effect.burst(), impact, effect.burstCount(), spread, spread, spread, 0.05);
        world.spawnParticle(Particle.BLOCK, impact, 8 + tier * 6, 0.4, 0.4, 0.4, 0.1, debris);
        // squareness: outline the hole
        Box box = new Box();
        for (Block block : removed) {
            box.add(block.getX(), block.getY(), block.getZ());
        }
        wireframe(world, box, new Particle.DustOptions(effect.colour(), 0.5f));
    }

    public static void restore(World world, List<BlockSnapshot> restored) {
        Box box = new Box();
        for (BlockSnapshot snapshot : restored) {
            box.add(snapshot.x(), snapshot.y(), snapshot.z());
        }
        Location centre = new Location(world, (box.minX + box.maxX + 1) / 2.0d, (box.minY + box.maxY + 1) / 2.0d, (box.minZ + box.maxZ + 1) / 2.0d);
        world.playSound(centre, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);
        world.playSound(centre, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.8f);
        world.spawnParticle(Particle.REVERSE_PORTAL, centre, 40, 0.6, 0.6, 0.6, 0.1);
        wireframe(world, box, new Particle.DustOptions(RESTORE_COLOUR, 0.6f));
    }

    private static final class Box {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        void add(int x, int y, int z) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
        }
    }

    private static void wireframe(World world, Box box, Particle.DustOptions dust) {
        double x0 = box.minX, x1 = box.maxX + 1.0d;
        double y0 = box.minY, y1 = box.maxY + 1.0d;
        double z0 = box.minZ, z1 = box.maxZ + 1.0d;
        for (double y : new double[]{y0, y1}) {
            for (double z : new double[]{z0, z1}) {
                line(world, new Vector(x0, y, z), new Vector(x1, y, z), dust);
            }
        }
        for (double x : new double[]{x0, x1}) {
            for (double z : new double[]{z0, z1}) {
                line(world, new Vector(x, y0, z), new Vector(x, y1, z), dust);
            }
        }
        for (double x : new double[]{x0, x1}) {
            for (double y : new double[]{y0, y1}) {
                line(world, new Vector(x, y, z0), new Vector(x, y, z1), dust);
            }
        }
    }

    private static void line(World world, Vector from, Vector to, Particle.DustOptions dust) {
        Vector delta = to.clone().subtract(from);
        double length = delta.length();
        if (length < 0.01d) {
            return;
        }
        int steps = Math.max(1, (int) Math.ceil(length / STEP));
        delta.multiply(1.0d / steps);
        double x = from.getX(), y = from.getY(), z = from.getZ();
        for (int i = 0; i <= steps; i++) {
            world.spawnParticle(Particle.DUST, x, y, z, 1, 0, 0, 0, 0, dust);
            x += delta.getX();
            y += delta.getY();
            z += delta.getZ();
        }
    }
}
