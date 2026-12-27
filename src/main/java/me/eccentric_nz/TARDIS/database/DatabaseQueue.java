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
package me.eccentric_nz.TARDIS.database;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Runs database writes one at a time, in the order they were requested. Separate async tasks can finish in any order,
 * so a delete could otherwise run after the inserts that were meant to follow it.
 */
public final class DatabaseQueue {

    private static ThreadPoolExecutor executor;

    private DatabaseQueue() {
    }

    static synchronized void submit(Runnable task) {
        if (executor == null || executor.isShutdown()) {
            executor = new ThreadPoolExecutor(1, 1, 5, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), (r) -> new Thread(r, "TARDIS-database"));
            // the thread exits when idle, so it can't hold up server shutdown
            executor.allowCoreThreadTimeOut(true);
        }
        executor.execute(task);
    }

    /**
     * Call from onDisable(), before the connection is closed, to finish any pending writes.
     *
     * @return false if writes were still pending after 30 seconds
     */
    public static synchronized boolean shutdown() {
        if (executor == null) {
            return true;
        }
        executor.shutdown();
        try {
            return executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
