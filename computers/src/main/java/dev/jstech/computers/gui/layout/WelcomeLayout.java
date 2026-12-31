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

    /** The edition of tips. */
    public static final WelcomeLayout SMALL = new WelcomeLayout(250, 136);
    /** The editions of a pane of doors, which write the computer's parts out beside it, a processor's whole name in. */
    public static final WelcomeLayout PANED = new WelcomeLayout(330, 142);
    /** The editions of cards and of tiles, which say a sentence under each program's whole name. */
    public static final WelcomeLayout WIDE = new WelcomeLayout(304, 166);
    /** Frames 12's, whose four cards say a line each beside the program's picture. */
    public static final WelcomeLayout TWELVE = new WelcomeLayout(292, 118);
    /** Manage Your Server, which Frames Server 2003 opens on, and the tasks Server 2008 does. */
    public static final WelcomeLayout SERVER_2003 = new WelcomeLayout(424, 292);
    public static final WelcomeLayout SERVER_2008 = new WelcomeLayout(432, 290);
    /** CachyOS Hello, the welcome CachyOS has of its own. */
    public static final WelcomeLayout CACHYOS = new WelcomeLayout(CachyHelloLayout.WIDTH, CachyHelloLayout.HEIGHT);

    /** Where in its family Frames XP sits, the first edition whose welcome has a pane. */
    private static final int FIRST_PANED_RANK = 2;
    /** Where in its family Frames 10 sits, the first edition whose welcome is of tiles or cards. */
    private static final int FIRST_WIDE_RANK = 4;
    /** And where Frames 12 does, whose cards are lower. */
    private static final int TWELVE_RANK = 6;

    /** The room the welcome of the edition at {@code familyRank} opens with. */
    public static WelcomeLayout of(final int familyRank) {
        return familyRank >= TWELVE_RANK ? TWELVE : familyRank >= FIRST_WIDE_RANK ? WIDE
                : familyRank >= FIRST_PANED_RANK ? PANED : SMALL;
    }
}
