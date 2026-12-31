/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.WorkRing;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.Map;

/**
 * How hard each machine works at its models, second by second, for whatever shows it: the Neural Manager's graphs, the
 * task managers and the drivers' own command. Kept while the server runs, not saved.
 */
public final class MachineWork {

    private static final Map<NodeUuid, WorkRing> WORK = new HashMap<>();
    private static final int[] NOTHING = new int[WorkRing.SECONDS];

    private MachineWork() {
    }

    /** Marks {@code tokens} made on {@code machine} in the tick {@code now}, which worked it {@code permille} hard. */
    static void mark(final NodeUuid machine, final long now, final long tokens, final int permille) {
        WORK.computeIfAbsent(machine, any -> new WorkRing()).mark(now, tokens, permille);
    }

    /** How hard {@code machine} works now, in whole percent. */
    public static int percentOf(final NodeUuid machine, final long now) {
        final WorkRing ring = WORK.get(machine);
        return ring == null ? 0 : ring.percentNow(now);
    }

    /** The tokens {@code machine} makes a second now. */
    public static long tokensOf(final NodeUuid machine, final long now) {
        final WorkRing ring = WORK.get(machine);
        return ring == null ? 0L : ring.tokensNow(now);
    }

    /** How hard {@code machine} worked each second of the last two minutes, the oldest first. */
    public static int[] lately(final NodeUuid machine, final long now) {
        final WorkRing ring = WORK.get(machine);
        return ring == null ? NOTHING.clone() : ring.percents(now);
    }

    /** Lets everything go, as the server stops. */
    static void clear() {
        WORK.clear();
    }
}
