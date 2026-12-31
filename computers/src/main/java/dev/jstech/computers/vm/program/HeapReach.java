/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * What a process can still reach of what it holds: what its calls name, the running and the waiting ones, what its
 * types keep for themselves, who it told to hear what, its windows, its ports and its files, and everything those name
 * in turn. What is held and is not among it is lost to the program: no instruction it could run would give it back.
 *
 * <p>The runtime keeps more of the program's than a save writes down, the connections it holds above all, and that is
 * counted as reached here too. Something freed that is still named counts as well, and so does what it names, since a
 * save writes both.
 */
final class HeapReach {

    private final Heap heap;
    private final Set<Object> reached = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Deque<Object> unread = new ArrayDeque<>();

    private HeapReach(final Heap heap) {
        this.heap = heap;
    }

    /** Everything {@code process} can still reach, each thing as itself and not as what it is equal to. */
    static Set<Object> of(final Process process) {
        final HeapReach reach = new HeapReach(process.heap0());
        reach.begin(process);
        while (!reach.unread.isEmpty()) {
            reach.read(reach.unread.poll());
        }
        return reach.reached;
    }

    /* What the process names by itself, which everything else is reached from. */
    private void begin(final Process process) {
        for (final ProgramThread thread : process.scheduler().threads()) {
            thread.frames.forEach(this::frame);
            this.add(thread.token);
            this.add(IWait.onOf(thread.wait));
            this.add(thread.card == null ? null : thread.card.work);
        }
        process.callbacks().forEach(this::frame);
        process.fieldAccess().statics().values().forEach(own -> own.fields().values().forEach(this::add));
        for (final ProgramWatches.Watch watch : process.watches().all()) {
            this.add(watch.handler());
            this.add(watch.token());
        }
        process.locks().forEach((target, owner, count) -> this.add(target));
        this.add(process.script());
        this.add(process.ownToken());
        process.windows0().held().forEach(this::add);
        final ProgramListeners listeners = process.listeners();
        this.add(listeners.onMessage());
        this.add(listeners.onGatewayMessage());
        this.add(listeners.onSettled());
        this.add(listeners.onEvent());
        listeners.settledFor().values().forEach(this::add);
        listeners.channels().values().forEach(this::add);
        process.ports().kept().forEach(this::add);
        process.http().saved().values().forEach(this::add);
        process.memory().held().forEach(this::add);
        this.heap.files().forEach(this::add);
    }

    private void frame(final Frame frame) {
        this.add(frame.self);
        for (final Object slot : frame.slots) {
            this.add(slot);
        }
        frame.stack.forEach(this::add);
        if (frame.pendings != null) {
            for (final Unwinder.Pending pending : frame.pendings) {
                if (pending instanceof Unwinder.Throwing throwing) {
                    this.add(throwing.exception());
                }
            }
        }
    }

    /* A number, a truth or a letter is no thing of the heap's, and what is met twice is read once. */
    private void add(final Object thing) {
        if (thing != null && (this.heap.holds(thing) || this.heap.isFreed(thing)) && this.reached.add(thing)) {
            this.unread.add(thing);
        }
    }

    /* What that thing names in its turn: nothing for a text, a block of memory or an array of numbers. */
    private void read(final Object thing) {
        switch (thing) {
            case Values.Obj object -> object.fields().values().forEach(this::add);
            case Values.Arr array when array.packed() == null -> array.all().forEach(this::add);
            case Values.ListValue list -> list.items().forEach(this::add);
            case Values.MapValue map -> {
                map.entries().keySet().forEach(this::add);
                map.entries().values().forEach(this::add);
            }
            case Values.DelegateValue delegate -> delegate.chain().forEach(bound -> this.add(bound.target()));
            default -> {
                // It names nothing.
            }
        }
    }
}
