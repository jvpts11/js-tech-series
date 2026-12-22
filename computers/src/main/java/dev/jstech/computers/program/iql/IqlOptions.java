/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.Objects;

/**
 * What a request says beyond its item, its places and its order (computers/docs/design/operations.md): a LOCK's name
 * ({@code AS 'rocket'}), time ({@code FOR 30m}), memory ({@code IN MEMORY [ON 'srv-02'] [FOR NETWORK 'Base A']}); the
 * network beyond this one it reaches ({@code ON}, {@code FROM} or {@code TO} a {@link IqlPlace}); the hold it spends
 * ({@code USING LOCK 'rocket'}); and what it does when what it needs is held ({@code WAIT 5m}, {@code NOWAIT},
 * {@code SKIP LOCKED}). Pure: no part of the game.
 *
 * @param lockName   a LOCK's name, empty for none
 * @param lockTicks  a LOCK's time in ticks, 0 for one kept until let go
 * @param inMemory   whether a LOCK keeps a hot copy in memory
 * @param memoryOn   the machine whose memory keeps it, empty for the Mainframe's
 * @param forNetwork the federated network a LOCK IN MEMORY is set aside for, empty for this one
 * @param place      the network beyond this one the request reaches
 * @param placeBy    the word the place came after: {@code FROM}, {@code TO} or {@code ON}; empty for none
 * @param usingLock  the hold the request spends, empty for none
 * @param held       what the request does when what it needs is held
 * @param waitTicks  how long it waits for held items, with {@link Held#WAIT}; 0 for the server's time
 */
public record IqlOptions(String lockName, long lockTicks, boolean inMemory, String memoryOn, String forNetwork,
                         IqlPlace place, String placeBy, String usingLock, Held held, long waitTicks) {

    /** Nothing beyond what every request says. */
    public static final IqlOptions NONE = new IqlOptions("", 0L, false, "", "", IqlPlace.NONE, "", "", Held.WAIT,
            0L);

    public IqlOptions {
        lockName = lockName == null ? "" : lockName;
        memoryOn = memoryOn == null ? "" : memoryOn;
        forNetwork = forNetwork == null ? "" : forNetwork;
        place = place == null ? IqlPlace.NONE : place;
        placeBy = placeBy == null ? "" : placeBy;
        usingLock = usingLock == null ? "" : usingLock;
        held = Objects.requireNonNullElse(held, Held.WAIT);
    }

    /** Whether it says anything only a LOCK takes: a name, a time or memory. */
    public boolean saysLockOnly() {
        return !lockName.isEmpty() || lockTicks > 0L || inMemory || !memoryOn.isEmpty() || !forNetwork.isEmpty();
    }

    /** Whether it says what to do with held items, beyond waiting the server's time. */
    public boolean saysHeld() {
        return held != Held.WAIT || waitTicks > 0L;
    }

    /** What a request does when what it needs is held by another Operation. */
    public enum Held {
        /** It waits: the server's time, or its own. */
        WAIT,
        /** It fails at once. */
        NOWAIT,
        /** It takes what is free and ends partial. */
        SKIP_LOCKED
    }
}
