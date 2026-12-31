/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * The order the icons of a portable's home stand in, by name: the system's apps, the apps made by players, the store
 * and the settings, until the player moves one or an app is installed. From then on every icon keeps its place, and
 * an app that comes stands after them all, as on any phone. Pure.
 */
public final class HomeOrder {

    /** The store's own name among the icons. */
    public static final String STORE = "store";

    private HomeOrder() {
    }

    /** Every icon there is, in the order they stand: those in {@code kept} as it has them, the rest after them. */
    public static List<String> of(final Collection<MobileApp> installed, final Collection<String> owned,
                                  final List<String> kept) {
        final List<String> out = new ArrayList<>();
        for (final MobileApp app : installed) {
            out.add(app.serializedName());
        }
        out.addAll(owned);
        out.add(STORE);
        out.add(MobileApp.SETTINGS.serializedName());
        out.sort(Comparator.comparingInt(name -> placeIn(kept, name)));
        return out;
    }

    /** The same with the icon named {@code come} after all the others: where an app just installed goes. */
    public static List<String> with(final List<String> standing, final String come) {
        final List<String> out = new ArrayList<>(standing);
        out.remove(come);
        out.add(come);
        return out;
    }

    /** Where {@code name} stands by what is kept; every icon not in it stands after those that are. */
    public static int placeIn(final List<String> kept, final String name) {
        final int at = kept.indexOf(name);
        return at < 0 ? kept.size() : at;
    }
}
