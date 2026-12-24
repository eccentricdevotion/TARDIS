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
package me.eccentric_nz.TARDIS.portal;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/**
 * A one way view: players in front of "from" see what is in front of "to".
 */
public class PortalView {

    // view volume, relative to the door
    private static final int RADIUS = 8;
    private static final int MIN_Y = -2;
    private static final int MAX_Y = 7;
    // how close to the door you must be to see through it
    private static final double RANGE = 16;
    // door opening, increase MARGIN if fake blocks peek around the frame
    private static final double HALF_WIDTH = 0.5;
    private static final double HEIGHT = 2.0;
    private static final double MARGIN = 0.02;

    private final Plugin plugin;
    private final PortalSide from;
    private final PortalSide to;
    private final int depth;
    private final BlockData backdrop;
    private final UUID rotor;
    private final List<Cell> cells = new ArrayList<>();
    private final Map<UUID, Map<BlockPosition, BlockData>> sent = new HashMap<>();
    private final Set<Long> tickets = new HashSet<>();
    private ItemDisplay rotorDisplay;
    private int rotorR, rotorH, rotorD;

    private record Cell(int r, int h, int d, BlockPosition pos, BlockData data) {
    }

    public PortalView(Plugin plugin, PortalSide from, PortalSide to, int depth, Material backdrop, UUID rotor) {
        this.plugin = plugin;
        this.from = from;
        this.to = to;
        this.depth = depth;
        this.backdrop = backdrop == null ? null : backdrop.createBlockData();
        this.rotor = rotor;
    }

    /**
     * @param refresh whether to re-read the blocks and resend everything
     */
    public void tick(boolean refresh) {
        List<Player> viewers = from.world().getPlayers().stream().filter(this::canSee).toList();
        // tidy up players who have stopped looking
        for (UUID uuid : List.copyOf(sent.keySet())) {
            if (viewers.stream().noneMatch(p -> p.getUniqueId().equals(uuid))) {
                clear(uuid);
            }
        }
        if (viewers.isEmpty()) {
            release();
            return;
        }
        if (refresh || cells.isEmpty()) {
            read();
        }
        viewers.forEach(p -> update(p, refresh));
    }

    public void close() {
        List.copyOf(sent.keySet()).forEach(this::clear);
        release();
    }

    public void forget(UUID uuid) {
        sent.remove(uuid);
    }

    private double eyeDistance(Location eye) {
        BlockFace f = from.into();
        return 0.5 - ((eye.getX() - from.x() - 0.5) * f.getModX() + (eye.getZ() - from.z() - 0.5) * f.getModZ());
    }

    private double eyeSideways(Location eye) {
        BlockFace f = PortalSide.rightOf(from.into());
        return (eye.getX() - from.x() - 0.5) * f.getModX() + (eye.getZ() - from.z() - 0.5) * f.getModZ();
    }

    private boolean canSee(Player player) {
        Location eye = player.getEyeLocation();
        double e = eyeDistance(eye);
        return e > 0.4 && e < RANGE && Math.abs(eyeSideways(eye)) < RANGE && Math.abs(eye.getY() - from.y()) < RANGE;
    }

    /**
     * Read the far side, keeping only blocks that differ from what is really behind the door
     */
    private void read() {
        hold();
        cells.clear();
        BlockFace in = from.into();
        BlockFace right = PortalSide.rightOf(in);
        BlockFace out = to.into().getOppositeFace();
        BlockFace farRight = PortalSide.rightOf(out);
        StructureRotation rotation = rotation(out, in);
        World world = from.world();
        for (int d = 1; d <= depth; d++) {
            for (int r = -RADIUS; r <= RADIUS; r++) {
                for (int h = MIN_Y; h <= MAX_Y; h++) {
                    int y = from.y() + h;
                    if (y < world.getMinHeight() || y >= world.getMaxHeight()) {
                        continue;
                    }
                    // getBlockData() returns a copy, so it is safe to rotate
                    BlockData data = to.world().getBlockData(
                            to.x() + out.getModX() * d + farRight.getModX() * r,
                            to.y() + h,
                            to.z() + out.getModZ() * d + farRight.getModZ() * r);
                    data.rotate(rotation);
                    // close off the edges so the real world doesn't show through
                    boolean edge = d == depth || Math.abs(r) == RADIUS || h == MIN_Y || h == MAX_Y;
                    if (backdrop != null && edge && data.getMaterial().isAir()) {
                        data = backdrop;
                    }
                    int x = from.x() + in.getModX() * d + right.getModX() * r;
                    int z = from.z() + in.getModZ() * d + right.getModZ() * r;
                    if (!data.equals(world.getBlockData(x, y, z))) {
                        cells.add(new Cell(r, h, d, Position.block(x, y, z), data));
                    }
                }
            }
        }
        readRotor(out, farRight);
    }

    private static StructureRotation rotation(BlockFace source, BlockFace target) {
        List<BlockFace> compass = List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
        return switch (Math.floorMod(compass.indexOf(target) - compass.indexOf(source), 4)) {
            case 1 -> StructureRotation.CLOCKWISE_90;
            case 2 -> StructureRotation.CLOCKWISE_180;
            case 3 -> StructureRotation.COUNTERCLOCKWISE_90;
            default -> StructureRotation.NONE;
        };
    }

