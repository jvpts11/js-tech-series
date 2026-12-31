/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileLock;

/**
 * The secret being given to a portable's lock (computers/docs/design/wireless.md): the digits typed so far, or the dots
 * a pattern goes through as it is drawn. It gives the whole secret once, when the digits are all there or the finger
 * goes up at the end of the pattern; told the secret was wrong, it shakes and starts again.
 *
 * <p>A pattern's dots are numbered from 1 at the top left to 9 at the bottom right; drawn past a dot it had not gone
 * through, a pattern goes through it too, as the real ones do.
 *
 * <p>Pure: it is told the time, in milliseconds.
 */
public final class LockEntry {

    private MobileLock kind = MobileLock.NONE;
    private String typed = "";
    /* A pattern being drawn: whether the finger is down, and where it is, as shares of the square of dots. */
    private boolean drawing;
    private boolean tooShort;
    private float fingerX;
    private float fingerY;
    private double wrongAt = Double.NEGATIVE_INFINITY;

    /** How long being told the secret was wrong shows, in milliseconds. */
    public static final double SHAKES = 400.0;
    private static final int ACROSS = 3;
    /* How near a dot the finger goes through it, as a share of the room between two. */
    private static final double NEAR = 0.32;

    /** Starts over, for a secret of {@code of}. */
    public void start(final MobileLock of) {
        kind = of;
        typed = "";
        drawing = false;
        tooShort = false;
        wrongAt = Double.NEGATIVE_INFINITY;
    }

    /** What it is a secret of. */
    public MobileLock kind() {
        return kind;
    }

    /** The digits typed, or the dots gone through, so far. */
    public String typed() {
        return typed;
    }

    /** Whether a pattern is being drawn now. */
    public boolean drawing() {
        return drawing;
    }

    /** Where the finger is across the square of dots, from 0 at the first column to 1 at the last. */
    public float fingerX() {
        return fingerX;
    }

    /** Where the finger is down the square of dots. */
    public float fingerY() {
        return fingerY;
    }

    /** Types {@code digit}; the whole secret when that was its last, else empty. */
    public String digit(final char digit) {
        if (kind == MobileLock.PATTERN || !kind.asks() || digit < '0' || digit > '9' || typed.length() >= kind.most()) {
            return "";
        }
        typed += digit;
        return typed.length() == kind.most() ? typed : "";
    }

    /** Takes the last digit back; false when there was none. */
    public boolean rub() {
        if (typed.isEmpty() || kind == MobileLock.PATTERN) {
            return false;
        }
        typed = typed.substring(0, typed.length() - 1);
        return true;
    }

    /** The finger goes to {@code (x, y)} across the square of dots, from 0 to 1 between its first and last ones. */
    public void draw(final float x, final float y) {
        if (kind != MobileLock.PATTERN) {
            return;
        }
        if (!drawing) {
            drawing = true;
            tooShort = false;
            typed = "";
        }
        fingerX = x;
        fingerY = y;
        final int column = Math.round(x * (ACROSS - 1));
        final int row = Math.round(y * (ACROSS - 1));
        if (column < 0 || column >= ACROSS || row < 0 || row >= ACROSS
                || Math.hypot(x * (ACROSS - 1) - column, y * (ACROSS - 1) - row) > NEAR) {
            return;
        }
        final int dot = row * ACROSS + column;
        if (typed.indexOf(number(dot)) >= 0) {
            return;
        }
        if (!typed.isEmpty()) {
            through(typed.charAt(typed.length() - 1) - '1', dot);
        }
        typed += number(dot);
    }

    /** The finger goes up: the whole pattern when it goes through dots enough, else empty and it starts again. */
    public String lift() {
        if (!drawing) {
            return "";
        }
        drawing = false;
        if (kind.takes(typed)) {
            return typed;
        }
        tooShort = !typed.isEmpty();
        typed = "";
        return "";
    }

    /** Whether the last pattern drawn went through too few dots to be one, until another is begun. */
    public boolean tooShort() {
        return tooShort;
    }

    /** The secret was wrong, at {@code now}: it shakes and starts again. */
    public void wrong(final double now) {
        typed = "";
        drawing = false;
        tooShort = false;
        wrongAt = now;
    }

    /** How far aside what is shown stands as it shakes at {@code now}, from -1 to 1; 0 when it does not. */
    public float shake(final double now) {
        final double since = now - wrongAt;
        if (since < 0.0 || since >= SHAKES) {
            return 0.0F;
        }
        final double left = 1.0 - since / SHAKES;
        return (float) (Math.sin(since / SHAKES * Math.PI * 6.0) * left);
    }

    /** Where the dot numbered {@code number} is across the square, from 0 to 1. */
    public static float dotX(final char number) {
        return (number - '1') % ACROSS / (float) (ACROSS - 1);
    }

    /** Where it is down the square. */
    public static float dotY(final char number) {
        return (number - '1') / ACROSS / (float) (ACROSS - 1);
    }

    /* A dot between the last one and {@code to}, not gone through yet, is gone through on the way. */
    private void through(final int from, final int to) {
        final int columns = from % ACROSS + to % ACROSS;
        final int rows = from / ACROSS + to / ACROSS;
        if (columns % 2 == 0 && rows % 2 == 0) {
            final int between = rows / 2 * ACROSS + columns / 2;
            if (between != from && between != to && typed.indexOf(number(between)) < 0) {
                typed += number(between);
            }
        }
    }

    private static char number(final int dot) {
        return (char) ('1' + dot);
    }
}
