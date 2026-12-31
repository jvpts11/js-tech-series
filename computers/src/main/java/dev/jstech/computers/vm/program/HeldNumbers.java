/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The numbers a process's objects are written under in its snapshot.
 *
 * <p>A thing is numbered as it is first met while the process is written down, so only what the program can still
 * reach is numbered at all, in an order that is the same for two saves of the same program. The language has no
 * collector, and a program that never frees what it makes holds everything it ever made: written whole, a save
 * grew with every text such a program had put together and dropped, without end. What it holds and can no longer
 * reach is counted, not written (see {@link ProcessSnapshotWriter}).
 *
 * <p>Something the program has freed is numbered only when something being written down still points at it: that
 * reference has to come back pointing at a freed thing, so using it still stops the program, while a freed thing
 * nothing points at is not written at all. Writing an object down can number another, so whoever writes the objects
 * walks them while this grows.
 */
final class HeldNumbers {

    private final Map<Object, Integer> numbers = new IdentityHashMap<>();
    private final List<Object> order = new ArrayList<>();
    private final Heap heap;

    HeldNumbers(final Heap heap) {
        this.heap = heap;
    }

    /**
     * The number a thing is written under, or null for something that is not the program's to write. A text the runtime
     * keeps in one of the program's objects without counting it, as a StringBuilder does the lines it appends, is
     * numbered as it is met, and comes back as it was: held, and weighing nothing of its own.
     */
    Integer numberOf(final Object thing) {
        final Integer known = this.numbers.get(thing);
        if (known != null || !(thing instanceof String) && !this.heap.holds(thing) && !this.heap.isFreed(thing)) {
            return known;
        }
        return this.add(thing);
    }

    /** How many things are numbered so far. */
    int size() {
        return this.order.size();
    }

    /** The thing written under that number. */
    Object thing(final int number) {
        return this.order.get(number);
    }

    private Integer add(final Object thing) {
        final int number = this.order.size();
        this.numbers.put(thing, number);
        this.order.add(thing);
        return number;
    }
}
