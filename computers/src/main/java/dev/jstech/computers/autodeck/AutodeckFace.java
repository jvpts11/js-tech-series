/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

/**
 * The faces AutodeckCAD wears in a window, one for each era's system, as its real counterpart changed over the years:
 * AutodeckCAD 2002 with its menus and toolbars on Frames XP, AutodeckCAD 2010's light ribbon on Frames 7, the dark
 * ribbon on Frames 10, Frames 11's flat one with its floating command line, and the Exa's on Frames 12, a rail of tools
 * round a glass volume with Assist beside it. The Vintage's is the DOS screen with its side menu, not a window.
 */
public enum AutodeckFace {
    LEGACY("frames_xp"),
    TRANSITION("frames_7"),
    STANDARD("frames_10"),
    ADVANCED("frames_11"),
    EXA("frames_12");

    private final String look;

    AutodeckFace(final String look) {
        this.look = look;
    }

    /** The desktop look its pictures are drawn for: the system it was made for, whichever desktop it opens on. */
    public String look() {
        return this.look;
    }

    /** The face the program wears on the desktop {@code desktop} (its id's path), the Frames 10 ribbon by default. */
    public static AutodeckFace of(final String desktop) {
        return switch (desktop) {
            case "frames_95", "frames_xp" -> LEGACY;
            case "frames_7" -> TRANSITION;
            case "frames_11" -> ADVANCED;
            case "frames_12" -> EXA;
            default -> STANDARD;
        };
    }

    /** Whether it wears the ribbon (2010 on). */
    public boolean ribbon() {
        return this == TRANSITION || this == STANDARD || this == ADVANCED;
    }

    /** Whether its ribbon and panels are light, as 2010's were. */
    public boolean light() {
        return this == LEGACY || this == TRANSITION;
    }
}
