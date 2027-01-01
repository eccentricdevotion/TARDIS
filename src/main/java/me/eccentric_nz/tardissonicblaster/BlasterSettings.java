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
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

/**
 * All blaster tuning values, read once from the blaster config.
 *
 * @author eccentric_nz
 */
public class BlasterSettings {

    private final double maxDistance;
    private final double tierStep;
    private final long cooldown;
    private final int maxCharge;
    private final int costPerBlock;
    private final int restoreCostPerBlock;
    private final boolean applyPhysics;
    private final boolean effects;
    private final boolean persistHistory;
    private final boolean readyPing;
    private final long undoExpiry;
    private final Set<Material> blockedMaterials = EnumSet.noneOf(Material.class);
    private final Map<UUID, Long> lastUse = new HashMap<>();
    private final BlasterHistory history;
    private final ConfigurationSection config;
    private final TARDIS plugin;

    public BlasterSettings(TARDIS plugin) {
        this.plugin = plugin;
        this.config = plugin.getBlasterConfig();
        maxDistance = config.getDouble("max_distance", 10.0d);
        tierStep = Math.max(0.5d, config.getDouble("tier_step", 2.0d));
        cooldown = config.getLong("cooldown", 2) * 1000L;
        maxCharge = Math.max(1, config.getInt("max_charge", 1000));
        costPerBlock = Math.max(1, config.getInt("cost_per_block", 5));
        restoreCostPerBlock = Math.max(0, config.getInt("restore_cost_per_block", 2));
        applyPhysics = config.getBoolean("apply_physics", true);
        effects = config.getBoolean("effects", true);
        persistHistory = config.getBoolean("persist_history", true);
        readyPing = config.getBoolean("ready_ping", true);
        undoExpiry = config.getLong("undo_expiry", 600) * 1000L;
        List<String> names = config.contains("blocked_materials")
                ? config.getStringList("blocked_materials")
                : List.of("OBSIDIAN", "CRYING_OBSIDIAN", "REINFORCED_DEEPSLATE");
        for (String name : names) {
            Material material = Material.matchMaterial(name);
            if (material != null) {
                blockedMaterials.add(material);
            } else {
                Bukkit.getLogger().warning("[TARDISSonicBlaster] Unknown material in blocked_materials: " + name);
            }
        }
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.BLASTER, "Loaded " + blockedMaterials.size() + " blocked materials: " + blockedMaterials);
        history = new BlasterHistory(config.getInt("history_size", 5), undoExpiry);
    }

    public double getMaxDistance() {
        return maxDistance;
    }

    /**
     * Distance (in blocks) that each "distance tier" covers.
     */
    public double getTierStep() {
        return tierStep;
    }

    public long getCooldown() {
        return cooldown;
    }

    public int getMaxCharge() {
        return maxCharge;
    }

    public int getCostPerBlock() {
        return costPerBlock;
    }

    public int getRestoreCostPerBlock() {
        return restoreCostPerBlock;
    }

    public boolean isApplyPhysics() {
        return applyPhysics;
    }

    public boolean isEffects() {
        return effects;
    }

    public boolean isPersistHistory() {
        return persistHistory;
    }

    /**
     * Play a chime when the cooldown finishes.
     */
    public boolean isReadyPing() {
        return readyPing;
    }

    /**
     * Milliseconds; 0 means never expire.
     */
    public long getUndoExpiry() {
        return undoExpiry;
    }

    public Set<Material> getBlockedMaterials() {
        return blockedMaterials;
    }

    public BlasterHistory getHistory() {
        return history;
    }

    public boolean isCoolingDown(UUID uuid) {
        Long last = lastUse.get(uuid);
        return last != null && System.currentTimeMillis() < last + cooldown;
    }

    /**
     * Milliseconds of cooldown left, 0 if ready.
     */
    public long getRemaining(UUID uuid) {
        Long last = lastUse.get(uuid);
        if (last == null) {
            return 0L;
        }
        return Math.max(0L, last + cooldown - System.currentTimeMillis());
    }

    public void markUsed(UUID uuid) {
        lastUse.put(uuid, System.currentTimeMillis());
    }

    /**
     * Free everything held in memory for a player (call on quit). Saved history stays in the database.
     */
    public void forget(UUID uuid) {
        lastUse.remove(uuid);
        history.unload(uuid);
    }
}
