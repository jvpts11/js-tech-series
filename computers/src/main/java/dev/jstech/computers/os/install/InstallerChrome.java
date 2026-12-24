/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import org.jetbrains.annotations.ApiStatus;

/**
 * The shape a page is drawn in.
 *
 * <p>The look is the installer's, not the machine's: a text-mode installer fills the screen with text whatever
 * the computer under it, and a wizard is a grey box with buttons along the bottom on every machine that can run
 * one. One installer can change shape partway through, which is why this belongs to the page and not to the
 * system: the one that starts blue and text-only finishes behind its own graphical phase.
 */
@ApiStatus.Experimental
public enum InstallerChrome {

    /** The whole screen in text, a heading at the top and a line of keys along the bottom. */
    FULL_TEXT,

    /** A grey window over a coloured ground, its title in a tab on the top edge. */
    BOXED_TEXT,

    /** A grey dialog with a picture down one side and Back, Next and Cancel along the bottom. */
    WIZARD,

    /** A coloured ground with the steps listed down one side, and the question in a dialog over it. */
    SIDE_PANEL,

    /** A pale card, the question at the top and the buttons at the bottom right. */
    CARD,

    /** A plain ground with a small grey dialog box centred on it, its title flush in the top of its own border. */
    DIALOG_BOX,

    /**
     * A window of tinted glass over a picture, the page on white inside it, and a strip along the foot of the screen
     * naming the two phases of the whole install.
     */
    GLASS,

    /** A white window with a thin blue border over the dark, square, its buttons flat and grey. */
    METRO,

    /** The whole screen in one blue, the question large in the middle and one button under it. */
    FIRST_SETUP,

    /**
     * Quince's own: the installer is a program on the system's desktop, under the menu bar, with the disks it reads
     * and writes lying on the desktop beside it; a classic dialog on the Quince System, and an assistant listing its
     * steps down its left side on Quince OS 9 and Quince OS X.
     */
    QUINCE_DESKTOP,

    /**
     * Questions and answers at the terminal, each answer typed after its question and a default in brackets taken
     * with Enter, the screen scrolling as a terminal does (OpenBSD's, computers/docs/design/operating-systems.md).
     */
    TERMINAL,

    /**
     * A window on the desktop the live medium started, its page on white, a row of dots under it for the steps
     * and the buttons at its foot (Linux Mint's).
     */
    LIVE_DESKTOP,

    /**
     * The whole screen in two, square and pale: the system's mark and name in a band down the left, the question on
     * white at its right with its buttons at the foot (ChromoOS Flex's).
     */
    SPLIT_PAGE
}
