/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.operation.payload.desktop.DeskGlancePayload;
import java.util.Map;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;

/** What each machine's desk was last told for its widgets, asked again every few seconds while they are looked at. */
public final class DeskGlance {

    private DeskGlancePayload last;
    private long askedAt;

    private static final long EVERY_MS = 3_000L;
    private static final Map<IHostAddress, DeskGlance> KNOWN = HostMemory.ofAll();

    private DeskGlance(final IHostAddress host) {
        this.last = DeskGlancePayload.asking(host);
    }

    /** The machine answered. */
    public static void accept(final DeskGlancePayload payload) {
        KNOWN.computeIfAbsent(payload.hostPos(), DeskGlance::new).last = payload;
    }

    /** What the desk of {@code desktop} shows now. */
    static DeskGlancePayload at(final DesktopState desktop) {
        final DeskGlance glance = KNOWN.computeIfAbsent(desktop.hostPos(), DeskGlance::new);
        final long now = Util.getMillis();
        if (now - glance.askedAt >= EVERY_MS) {
            glance.askedAt = now;
            PacketDistributor.sendToServer(DeskGlancePayload.asking(desktop.hostPos()));
        }
        return glance.last;
    }
}
