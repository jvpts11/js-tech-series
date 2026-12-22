/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * Which of a home's pages a portable shows, side by side (computers/docs/design/wireless.md): dragged with a finger,
 * it goes on to the page it was thrown towards, or back to the one it was on when it was hardly moved, and springs at
 * the first and the last, which have nothing past them.
 *
 * <p>Pure: it is told the time, in milliseconds.
 */
public final class MobilePager {

    private int pages = 1;
    private int page;
    /* How far from its page's place it is, in pages, and when that was; it comes back to nothing by itself. */
    private double off;
    private double offAt;
    private boolean held;
    private double fingerX;
    private double fingerAt;
    private double speed;

    /* How much of the way back is left after each millisecond, and of a drag past the first or the last page. */
    private static final double SETTLES = 0.988;
    private static final double RESISTS = 0.35;
    /* How far a page is moved, or how fast it is thrown in pages a millisecond, to go on to the next. */
    private static final double FAR = 0.35;
    private static final double FAST = 0.0012;
    private static final double CLOSE = 0.002;

    /** There are {@code count} pages. */
    public void of(final int count) {
        pages = Math.max(1, count);
        if (page >= pages) {
            page = pages - 1;
        }
    }

    /** How many pages there are. */
    public int pages() {
        return pages;
    }

    /** The page it is on, or on its way to. */
    public int page() {
        return page;
    }

    /** Goes to {@code to} at once. */
    public void show(final int to) {
        page = Math.max(0, Math.min(pages - 1, to));
        off = 0.0;
        held = false;
    }

    /** Where it is at {@code now}, in pages from the first. */
    public float at(final double now) {
        if (!held && off != 0.0) {
            off *= Math.pow(SETTLES, Math.max(0.0, now - offAt));
            if (Math.abs(off) < CLOSE) {
                off = 0.0;
            }
        }
        offAt = now;
        return (float) (page + off);
    }

    /** Whether it is being dragged, or still on its way. */
    public boolean moving() {
        return held || off != 0.0;
    }

    /** A finger goes down at {@code x}, counted in pages' widths. */
    public void hold(final double x, final double now) {
        at(now);
        held = true;
        fingerX = x;
        fingerAt = now;
        speed = 0.0;
    }

    /** The finger is at {@code x}, counted in pages' widths. */
    public void drag(final double x, final double now) {
        if (!held) {
            return;
        }
        double by = fingerX - x;
        if (page + off + by < 0.0 || page + off + by > pages - 1) {
            by *= RESISTS;
        }
        off += by;
        speed = by / Math.max(1.0, now - fingerAt);
        fingerX = x;
        fingerAt = now;
    }

    /** The finger goes up at {@code now}: on to the next page, or back; at once without motion. */
    public void letGo(final double now, final boolean moves) {
        if (!held) {
            return;
        }
        held = false;
        int to = page;
        if (off > FAR || speed > FAST) {
            to = page + 1;
        } else if (off < -FAR || speed < -FAST) {
            to = page - 1;
        }
        to = Math.max(0, Math.min(pages - 1, to));
        off = moves ? off + page - to : 0.0;
        page = to;
        offAt = now;
    }
}
