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
package me.eccentric_nz.TARDIS.builders.interior;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.desktop.ChunkUtils;
import me.eccentric_nz.TARDIS.enumeration.UseClay;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.HashMap;

/**
 * The lifecycle shared by the interior builders: prepare on the main thread, load asynchronously, then place one row
 * per run back on the main thread.
 *
 * @author eccentric_nz
 */
public abstract class AbstractInteriorBuildRunnable implements Runnable {

    private enum State {
        NEW, LOADING, BUILDING, DONE
    }

    protected final TARDIS plugin;
    protected World world;
    protected final HashMap<String, Object> set = new HashMap<>();
    protected SchematicBlocks blocks;
    /**
     * The corner that blocks are placed from. Set by prepare().
     */
    protected Location origin;
    private State state = State.NEW;
    private int task;
    private int level = 0;
    private int row = 0;
    private int counter = 0;
    private BossBar bar;

    protected AbstractInteriorBuildRunnable(TARDIS plugin, World world) {
        this.plugin = plugin;
        this.world = world;
    }

    public void setTask(int task) {
        this.task = task;
    }

    @Override
    public void run() {
        switch (state) {
            case NEW -> startLoading();
            case BUILDING -> placeRow();
            default -> {
                // still loading, or finished
            }
        }
    }

    /**
     * Main thread. Work out where to build. Return false to abandon the build.
     */
    protected abstract boolean prepare();

    /**
     * Async thread. Read or generate the blocks, without touching the world.
     */
    protected abstract SchematicBlocks load();

    /**
     * Main thread, once the blocks are available.
     */
    protected void ready() {
    }

    protected abstract void process(SchematicBlocks.Cell cell, int level, int x, int y, int z);

    protected void afterRow() {
    }

    /**
     * Main thread, after the last row has been placed.
     */
    protected abstract void finish();

    /**
     * Who sees the progress bar, or null for nobody.
     */
    protected Player viewer() {
        return null;
    }

    private void startLoading() {
        if (!prepare()) {
            stop();
            return;
        }
        state = State.LOADING;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            SchematicBlocks loaded = null;
            try {
                loaded = load();
            } catch (RuntimeException e) {
                plugin.debug("Could not load interior! " + e);
            }
            SchematicBlocks result = loaded;
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (result == null) {
                    stop();
                    return;
                }
                blocks = result;
                ready();
                startProgress();
                state = State.BUILDING;
            });
        });
    }

    private void placeRow() {
        SchematicBlocks.Cell[] cells = blocks.cells()[level][row];
        for (int col = 0; col < cells.length; col++) {
            process(cells[col], level, origin.getBlockX() + row, origin.getBlockY() + level, origin.getBlockZ() + col);
        }
        afterRow();
        counter += cells.length;
        if (bar != null) {
            bar.setProgress(Math.min(1.0d, counter / (double) (blocks.height() * blocks.width() * blocks.length())));
        }
        if (++row < blocks.width()) {
            return;
        }
        row = 0;
        if (++level < blocks.height()) {
            if (bar != null) {
                bar.setTitle(TARDISConstants.GROWTH_STATES.get(level == blocks.height() - 1 ? 31 : level));
            }
            return;
        }
        // stop first, so that an exception in finish() can't leave the task repeating
        stop();
        finish();
    }

    private void startProgress() {
        Player player = viewer();
        if (player != null) {
            bar = Bukkit.createBossBar(TARDISConstants.GROWTH_STATES.getFirst(), BarColor.WHITE, BarStyle.SOLID, TARDISConstants.EMPTY_ARRAY);
            bar.setProgress(0);
            bar.addPlayer(player);
            bar.setVisible(true);
        }
    }

    private void stop() {
        state = State.DONE;
        plugin.getServer().getScheduler().cancelTask(task);
        if (bar != null) {
            bar.removeAll();
            bar = null;
        }
    }

    protected UseClay useClay() {
        try {
            return UseClay.valueOf(plugin.getConfig().getString("creation.use_clay"));
        } catch (IllegalArgumentException e) {
            return UseClay.WOOL;
        }
    }

    /**
     * Record the console chunk, and all the chunks the interior covers.
     */
    protected void recordChunks(int dbID) {
        Chunk console = world.getChunkAt(origin);
        set.put("chunk", world.getKey().asString() + ":" + console.getX() + ":" + console.getZ());
        ChunkUtils.getConsoleChunks(world, console.getX(), console.getZ(), blocks.width(), blocks.length() - 1).forEach((chunk) -> {
            chunk.load(true);
            HashMap<String, Object> setc = new HashMap<>();
            setc.put("tardis_id", dbID);
            setc.put("world", world.getKey().asString());
            setc.put("x", chunk.getX());
            setc.put("z", chunk.getZ());
            plugin.getQueryFactory().doInsert("chunks", setc);
        });
    }

    protected void updateTardis(int dbID) {
        HashMap<String, Object> where = new HashMap<>();
        where.put("tardis_id", dbID);
        plugin.getQueryFactory().doUpdate("tardis", set, where);
    }
}
