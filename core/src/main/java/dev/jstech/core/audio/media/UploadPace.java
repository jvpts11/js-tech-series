/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

/**
 * How much of what one player sends may be taken now, so what the server's owner lets a player send a second holds
 * whatever the player's game does. What a player may send builds up while they send nothing, no further than a couple
 * of seconds of it, and a piece that goes over is paid back before the next one is taken.
 *
 * <p>It goes by the clock rather than by the game's ticks: a player sends by the clock too, and a server that runs slow
 * or is paused would otherwise fall behind one who keeps to the pace they were told.
 *
 * <p>This class is pure and carries no Minecraft dependency.
 */
final class UploadPace {

    /* The bytes that may be taken now; below nothing when the last piece went over. */
    private double allowance;
    private long lastNanos;
    private boolean started;

    /** How many seconds' worth builds up at most, which is what the first pieces of an upload may come in at once. */
    static final double MOST_SAVED_SECONDS = 2.0;
    private static final double NANOS_PER_SECOND = 1.0e9;

    /** Whether another piece may be taken at {@code nanos}, the pace being {@code bytesPerSecond}. */
    boolean open(final long nanos, final long bytesPerSecond) {
        final double most = MOST_SAVED_SECONDS * bytesPerSecond;
        if (this.started) {
            final double since = Math.max(0L, nanos - this.lastNanos) / NANOS_PER_SECOND;
            this.allowance = Math.min(most, this.allowance + since * bytesPerSecond);
        } else {
            this.started = true;
            this.allowance = most;
        }
        this.lastNanos = nanos;
        return this.allowance > 0.0;
    }

    /** A piece of {@code bytes} was taken. */
    void took(final int bytes) {
        this.allowance -= Math.max(1, bytes);
    }
}
