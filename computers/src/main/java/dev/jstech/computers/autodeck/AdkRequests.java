/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * How AutodeckCAD asks the network for the blocks a drawing is short of: as {@code id=amount} pairs, each request at
 * most so many pairs and so long, as many requests as a drawing of many kinds takes.
 *
 * <p>Pure: no part of the game.
 */
public final class AdkRequests {

    private AdkRequests() {
    }

    /**
     * The requests that ask for {@code missing}, each of at most {@code mostPairs} pairs and {@code mostChars}
     * characters, in the order the blocks come; none for nothing missing.
     */
    public static List<String> batches(final Map<String, Long> missing, final int mostPairs, final int mostChars) {
        final List<String> out = new ArrayList<>();
        final List<String> batch = new ArrayList<>();
        int chars = 0;
        for (final Map.Entry<String, Long> each : missing.entrySet()) {
            final String pair = each.getKey() + "=" + each.getValue();
            final int joined = batch.isEmpty() ? pair.length() : chars + 1 + pair.length();
            if (!batch.isEmpty() && (batch.size() >= mostPairs || joined > mostChars)) {
                out.add(String.join(";", batch));
                batch.clear();
            }
            chars = batch.isEmpty() ? pair.length() : chars + 1 + pair.length();
            batch.add(pair);
        }
        if (!batch.isEmpty()) {
            out.add(String.join(";", batch));
        }
        return out;
    }
}
