/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

/**
 * How big a system's welcome opens, frame and title included, a Frames' by the edition it is of: the machine opens the
 * first one by itself, and a player opens it again from the desktop, and both take the same room.
 *
 * @param width  how wide the window opens
 * @param height how tall
 */
public record WelcomeLayout(int width, int height) {

    /** The editions of tips and of a pane of doors. */
    public static final WelcomeLayout SMALL = new WelcomeLayout(250, 136);
    /** The editions of cards and of tiles, which say a sentence under each program's whole name. */
    public static final WelcomeLayout WIDE = new WelcomeLayout(304, 166);
    /** CachyOS Hello, the welcome CachyOS has of its own. */
    public static final WelcomeLayout CACHYOS = new WelcomeLayout(CachyHelloLayout.WIDTH, CachyHelloLayout.HEIGHT);

    /** Where in its family Frames 10 sits, the first edition whose welcome is of tiles or cards. */
    private static final int FIRST_WIDE_RANK = 4;

    /** The room the welcome of the edition at {@code familyRank} opens with. */
    public static WelcomeLayout of(final int familyRank) {
        return familyRank >= FIRST_WIDE_RANK ? WIDE : SMALL;
    }
}