    /**
     * Is any part of this block visible through the door opening?
     */
    private boolean visible(double e, double u, double v, int r, int h, int d) {
        double near = e / (e + d - 1);
        double far = e / (e + d);
        return overlaps(u, r - 0.5, r + 0.5, near, far, -HALF_WIDTH + MARGIN, HALF_WIDTH - MARGIN)
                && overlaps(v, h, h + 1, near, far, MARGIN, HEIGHT - MARGIN);
    }

    private static boolean overlaps(double eye, double min, double max, double near, double far, double lo, double hi) {
        double a = Math.min(eye + (min - eye) * near, eye + (min - eye) * far);
        double b = Math.max(eye + (max - eye) * near, eye + (max - eye) * far);
        return b > lo && a < hi;
    }

    private void update(Player player, boolean resend) {
        Location eye = player.getEyeLocation();
        double e = eyeDistance(eye);
        double u = eyeSideways(eye);
        double v = eye.getY() - from.y();
        Map<BlockPosition, BlockData> wanted = new HashMap<>();
        for (Cell c : cells) {
            if (visible(e, u, v, c.r(), c.h(), c.d())) {
                wanted.put(c.pos(), c.data());
            }
        }
        Map<BlockPosition, BlockData> previous = sent.getOrDefault(player.getUniqueId(), Map.of());
        Map<Position, BlockData> changes = new HashMap<>();
        wanted.forEach((pos, data) -> {
            if (resend || !data.equals(previous.get(pos))) {
                changes.put(pos, data);
            }
        });
        // put back blocks that have gone out of view
        previous.keySet().forEach(pos -> {
            if (!wanted.containsKey(pos)) {
                changes.put(pos, real(pos));
            }
        });
        if (!changes.isEmpty()) {
            player.sendMultiBlockChange(changes);
        }
        sent.put(player.getUniqueId(), wanted);
        if (rotorDisplay != null) {
            if (visible(e, u, v, rotorR, rotorH, rotorD)) {
                player.showEntity(plugin, rotorDisplay);
            } else {
                player.hideEntity(plugin, rotorDisplay);
            }
        }
    }

    private BlockData real(BlockPosition pos) {
        return from.world().getBlockData(pos.blockX(), pos.blockY(), pos.blockZ());
    }

    private void clear(UUID uuid) {
        Map<BlockPosition, BlockData> previous = sent.remove(uuid);
        Player player = plugin.getServer().getPlayer(uuid);
        // if they've changed world the client has already dropped the fake blocks
        if (previous == null || player == null || !player.getWorld().equals(from.world())) {
            return;
        }
        Map<Position, BlockData> changes = new HashMap<>();
        previous.keySet().forEach(pos -> changes.put(pos, real(pos)));
        if (!changes.isEmpty()) {
            player.sendMultiBlockChange(changes);
        }
        if (rotorDisplay != null) {
            player.hideEntity(plugin, rotorDisplay);
        }
    }

    private void readRotor(BlockFace out, BlockFace farRight) {
        if (rotor == null || rotorDisplay != null) {
            return;
        }
        Entity entity = plugin.getServer().getEntity(rotor);
        if (!(entity instanceof ItemFrame frame) || !frame.getWorld().equals(to.world())) {
            return;
        }
        Location l = frame.getLocation();
        int dx = l.getBlockX() - to.x();
        int dz = l.getBlockZ() - to.z();
        rotorD = dx * out.getModX() + dz * out.getModZ();
        rotorR = dx * farRight.getModX() + dz * farRight.getModZ();
        rotorH = l.getBlockY() - to.y();
        if (rotorD < 1 || rotorD > depth || Math.abs(rotorR) > RADIUS) {
            return;
        }
        BlockFace in = from.into();
        BlockFace right = PortalSide.rightOf(in);
        Location at = new Location(from.world(),
                from.x() + in.getModX() * rotorD + right.getModX() * rotorR + 0.5,
                from.y() + rotorH + 0.05,
                from.z() + in.getModZ() * rotorD + right.getModZ() * rotorR + 0.5);
        rotorDisplay = from.world().spawn(at, ItemDisplay.class, display -> {
            display.setPersistent(false);
            display.setVisibleByDefault(false);
            display.setItemStack(frame.getItem());
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            // lie flat, like an item in a floor mounted frame
            display.setTransformation(new Transformation(new Vector3f(),
                    new Quaternionf().rotationX((float) -Math.PI / 2), new Vector3f(0.5f), new Quaternionf()));
        });
    }

    private void hold() {
        if (!tickets.isEmpty()) {
            return;
        }
        BlockFace out = to.into().getOppositeFace();
        BlockFace right = PortalSide.rightOf(out);
        for (int d = 0; d <= depth; d++) {
            for (int r = -RADIUS; r <= RADIUS; r++) {
                int cx = (to.x() + out.getModX() * d + right.getModX() * r) >> 4;
                int cz = (to.z() + out.getModZ() * d + right.getModZ() * r) >> 4;
                // only remember tickets we added, so we don't remove anyone else's
                if (to.world().addPluginChunkTicket(cx, cz, plugin)) {
                    tickets.add(((long) cx << 32) | (cz & 0xffffffffL));
                }
            }
        }
    }

    private void release() {
        tickets.forEach(k -> to.world().removePluginChunkTicket((int) (k >> 32), (int) k.longValue(), plugin));
        tickets.clear();
        cells.clear();
        if (rotorDisplay != null) {
            rotorDisplay.remove();
            rotorDisplay = null;
        }
    }
}
