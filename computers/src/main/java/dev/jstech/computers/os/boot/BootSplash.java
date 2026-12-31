/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import org.jetbrains.annotations.Nullable;

/**
 * The picture a system puts up while it comes up, and the one it puts up on its way down.
 *
 * <p>Which one a system wears, not how it is drawn: the drawing is the client's business, and this is the
 * answer a machine gives when asked what its screen should look like. A system that says nothing here shows
 * its name over a bar, which is what a system with no picture of its own has always shown and what every
 * system showed before each of them was given the one it really had.
 */
public enum BootSplash implements IStableName {

    /** A name in the middle of the glass over a bar: what a system with no picture of its own gets. */
    PLAIN("plain"),

    /** The sky: a logo over the horizon with the bar running along the foot of it. */
    FRAMES_95("frames_95"),

    /** Black, the logo above the middle, and three blocks running through a trough beneath it. */
    FRAMES_XP("frames_xp"),

    /** Frames Server 2003's: XP's black and its trough, under the server's own name. */
    FRAMES_SERVER_2003("frames_server_2003"),

    /** Black, four coloured lights that sweep in and close into the waving flag, and the system's words under it. */
    FRAMES_7("frames_7"),

    /** Black, the window of four panes in blue, and a ring of dots chasing round below it. */
    FRAMES_10("frames_10"),

    /** Near black, the maker's mark in the middle, and a ring of dots turning below it. */
    FRAMES_11("frames_11"),

    /**
     * Black, Linux Mint's mark in the middle, and five dots pulsing under it
     * (computers/docs/design/operating-systems.md).
     */
    MINT("mint"),

    /**
     * The Quince System's: the Happy Quince, and its welcome box over the checked grey
     * (computers/docs/design/quince.md).
     */
    QUINCE_SYSTEM("quince_system"),

    /** Quince OS 9's: its window with the two faces, and the extensions coming in along the foot. */
    QUINCE_OS_9("quince_os_9"),

    /** Quince OS X's: its striped panel in Pulp, or its login window once it has gone flat, by the machine's era. */
    QUINCE_OS_X("quince_os_x"),

    /** Quince OS X Server's: the same, by its own name and with its own services starting. */
    QUINCE_OS_X_SERVER("quince_os_x_server"),

    /** quinceOS's: the fruit and its bar, and the login window over the softened wallpaper. */
    QUINCE_OS("quinceos"),

    /** quinceOS 30's: the same, the hour large and the account in a strip of glass. */
    QUINCE_OS_30("quinceos_30"),

    /** Droidix's on the PC: the droid over its word, a light running through the letters. */
    DROIDIX("droidix"),

    /** ChromoOS's: Doodle's round mark over its name on a plain glass, and then the sign-in over its wallpaper. */
    CHROMO("chromo"),

    /** Frames 12's: four panes lit one after another, circles going out from them, and the sign-in. */
    FRAMES_12("frames_12");

    private final String serializedName;

    BootSplash(final String serializedName) {
        this.serializedName = serializedName;
    }

    /**
     * The picture a system of that platform, at that place in its family, comes up behind.
     *
     * <p>Asked of the two things that decide it rather than of the system itself, so the answer is worked out
     * without the game being loaded and a distribution an addon brings gets the plain one without anybody
     * having to write its name down anywhere.
     *
     * @param platform    the family the system belongs to
     * @param familyRank  where it sits in that family, counting from one; zero for a family with no order
     */
    public static BootSplash of(@Nullable final Platform platform, final int familyRank) {
        if (platform != Platform.FRAMES) {
            return PLAIN;
        }
        return switch (familyRank) {
            case 1 -> FRAMES_95;
            case 2 -> FRAMES_XP;
            case 3 -> FRAMES_7;
            case 4 -> FRAMES_10;
            case 5 -> FRAMES_11;
            case 6 -> FRAMES_12;
            default -> PLAIN;
        };
    }

    /** The splash with that name, or the plain one for a name nothing answers to. */
    public static BootSplash byName(final String name) {
        final BootSplash found = StableNames.of(BootSplash.class).find(name);
        return found == null ? PLAIN : found;
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }

    /**
     * Whether this picture stands for the whole wait, the desktop's own loading screen included: Linux Mint's, whose
     * mark stays up until Cinnamon is there.
     */
    public boolean coversDesktop() {
        return this == MINT;
    }
}
