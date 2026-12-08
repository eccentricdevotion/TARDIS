package me.eccentric_nz.tardischunkgenerator.worldgen.utils;

import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class RegionPreGenerator {

    private final TARDIS plugin;
    private final World world;
    private final int maxConcurrentChunks;
    private final int overhangChunks;
    private final Queue<Long> chunkQueue = new ArrayDeque<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);
    private final AtomicInteger completed = new AtomicInteger(0);
    private final AtomicBoolean running = new AtomicBoolean(false);
    private int totalChunks = 0;
    private long startTimeMillis = 0;
    private BukkitTask progressTask;

    /**
     * @param plugin              TARDIS plugin instance
     * @param world               The target multi-region world
     * @param maxConcurrentChunks Max chunks generating simultaneously (recommended: 8 to 24 depending on CPU cores)
     * @param overhangChunks      Extra chunks outside the playable border to generate for visual continuity (e.g., 2)
     */
    public RegionPreGenerator(TARDIS plugin, World world, int maxConcurrentChunks, int overhangChunks) {
        this.plugin = plugin;
        this.world = world;
        this.maxConcurrentChunks = maxConcurrentChunks;
        this.overhangChunks = overhangChunks;
    }

    public void queueRegions() {
        if (running.get()) {
            throw new IllegalStateException("Pre-generation is already running!");
        }
        chunkQueue.clear();
        for (PlayableRegion region : CompositeGrid.PLAYABLE) {
            int minX = region.minChunkX() - overhangChunks;
            int maxX = region.maxChunkX() + overhangChunks;
            int minZ = region.minChunkZ() - overhangChunks;
            int maxZ = region.maxChunkZ() + overhangChunks;
            // spiral or row-by-row queuing inside this region's bounds + overhang
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    chunkQueue.add(packChunkKey(x, z));
                }
            }
        }
        this.totalChunks = chunkQueue.size();
    }

    public void start() {
        if (totalChunks == 0) {
            plugin.getLogger().warning("No chunks queued for pre-generation.");
            return;
        }
        if (!running.compareAndSet(false, true)) return;
        completed.set(0);
        inFlight.set(0);
        startTimeMillis = System.currentTimeMillis();
        plugin.getLogger().info("Starting async pre-generation of " + totalChunks + " chunks...");
        // log progress & save periodically every 5 seconds (100 ticks)
        progressTask = Bukkit.getScheduler().runTaskTimer(plugin, this::reportProgress, 100L, 100L);
        // kick off initial batch on main thread
        Bukkit.getScheduler().runTask(plugin, this::pumpQueue);
    }

    public void stop() {
        running.set(false);
        if (progressTask != null) {
            progressTask.cancel();
            progressTask = null;
        }
        plugin.getLogger().info("Pre-generation stopped at " + completed.get() + "/" + totalChunks + " chunks.");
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
            inFlight.incrementAndGet();
            // paper async chunk generation; urgency=false keeps player chunk loading prioritized
            world.getChunkAtAsync(chunkX, chunkZ, true, false).whenComplete((chunk, throwable) -> {
                inFlight.decrementAndGet();
                completed.incrementAndGet();
                if (throwable != null) {
                    plugin.getLogger().warning("Failed generating chunk (" + chunkX + ", " + chunkZ + "): " + throwable.getMessage());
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
            String doneMsg = String.format("Pre-generation complete! %d chunks generated in %ds.", totalChunks, elapsedSec);
            plugin.getLogger().info(doneMsg);
            Bukkit.broadcast(Component.text(doneMsg, NamedTextColor.GREEN), "multiregion.admin");
        }
    }

    private void reportProgress() {
        if (!running.get()) {
            return;
        }
        int done = completed.get();
        double percent = (done * 100.0) / totalChunks;
        long elapsedMs = Math.max(1, System.currentTimeMillis() - startTimeMillis);
        double chunksPerSec = (done * 1000.0) / elapsedMs;
        long remainingChunks = totalChunks - done;
        long etaSeconds = chunksPerSec > 0 ? (long) (remainingChunks / chunksPerSec) : 0;
        String status = String.format(
                "[TARDIS PreGen] %.1f%% (%d/%d) | Speed: %.1f chunks/s | ETA: %dm %ds | In-Flight: %d",
                percent, done, totalChunks, chunksPerSec, etaSeconds / 60, etaSeconds % 60, inFlight.get()
        );
        plugin.getLogger().info(status);
//        Bukkit.broadcast(Component.text(status, NamedTextColor.GRAY), "multiregion.admin");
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
}
