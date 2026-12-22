/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * How far down a portable's page is scrolled, in its screen's pixels: turned by the wheel, or dragged by a finger,
 * which throws it, so it runs on and slows down, as a touch screen's pages do. qOS's pages go a little past their
 * ends and spring back; the others stop at them.
 *
 * <p>Pure: it is told the time, in milliseconds, so it moves the same whatever the frame rate.
 */
public final class MobileScroll {

    /* Where it is, how fast it runs in pixels a millisecond, and when it was last moved on. */
    private double at;
    private double speed;
    private double movedAt;
    /* How far down the page goes, as it was last drawn, and whether it springs past its ends. */
    private double most = Double.MAX_VALUE;
    private boolean springs;
    private boolean held;
    /* Where a finger last was, and when, for how fast it throws the page. */
    private double fingerY;
    private double fingerAt;

    /** How far one notch of the wheel, and one row of a list drawn a row at a time, goes. */
    public static final double NOTCH = 15.0;

    /* How much of its speed is left after each millisecond, and the slowest it still runs at. */
    private static final double SLOWS = 0.9965;
    private static final double SLOWEST = 0.01;
    /* How much of a drag past an end shows, and how much of what is past it is left after each millisecond. */
    private static final double RESISTS = 0.35;
    private static final double SPRINGS_BACK = 0.985;
    /* The same for the speed it went past it with. */
    private static final double STOPS = 0.97;
    /* A finger still for longer than this before it goes up throws nothing, and the longest step moved at once. */
    private static final double STILL = 80.0;
    private static final double LONGEST = 250.0;
    /* How much of the speed it had a drag leaves it, against what the finger does now. */
    private static final double KEEPS = 0.4;
    private static final double CLOSE = 0.25;

    /** Goes to the top of a page, at rest. */
    public void top() {
        at = 0.0;
        speed = 0.0;
        most = Double.MAX_VALUE;
        held = false;
    }

    /** Where it is at {@code now}, in pixels down the page; less than nought where it springs past its top. */
    public float at(final double now) {
        move(now);
        return (float) at;
    }

    /** How many whole rows down it is at {@code now}, for a list drawn a row at a time. */
    public int rows(final double now) {
        return (int) Math.max(0L, Math.round(at(now) / NOTCH));
    }

    /** The page goes {@code pixels} down past what fits, and springs past its ends when {@code bounces}. */
    public void limit(final float pixels, final boolean bounces) {
        most = Math.max(0.0, pixels);
        springs = bounces;
        if (!held && !springs && at > most) {
            at = most;
        }
    }

    /** Turned by {@code rows} notches of the wheel. */
    public void turn(final int rows) {
        speed = 0.0;
        at = Math.max(0.0, Math.min(most, at + rows * NOTCH));
    }

    /** A finger goes down on it at {@code y}: it stops where it is. */
    public void hold(final double y, final double now) {
        move(now);
        held = true;
        speed = 0.0;
        fingerY = y;
        fingerAt = now;
    }

    /** The finger is at {@code y} at {@code now}. */
    public void drag(final double y, final double now) {
        if (!held) {
            return;
        }
        double by = fingerY - y;
        if (at + by < 0.0 || at + by > most) {
            by = springs ? by * RESISTS : Math.max(-at, Math.min(most - at, by));
        }
        at += by;
        final double passed = Math.max(1.0, now - fingerAt);
        speed = speed * KEEPS + by / passed * (1.0 - KEEPS);
        fingerY = y;
        fingerAt = now;
    }

    /** The finger goes up at {@code now}: the page runs on as it was thrown, or stays where it is without motion. */
    public void letGo(final double now, final boolean moves) {
        held = false;
        movedAt = now;
        if (!moves || now - fingerAt > STILL) {
            speed = 0.0;
        }
    }

    /* Moves it on to {@code now}: it slows down, stops at an end, or springs back to it. */
    private void move(final double now) {
        final double passed = Math.max(0.0, Math.min(LONGEST, now - movedAt));
        movedAt = now;
        if (held || passed <= 0.0) {
            return;
        }
        if (Math.abs(speed) >= SLOWEST) {
            final double left = Math.pow(SLOWS, passed);
            at += speed * (1.0 - left) / (1.0 - SLOWS);
            speed *= left;
        } else {
            speed = 0.0;
        }
        final double end = at < 0.0 ? 0.0 : Math.min(at, most);
        if (at != end) {
            at = springs ? end + (at - end) * Math.pow(SPRINGS_BACK, passed) : end;
            speed *= springs ? Math.pow(STOPS, passed) : 0.0;
            if (Math.abs(at - end) < CLOSE) {
                at = end;
            }
        }
    }
}
