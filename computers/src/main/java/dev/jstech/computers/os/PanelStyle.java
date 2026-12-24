/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import org.jetbrains.annotations.ApiStatus;

/**
 * The chrome family a desktop environment draws with: where its panel sits, what its launcher menu looks
 * like, and how its windows behave. The desktop screen renders one of these; an add-on desktop environment
 * picks the closest style and brings its own skin, names and icons.
 */
@ApiStatus.Experimental
public enum PanelStyle {

    /** Bottom grey bevelled taskbar, classic side-band Start list (Frames 95). */
    FRAMES_95(false),

    /** Bottom Luna taskbar, two-column Start menu (Frames XP). */
    FRAMES_XP(false),

    /**
     * Bottom glass superbar of icons with no titles, a round orb for Start, and a two-column Start menu with a glass
     * column of places (Frames 7).
     */
    FRAMES_7(false),

    /**
     * Bottom dark taskbar with a search box and task view beside Start, a Start menu of a list and live tiles, and
     * the Action Center at the right edge (Frames 10).
     */
    FRAMES_10(false),

    /** Bottom dark centred taskbar, floating Start with search and a pinned grid (Frames 11). */
    FRAMES_11(false),

    /** Bottom dark panel with a Kickoff-style two-pane launcher (KDE Plasma). */
    KDE(true),

    /** Top bar with an Activities overview: search, workspaces, app grid and a dash (GNOME). */
    GNOME(true),

    /** Bottom panel with a favourites-rail / categories / apps menu (Cinnamon). */
    CINNAMON(true),

    /**
     * A Front Panel at the bottom centre with the four workspaces in its middle, no list of open windows at
     * all (a minimised window is an icon on its workspace), and the applications found through a manager that
     * opens like a folder (CDE).
     */
    CDE(true),

    /**
     * Quince's classic menu bar across the top, with the fruit's menu at its left and no list of what is open but the
     * application menu at its right on Quince OS 9; the disks and the Trash lie on the desktop (the Quince System and
     * Quince OS 9).
     */
    QUINCE_CLASSIC(true),

    /**
     * Quince's menu bar over a Dock at the bottom centre that holds the system's programs, what is open, and the
     * Trash at its end (Quince OS X, its Server, and quinceOS).
     */
    QUINCE_X(true),
    /**
     * A desktop a player wrote: one panel along the top or the foot, its name opening the menu of its programs, and
     * the clock, in the colours it declares (computers/docs/design/player-systems.md).
     */
    PLAYER(true),

    /**
     * Droidix on the PC, Doodle's (computers/docs/design/operating-systems.md): a shelf along the foot with the
     * launcher's ring at its left, the pinned apps in its middle and the status at its right, and the launcher, its
     * search over the grid of apps, rising from the ring.
     */
    DROIDIX(true),

    /**
     * ChromoOS, Doodle's (computers/docs/design/operating-systems.md): a shelf along the foot with the launcher at its
     * left, the pinned apps on it and the status at its right, the launcher and the quick settings rising from their
     * ends of it; its face changes with the machine's age.
     */
    CHROMO(true),

    /**
     * OpenWindows on Solarix 2, OPEN LOOK's desktop (computers/docs/design/operating-systems.md): no panel at all, the
     * Workspace menu under the right button anywhere on the backdrop, and a window put away lying as its icon along
     * the foot at the left.
     */
    OPEN_LOOK(true),

    /**
     * CTWM, the window manager NetBSD's X starts (computers/docs/design/operating-systems.md): its workspace manager's
     * four boxes at the top left, its Icon Manager listing the windows at the top right, and its menu on the root.
     */
    CTWM(true);

    /**
     * Whether the desktop stands on a system of a Unix family. Every style says so for itself, so that a
     * program which has to know (a terminal, a file dialog) asks here instead of keeping a list of its own
     * that the next desktop is missing from.
     */
    private final boolean unixLike;

    PanelStyle(final boolean unixLike) {
        this.unixLike = unixLike;
    }

    /** Whether what runs on this desktop speaks a Unix shell and sees one tree from {@code /}. */
    public boolean unixLike() {
        return this.unixLike;
    }
}
