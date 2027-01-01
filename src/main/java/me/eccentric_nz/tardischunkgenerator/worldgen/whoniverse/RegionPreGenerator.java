package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class RegionPreGenerator {

    private final TARDIS plugin;
    private final World world;
    private final int maxConcurrentChunks;
    private final Queue<Long> chunkQueue = new ArrayDeque<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);
    private final AtomicInteger generated = new AtomicInteger(0);
    private final AtomicInteger skipped = new AtomicInteger(0);
    private final AtomicBoolean running = new AtomicBoolean(false);
    private int totalChunks = 0;
    private long startTimeMillis = 0;
    private BukkitTask progressTask;
    private String activeLabel = "All Regions";

    /**
     * @param plugin              TARDIS plugin instance
     * @param world               The target multi-region world
     * @param maxConcurrentChunks Max chunks generating simultaneously (recommended: 8 to 24 depending on CPU cores)
     */
    public RegionPreGenerator(TARDIS plugin, World world, int maxConcurrentChunks) {
        this.plugin = plugin;
        this.world = world;
        this.maxConcurrentChunks = maxConcurrentChunks;
    }

    public static Optional<PlayableRegion> findRegion(String name) {
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            if (region.id().equalsIgnoreCase(name)) {
                return Optional.of(region);
            }
        }
        return Optional.empty();
    }

    public boolean isRunning() {
        return running.get();
    }

    public void queueAllRegions() {
        queueRegions(CompositeGrid.PLAYABLE, "All Regions");
    }

    public void queueSingleRegion(PlayableRegion region) {
        queueRegions(List.of(region), region.id());
    }

    private void queueRegions(List<PlayableRegion> regions, String label) {
        if (running.get()) {
            throw new IllegalStateException("Pre-generation is already running!");
        }
        chunkQueue.clear();
        this.activeLabel = label;
        for (PlayableRegion region : regions) {
            for (int x = region.minChunkX(); x <= region.maxChunkX(); x++) {
                for (int z = region.minChunkZ(); z <= region.maxChunkZ(); z++) {
                    chunkQueue.add(packChunkKey(x, z));
                }
            }
        }
        this.totalChunks = chunkQueue.size();
    }

    public void start() {
        if (totalChunks == 0) {
            plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "No chunks queued for pre-generation.");
            return;
        }
        if (!running.compareAndSet(false, true)) {
            return;
        }
        generated.set(0);
        skipped.set(0);
        inFlight.set(0);
        startTimeMillis = System.currentTimeMillis();
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Starting async pre-generation for [" + activeLabel + "] (" + totalChunks + " chunks)...");
        // log progress & save periodically every 5 seconds (100 ticks)
        progressTask = Bukkit.getScheduler().runTaskTimer(plugin, this::reportProgress, 100L, 100L);
        // kick off initial batch on main thread
        Bukkit.getScheduler().runTask(plugin, this::pumpQueue);
    }

    public void stop() {
        running.set(false);
        chunkQueue.clear();
        if (progressTask != null) {
            progressTask.cancel();
            progressTask = null;
        }
        int processed = generated.get() + skipped.get();
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Pre-generation stopped at " + processed + "/" + totalChunks + " chunks.");
    }

    private void pumpQueue() {
        if (!running.get()) {
            return;
        }
        // keep the sliding window full up to maxConcurrentChunks
        while (inFlight.get() < maxConcurrentChunks && !chunkQueue.isEmpty()) {
            Long key = chunkQueue.poll();
            if (key == null) {
                break;
            }
            int chunkX = unpackX(key);
            int chunkZ = unpackZ(key);
            if (world.isChunkGenerated(chunkX, chunkZ)) {
                skipped.incrementAndGet();
                continue;
            }
            inFlight.incrementAndGet();
            // paper async chunk generation; urgency=false keeps player chunk loading prioritized
            world.getChunkAtAsync(chunkX, chunkZ, true, false).whenComplete((_, throwable) -> {
                inFlight.decrementAndGet();
                generated.incrementAndGet();
                if (throwable != null) {
                    plugin.getMessenger().message(plugin.getConsole(), TardisModule.WARNING, "Failed generating chunk (" + chunkX + ", " + chunkZ + "): " + throwable.getMessage());
                }
                // schedule next dispatch back on the main thread (chunkQueue is not thread-safe)
                if (running.get()) {
                    Bukkit.getScheduler().runTask(plugin, this::pumpQueue);
                }
            });
        }
        // check for completion
        if (chunkQueue.isEmpty() && inFlight.get() == 0 && running.compareAndSet(true, false)) {
            if (progressTask != null) {
                progressTask.cancel();
            }
            long elapsedSec = (System.currentTimeMillis() - startTimeMillis) / 1000L;
            String doneMsg = String.format(
                    "Pre-generation complete [%s]! Generated: %d | Skipped: %d | Time: %ds",
                    activeLabel, generated.get(), skipped.get(), elapsedSec
            );
            plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, doneMsg);
        }
    }

    private void reportProgress() {
        if (!running.get()) {
            return;
        }
        int genCount = generated.get();
        int skipCount = skipped.get();
        int done = genCount + skipCount;
        double percent = (done * 100.0) / totalChunks;
        long elapsedMs = Math.max(1, System.currentTimeMillis() - startTimeMillis);
        double chunksPerSec = (genCount * 1000.0) / elapsedMs;
        long remainingChunks = totalChunks - done;
        long etaSeconds = chunksPerSec > 0 ? (long) (remainingChunks / chunksPerSec) : 0;
        String status = String.format(
                "[PreGen:%s] %.1f%% (%d/%d) | New: %d | Skipped: %d | Speed: %.1f/s | ETA: %dm %ds",
                activeLabel, percent, done, totalChunks, genCount, skipCount, chunksPerSec, etaSeconds / 60, etaSeconds % 60
        );
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, status);
    }

    // bit-packing helpers to store (chunkX, chunkZ) in a primitive long without allocating objects
    private static long packChunkKey(int x, int z) {
        return ((long) x & 0xFFFFFFFFL) | (((long) z & 0xFFFFFFFFL) << 32);
    }

    private static int unpackX(long key) {
        return (int) key;
    }

    private static int unpackZ(long key) {
        return (int) (key >>> 32);
    }

    public void resetRegion(PlayableRegion region, Runnable onComplete) {
        if (running.get()) {
            throw new IllegalStateException("Cannot reset a region while pre-generation is running!");
        }
        // evacuate any players inside this region (including its 2-chunk neighbor padding)
        int pad = 2;
        int minChunkX = region.minChunkX() - pad;
        int maxChunkX = region.maxChunkX() + pad;
        int minChunkZ = region.minChunkZ() - pad;
        int maxChunkZ = region.maxChunkZ() + pad;
        World fallbackWorld = Bukkit.getWorlds().getFirst();
        for (Player player : world.getPlayers()) {
            int px = player.getLocation().getBlockX() >> 4;
            int pz = player.getLocation().getBlockZ() >> 4;
            if (px >= minChunkX && px <= maxChunkX && pz >= minChunkZ && pz <= maxChunkZ) {
                player.teleportAsync(fallbackWorld.getSpawnLocation());
                player.sendMessage(Component.text("Evacuated from " + region.id() + " for region reset.", NamedTextColor.YELLOW));
            }
        }
        // unload all loaded chunks in the region without saving
        int unloaded = 0;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (world.isChunkLoaded(cx, cz)) {
                    world.unloadChunkRequest(cx, cz);
                    unloaded++;
                }
            }
        }
        // force-unload any remaining chunks synchronously so Moonrise releases the .mca file locks
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (world.isChunkLoaded(cx, cz)) {
                    world.unloadChunk(cx, cz, false);
                }
            }
        }
        plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Unloaded " + unloaded + " chunks in " + region.id() + ". Deleting region files...");
        // wait 20 ticks (1s) for Moonrise I/O workers to close open RegionFile handles, then delete .mca files async
        int minRegX = Math.floorDiv(minChunkX, 32);
        int maxRegX = Math.floorDiv(maxChunkX, 32);
        int minRegZ = Math.floorDiv(minChunkZ, 32);
        int maxRegZ = Math.floorDiv(maxChunkZ, 32);
        Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, () -> {
            File worldFolder = world.getWorldFolder();
            String[] subDirs = {"region", "poi", "entities"};
            int deletedCount = 0;
            for (String subDir : subDirs) {
                File dir = new File(worldFolder, subDir);
                if (!dir.exists()) {
                    continue;
                }
                for (int rx = minRegX; rx <= maxRegX; rx++) {
                    for (int rz = minRegZ; rz <= maxRegZ; rz++) {
                        File mca = new File(dir, "r." + rx + "." + rz + ".mca");
                        if (mca.exists() && mca.delete()) {
                            deletedCount++;
                        }
                    }
                }
            }
            int finalDeleted = deletedCount;
            Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.getMessenger().message(plugin.getConsole(), TardisModule.TARDIS, "Reset complete for " + region.id() + " (" + finalDeleted + " .mca files deleted).");
                if (onComplete != null) {
                    onComplete.run();
                }
            });
        }, 20L);
    }
}
