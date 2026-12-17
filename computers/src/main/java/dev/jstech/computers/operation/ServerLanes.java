/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * How many SubOperations a storage server runs at once at its full pace, and how many it is running
 * (computers/docs/design/storage.md). A server has a lane a core; past its lanes the SubOperations on it share it. The
 * SPARC T processors were built to serve many requests at once: four lanes a core, each at half the pace, so one
 * Operation goes slower there and many small ones go faster than on any other server.
 *
 * @param lanes       the SubOperations it runs at once at its lanes' pace
 * @param singleShare the pace of one lane, against the server's whole
 */
public record ServerLanes(int lanes, double singleShare) {

    /** A server nothing is known of: one lane at its whole pace, as every server ran before lanes were counted. */
    public static final ServerLanes WHOLE = new ServerLanes(Integer.MAX_VALUE, 1.0);
    /* The SPARC T line's microarchitectures, whose cores each run several threads. */
    private static final Set<String> SPARC_T = Set.of("niagara", "niagara_2", "s3", "s3_plus", "s4", "s5");
    private static final int SPARC_T_LANES_PER_CORE = 4;
    private static final double SPARC_T_SHARE = 0.5;
    private static final int FREEBSD_LANES_PER_CORE = 2;
    /* Each server's SubOperations: the tick they were last counted at, that tick's count, the tick before's. */
    private static final Map<NodeUuid, long[]> RUNNING = new HashMap<>();
    private static final long FORGET_AFTER_TICKS = 200L;

    public ServerLanes {
        lanes = Math.max(1, lanes);
        singleShare = Math.max(0.01, Math.min(1.0, singleShare));
    }

    /** A server's lanes from its cores, and whether its processors are of the SPARC T line by {@code arch}. */
    public static ServerLanes of(final int cores, final String arch) {
        return of(cores, arch, false);
    }

    /**
     * The same, on a server that runs FreeBSD when {@code freeBsd}: FreeBSD's network stack serves twice the clients
     * at once at the full pace, as it served a large share of the world's video.
     */
    public static ServerLanes of(final int cores, final String arch, final boolean freeBsd) {
        final int stack = freeBsd ? FREEBSD_LANES_PER_CORE : 1;
        return SPARC_T.contains(arch) ? new ServerLanes(cores * SPARC_T_LANES_PER_CORE * stack, SPARC_T_SHARE)
                : new ServerLanes(cores * stack, 1.0);
    }

    /** The share of its whole pace each of {@code running} SubOperations gets: its lane's, less when over its lanes. */
    public double paceOf(final int running) {
        final int n = Math.max(1, running);
        return singleShare * Math.min(1.0, lanes / (double) n);
    }

    /** That a SubOperation runs on {@code server} at {@code tick}. */
    public static void count(final NodeUuid server, final long tick) {
        final long[] row = RUNNING.computeIfAbsent(server, any -> new long[] {tick, 0L, 0L});
        if (row[0] != tick) {
            row[2] = row[0] == tick - 1 ? row[1] : 0L;
            row[1] = 0L;
            row[0] = tick;
        }
        row[1]++;
    }

    /** How many SubOperations ran on {@code server} the tick before {@code tick}. */
    public static int runningBefore(final NodeUuid server, final long tick) {
        final long[] row = RUNNING.get(server);
        if (row == null) {
            return 0;
        }
        return (int) (row[0] == tick ? row[2] : row[0] == tick - 1 ? row[1] : 0L);
    }

    /** Forgets the servers nothing has run on for a while, so the count holds only the live ones. */
    public static void forgetIdle(final long tick) {
        for (final Iterator<long[]> it = RUNNING.values().iterator(); it.hasNext();) {
            if (tick - it.next()[0] > FORGET_AFTER_TICKS) {
                it.remove();
            }
        }
    }
}
