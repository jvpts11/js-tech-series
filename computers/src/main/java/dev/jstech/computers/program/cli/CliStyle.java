/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import org.jetbrains.annotations.ApiStatus;

/**
 * The visual weight of a console line. The shell and commands tag every line with one of these; the client maps them to the terminal palette, so the pure-logic side never mentions a colour value. A line travels with its style's id.
 */
@ApiStatus.Experimental
public enum CliStyle implements IStableId {
    PLAIN(0),
    PROMPT(1),
    OK(2),
    ERROR(3),
    WARN(4),
    INFO(5),
    DIM(6),
    ACCENT(7),
    HEADER(8),
    /*
     * The terminal's extended palette: brand-tinted colors a program can paint with, the way a real terminal
     * exposes its 16-color set. screenfetch keys each distribution's logo to one of these.
     */
    ORANGE(9),
    MAGENTA(10),
    BLUE(11),
    CYAN(12),
    PURPLE(13),
    /*
     * The terminal's bold: the same white, brighter. It is what a real tool uses for the words it wants read
     * first, a heading over a list of packages or the question it has stopped to ask.
     */
    BRIGHT(14),
    /* One more of the extended palette: a brand red, which is not the red an error is written in. */
    RED(15),
    /*
     * The last two of a terminal's eight colours, which a logo drawn in all of them needs: the green and the
     * yellow panes of a flag are not the green of success nor the amber of a warning.
     */
    GREEN(16),
    YELLOW(17),
    /*
     * Words on a ground of their own, as a tool shows a change: a line put in a file, one taken out of it, a name set
     * as a label in the terminal's own light, and the same label in the green of success.
     */
    ADDED(18),
    REMOVED(19),
    TAG(20),
    TAG_OK(21);

    private static final StableIds<CliStyle> IDS = StableIds.of(CliStyle.class);

    private final int id;

    CliStyle(final int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }

    /** The style that declares {@code id}; an id no style declares reads as {@link #PLAIN}. */
    public static CliStyle byId(final int id) {
        return IDS.byId(id, PLAIN);
    }
}
