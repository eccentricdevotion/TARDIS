package me.eccentric_nz.tardisweepingangels.battles;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Settings from planets.yml, read again for each new battle. All times are in seconds.
 */
record BattleConfig(List<Monster> monsters, boolean randomOrder, int waves, int minAliens, int maxAliens,
                    int initialDelay, int waveDelay, int waveTimeout, int cooldown, int minSpawnDistance,
                    int maxSpawnDistance, int battleRadius, boolean bossBar) {

    static final String PATH = "planets.trenzalore.battles.";

    static boolean isEnabled(TARDIS plugin) {
        return plugin.getPlanetsConfig().getBoolean(PATH + "enabled", false);
    }

    static BattleConfig load(TARDIS plugin) {
        FileConfiguration config = plugin.getPlanetsConfig();
        List<Monster> monsters = new ArrayList<>();
        for (String name : config.getStringList(PATH + "monsters")) {
            try {
                monsters.add(Monster.valueOf(name.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "Unknown monster in " + PATH + "monsters: " + name);
            }
        }
        if (monsters.isEmpty()) {
            monsters = List.of(Monster.DALEK, Monster.CYBERMAN, Monster.WEEPING_ANGEL, Monster.SONTARAN);
        }
        int minAliens = Math.max(1, config.getInt(PATH + "aliens_per_wave.min", 10));
        int minSpawn = Math.max(4, config.getInt(PATH + "spawn_distance.min", 16));
        int maxSpawn = Math.max(minSpawn, config.getInt(PATH + "spawn_distance.max", 32));
        return new BattleConfig(
                monsters,
                config.getBoolean(PATH + "random_order", true),
                Math.max(1, config.getInt(PATH + "waves", 4)),
                minAliens,
                Math.max(minAliens, config.getInt(PATH + "aliens_per_wave.max", 12)),
                Math.max(0, config.getInt(PATH + "initial_delay", 30)),
                Math.max(0, config.getInt(PATH + "delay_between_waves", 45)),
                Math.max(30, config.getInt(PATH + "wave_timeout", 300)),
                Math.max(0, config.getInt(PATH + "cooldown", 1800)),
                minSpawn,
                maxSpawn,
                Math.max(maxSpawn + 16, config.getInt(PATH + "battle_radius", 64)),
                config.getBoolean(PATH + "boss_bar", true)
        );
    }
}
