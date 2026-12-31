/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.Map;

/**
 * What other networks turned down of a network's overflow, for a while after they did. A machine goes on making what
 * its network has no room for, batch after batch, and each batch would cross the line to be turned away again, with a
 * row of the log on both sides for nothing: so one that is refused is not offered there again until some time passes.
 */
public final class RefusedOverflow {

    private final Map<Refusal, Long> until = new HashMap<>();

    /** How long a network that turned a thing down is not offered more of it, in ticks. */
    public static final int WAIT_TICKS = 600;

    /** {@code network} had no room at {@code now} for any of what it was offered of {@code key}. */
    public void refused(final NetworkUuid network, final StorageKey key, final long now) {
        this.until.values().removeIf(end -> end <= now);
        this.until.put(new Refusal(network, key), now + WAIT_TICKS);
    }

    /** Whether {@code network} turned {@code key} down too short a while before {@code now} to be asked again. */
    public boolean waits(final NetworkUuid network, final StorageKey key, final long now) {
        return this.until.getOrDefault(new Refusal(network, key), now) > now;
    }

    private record Refusal(NetworkUuid network, StorageKey key) {
    }
}
