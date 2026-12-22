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

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure geometry: works out which blocks a blast covers. No world changes happen here.
 * <p>
 * The cut is a stack of rectangular layers driven INTO the surface that was hit:
 * <ul>
 * <li>distance picks the profile (close = narrow and deep, far = wide and shallow;
 * every profile is roughly the same ~25 block budget)</li>
 * <li>angle of incidence (view ray vs. surface normal) shortens the depth of oblique shots</li>
 * <li>power (battery fraction) shortens the depth when the battery is low</li>
 * <li>the surface normal decides orientation, so aiming at the floor drills a vertical shaft
 * and aiming at a wall drills a horizontal tunnel</li>
 * </ul>
 *
 * @author eccentric_nz
 */
public final class BlasterShape {

    public record Layer(int width, int height, int depth) {
    }

    private static final List<List<Layer>> PROFILES = List.of(
            List.of(new Layer(1, 2, 13)),                       // tier 1: 1x2x13 drill
            List.of(new Layer(2, 2, 6)),                        // tier 2: 2x2x6
            List.of(new Layer(3, 3, 3)),                        // tier 3: 3x3x3
            List.of(new Layer(4, 4, 1), new Layer(3, 3, 1)),    // tier 4: 4x4 then 3x3
            List.of(new Layer(5, 5, 1))                         // tier 5+: 5x5x1
    );

    public static final int TIERS = PROFILES.size();

    private BlasterShape() {
    }

    /**
     * @param origin       the block that was hit
     * @param face         the face of that block that was hit
     * @param playerFacing player's cardinal facing, used to orient cuts made into floors/ceilings
     * @param tier         1..5 TIERS, derived from distance
     * @param incidenceCos |viewDirection . faceNormal|, 1 = straight on, 0 = grazing
     * @param power        0..1 battery fraction
     * @return blocks in nearest-first order (so a partial blast on a low battery still looks clean)
     */
    public static List<Block> compute(Block origin, BlockFace face, BlockFace playerFacing, int tier, double incidenceCos, double power) {
        List<Layer> profile = PROFILES.get(Math.clamp(tier, 1, TIERS) - 1);
        double depthFactor = Math.clamp(incidenceCos, 0.35d, 1.0d) * (0.5d + 0.5d * Math.clamp(power, 0.0d, 1.0d));
        // n = direction of travel (into the surface)
        int nx = -face.getModX();
        int ny = -face.getModY();
        int nz = -face.getModZ();
        // u = cross-section "width" axis, v = cross-section "height" axis
        int[] u;
        int[] v;
        if (face.getModY() != 0) {
            boolean alongX = playerFacing == BlockFace.EAST || playerFacing == BlockFace.WEST;
            v = alongX ? new int[]{1, 0, 0} : new int[]{0, 0, 1};
            u = alongX ? new int[]{0, 0, 1} : new int[]{1, 0, 0};
        } else if (face.getModX() != 0) {
            u = new int[]{0, 0, 1};
            v = new int[]{0, 1, 0};
        } else {
            u = new int[]{1, 0, 0};
            v = new int[]{0, 1, 0};
        }
        World world = origin.getWorld();
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight() - 1;
        List<Block> blocks = new ArrayList<>(32);
        int travelled = 0;
        for (Layer layer : profile) {
            int depth = Math.max(1, (int) Math.round(layer.depth() * depthFactor));
            int uLo = -((layer.width() - 1) / 2);
            int vLo = -((layer.height() - 1) / 2);
            for (int k = 0; k < depth; k++) {
                int step = travelled + k;
                for (int a = 0; a < layer.width(); a++) {
                    for (int b = 0; b < layer.height(); b++) {
                        int ua = uLo + a;
                        int vb = vLo + b;
                        int x = origin.getX() + nx * step + u[0] * ua + v[0] * vb;
                        int y = origin.getY() + ny * step + u[1] * ua + v[1] * vb;
                        int z = origin.getZ() + nz * step + u[2] * ua + v[2] * vb;
                        if (y < minY || y > maxY) {
                            continue;
                        }
                        blocks.add(world.getBlockAt(x, y, z));
                    }
                }
            }
            travelled += depth;
        }
        return blocks;
    }
}
