/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The apps on their way to a portable (computers/docs/design/wireless.md), one after another as a phone brings them,
 * each as far as it has come. Out of reach of its network what has come stays, and the rest comes once it is back.
 *
 * <p>Pure: no part of the game. It is counted in kilobytes, as the smallest app a player makes is a few of them.
 */
public final class AppDownloads {

    private final List<Coming> queue = new ArrayList<>();

    /** The most apps that wait their turn at once: as many as there is any use in asking for. */
    public static final int MOST = 32;

    /** The apps on their way, the one coming now first. */
    public List<Coming> all() {
        return List.copyOf(queue);
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /** How the app {@code id} is coming, or null when it is not on its way. */
    @Nullable
    public Coming find(final String id) {
        for (final Coming coming : queue) {
            if (coming.id().equals(id)) {
                return coming;
            }
        }
        return null;
    }

    /** Asks for the app {@code id} of {@code kilobytes}; false when it is on its way, or too many are. */
    public boolean ask(final String id, final int kilobytes) {
        if (id.isEmpty() || find(id) != null || queue.size() >= MOST) {
            return false;
        }
        queue.add(new Coming(id, Math.max(1, kilobytes), 0));
        return true;
    }

    /** Puts back an app that was on its way, as far as it had come. */
    public void restore(final Coming coming) {
        if (find(coming.id()) == null && queue.size() < MOST) {
            queue.add(coming);
        }
    }

    /** Gives the app {@code id} up, with what had come of it; false when it was not on its way. */
    public boolean cancel(final String id) {
        return queue.removeIf(coming -> coming.id().equals(id));
    }

    /**
     * Brings {@code kilobytes} more, the first in line first; the apps that are whole now, in the order they came.
     * What is left over of one goes to the next, so small apps come together.
     */
    public List<String> bring(final int kilobytes) {
        final List<String> whole = new ArrayList<>();
        int left = Math.max(0, kilobytes);
        while (left > 0 && !queue.isEmpty()) {
            final Coming first = queue.getFirst();
            final int took = Math.min(left, first.kilobytes() - first.got());
            left -= took;
            if (first.got() + took < first.kilobytes()) {
                queue.set(0, new Coming(first.id(), first.kilobytes(), first.got() + took));
            } else {
                queue.removeFirst();
                whole.add(first.id());
            }
        }
        return whole;
    }

    /**
     * An app on its way.
     *
     * @param id        what it goes by: the serialized name of a system's own, the package's name of a player's
     * @param kilobytes how large it is
     * @param got       how much of it has come
     */
    public record Coming(String id, int kilobytes, int got) {

        public Coming {
            kilobytes = Math.max(1, kilobytes);
            got = Math.clamp(got, 0, kilobytes);
        }

        /** How much of it has come, from 0 to 1. */
        public float share() {
            return (float) got / kilobytes;
        }
    }
}
