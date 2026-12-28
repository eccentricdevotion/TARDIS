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
package me.eccentric_nz.TARDIS;

import me.eccentric_nz.TARDIS.ARS.ARSConverter;
import me.eccentric_nz.TARDIS.chameleon.construct.ConstructsConverter;
import me.eccentric_nz.TARDIS.database.converters.*;
import me.eccentric_nz.TARDIS.doors.InteractionDoorUpdater;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.files.AllInOneConfigConverter;
import me.eccentric_nz.TARDIS.rooms.eye.EyePopulator;
import org.bukkit.util.FileUtil;

import java.io.File;

public class TARDISConversions {

    private final TARDIS plugin;
    private int conversions = 0;

    public TARDISConversions(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void convert() {
        if (!plugin.getConfig().getBoolean("conversions.condenser_materials") || !plugin.getConfig().getBoolean("conversions.player_prefs_materials") || !plugin.getConfig().getBoolean("conversions.block_materials")) {
            MaterialIDConverter converter = new MaterialIDConverter(plugin);
            converter.checkCondenserData();
            converter.checkPlayerPrefsData();
            converter.checkBlockData();
            new FarmingConverter(plugin).update();
        }
        if (!plugin.getConfig().getBoolean("conversions.block_wall_signs")) {
            new WallSignConverter(plugin).convertSignBlocks();
            plugin.getConfig().set("conversions.block_wall_signs", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.short_grass")) {
            new GrassConverter(plugin).checkBlockData();
            plugin.getConfig().set("conversions.short_grass", true);
            conversions++;
        }
        // insert eye records
        if (!plugin.getConfig().getBoolean("conversions.eyes")) {
            new EyePopulator(plugin).insert();
            plugin.getConfig().set("conversions.eyes", true);
            conversions++;
        }
        // update database materials
        if (!plugin.getConfig().getBoolean("conversions.ars_materials")) {
            new ARSConverter(plugin).convertARS();
            plugin.getConfig().set("conversions.ars_materials", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.constructs")) {
            new ConstructsConverter(plugin).convertConstructs();
            plugin.getConfig().set("conversions.constructs", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.controls")) {
            new ControlsConverter(plugin).update();
            plugin.getConfig().set("conversions.controls", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.bind")) {
            new BindConverter(plugin).update();
            plugin.getConfig().set("conversions.bind", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.icons")) {
            new SaveIconUpdate(plugin).addIcons();
            plugin.getConfig().set("conversions.icons", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.archive_wall_data")) {
            new WallConverter(plugin).processArchives();
            plugin.getConfig().set("conversions.archive_wall_data", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.legacy_default")) {
            new LegacyConverter(plugin).setOriginal();
            plugin.getConfig().set("conversions.legacy_default", true);
            conversions++;
        }
        if (!plugin.getConfig().getBoolean("conversions.all_in_one.helper")) {
            if (new AllInOneConfigConverter(plugin).transferConfig(TardisModule.HELPER)) {
                plugin.getConfig().set("conversions.all_in_one.helper", true);
                conversions++;
            }
        }
        if (!plugin.getConfig().getBoolean("conversions.interior_door_id")) {
            if (new InteractionDoorUpdater(plugin).addIds()) {
                plugin.getConfig().set("conversions.interior_door_id", true);
                conversions++;
            }
        }
        if (!plugin.getConfig().getBoolean("conversions.keyed_worlds")) {
            // backup database
            File oldFile = new File(plugin.getDataFolder() + File.separator + "TARDIS.db");
            File newFile = new File(plugin.getDataFolder() + File.separator + "TARDIS_" + System.currentTimeMillis() + ".db");
            // back up the file
            FileUtil.copy(oldFile, newFile);
            if (new KeyedWorldsUpdater(plugin).setKeys() && new WorldNameConverter(plugin).update()) {
                plugin.getConfig().set("conversions.keyed_worlds", true);
                conversions++;
            }
        }
        if (!plugin.getConfig().getBoolean("conversions.hell_bent")) {
            if (new HellBentUpdater(plugin).convert()) {
                plugin.getConfig().set("conversions.hell_bent", true);
                conversions++;
            }
        }
        if (conversions > 0) {
            plugin.saveConfig();
        }
    }
}
