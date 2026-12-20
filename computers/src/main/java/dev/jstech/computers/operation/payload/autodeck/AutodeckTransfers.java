/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.autodeck;

import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkPacked;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The drawings on their way from players' AutodeckCAD windows, part by part: kept per player and transfer until the
 * action that uses one comes, then put together, unpacked and checked whole. A player keeps only a few transfers at
 * once; an older unfinished one gives way to a new one.
 */
public final class AutodeckTransfers {

    /** The most transfers one player has on the way at once. */
    public static final int MOST_OPEN = 4;
    private static final Map<UUID, Map<Integer, byte[][]>> OPEN = new HashMap<>();

    private AutodeckTransfers() {
    }

    /**
     * Keeps part {@code index} of {@code count} of {@code player}'s transfer {@code transfer}; a misshapen part drops.
     */
    public static synchronized void part(final UUID player, final int transfer, final int index, final int count,
                                         final byte[] bytes) {
        if (count <= 0 || count > AdkPacked.MOST_PARTS || index < 0 || index >= count
                || bytes.length > AdkPacked.PART) {
            return;
        }
        final Map<Integer, byte[][]> mine = OPEN.computeIfAbsent(player, id -> new LinkedHashMap<>());
        byte[][] parts = mine.get(transfer);
        if (parts == null || parts.length != count) {
            while (mine.size() >= MOST_OPEN) {
                mine.remove(mine.keySet().iterator().next());
            }
            parts = new byte[count][];
            mine.put(transfer, parts);
        }
        parts[index] = bytes;
    }

    /**
     * {@code player}'s drawing of transfer {@code transfer}, which must hold exactly {@code cells} cells: nothing when
     * a part is missing or the drawing is broken. The transfer is let go either way.
     */
    public static synchronized Optional<AdkDrawing> take(final UUID player, final int transfer, final int cells) {
        final Map<Integer, byte[][]> mine = OPEN.get(player);
        final byte[][] parts = mine == null ? null : mine.remove(transfer);
        if (parts == null) {
            return Optional.empty();
        }
        final ByteArrayOutputStream whole = new ByteArrayOutputStream();
        for (final byte[] part : parts) {
            if (part == null) {
                return Optional.empty();
            }
            whole.writeBytes(part);
        }
        return AdkPacked.unpack(whole.toByteArray(), cells);
    }

    /** Lets every transfer of {@code player} go, as when they leave. */
    public static synchronized void forget(final UUID player) {
        OPEN.remove(player);
    }
}
