/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The name the game shows a thing by, from its id, as a query compares an item with a name written as text: read once
 * for each id and kept, since a WHERE over a large table asks for the same few names thousands of times. The names are
 * the language the server reads its names in: English on a server of its own.
 */
public final class ShownNames {

    private static final Map<String, String> NAMES = new ConcurrentHashMap<>();

    private ShownNames() {
    }

    /** The name {@code id} is shown by, or the id itself for a thing the game does not know. */
    public static String of(final String id) {
        return NAMES.computeIfAbsent(id, ShownNames::read);
    }

    private static String read(final String id) {
        final StorageKey key = StorageKey.byName(id);
        return key == null ? id : key.displayName().getString();
    }
}
