package me.eccentric_nz.tardisweepingangels.battles;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;

import java.util.*;

/**
 * Starts battles for players on Trenzalore, both the stand-alone world and the Whoniverse region
 */
public class TrenzaloreBattleManager implements Listener, Runnable {

    private final TARDIS plugin;
    private final List<TrenzaloreBattle> battles = new ArrayList<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public TrenzaloreBattleManager(TARDIS plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, this, 100L, 20L);
    }

    /**
     * Call from onDisable, so that no battle aliens are saved with the world
     */
    public void stop() {
        battles.forEach(TrenzaloreBattle::end);
        battles.clear();
    }

    @Override
    public void run() {
        if (!BattleConfig.isEnabled(plugin)) {
            stop();
            return;
        }
        long now = System.currentTimeMillis();
        battles.removeIf(battle -> {
            if (battle.tick()) {
                return false;
            }
            battle.end();
            battle.participants().forEach(uuid -> cooldowns.put(uuid, now + battle.cooldown() * 1000L));
            return true;
        });
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isEligible(player, now)) {
                battles.add(new TrenzaloreBattle(plugin.getBattleTag(), BattleConfig.load(plugin), player.getLocation()));
            }
        }
    }

    private boolean isEligible(Player player, long now) {
        return !player.isDead()
                && (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE)
                && player.getWorld().getDifficulty() != Difficulty.PEACEFUL
                && isTrenzalore(player.getLocation())
                && cooldowns.getOrDefault(player.getUniqueId(), 0L) <= now
                // join a battle that is already happening nearby, rather than starting another
                && battles.stream().noneMatch(b -> b.isNear(player));
    }

    private boolean isTrenzalore(Location location) {
        String key = location.getWorld().getKey().getKey();
        if (key.equals("trenzalore")) {
            return true;
        }
        int chunkX = location.getBlockX() >> 4;
        int chunkZ = location.getBlockZ() >> 4;
        return key.contains("whoniverse") && chunkX >= 160 && chunkX <= 287 && chunkZ >= 320 && chunkZ <= 447;
    }

    /**
     * Removes aliens left behind by a crash or an unloaded chunk
     */
    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity.getPersistentDataContainer().has(plugin.getBattleTag())
                    && battles.stream().noneMatch(b -> b.owns(entity.getUniqueId()))) {
                entity.remove();
            }
        }
    }
}
