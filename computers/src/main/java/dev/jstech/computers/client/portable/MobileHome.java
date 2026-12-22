/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The home of one portable on its player's game (computers/docs/design/wireless.md): its pages, side by side, and its
 * icons while they are put in another order: a long press sets them shaking, one is dragged to its new place, its
 * cross takes its app off the device, and Done stills them.
 */
public final class MobileHome {

    private final MobilePager pager = new MobilePager();
    private boolean rearranging;
    /* The order its icons stand in, by name, as the server keeps it or as they are being moved now. */
    private List<String> order = List.of();
    /* Every icon by name, as they were last drawn, which one is moved among. */
    private List<String> shown = List.of();
    @Nullable
    private String carried;
    /* The icon whose cross was pressed, whose app is asked about before it goes. */
    @Nullable
    private HomeTile leaving;

    /** Its pages. */
    public MobilePager pager() {
        return pager;
    }

    /** Whether its icons are being put in another order. */
    public boolean rearranging() {
        return rearranging;
    }

    /** Sets its icons shaking, or stills them. */
    public void rearrange(final boolean on) {
        rearranging = on;
        carried = null;
        leaving = null;
    }

    /** The icon being carried to another place, by its name, or null for none. */
    @Nullable
    public String carried() {
        return carried;
    }

    /** Takes up the icon named {@code name}, or puts the one carried down with null. */
    public void carry(@Nullable final String name) {
        carried = name;
    }

    /** The order its icons stand in, by name; those not in it come after, in their own order. */
    public List<String> order() {
        return order;
    }

    /** Every icon by name, as they were last drawn. */
    List<String> shown() {
        return shown;
    }

    /** These are its icons this frame, in order. */
    void shown(final List<HomeTile> tiles) {
        shown = tiles.stream().map(HomeTile::id).toList();
    }

    /** Puts the icon carried where the one named {@code there} is, {@code icons} being every icon as they stand. */
    void put(final String there, final List<String> icons) {
        if (carried == null || carried.equals(there) || !icons.contains(there) || !icons.contains(carried)) {
            return;
        }
        final List<String> to = new ArrayList<>(icons);
        final int at = to.indexOf(there);
        to.remove(carried);
        to.add(at, carried);
        order = List.copyOf(to);
        shown = order;
    }

    /** The icon whose app is about to be taken off the device, or null for none. */
    @Nullable
    HomeTile leaving() {
        return leaving;
    }

    /** Asks about taking the app of {@code tile} off the device, or puts the question away with null. */
    void remove(@Nullable final HomeTile tile) {
        leaving = tile;
    }

    /** The server said the order its icons stand in; not while they are being moved here. */
    void told(final List<String> kept) {
        if (!rearranging) {
            order = List.copyOf(kept);
        }
    }
}
