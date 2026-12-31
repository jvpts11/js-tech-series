/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Where a setup has got to among the parts it puts in: each takes the share of the bar its size is of the whole, in
 * the order the setup lists them, and within one its files go by one after another.
 *
 * @param part the part being copied, by its place in the list; the list's length once all are
 * @param file the file being copied, or empty when the part names none
 */
public record SetupPace(int part, String file) {

    private static final int WHOLE = 1_000;

    /**
     * Where a bar at {@code permille} stands among {@code parts}.
     *
     * @param sizeKb what each part takes, the programs they bring counted in; one of no size goes by unseen
     */
    public static SetupPace at(final List<ProgramPart> parts, final ToIntFunction<ProgramPart> sizeKb,
                               final int permille) {
        long all = 0L;
        final List<Long> ends = new ArrayList<>(parts.size());
        for (final ProgramPart part : parts) {
            all += Math.max(0, sizeKb.applyAsInt(part));
            ends.add(all);
        }
        if (permille >= WHOLE || all == 0L) {
            return new SetupPace(parts.size(), "");
        }
        final long now = all * Math.max(0, permille) / WHOLE;
        long from = 0L;
        for (int i = 0; i < parts.size(); i++) {
            if (now < ends.get(i)) {
                final List<String> files = parts.get(i).files();
                final long span = ends.get(i) - from;
                return new SetupPace(i, files.isEmpty() ? ""
                        : files.get((int) Math.min(files.size() - 1L, (now - from) * files.size() / span)));
            }
            from = ends.get(i);
        }
        return new SetupPace(parts.size(), "");
    }
}
