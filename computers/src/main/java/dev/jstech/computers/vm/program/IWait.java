/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

/**
 * What a thread is waiting for, if anything.
 *
 * <p>Each kind carries only what its own wait needs: a sleep the tick it ends on, a join the thread and when it gives
 * up, a lock the object, a wait on another program which program on which machine and when it gives up. A tick of
 * zero is never. A thread that waits is given no budget until its wait is over, so waiting costs nothing.
 */
sealed interface IWait {

    /** Not waiting. */
    None NONE = None.INSTANCE;

    /** Waiting for a line to be typed at the terminal. */
    Input INPUT = new Input();

    /** Waiting for a key to be pressed there. */
    Key KEY = new Key();

    /**
     * Not waiting: the thread runs when it is given budget. There is only ever the one, so asking whether a thread
     * waits is a comparison with it, the cheapest test there is, on a path taken once per instruction.
     */
    enum None implements IWait {
        INSTANCE
    }

    /** Waiting for a line to be typed at the terminal. */
    record Input() implements IWait {
    }

    /** Waiting for a key to be pressed at the terminal. */
    record Key() implements IWait {
    }

    /** Waiting for the tick {@code until}. */
    record Sleep(long until) implements IWait {
    }

    /** Waiting for the thread numbered {@code thread} to end, or for the tick {@code until} when it is not zero. */
    record Join(int thread, long until) implements IWait {
    }

    /** Waiting for another thread to let go of the lock of {@code target}. */
    record Lock(Object target) implements IWait {
    }

    /**
     * Waiting for the program numbered {@code program} to end on the machine {@code host} (empty for this one), or for
     * the tick {@code until} when it is not zero.
     */
    record Child(int program, String host, long until) implements IWait {
    }

    /**
     * Waiting for the answer to the request numbered {@code request} the thread sent over the network
     * (computers/docs/design/internet.md), or for the tick {@code until}, when it gives up.
     */
    record Reply(long request, long until) implements IWait {
    }

    // the names and numbers a snapshot writes a wait as

    /** The name a snapshot writes the wait under. */
    static String kindOf(final IWait wait) {
        return switch (wait) {
            case None none -> "none";
            case Input input -> "input";
            case Key key -> "key";
            case Sleep sleep -> "sleep";
            case Join join -> "join";
            case Lock lock -> "lock";
            case Child child -> "child";
            case Reply reply -> "reply";
        };
    }

    /** The tick the wait ends or gives up on, zero for never. */
    static long untilOf(final IWait wait) {
        return switch (wait) {
            case Sleep sleep -> sleep.until();
            case Join join -> join.until();
            case Child child -> child.until();
            case Reply reply -> reply.until();
            case None none -> 0L;
            case Input input -> 0L;
            case Key key -> 0L;
            case Lock lock -> 0L;
        };
    }

    /** What the wait is on: the thread's or the program's number, or the locked object; null for the rest. */
    static Object onOf(final IWait wait) {
        return switch (wait) {
            case Join join -> join.thread();
            case Lock lock -> lock.target();
            case Child child -> child.program();
            case Reply reply -> reply.request();
            case None none -> null;
            case Input input -> null;
            case Key key -> null;
            case Sleep sleep -> null;
        };
    }

    /** The machine a wait on another program looks at, empty for this one and for every other kind. */
    static String hostOf(final IWait wait) {
        return wait instanceof Child child ? child.host() : "";
    }

    /**
     * The wait a snapshot wrote.
     *
     * @throws IllegalArgumentException for a name no wait declares, which only a damaged snapshot holds
     */
    static IWait read(final String kind, final long until, final Object on, final String host) {
        return switch (kind) {
            case "none" -> NONE;
            case "input" -> INPUT;
            case "key" -> KEY;
            case "sleep" -> new Sleep(until);
            case "join" -> new Join(on instanceof Integer thread ? thread : 0, until);
            case "lock" -> new Lock(on);
            case "child" -> new Child(on instanceof Integer program ? program : 0, host == null ? "" : host, until);
            // An answer does not come back from a save: the request went with the world, and the wait gives up.
            case "reply" -> new Reply(on instanceof Number request ? request.longValue() : 0L, until);
            default -> throw new IllegalArgumentException("no thread wait is named '" + kind + "'");
        };
    }
}
