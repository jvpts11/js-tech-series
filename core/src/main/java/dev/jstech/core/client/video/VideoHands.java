/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The threads videos are written and read by: fewer than the machine has, and behind the game's own in line, so
 * taking a video never costs the game the thread it draws on. They go when there is nothing left to do.
 */
final class VideoHands {

    /** How many work on one picture at once. */
    static final int COUNT = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() / 2));
    /** Who lends them. */
    static final Executor EXECUTOR = pool();

    private static final int IDLE_SECONDS = 20;

    private VideoHands() {
    }

    /** Runs {@code work} on a thread of its own, called {@code name}. */
    static void run(final String name, final Runnable work) {
        thread(work, name).start();
    }

    private static Executor pool() {
        final AtomicInteger number = new AtomicInteger();
        final ThreadPoolExecutor pool = new ThreadPoolExecutor(COUNT, COUNT, IDLE_SECONDS, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(), work -> thread(work, "jscore-video-" + number.incrementAndGet()));
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private static Thread thread(final Runnable work, final String name) {
        final Thread thread = new Thread(work, name);
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    }
}
