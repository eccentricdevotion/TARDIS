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
package me.eccentric_nz.TARDIS.geyser;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.files.FileCopier;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class GeyserMappings {

    private final TARDIS plugin;
    private final List<String> jsonMappings = List.of(
            "biome_mappings.json",
            "chameleon_item_mappings.json",
            "circuit_mappings.json",
            "dalekanium_mappings.json",
            "door_mappings.json",
            "key_mappings.json",
            "monster_item_mappings.json",
            "monster_mappings.json",
            "sonic_mappings.json",
            "tardis_item_mappings.json",
            "tardis_model_mappings.json",
            "time_rotor_item_mappings.json"
    );

    public GeyserMappings(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void install(CommandSender sender) {
        // get Geyser plugin
        Plugin geyser = plugin.getServer().getPluginManager().getPlugin("Geyser-Spigot");
        if (geyser == null) {
            return;
        }
        if (!geyser.isEnabled()) {
            return;
        }
        // get the geyser mappings folder
        File file = new File(geyser.getDataFolder() + File.separator + "custom_mappings");
        if (!file.exists()) {
            return;
        }
        // check for tardis mappings file
        File mappings = new File(geyser.getDataFolder() + File.separator + "custom_mappings" + File.separator + "tardis_item_mappings.json");
        if (!mappings.exists()) {
            // copy files to folder
            for (String jm : jsonMappings) {
                FileCopier.copy(geyser.getDataFolder() + File.separator + "custom_mappings" + File.separator + jm, plugin.getResource("geyser/" + jm), true);
            }
            String key = plugin.getConfig().getString("preferences.key", "gold_nugget");
            if (!key.equals("GOLD_NUGGET")) {
                // edit key_mappings.json to use the configured key material
                File keyFile = new File(geyser.getDataFolder() + File.separator + "custom_mappings" + File.separator + "key_mappings.json");
                if (!keyFile.exists()) {
                    return;
                }
                // edit the file
                KeyMappingEditor.updateType(plugin, keyFile.toPath(), key.toLowerCase(Locale.ROOT), sender);
            }
        }
        plugin.getMessenger().send(sender, TardisModule.TARDIS, "GEYSER_MAPPINGS");
        // check if TARDISBedrockResourcePack is installed
        File pack = new File(geyser.getDataFolder() + File.separator + "packs" + File.separator + "TARDISBedrockResourcePack.mcpack");
        if (!pack.exists()) {
            // download and install pack from GitHub
            new DownloadBedrockPack(plugin).fetchFromGitHub(sender);
        }
    }
}
