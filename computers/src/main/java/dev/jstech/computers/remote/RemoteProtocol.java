/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/**
 * How a computer's screen is reached from another (computers/docs/design/programs.md): RDP, which takes the far
 * computer's session over and locks its own monitor while it does, or VNC, which shares the screen as it is, both ends
 * seeing it. Each answers on its own port, which firewalls and port forwarding let through or not, and travels by its
 * id between the viewer and the server.
 *
 * <p>Pure: no part of the game.
 */
public enum RemoteProtocol implements IStableId {

    RDP(0, 3389, true),
    VNC(1, 5900, false),
    /** PC Elsewhere's own, from the Frames 95 days: a host waits for calls, and both see the same screen. */
    PC_ELSEWHERE(2, 5631, false),
    /** TeamPeeker's, which goes round by its own way: no port is forwarded, and both see the same screen. */
    TEAMPEEKER(3, 5938, false);

    private final int id;
    private final int port;
    private final boolean locksTheFarMonitor;

    private static final StableIds<RemoteProtocol> IDS = StableIds.of(RemoteProtocol.class);

    RemoteProtocol(final int id, final int port, final boolean locksTheFarMonitor) {
        this.id = id;
        this.port = port;
        this.locksTheFarMonitor = locksTheFarMonitor;
    }

    @Override
    public int id() {
        return id;
    }

    /** The protocol of id {@code id}, or RDP for one no protocol has. */
    public static RemoteProtocol byId(final int id) {
        return IDS.byId(id, RDP);
    }

    /** The port it answers on. */
    public int port() {
        return port;
    }

    /** Whether the far computer's own monitor is locked while the session is on. */
    public boolean locksTheFarMonitor() {
        return locksTheFarMonitor;
    }
}
