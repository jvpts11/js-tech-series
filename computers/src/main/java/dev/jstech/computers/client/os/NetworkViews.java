/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.desktop.NetworkViewPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Where a machine's view of its network lands on this side: OverView and Serviceward each listen while open.
 */
public final class NetworkViews {

    private static final List<Consumer<NetworkViewPayload>> LISTENERS = new ArrayList<>();

    private NetworkViews() {
    }

    static void listen(final Consumer<NetworkViewPayload> listener) {
        LISTENERS.add(listener);
    }

    static void forget(final Consumer<NetworkViewPayload> listener) {
        LISTENERS.remove(listener);
    }

    /** A view came back: every window listening hears it. */
    public static void accept(final NetworkViewPayload view) {
        for (final Consumer<NetworkViewPayload> listener : List.copyOf(LISTENERS)) {
            listener.accept(view);
        }
    }
}
