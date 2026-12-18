/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Consumer;

/**
 * What is on its way between machines, each until the server's tick it arrives in: ports' packets, HTTP's requests and
 * answers. A tick with nothing due costs one look at the head, never a pass over all that travels; what is due comes
 * out in the order it was sent.
 *
 * <p>What is due is taken out before any of it is handed over, so what the handing sends, however soon it is due,
 * arrives in a later tick, as a packet always has.
 *
 * @param <T> what travels
 */
final class TimedQueue<T> {

    private final PriorityQueue<Timed<T>> queue = new PriorityQueue<>(ORDER);
    /* What is due this tick, handed over after it is all taken out; kept to be filled again each tick. */
    private final List<T> due = new ArrayList<>();
    private long sent;

    private static final Comparator<Timed<?>> ORDER = Comparator.<Timed<?>>comparingInt(Timed::due)
            .thenComparingLong(Timed::order);

    /* An item, the tick it arrives in, and the order it was sent in, which keeps two of one tick in turn. */
    private record Timed<T>(int due, long order, T item) {
    }

    /** Sends {@code item} to arrive in the server's tick {@code due}. */
    void add(final T item, final int due) {
        queue.add(new Timed<>(due, sent++, item));
    }

    /** Hands {@code arrive} everything due by the server's tick {@code now}, in the order it was sent. */
    void drain(final int now, final Consumer<T> arrive) {
        while (!queue.isEmpty() && queue.peek().due() <= now) {
            due.add(queue.poll().item());
        }
        try {
            due.forEach(arrive);
        } finally {
            due.clear();
        }
    }

    /** Drops everything on its way, as a server that stops does. */
    void clear() {
        queue.clear();
        due.clear();
    }
}
