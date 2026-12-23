/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.grid;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Something a machine works out from where the lines of one kind lead (the wires that reach it, the machines along
 * them), kept until those lines change. A machine that asks every tick then looks round once, and again only when a
 * cable of its dimension came, went or turned ({@link CoreGrids#version}), instead of walking its whole network twenty
 * times a second. No line tells of a block beside it coming or going, so it looks again once a second all the same,
 * machines in different places at different moments.
 *
 * <p>One for each thing a machine works out, on the server's thread; never saved.
 *
 * @param <T> what is worked out
 */
@ApiStatus.Experimental
public final class GridMemo<T> {

    private final GridKind kind;
    private final long spread;
    @Nullable
    private T kept;
    private long version;
    private long workedAt;

    /** How many ticks something is kept at most while the lines stay as they are. */
    public static final int LOOKED_AGAIN_TICKS = 20;
    private static final long SPREAD_TICKS = 8;

    /**
     * @param kind   the lines it depends on
     * @param spread a number of the machine's own, as its packed position, so not every machine looks on one tick
     */
    public GridMemo(final GridKind kind, final long spread) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.spread = Math.floorMod(spread * 31 + (spread >> 32), SPREAD_TICKS);
    }

    /** What {@code work} worked out, asked again only when the lines have changed since or a second has gone by. */
    public T get(final ServerLevel level, final Supplier<T> work) {
        final T known = this.kept;
        final long now = level.getGameTime();
        final long lines = CoreGrids.version(level, this.kind);
        if (known != null && lines == this.version && now >= this.workedAt
                && now - this.workedAt < LOOKED_AGAIN_TICKS + this.spread) {
            return known;
        }
        final T worked = Objects.requireNonNull(work.get(), "work");
        this.kept = worked;
        this.workedAt = now;
        // Asked again: what is worked out may itself have said something of the lines.
        this.version = CoreGrids.version(level, this.kind);
        return worked;
    }

    /** Forgets what is kept, so it is worked out the next time it is asked for. */
    public void forget() {
        this.kept = null;
    }
}
