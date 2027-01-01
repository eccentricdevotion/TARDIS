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

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardissonicblaster.BlasterHistory.BlockSnapshot;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Blast (remove), restore (undo) and recharge.
 *
 * @author eccentric_nz
 */
public class TARDISSonicBlasterAction {

    private final TARDIS plugin;
    private final BlasterSettings settings;

    public TARDISSonicBlasterAction(TARDIS plugin, BlasterSettings settings) {
        this.plugin = plugin;
        this.settings = settings;
    }

    public void blast(Player player, ItemStack blaster, RayTraceResult hit) {
        Block origin = hit.getHitBlock();
        BlockFace face = hit.getHitBlockFace();
        if (origin == null || face == null) {
            return;
        }
        int charge = TARDISSonicBlasterUtils.getCharge(blaster);
        int affordable = charge / settings.getCostPerBlock();
        if (affordable < 1) {
            actionBar(player, "Battery depleted! Sneak + right-click with a Blaster Battery in your off hand.", NamedTextColor.RED);
            return;
        }
        Location eye = player.getEyeLocation();
        double distance = eye.toVector().distance(hit.getHitPosition());
        int tier = Math.clamp((long) Math.ceil(distance / settings.getTierStep()), 1, BlasterShape.TIERS);
        double incidence = Math.abs(eye.getDirection().dot(face.getDirection()));
        double power = (double) charge / settings.getMaxCharge();

        List<Block> candidates = BlasterShape.compute(origin, face, player.getFacing(), tier, incidence, power);
        List<Block> targets = new ArrayList<>(candidates.size());
        List<BlockSnapshot> snapshots = new ArrayList<>(candidates.size());
        for (Block block : candidates) {
            if (targets.size() >= affordable) {
                break;
            }
            if (canBlast(player, block)) {
                targets.add(block);
                snapshots.add(new BlockSnapshot(block.getX(), block.getY(), block.getZ(), block.getBlockData()));
            }
        }
        if (targets.isEmpty()) {
            actionBar(player, "Nothing to blast there.", NamedTextColor.GRAY);
            return;
        }
        // snapshots were taken above; now remove
        boolean physics = settings.isApplyPhysics();
        for (Block block : targets) {
            block.setType(Material.AIR, physics);
        }
        UUID uuid = player.getUniqueId();
        settings.getHistory().push(uuid, new BlasterHistory.Cut(UUID.randomUUID(), origin.getWorld().getUID(), snapshots, System.currentTimeMillis()));
        int remaining = charge - targets.size() * settings.getCostPerBlock();
        TARDISSonicBlasterUtils.setCharge(blaster, remaining);
        player.getInventory().setItemInMainHand(blaster);
        startCooldown(player, blaster);
        if (settings.isEffects()) {
            BlasterEffects.blast(player, tier, hit.getHitPosition(), snapshots.getFirst().data(), targets);
        }
        actionBar(player, "Blasted " + targets.size() + " blocks (tier " + tier + ")  |  Charge: " + remaining + "/" + settings.getMaxCharge(), NamedTextColor.GOLD);
    }

