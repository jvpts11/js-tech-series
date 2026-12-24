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
 * Operation's life (computers/docs/design/operations.md); and, of a craft asked for, the Operation it became once its
 * plan was made. It lasts as long as the Mainframe is loaded, as a session's USE does.
 */
final class LastStarted {

    private final Map<String, UUID> byActor = newest();
    private final Map<UUID, UUID> became = newest();

    /* How many of each are kept, the oldest let go first. */
    private static final int MOST_KEPT = 256;

    LastStarted() {
    }

    /** Notes that whoever {@code actor} says started the Operation {@code id}. */
    void started(final String actor, final UUID id) {
        byActor.remove(actor);
        byActor.put(actor, id);
    }

    /** Notes that the craft asked for as {@code asked} goes on as the Operation {@code id}, its plan made. */
    void became(final UUID asked, final UUID id) {
        became.put(asked, id);
    }

    /** The id of the last Operation {@code actor} started, as it runs now; null when they started none. */
    @Nullable
    UUID of(final String actor) {
        final UUID id = byActor.get(actor);
        return id == null ? null : now(id);
    }

    /** The id the Operation started as {@code id} runs under now: its own, or that of the craft it became. */
    UUID now(final UUID id) {
        return became.getOrDefault(id, id);
    }

    private static <K> Map<K, UUID> newest() {
        return new LinkedHashMap<>() {

            private static final long serialVersionUID = 1L;

            @Override
            protected boolean removeEldestEntry(final Map.Entry<K, UUID> eldest) {
                return size() > MOST_KEPT;
            }
        };
    }
}
