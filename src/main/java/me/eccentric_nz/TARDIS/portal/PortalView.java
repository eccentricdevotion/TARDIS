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
import org.bukkit.entity.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/**
 * A one way view: players in front of "from" see what is in front of "to".
 */
public class PortalView {

    // most blocks to read per tick, to avoid lag spikes with long view distances
    private static final int BUDGET = 5000;
    // how close to the door you must be to see through it
    private static final double RANGE = 16;
    // door opening, decrease MARGIN if fake blocks peek around the frame
    private static final double HALF_WIDTH = 0.5;
    private static final double HEIGHT = 2.0;
    private static final double MARGIN = 0.01;

    private final Plugin plugin;
    private final PortalSide from;
    private final PortalSide to;
    private final int depth;
    // view volume, relative to the door
    private final int radius;
    private final int minY;
    private final int maxY;
    private List<Cell> next = new ArrayList<>();
    private int index;
    private boolean scanned;
    private final Map<UUID, Location> lastEye = new HashMap<>();
    private final BlockData backdrop;
    private final UUID rotor;
    private List<Cell> cells = new ArrayList<>();
    private final Map<UUID, Map<BlockPosition, BlockData>> sent = new HashMap<>();
    private final Set<Long> tickets = new HashSet<>();
    private ItemDisplay rotorDisplay;
    // real entities behind the door, and the ones we have hidden from each viewer
    private Collection<Entity> behind = List.of();
    private final Map<UUID, Set<Entity>> hidden = new HashMap<>();
    private int rotorR, rotorH, rotorD;

    public PortalView(Plugin plugin, PortalSide from, PortalSide to, int depth, int radius, int minY, int maxY, Material backdrop, UUID rotor) {
        this.plugin = plugin;
        this.from = from;
        this.to = to;
        this.depth = depth;
        this.radius = radius;
        this.minY = minY;
        this.maxY = maxY;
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
        // carry on with the current pass, or start a new one
        if (refresh || index > 0 || !scanned) {
            read();
        }
        if (refresh || !scanned) {
            findEntities();
        }
        viewers.forEach(p -> update(p, refresh));
    }

    public void close() {
        List.copyOf(sent.keySet()).forEach(this::clear);
        release();
    }

