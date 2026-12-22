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
package me.eccentric_nz.tardissonicblaster.database;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.TARDISDatabaseConnection;
import me.eccentric_nz.tardissonicblaster.BlasterHistory.BlockSnapshot;
import me.eccentric_nz.tardissonicblaster.BlasterHistory.Cut;
import me.eccentric_nz.tardissonicblaster.BlasterStore;
import org.bukkit.Bukkit;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Persists undo history. One row per cut; the blocks are stored as lines of
 * {@code x|y|z|blockdata}. All SQL runs on a single background thread (so operations
 * stay in order); Bukkit objects are only built and parsed on the main thread.
 * Works on both SQLite and MySQL.
 *
 * @author eccentric_nz
 */
public class BlasterCutStore implements BlasterStore {

    @FunctionalInterface
    private interface SqlTask {
        void run() throws SQLException;
    }

    private record RawCut(String id, String world, long time, String blocks) {
    }

    private final TARDISDatabaseConnection service = TARDISDatabaseConnection.getINSTANCE();
    private final Connection connection = service.getConnection();
    private final TARDIS plugin;
    private final String table;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "TARDISSonicBlaster-DB");
        thread.setDaemon(true);
        return thread;
    });

    public BlasterCutStore(TARDIS plugin) {
        this.plugin = plugin;
        table = plugin.getPrefix() + "blaster_cuts";
    }

    /**
     * Run once at startup, on the main thread.
     */
    public void createTable() {
        String query = "CREATE TABLE IF NOT EXISTS " + table + " ("
                + "cut_id VARCHAR(36) NOT NULL PRIMARY KEY, "
                + "uuid VARCHAR(36) NOT NULL, "
                + "world VARCHAR(36) NOT NULL, "
                + "cut_time BIGINT NOT NULL, "
                + "blocks TEXT NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            service.testConnection(connection);
            statement.executeUpdate(query);
        } catch (SQLException e) {
            plugin.debug("Error creating blaster_cuts table! " + e.getMessage());
        }
    }

    /**
     * Remove rows older than the undo expiry. No-op if expiry is 0 (never expire).
     */
    public void purgeOlderThan(long expiryMillis) {
        if (expiryMillis <= 0) {
            return;
        }
        long cutoff = System.currentTimeMillis() - expiryMillis;
        submit("purge", () -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM " + table + " WHERE cut_time < ?")) {
                ps.setLong(1, cutoff);
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void save(UUID player, Cut cut) {
        String blocks = serialize(cut.blocks()); // main thread
        String id = cut.id().toString();
        String uuid = player.toString();
        String world = cut.world().toString();
        long time = cut.time();
        submit("save", () -> {
            String sql = "INSERT INTO " + table + " (cut_id, uuid, world, cut_time, blocks) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, uuid);
                ps.setString(3, world);
                ps.setLong(4, time);
                ps.setString(5, blocks);
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void delete(Collection<UUID> cutIds) {
        if (cutIds.isEmpty()) {
            return;
        }
        List<String> ids = cutIds.stream().map(UUID::toString).toList();
        submit("delete", () -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM " + table + " WHERE cut_id = ?")) {
                for (String id : ids) {
                    ps.setString(1, id);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        });
    }

    @Override
    public void load(UUID player, Consumer<List<Cut>> callback) {
        String uuid = player.toString();
        submit("load", () -> {
            List<RawCut> rows = new ArrayList<>();
            String sql = "SELECT cut_id, world, cut_time, blocks FROM " + table + " WHERE uuid = ? ORDER BY cut_time DESC";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, uuid);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new RawCut(rs.getString("cut_id"), rs.getString("world"), rs.getLong("cut_time"), rs.getString("blocks")));
                    }
                }
            }
            if (rows.isEmpty() || !plugin.isEnabled()) {
                return;
            }
            // parse block data back on the main thread
            Bukkit.getScheduler().runTask(plugin, () -> {
                List<Cut> cuts = new ArrayList<>(rows.size());
                for (RawCut row : rows) {
                    try {
                        List<BlockSnapshot> blocks = deserialize(row.blocks());
                        if (!blocks.isEmpty()) {
                            cuts.add(new Cut(UUID.fromString(row.id()), UUID.fromString(row.world()), blocks, row.time()));
                        }
                    } catch (IllegalArgumentException ignored) {
                        // corrupt row: skip it
                    }
                }
                callback.accept(cuts);
            });
        });
    }

    /**
     * Finish pending writes. Call from the plugin's onDisable.
     */
    public void close() {
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void submit(String what, SqlTask task) {
        if (executor.isShutdown()) {
            return;
        }
        executor.execute(() -> {
            try {
                service.testConnection(connection);
                task.run();
            } catch (SQLException e) {
                plugin.debug("Blaster cut " + what + " error! " + e.getMessage());
            }
        });
    }

    private static String serialize(List<BlockSnapshot> blocks) {
        StringBuilder sb = new StringBuilder(blocks.size() * 40);
        for (BlockSnapshot snapshot : blocks) {
            sb.append(snapshot.x()).append('|')
                    .append(snapshot.y()).append('|')
                    .append(snapshot.z()).append('|')
                    .append(snapshot.data().getAsString()).append('\n');
        }
        return sb.toString();
    }

    private static List<BlockSnapshot> deserialize(String text) {
        List<BlockSnapshot> blocks = new ArrayList<>();
        for (String line : text.split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", 4);
            if (parts.length < 4) {
                continue;
            }
            try {
                blocks.add(new BlockSnapshot(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Bukkit.createBlockData(parts[3])));
            } catch (IllegalArgumentException ignored) {
                // block data no longer valid on this version: drop just that block
            }
        }
        return blocks;
    }
}
