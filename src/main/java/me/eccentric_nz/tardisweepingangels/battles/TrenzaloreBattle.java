package me.eccentric_nz.tardisweepingangels.battles;

import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.tardisweepingangels.equip.Equipper;
import me.eccentric_nz.tardisweepingangels.monsters.daleks.DalekEquipment;
import me.eccentric_nz.tardisweepingangels.utils.Monster;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * One battle, fought around a fixed point. tick() is called once a second on the main thread.
 */
class TrenzaloreBattle {

    /* how long a battle waits for a player to come back */
    private static final int ABANDON_AFTER = 15;

    private final NamespacedKey tag;
    private final BattleConfig config;
    private final Location centre;
    private final Set<UUID> mobs = new HashSet<>();
    private final Set<UUID> participants = new HashSet<>();
    private final Set<UUID> viewers = new HashSet<>();
    private final List<Monster> order;
    private final BossBar bar = BossBar.bossBar(Component.empty(), 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);

    private int wave = 0;
    private int countdown;
    private int elapsed = 0;
    private int empty = 0;
    private int waveSize = 0;
    private int toSpawn = 0;
    private boolean fighting = false;

    TrenzaloreBattle(NamespacedKey tag, BattleConfig config, Location centre) {
        this.tag = tag;
        this.config = config;
        this.centre = centre;
        countdown = config.initialDelay();
        order = new ArrayList<>(config.monsters());
        if (config.randomOrder()) {
            Collections.shuffle(order);
        }
    }

    /**
     * @return false once the battle is over
     */
    boolean tick() {
        List<Player> players = players();
        if (players.isEmpty()) {
            hideBar();
            return ++empty < ABANDON_AFTER;
        }
        empty = 0;
        players.forEach(p -> participants.add(p.getUniqueId()));
        if (!fighting) {
            if (countdown-- > 0) {
                showBar(players, "Wave " + (wave + 1) + " of " + config.waves() + " in " + (countdown + 1) + "s", 1.0f);
                return true;
            }
            startWave();
        }
        Monster monster = order.get((wave - 1) % order.size());
        // keep trying if there was nowhere to put some of the wave
        while (toSpawn > 0 && spawn(monster, players)) {
            toSpawn--;
        }
        mobs.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead();
        });
        retarget(players);
        int remaining = mobs.size() + toSpawn;
        showBar(players, monster.getName() + " wave " + wave + " of " + config.waves() + " - " + remaining + " left",
                Math.min(1.0f, remaining / (float) waveSize));
        if (remaining == 0 || ++elapsed >= config.waveTimeout()) {
            removeMobs();
            fighting = false;
            countdown = config.waveDelay();
            if (wave >= config.waves()) {
                players.forEach(p -> p.sendMessage(Component.text("The Siege of Trenzalore is over... for now.")));
                return false;
            }
        }
        return true;
    }

    private void startWave() {
        wave++;
        elapsed = 0;
        fighting = true;
        waveSize = config.minAliens() + TARDISConstants.RANDOM.nextInt(config.maxAliens() - config.minAliens() + 1);
        toSpawn = waveSize;
    }

    private boolean spawn(Monster monster, List<Player> players) {
        Player player = players.get(TARDISConstants.RANDOM.nextInt(players.size()));
        Location location = findSpawn(player.getLocation());
        if (location == null) {
            return false;
        }
        LivingEntity le = (LivingEntity) location.getWorld().spawnEntity(location, monster.getEntityType());
        if (le.getVehicle() != null) {
            le.getVehicle().remove(); // no chicken jockeys
        }
        if (monster == Monster.DALEK) {
            DalekEquipment.set(le, false);
        } else {
            new Equipper(monster, le, false).setHelmetAndInvisibility();
        }
        le.getPersistentDataContainer().set(tag, PersistentDataType.BOOLEAN, true);
        if (le instanceof Mob mob) {
            mob.setTarget(player);
        }
        mobs.add(le.getUniqueId());
        return true;
    }

    /**
     * A random spot in a ring around the player, standing on something that won't kill the alien
     */
    private Location findSpawn(Location near) {
        World world = near.getWorld();
        int range = config.maxSpawnDistance() - config.minSpawnDistance() + 1;
        for (int i = 0; i < 12; i++) {
            double angle = TARDISConstants.RANDOM.nextDouble() * Math.PI * 2;
            int distance = config.minSpawnDistance() + TARDISConstants.RANDOM.nextInt(range);
            int x = near.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = near.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                continue;
            }
            Block ground = world.getHighestBlockAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            if (!ground.getType().isSolid() || ground.getType() == Material.MAGMA_BLOCK
                    || Math.abs(ground.getY() - near.getBlockY()) > 12
                    || !ground.getRelative(0, 1, 0).isPassable() || !ground.getRelative(0, 2, 0).isPassable()) {
                continue;
            }
            return ground.getLocation().add(0.5, 1, 0.5);
        }
        return null;
    }

    private void retarget(List<Player> players) {
        for (UUID uuid : mobs) {
            if (!(Bukkit.getEntity(uuid) instanceof Mob mob)) {
                continue;
            }
            Player nearest = players.stream()
                    .min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(mob.getLocation())))
                    .orElseThrow();
            // bring back any that have wandered off
            if (mob.getLocation().distanceSquared(centre) > (double) config.battleRadius() * config.battleRadius()) {
                Location back = findSpawn(nearest.getLocation());
                if (back != null) {
                    mob.teleport(back);
                }
            }
            if (!(mob.getTarget() instanceof Player target && players.contains(target))) {
                mob.setTarget(nearest);
            }
        }
    }

    private List<Player> players() {
        return centre.getWorld().getPlayers().stream()
                .filter(p -> !p.isDead() && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE))
                .filter(this::isNear)
                .toList();
    }

    boolean isNear(Player player) {
        return player.getWorld().equals(centre.getWorld())
                && player.getLocation().distanceSquared(centre) <= (double) config.battleRadius() * config.battleRadius();
    }

    private void showBar(List<Player> players, String title, float progress) {
        if (!config.bossBar()) {
            return;
        }
        bar.name(Component.text(title));
        bar.progress(progress);
        hideBar();
        players.forEach(p -> {
            p.showBossBar(bar);
            viewers.add(p.getUniqueId());
        });
    }

    private void hideBar() {
        viewers.forEach(uuid -> {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                p.hideBossBar(bar);
            }
        });
        viewers.clear();
    }

    private void removeMobs() {
        mobs.forEach(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            if (e != null) {
                e.remove();
            }
        });
        mobs.clear();
        toSpawn = 0;
    }

    void end() {
        removeMobs();
        hideBar();
    }

    boolean owns(UUID uuid) {
        return mobs.contains(uuid);
    }

    Set<UUID> participants() {
        return participants;
    }

    int cooldown() {
        return config.cooldown();
    }
}