    public void forget(UUID uuid) {
        sent.remove(uuid);
        lastEye.remove(uuid);
        hidden.remove(uuid);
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
     * Read some of the far side, keeping only blocks that differ from what is really behind the door
     */
    private void read() {
        hold();
        BlockFace in = from.into();
        BlockFace right = PortalSide.rightOf(in);
        BlockFace out = to.into().getOppositeFace();
        BlockFace farRight = PortalSide.rightOf(out);
        StructureRotation rotation = rotation(out, in);
        World world = from.world();
        int width = radius * 2 + 1;
        int height = maxY - minY + 1;
        int total = depth * width * height;
        // nearest blocks are read first
        for (int count = 0; count < BUDGET && index < total; count++, index++) {
            int d = index / (width * height) + 1;
            int r = (index / height) % width - radius;
            int h = index % height + minY;
            int y = from.y() + h;
            int farY = to.y() + h;
            if (y < world.getMinHeight() || y >= world.getMaxHeight() || farY < to.world().getMinHeight() || farY >= to.world().getMaxHeight()) {
                continue;
            }
            // getBlockData() returns a copy, so it is safe to rotate
            BlockData data = to.world().getBlockData(
                    to.x() + out.getModX() * d + farRight.getModX() * r,
                    farY,
                    to.z() + out.getModZ() * d + farRight.getModZ() * r);
            data.rotate(rotation);
            // close off the edges so the real world doesn't show through
            boolean edge = d == depth || Math.abs(r) == radius || h == minY || h == maxY;
            if (backdrop != null && edge && data.getMaterial().isAir()) {
                data = backdrop;
            }
            int x = from.x() + in.getModX() * d + right.getModX() * r;
            int z = from.z() + in.getModZ() * d + right.getModZ() * r;
            if (!data.equals(world.getBlockData(x, y, z))) {
                Cell cell = new Cell(r, h, d, Position.block(x, y, z), data);
                next.add(cell);
                // on the first pass, show blocks as soon as they are read
                if (!scanned) {
                    cells.add(cell);
                }
            }
        }
        if (index >= total) {
            cells = next;
            next = new ArrayList<>();
            index = 0;
            scanned = true;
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
        // nothing to do if they haven't moved
        if (!resend && eye.equals(lastEye.get(player.getUniqueId()))) {
            return;
        }
        lastEye.put(player.getUniqueId(), eye);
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
        hideEntities(player, e, u, v);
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
        lastEye.remove(uuid);
        Player player = plugin.getServer().getPlayer(uuid);
        // hidden entities stay hidden until shown again, even after changing world
        Set<Entity> mine = hidden.remove(uuid);
        if (player != null && mine != null) {
            mine.forEach(entity -> player.showEntity(plugin, entity));
        }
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

    private void findEntities() {
        BlockFace in = from.into();
        BlockFace right = PortalSide.rightOf(in);
        Vector door = new Vector(from.x() + 0.5, from.y(), from.z() + 0.5);
        Vector a = door.clone().add(in.getDirection()).add(right.getDirection().multiply(-radius)).add(new Vector(0, minY, 0));
        Vector b = door.clone().add(in.getDirection().multiply(depth)).add(right.getDirection().multiply(radius)).add(new Vector(0, maxY + 1, 0));
        // skip players, and entities that are only shown to certain players (like our rotor)
        behind = from.world().getNearbyEntities(BoundingBox.of(a, b).expand(1), entity -> !(entity instanceof Player) && entity.isVisibleByDefault());
    }

    private void hideEntities(Player player, double e, double u, double v) {
        Set<Entity> mine = hidden.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>());
        Set<Entity> wanted = new HashSet<>();
        for (Entity entity : behind) {
            // only hide what they can currently see, so we never reveal something hidden elsewhere
            if (entity.isValid() && visible(e, u, v, entity) && (mine.contains(entity) || player.canSee(entity))) {
                wanted.add(entity);
            }
        }
        wanted.forEach(entity -> {
            if (!mine.contains(entity)) {
                player.hideEntity(plugin, entity);
            }
        });
        mine.forEach(entity -> {
            if (!wanted.contains(entity)) {
                player.showEntity(plugin, entity);
            }
        });
        hidden.put(player.getUniqueId(), wanted);
    }

    /**
     * Is any part of this entity visible through the door opening?
     */
    private boolean visible(double e, double u, double v, Entity entity) {
        BoundingBox box = entity.getBoundingBox();
        if (entity instanceof Display) {
            box.expand(0.5); // display entities have no size
        }
        BlockFace in = from.into();
        BlockFace right = PortalSide.rightOf(in);
        double x1 = box.getMinX() - from.x() - 0.5;
        double x2 = box.getMaxX() - from.x() - 0.5;
        double z1 = box.getMinZ() - from.z() - 0.5;
        double z2 = box.getMaxZ() - from.z() - 0.5;
        double d1 = x1 * in.getModX() + z1 * in.getModZ() - 0.5;
        double d2 = x2 * in.getModX() + z2 * in.getModZ() - 0.5;
        double r1 = x1 * right.getModX() + z1 * right.getModZ();
        double r2 = x2 * right.getModX() + z2 * right.getModZ();
        double dMin = Math.max(0, Math.min(d1, d2));
        double dMax = Math.max(d1, d2);
        if (dMax <= 0 || dMin > depth) {
            return false;
        }
        double near = e / (e + dMin);
        double far = e / (e + dMax);
        return overlaps(u, Math.min(r1, r2), Math.max(r1, r2), near, far, -HALF_WIDTH + MARGIN, HALF_WIDTH - MARGIN)
                && overlaps(v, box.getMinY() - from.y(), box.getMaxY() - from.y(), near, far, MARGIN, HEIGHT - MARGIN);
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
        if (rotorD < 1 || rotorD > depth || Math.abs(rotorR) > radius) {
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
            display.setTransformation(new Transformation(
                    new Vector3f(),
                    new Quaternionf().rotationX((float) -Math.PI / 2),
                    new Vector3f(0.5f), new Quaternionf()
                )
            );
        });
    }

    private void hold() {
        if (!tickets.isEmpty()) {
            return;
        }
        BlockFace out = to.into().getOppositeFace();
        BlockFace right = PortalSide.rightOf(out);
        for (int d = 0; d <= depth; d++) {
            for (int r = -radius; r <= radius; r++) {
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
        cells = new ArrayList<>();
        next = new ArrayList<>();
        index = 0;
        scanned = false;
        behind = List.of();
        if (rotorDisplay != null) {
            rotorDisplay.remove();
            rotorDisplay = null;
        }
    }
}
