/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The windows of a computer several players sit at. They are the computer's, one lot for everybody: each player's
 * desktop says what it did to them, and the machine keeps what comes of it and tells the others.
 */
public final class SharedWindows {

    /* The last changes to what each open window shows, by its machine and its number; gone as the window closes. */
    private static final Map<Key, WindowLog> LOGS = new HashMap<>();

    private SharedWindows() {
    }

    /** The changes to what window {@code window} of the machine at {@code host} shows. */
    public static WindowLog logOf(final IHostAddress host, final int window) {
        return LOGS.computeIfAbsent(new Key(host, window), key -> new WindowLog());
    }

    /** How many changes the machine at {@code host} has taken to what its window {@code window} shows. */
    public static int revisionOf(final IHostAddress host, final int window) {
        final WindowLog log = LOGS.get(new Key(host, window));
        return log == null ? 0 : log.revision();
    }

    /** Lets go of what was kept of the windows {@code closed} of the machine at {@code host}. */
    public static void closed(final IHostAddress host, final Collection<Integer> closed) {
        for (final int window : closed) {
            LOGS.remove(new Key(host, window));
        }
    }

    /** Lets go of everything, as the server stops. */
    public static void clear() {
        LOGS.clear();
    }

    /**
     * The computer's windows once a desktop has said {@code now} of them, front-most last, having closed {@code
     * closed}: those it named are as it says and those it does not know of, opened by somebody else a moment ago, stay
     * under them. A window it names that the machine has no more was closed by somebody else meanwhile, and stays so,
     * unless the desktop is telling of it for the first time.
     *
     * @param machine the windows the computer has, before this desktop's word
     * @param fresh   the numbers of the windows of {@code now} the desktop tells of for the first time
     */
    public static List<OpenWindow> merged(final List<OpenWindow> machine, final List<OpenWindow> now,
                                          final Collection<Integer> closed, final Collection<Integer> fresh) {
        final Map<Integer, OpenWindow> had = new HashMap<>();
        for (final OpenWindow window : machine) {
            had.put(window.id(), window);
        }
        final List<OpenWindow> said = new ArrayList<>();
        final Set<Integer> named = new HashSet<>(closed);
        for (final OpenWindow window : now) {
            final OpenWindow before = had.get(window.id());
            if (before == null && !fresh.contains(window.id()) || !named.add(window.id())) {
                continue;
            }
            // What is in a window the machine knows is told change by change, and is the machine's to say.
            said.add(before == null ? window : window.withState(before.state()));
        }
        final List<OpenWindow> all = new ArrayList<>();
        for (final OpenWindow window : machine) {
            if (!named.contains(window.id())) {
                all.add(window);
            }
        }
        final int others = all.size();
        all.addAll(said);
        return others == 0 ? all : inOrder(all, others);
    }

    /* The order they were opened in, told anew: that of the machine's own numbers, those with none of late last. */
    private static List<OpenWindow> inOrder(final List<OpenWindow> all, final int others) {
        final List<Integer> places = new ArrayList<>(all.size());
        for (int i = 0; i < all.size(); i++) {
            places.add(i);
        }
        places.sort(Comparator.<Integer>comparingInt(place -> all.get(place).opened())
                .thenComparingInt(place -> place < others ? 0 : 1));
        final List<OpenWindow> out = new ArrayList<>(all);
        for (int opened = 0; opened < places.size(); opened++) {
            out.set(places.get(opened), all.get(places.get(opened)).openedAt(opened));
        }
        return out;
    }

    /* A window of a machine. */
    private record Key(IHostAddress host, int window) {
    }
}
