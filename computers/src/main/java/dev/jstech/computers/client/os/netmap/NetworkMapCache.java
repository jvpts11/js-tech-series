/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.netmap;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * The Maps last told, by the computer whose Network Manager asked: the window on the screen, its mirror on a monitor
 * and the volume a holographic monitor draws all read the same one, since they all run on the one client.
 */
public final class NetworkMapCache {

    /* How many Network Managers' Maps are kept at once. */
    private static final int KEPT = 32;
    private static final Map<IHostAddress, NetworkMapPayload> MAPS = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<IHostAddress, NetworkMapPayload> eldest) {
            return size() > KEPT;
        }
    };

    private NetworkMapCache() {
    }

    /** Keeps what the computer told. */
    public static synchronized void accept(final NetworkMapPayload payload) {
        MAPS.put(payload.hostPos(), payload);
    }

    /** The Map last told for the Network Manager on {@code host}, or null. */
    public static synchronized @Nullable NetworkMapPayload of(final IHostAddress host) {
        return MAPS.get(host);
    }
}
