/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Counts what crosses a network outside its Operations: the files its machines send one another. */
public final class NetworkFlows {

    /* What an item takes on a disk, by which files are told beside items. */
    private static final double MB_PER_ITEM = 4.0;

    private NetworkFlows() {
    }

    /** {@code megabytes} of files crossed {@code network}, whose Mainframe counts them; nothing off a network. */
    public static void files(final ServerLevel level, @Nullable final NetworkUuid network, final double megabytes) {
        final MainframeBlockEntity mainframe = network == null ? null : NetworkLookup.resolveMainframe(level, network);
        if (mainframe != null) {
            mainframe.pulse().passed(NetworkPulse.Flow.FILES, (long) Math.ceil(megabytes / MB_PER_ITEM));
        }
    }
}