    public void restore(Player player, ItemStack blaster) {
        UUID uuid = player.getUniqueId();
        BlasterHistory.Cut cut = settings.getHistory().peek(uuid);
        if (cut == null) {
            actionBar(player, "Nothing to restore.", NamedTextColor.GRAY);
            return;
        }
        World world = Bukkit.getWorld(cut.world());
        if (world == null) {
            settings.getHistory().pop(uuid);
            return;
        }
        BlockSnapshot first = cut.blocks().getFirst();
        if (!player.getWorld().equals(world)
                || player.getLocation().distanceSquared(new Location(world, first.x(), first.y(), first.z())) > Math.pow(settings.getMaxDistance() * 2, 2)) {
            actionBar(player, "Too far from the last cut to restore it.", NamedTextColor.RED);
            return;
        }
        // only fill holes that are still empty: never overwrite anything built (or landed) since
        List<BlockSnapshot> restorable = new ArrayList<>(cut.blocks().size());
        for (BlockSnapshot snapshot : cut.blocks()) {
            Block block = world.getBlockAt(snapshot.x(), snapshot.y(), snapshot.z());
            if ((block.getType().isAir() || block.isLiquid()) && !isTardisProtected(block)) {
                restorable.add(snapshot);
            }
        }
        if (restorable.isEmpty()) {
            settings.getHistory().pop(uuid);
            actionBar(player, "The hole has already been filled.", NamedTextColor.GRAY);
            return;
        }
        int charge = TARDISSonicBlasterUtils.getCharge(blaster);
        int cost = restorable.size() * settings.getRestoreCostPerBlock();
        if (charge < cost) {
            actionBar(player, "Not enough charge to restore (need " + cost + ", have " + charge + ").", NamedTextColor.RED);
            return;
        }
        // no physics: put everything back exactly as it was, no cascades
        for (BlockSnapshot snapshot : restorable) {
            world.getBlockAt(snapshot.x(), snapshot.y(), snapshot.z()).setBlockData(snapshot.data(), false);
        }
        settings.getHistory().pop(uuid);
        int remaining = charge - cost;
        TARDISSonicBlasterUtils.setCharge(blaster, remaining);
        player.getInventory().setItemInMainHand(blaster);
        startCooldown(player, blaster);
        if (settings.isEffects()) {
            BlasterEffects.restore(world, restorable);
        }
        actionBar(player, "Restored " + restorable.size() + " blocks  |  Charge: " + remaining + "/" + settings.getMaxCharge(), NamedTextColor.AQUA);
    }

    /**
     * @return true if the off-hand held a battery (whether or not it was needed)
     */
    public boolean recharge(Player player, ItemStack blaster) {
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (!TARDISSonicBlasterUtils.isBattery(offHand)) {
            return false;
        }
        if (TARDISSonicBlasterUtils.getCharge(blaster) >= settings.getMaxCharge()) {
            actionBar(player, "Blaster is already fully charged.", NamedTextColor.GRAY);
            return true;
        }
        offHand.subtract(1);
        player.getInventory().setItemInOffHand(offHand);
        TARDISSonicBlasterUtils.setCharge(blaster, settings.getMaxCharge());
        player.getInventory().setItemInMainHand(blaster);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.2f);
        actionBar(player, "Blaster recharged: " + settings.getMaxCharge() + "/" + settings.getMaxCharge(), NamedTextColor.GREEN);
        return true;
    }

    /**
     * Tell the player how long until the blaster can be used again.
     */
    public void showCooldown(Player player) {
        double seconds = settings.getRemaining(player.getUniqueId()) / 1000.0d;
        actionBar(player, String.format("Blaster recharging... %.1fs", seconds), NamedTextColor.GRAY);
    }

    /**
     * Records the use, shows the vanilla cooldown sweep over the item in the hotbar and,
     * when it finishes, pings the player so they know it's ready.
     */
    private void startCooldown(Player player, ItemStack blaster) {
        settings.markUsed(player.getUniqueId());
        int ticks = (int) (settings.getCooldown() / 50L);
        if (ticks < 1) {
            return;
        }
        // uses the blaster's own cooldown group (see recipe), so ordinary golden hoes aren't affected
        player.setCooldown(blaster, ticks);
        if (settings.isReadyPing()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && TARDISSonicBlasterUtils.isBlaster(player.getInventory().getItemInMainHand())) {
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f, 2.0f);
                    actionBar(player, "Blaster ready", NamedTextColor.GREEN);
                }
            }, ticks);
        }
    }

    private boolean canBlast(Player player, Block block) {
        Material type = block.getType();
        if (type.isAir() || block.isLiquid() || type.getHardness() < 0 || settings.getBlockedMaterials().contains(type)) {
            return false;
        }
        // police box exteriors and other protected TARDIS blocks
        if (isTardisProtected(block)) {
            return false;
        }
        // containers, spawners, signs etc: avoids item loss / duplication
        if (block.getState(false) instanceof TileState) {
            return false;
        }
        // lets WorldGuard, Towny, GriefPrevention, CoreProtect etc. veto or log the removal
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        event.setDropItems(false);
        event.setExpToDrop(0);
        return event.callEvent();
    }

    private boolean isTardisProtected(Block block) {
        return plugin.getGeneralKeeper().getProtectBlockMap().containsKey(block.getLocation().toString());
    }

    private void actionBar(Player player, String message, NamedTextColor colour) {
        player.sendActionBar(Component.text(message, colour));
    }
}
