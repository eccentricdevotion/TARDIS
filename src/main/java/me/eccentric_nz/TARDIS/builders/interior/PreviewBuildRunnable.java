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
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.schematic.setters.ItemDisplaySetter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;

import java.util.HashMap;

/**
 * Builds a console preview.
 *
 * @author eccentric_nz
 */
public class PreviewBuildRunnable extends SchematicBuildRunnable {

    private final int tips;

    public PreviewBuildRunnable(TARDIS plugin, Schematic schematic, World world) {
        super(plugin, schematic, world);
        this.tips = schematic.getPreview();
    }

    @Override
    protected boolean prepare() {
        TIPSData pos = new TARDISInteriorPositioning(plugin).getTIPSData(tips);
        origin = new Location(world, pos.getCentreX(), schematic.getStartY(), pos.getCentreZ());
        world.getChunkAt(origin).load(true);
        return true;
    }

    @Override
    protected BlockData wool(Material type, BlockData data, int x, int y, int z) {
        return switch (type) {
            case ORANGE_WOOL -> displayBlock(data, TARDISBlockDisplayItem.HEXAGON, x, y, z);
            case BLUE_WOOL -> displayBlock(data, TARDISBlockDisplayItem.BLUE_BOX, x, y, z);
            default -> data;
        };
    }

    @Override
    protected void record(Material type, BlockData data, int x, int y, int z) {
        if (type == Material.IRON_DOOR && ((Bisected) data).getHalf() == Bisected.Half.BOTTOM) {
            // remember spawn location for this console preview
            HashMap<String, Object> transmat = new HashMap<>();
            transmat.put("tardis_id", tips);
            transmat.put("name", permission);
            transmat.put("world", world.getKey().asString());
            transmat.put("x", x + 0.5d);
            transmat.put("y", y);
            transmat.put("z", z + 1);
            plugin.getQueryFactory().doInsert("transmats", transmat);
        }
    }

    @Override
    protected void itemDisplays(JsonArray displays) {
        displays.forEach((display) -> ItemDisplaySetter.fakeBlock(display.getAsJsonObject(), origin, tips));
    }

    @Override
    protected void finish() {
        placeFinishingTouches();
    }
}
