/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.client.motion.MotionClock;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * What is shown over the pages of one portable for a moment, on its player's game (computers/docs/design/wireless.md):
 * where its screen was touched, which ripples on Droidix and rings the stylus on Frames Pocket, and a few words said
 * over its foot.
 */
public final class MobileOverlay {

    private final Deque<Touch> touches = new ArrayDeque<>();
    private String words = "";
    private double saidAt;
    /* Where the finger is now, or was last; whether it is down. */
    private float fingerX;
    private float fingerY;
    private boolean down;
    private double downAt;

    /** How long a touch ripples, and words stay, in milliseconds. */
    public static final double RIPPLES = 350.0;
    public static final double STAYS = 2_200.0;
    private static final int MOST_TOUCHES = 8;

    /** The screen was touched at {@code (x, y)}. */
    void touch(final double x, final double y) {
        final double now = MotionClock.now();
        fingerX = (float) x;
        fingerY = (float) y;
        down = true;
        downAt = now;
        touches.addLast(new Touch(fingerX, fingerY, now));
        while (touches.size() > MOST_TOUCHES) {
            touches.removeFirst();
        }
    }

    /** The finger is at {@code (x, y)}. */
    void move(final double x, final double y) {
        fingerX = (float) x;
        fingerY = (float) y;
    }

    /** The finger went up. */
    void lift() {
        down = false;
    }

    /** The touches still rippling. */
    public Iterable<Touch> touches() {
        final double now = MotionClock.now();
        touches.removeIf(touch -> now - touch.at() >= RIPPLES);
        return touches;
    }

    /** Whether the finger is down. */
    public boolean down() {
        return down;
    }

    /** How long it has been down, in milliseconds. */
    public double downFor() {
        return down ? MotionClock.now() - downAt : 0.0;
    }

    public float fingerX() {
        return fingerX;
    }

    public float fingerY() {
        return fingerY;
    }

    /** Says {@code what} over the page for a moment. */
    public void say(final String what) {
        words = what;
        saidAt = MotionClock.now();
    }

    /** The words said over the page now, or empty. */
    public String words() {
        return MotionClock.now() - saidAt < STAYS ? words : "";
    }

    /**
     * A touch of the screen.
     *
     * @param x  where across it
     * @param y  where down it
     * @param at when, on the motion clock
     */
    public record Touch(float x, float y, double at) {
    }
}
