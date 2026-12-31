/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The last Operation each one who asks a network started on it, which {@code @last} names in a statement about an
 * Operation's life (computers/docs/design/operations.md). A craft keeps its id from the request to the end, so the id
 * noted here is the one it runs under. It lasts as long as the Mainframe is loaded, as a session's USE does.
 */
final class LastStarted {

    private final Map<String, UUID> byActor = new LinkedHashMap<>() {

        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(final Map.Entry<String, UUID> eldest) {
            return size() > MOST_KEPT;
        }
    };

    /* How many are kept, the oldest let go first. */
    private static final int MOST_KEPT = 256;

    LastStarted() {
    }

    /** Notes that whoever {@code actor} says started the Operation {@code id}. */
    void started(final String actor, final UUID id) {
        byActor.remove(actor);
        byActor.put(actor, id);
    }

    /** The id of the last Operation {@code actor} started; null when they started none. */
    @Nullable
    UUID of(final String actor) {
        return byActor.get(actor);
    }
}
