/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.program.iql.query.IItemNames;
import dev.jstech.computers.storage.StorageKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * The names the game's items go by, for the statements that name them (computers/docs/design/databases.md): read once
 * for each name and kept, since a WHERE over a large table asks for the same few thousands of times. The names shown
 * are the language's the server reads its names in: English on a server of its own.
 */
public final class StatementItemNames implements IItemNames {

    private final Map<String, String> shown = new ConcurrentHashMap<>();
    private final Map<String, String> ids = new ConcurrentHashMap<>();
    /* The most names kept of each: a program may write any text where an item goes. */
    private static final int MOST_KEPT = 16_384;

    @Override
    public String shown(final String id) {
        return read(this.shown, id, key -> key.displayName().getString());
    }

    @Override
    public String id(final String written) {
        return read(this.ids, written, key -> key.registryId().toString());
    }

    /* What {@code of} tells of the thing {@code name} names, or the name itself when it names none, or several. */
    private static String read(final Map<String, String> kept, final String name,
                               final Function<StorageKey, String> of) {
        final String before = kept.get(name);
        if (before != null) {
            return before;
        }
        final String now = ItemNames.alone(name).map(of).orElse(name);
        if (kept.size() < MOST_KEPT) {
            kept.put(name, now);
        }
        return now;
    }
}
