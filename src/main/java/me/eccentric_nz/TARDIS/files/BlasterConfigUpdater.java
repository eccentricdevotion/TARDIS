package me.eccentric_nz.TARDIS.files;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class BlasterConfigUpdater {

    private final TARDIS plugin;
    private final FileConfiguration blasterConfig;

    public BlasterConfigUpdater(TARDIS plugin, FileConfiguration blasterConfig) {
        this.plugin = plugin;
        this.blasterConfig = blasterConfig;
    }

    public void checkOptions() {
        if (!blasterConfig.contains("tier_step")) {
            blasterConfig.set("max_distance", 10.0);
            blasterConfig.setComments("max_distance", List.of("how far the blaster can reach"));
            blasterConfig.set("tier_step", 2.0);
            blasterConfig.setComments("tier_step", List.of("blocks of distance per tier (tier 1..5)"));
            blasterConfig.set("cooldown", 5);
            blasterConfig.setComments("cooldown", List.of("seconds between uses"));
            blasterConfig.set("max_charge", 1000);
            blasterConfig.setComments("max_charge", List.of("full battery"));
            blasterConfig.set("cost_per_block", 5);
            blasterConfig.setComments("cost_per_block", List.of("charge per block removed (~25 block cut = ~125)"));
            blasterConfig.set("restore_cost_per_block", 20);
            blasterConfig.setComments("restore_cost_per_block", List.of("charge per block restored"));
            blasterConfig.set("history_size", 5);
            blasterConfig.setComments("history_size", List.of("undo steps kept per player"));
            blasterConfig.set("undo_expiry", 600);
            blasterConfig.set("persist_history", true);
            blasterConfig.setComments("persist_history", List.of("keep undo history in the database across restarts"));
            blasterConfig.set("effects", true);
            blasterConfig.setComments("effects", List.of("per-tier sounds, beam, particles and hole outline"));
            blasterConfig.setComments("undo_expiry", List.of("seconds before a cut can no longer be restored (0 = never)"));
            blasterConfig.set("apply_physics", true);
            blasterConfig.setComments("apply_physics", List.of("true, gravel falls, water flows, torches pop. false, clean cut"));
            blasterConfig.set("blocked_materials", List.of("OBSIDIAN", "CRYING_OBSIDIAN", "REINFORCED_DEEPSLATE"));
            blasterConfig.setComments("blocked_materials", List.of("blocks the blaster will not remove"));
            blasterConfig.set("ready_ping", true);
            blasterConfig.setComments("ready_ping", List.of("chime + 'Blaster ready' when the cooldown ends"));
            // remove recipes, tachyon_use & max_blocks
            blasterConfig.set("max_blocks", null);
            blasterConfig.set("recipes", null);
            blasterConfig.set("tachyon_use", null);
        }
        try {
            String blasterPath = plugin.getDataFolder() + File.separator + "blaster.yml";
            blasterConfig.save(new File(blasterPath));
            plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Updated blaster.yml");
        } catch (IOException io) {
            plugin.debug("Could not save blaster.yml, " + io.getMessage());
        }
    }
}
