/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * What a request does when what it needs is held by another Operation (computers/docs/design/operations.md,
 * "Concurrency"): wait the server's time or one of its own, fail at once, or take what is free and end partial. Set
 * while the request is made, and read by each Operation as it is made, whichever engine and door make it, so no door
 * between the statement and the Operation has to carry it.
 */
public final class HeldItems {

    /** The server's way: wait its time for held items, then end RESOURCE_LOCKED. */
    public static final Policy WAIT_THE_SERVERS_TIME = new Policy(Mode.WAIT, 0L);
    private static final ThreadLocal<Policy> NOW = ThreadLocal.withInitial(() -> WAIT_THE_SERVERS_TIME);

    private HeldItems() {
    }

    /** Makes a request with {@code submit} under {@code policy}, the way before put back after. */
    public static <T> T during(final Policy policy, final Supplier<T> submit) {
        final Policy before = NOW.get();
        NOW.set(policy);
        try {
            return submit.get();
        } finally {
            NOW.set(before);
        }
    }

    /** The way the request being made now treats held items; the server's when none was said. */
    public static Policy current() {
        return NOW.get();
    }

    /** What a request does with held items. */
    public enum Mode {
        /** It waits: the server's time, or its own. */
        WAIT,
        /** It fails at once. */
        NOWAIT,
        /** It takes what is free and ends partial. */
        SKIP_LOCKED
    }

    /**
     * A request's way with held items.
     *
     * @param mode      what it does
     * @param waitTicks how long it waits, with {@link Mode#WAIT}; 0 for the server's time
     */
    public record Policy(Mode mode, long waitTicks) {

        public Policy {
            Objects.requireNonNull(mode, "mode must not be null");
            waitTicks = Math.max(0L, waitTicks);
        }

        /** How long a waiting request waits, its own time or {@code serversTime}. */
        public long waitTicksOr(final long serversTime) {
            return mode == Mode.WAIT && waitTicks > 0L ? waitTicks : serversTime;
        }
    }
}
