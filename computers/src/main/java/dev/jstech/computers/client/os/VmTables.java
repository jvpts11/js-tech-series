/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.desktop.VmTablePayload;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Where a server's virtual machine table lands on this side: every open window that shows a server's guests (its
 * manager, a guest's console) hears each table that comes back.
 */
public final class VmTables {

    private static final List<Consumer<VmTablePayload>> LISTENERS = new ArrayList<>();

    private VmTables() {
    }

    /** That {@code listener} hears every table from now until it is forgotten. */
    static void listen(final Consumer<VmTablePayload> listener) {
        LISTENERS.add(listener);
    }

    /** That {@code listener} hears no more tables. */
    static void forget(final Consumer<VmTablePayload> listener) {
        LISTENERS.remove(listener);
    }

    /** A table came back: every window listening hears it. */
    public static void accept(final VmTablePayload table) {
        for (final Consumer<VmTablePayload> listener : List.copyOf(LISTENERS)) {
            listener.accept(table);
        }
    }
}
