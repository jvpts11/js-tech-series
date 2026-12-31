/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * The INSERTs a full network turns away, one row of its log for each thing and whoever keeps sending it. A bus or a
 * pump tries again a moment after it is refused, so a full network wrote a row a second, and everything its players
 * had asked for was pushed out of the log by the same refusal said over and over.
 */
@TextHolder
public final class FullNetworkRows {

    /** Wrote as much of it as would go, and the servers had no room for the rest. */
    static final TextKey NO_ROOM = TextKey.of("jsc.operation.failure.no_room",
            "the network had no room left for the %s");
    /** Not one of its servers has a system, so nothing on the network keeps what is new. */
    static final TextKey NO_SYSTEM = TextKey.of("jsc.operation.failure.no_system",
            "no server on the network has a system installed, so nothing keeps the %s");
    private static final TextKey NO_ROOM_AGAIN = TextKey.of("jsc.operation.failure.no_room.again",
            "the network had no room left for the %s, %s times in a row");
    private static final TextKey NO_SYSTEM_AGAIN = TextKey.of("jsc.operation.failure.no_system.again",
            "no server on the network has a system installed, so nothing keeps the %s, %s times in a row");
    /* Each reason by the one that counts it, and that one by itself. */
    private static final Map<String, TextKey> COUNTED = Map.of(NO_ROOM.key(), NO_ROOM_AGAIN,
            NO_ROOM_AGAIN.key(), NO_ROOM_AGAIN, NO_SYSTEM.key(), NO_SYSTEM_AGAIN,
            NO_SYSTEM_AGAIN.key(), NO_SYSTEM_AGAIN);
    /* How far down the log the same refusal is looked for: past it, it is old enough to be a row of its own. */
    private static final int ROWS_BACK = 64;

    private FullNetworkRows() {
    }

    /**
     * The row to write for {@code settled}: itself, or, for a refusal the log says already, the one row that counts
     * them, with the older one taken out of {@code log}.
     */
    public static OperationRecord joined(final Deque<OperationRecord> log, final OperationRecord settled) {
        final TextKey counting = refusal(settled);
        if (counting == null) {
            return settled;
        }
        int looked = 0;
        for (final Iterator<OperationRecord> rows = log.iterator(); rows.hasNext() && looked < ROWS_BACK; looked++) {
            final OperationRecord before = rows.next();
            if (refusal(before) == counting && before.key().equals(settled.key())
                    && before.machine().equals(settled.machine()) && before.by().equals(settled.by())) {
                rows.remove();
                return settled.withCause(OperationFailure.of(counting, settled.cause().arguments().getFirst(),
                        String.valueOf(times(before) + 1L)));
            }
        }
        return settled;
    }

    /* The reason that counts the refusal of that row, or null when it is no INSERT turned away whole for want of room. */
    private static TextKey refusal(final OperationRecord row) {
        return row.type() == OperationRecord.TYPE_INSERT && row.status() == OperationRecord.STATUS_FAILED
                && !row.cause().arguments().isEmpty() ? COUNTED.get(row.cause().key()) : null;
    }

    private static long times(final OperationRecord row) {
        final List<String> arguments = row.cause().arguments();
        if (arguments.size() < 2) {
            return 1L;
        }
        try {
            return Long.parseLong(arguments.get(1));
        } catch (final NumberFormatException e) {
            return 1L;
        }
    }
}
