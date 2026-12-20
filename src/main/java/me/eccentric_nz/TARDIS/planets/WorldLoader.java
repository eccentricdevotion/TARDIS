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
package me.eccentric_nz.TARDIS.planets;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.areas.PlotArea;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardischunkgenerator.worldgen.utils.PlotListener;
import org.bukkit.*;

import java.util.Locale;
import java.util.logging.Level;

public class WorldLoader {

    private final TARDIS plugin;

    public WorldLoader(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void loadWorld(String world) {
        try {
            String g = plugin.getPlanetsConfig().getString("planets." + world + ".generator");
            World w = hasDimensionType(world) ? TARDISDimensionLoader.loadWorld(plugin, world) : CustomDimensionLoader.loadWorld(plugin, world);
            if (w != null) {
                if (world.equals("tardis_timevortex")) {
                    // set the world time to day, so that villagers are active
                    // if "creation.keep_night" is enabled in the config player's time will be set to night when they enter the TARDIS
                    w.setTime(6500);
                }
                if (g != null && g.equals("TARDIS:plot")) {
                    // load the plot listener
                    plugin.getPM().registerEvents(new PlotListener(plugin), plugin);
                    // add WorldGuard protection
                    if (plugin.isWorldGuardOnServer()) {
                        plugin.getWorldGuardUtils().addPlotWorldProtection(w);
                    }
                    // should we run a TARDIS area?
                    if (plugin.getGeneratorConfig().getBoolean("plot.create_area")) {
                        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new PlotArea(plugin, w), 100L);
                    }
                }
                String gm = plugin.getPlanetsConfig().getString("planets." + world + ".gamemode");
                if (gm != null) {
                    GameMode gamemode = GameMode.valueOf(gm.toUpperCase(Locale.ROOT));
                    plugin.getTardisHelper().setWorldGameMode(world, gamemode);
                }
                if (plugin.getPlanetsConfig().contains("planets." + world + ".gamerules") && plugin.getPlanetsConfig().getConfigurationSection("planets." + world + ".gamerules") != null) {
                    for (String rule : plugin.getPlanetsConfig().getConfigurationSection("planets." + world + ".gamerules").getKeys(false)) {
                        GameRule<?> gameRule = Registry.GAME_RULE.get(NamespacedKey.minecraft(rule.toLowerCase(Locale.ROOT)));
                        if (gameRule != null) {
                            boolean value = plugin.getPlanetsConfig().getBoolean("planets." + world + ".gamerules." + rule);
                            setGameRuleHelper(w, gameRule, value);
                        } else {
                            plugin.getLogger().log(Level.WARNING, "Invalid game rule detected in planets.yml!");
                            plugin.getLogger().log(Level.WARNING, "The rule was '" + rule + "' in world '" + world + "'.");
                        }
                    }
                }
                String d = plugin.getPlanetsConfig().getString("planets." + world + ".difficulty");
                if (d != null) {
                    try {
                        Difficulty difficulty = Difficulty.valueOf(d.toUpperCase(Locale.ROOT));
                        w.setDifficulty(difficulty);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            plugin.getMessenger().sendWithColour(plugin.getConsole(), TardisModule.DEBUG, "Could not load world '" + world + "'! " + e.getMessage(), "#FF5555");
        }
    }

    private boolean hasDimensionType(String world) {
        switch (world) {
            case "caves", "consoles", "gallifrey", "karn", "siluria", "skaro", "telos", "tardis_timevortex", "tardis_zero_room", "whoniverse" -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private <T> void setGameRuleHelper(World world, GameRule<T> rule, Object value) {
        // cast the value to the rule's expected type
        world.setGameRule(rule, rule.getType().cast(value));
    }
}
