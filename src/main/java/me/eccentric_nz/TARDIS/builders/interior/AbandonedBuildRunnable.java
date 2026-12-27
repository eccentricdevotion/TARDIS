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
package me.eccentric_nz.TARDIS.builders.interior;

import com.google.gson.JsonArray;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.schematic.setters.ItemDisplaySetter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Builds the interior of an abandoned TARDIS.
 *
 * @author eccentric_nz
 */
class AbandonedBuildRunnable extends TardisBuildRunnable {

    private final Player player;
    private TIPSData pos;

    /**
     * @param player the player to show the progress bar to, may be null.
     */
    AbandonedBuildRunnable(TARDIS plugin, Schematic schematic, World world, int dbID, Player player) {
        super(plugin, schematic, world, dbID);
        this.player = player;
    }

    @Override
    protected boolean prepare() {
        TARDISInteriorPositioning positioning = new TARDISInteriorPositioning(plugin);
        int slot = positioning.getFreeSlot();
        pos = positioning.getTIPSData(slot);
        set.put("tips", slot);
        origin = new Location(world, pos.getCentreX(), schematic.getStartY(), pos.getCentreZ());
        return true;
    }

    @Override
    protected void ready() {
        super.ready();
        recordChunks(dbID);
    }

    @Override
    protected Player viewer() {
        return player;
    }

    @Override
    protected String consoleOwner() {
        return TARDISConstants.UUID_ZERO.toString();
    }

    @Override
    protected Material emptyBlock() {
        return Material.AIR;
    }

    @Override
    protected BlockData wool(Material type, BlockData data, int x, int y, int z) {
        // wall and floor are always plain orange and light grey wool
        return themedWool(type, data, x, y, z, Material.ORANGE_WOOL, Material.LAPIS_BLOCK, Material.LIGHT_GRAY_WOOL, Material.LAPIS_BLOCK);
    }

    @Override
    protected void itemDisplays(JsonArray displays) {
        if (player != null) {
            ItemDisplaySetter.process(displays, player, origin, dbID);
        } else {
            displays.forEach((display) -> ItemDisplaySetter.fakeBlock(display.getAsJsonObject(), origin, dbID));
        }
    }

    @Override
    protected void finish() {
        placeFinishingTouches();
        if (plugin.isWorldGuardOnServer() && plugin.getConfig().getBoolean("preferences.use_worldguard")) {
            UUID uuid = UUID.randomUUID();
            plugin.getWorldGuardUtils().addWGProtection(uuid, uuid.toString(), pos, world);
        }
        updateTardis(dbID);
    }
}
