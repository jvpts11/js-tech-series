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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The windows of a computer several players sit at: each player's desktop says only what it has open itself, so what
 * the others opened since is kept beside it rather than written over.
 */
public final class SharedWindows {

    /* What each player's desktop last had open, by the player and the computer. */
    private static final Map<UUID, Map<IHostAddress, List<OpenWindow>>> TOLD = new HashMap<>();

    private SharedWindows() {
    }

    /** {@code player}'s desktop of the computer at {@code host} has {@code windows} open now. */
    public static void told(final UUID player, final IHostAddress host, final List<OpenWindow> windows) {
        TOLD.computeIfAbsent(player, id -> new HashMap<>()).put(host, List.copyOf(windows));
    }

    /**
     * {@code player} left the desktop of the computer at {@code host}: what it had open is let go, or they would come
     * back weighed against an old list, with every window opened since taken for somebody else's.
     */
    public static void left(final UUID player, final IHostAddress host) {
        final Map<IHostAddress, List<OpenWindow>> told = TOLD.get(player);
        if (told != null) {
            told.remove(host);
        }
    }

    /** Forgets what {@code player}'s desktops had open, as they leave the world. */
    public static void forget(final UUID player) {
        TOLD.remove(player);
    }

    /**
     * The computer's windows once {@code player}'s desktop has {@code now} open: those it knew of are now as it says,
     * and those another desktop opened since stay under them. With nothing known of it, its word is taken whole.
     *
     * @param machine the windows the computer keeps, before this desktop's word
     */
    public static List<OpenWindow> merged(final UUID player, final IHostAddress host, final List<OpenWindow> machine,
                                          final List<OpenWindow> now) {
        final List<String> known = new ArrayList<>();
        for (final OpenWindow window : TOLD.getOrDefault(player, Map.of()).getOrDefault(host, machine)) {
            known.add(window.key());
        }
        final List<OpenWindow> others = new ArrayList<>();
        for (final OpenWindow window : machine) {
            if (!known.remove(window.key())) {
                others.add(window);
            }
        }
        if (others.isEmpty()) {
            return now;
        }
        final List<OpenWindow> all = new ArrayList<>(others);
        all.addAll(now);
        // The order they were opened in starts again: the others' first, then this desktop's own.
        final int ofOthers = others.size();
        final List<Integer> places = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            places.add(i);
        }
        places.sort(Comparator.<Integer>comparingInt(place -> place < ofOthers ? 0 : 1)
                .thenComparingInt(place -> all.get(place).opened()));
        final List<OpenWindow> out = new ArrayList<>(all);
        for (int opened = 0; opened < places.size(); opened++) {
            final int place = places.get(opened);
            final OpenWindow w = all.get(place);
            out.set(place, new OpenWindow(w.key(), w.x(), w.y(), w.w(), w.h(), w.minimized(), w.maximized(),
                    w.state(), w.workspaces(), opened));
        }
        return out;
    }
}
