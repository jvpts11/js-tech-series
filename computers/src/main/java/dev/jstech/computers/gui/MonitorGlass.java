/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

/**
 * How big the glass of a monitor is, which is one size whatever the machine behind it is showing.
 *
 * <p>A monitor does not change size when the machine leaves its self-test for a prompt, or a prompt for a
 * desktop. Each of those screens used to pick a size of its own, so the glass jumped as a machine came up, and
 * a terminal was a smaller monitor than the desktop of the same machine. They all ask here.
 */
public final class MonitorGlass {

    /** The glass at its full size, which is what it is on any window with the room for it. */
    public static final int WIDTH = 384;
    public static final int HEIGHT = 256;
    /**
     * The widest a desktop is on monitors joined into one screen, 21 to 9: as wide as the glass can open in a game
     * window at the size the game picks for a full screen of its own.
     */
    public static final int WIDEST = 596;

    /** What is kept clear beside the glass and above and below it, for the monitor's own shell. */
    public static final int BESIDE = 44;
    public static final int ABOVE_AND_BELOW = 60;

    private MonitorGlass() {
    }

    /** How wide the glass is in a window that wide: all of it, or what the window leaves. */
    public static int width(final int windowWidth) {
        return width(windowWidth, WIDTH);
    }

    /** How wide the glass of a screen whose desktop is that wide is in a window that wide. */
    public static int width(final int windowWidth, final int desktop) {
        return Math.max(0, Math.min(windowWidth - BESIDE, desktop));
    }

    /** How tall the glass is in a window that tall. */
    public static int height(final int windowHeight) {
        return Math.max(0, Math.min(windowHeight - ABOVE_AND_BELOW, HEIGHT));
    }
}
