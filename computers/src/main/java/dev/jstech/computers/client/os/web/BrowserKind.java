/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.internet.web.WebLook;
import java.util.Set;

/**
 * The browsers of the eras (computers/docs/design/internet.md), each its program, and the look it is drawn in on the
 * desktop it runs on: Fireferret as Firefox 3 on the desktops of its time and as today's on GNOME, KDE and Cinnamon;
 * Safaro gone to glass on quinceOS 30; Ledge with Autopilot on Frames 12.
 */
public enum BrowserKind {
    MOSAIK("mosaik"),
    NETSCOPE("netscope"),
    EXPEDITION("internet_expedition"),
    FIREFERRET("fireferret"),
    CHROMO("chromo"),
    SAFARO("safaro"),
    LEDGE("ledge");

    private final String program;

    private static final Set<String> MODERN_LINUX = Set.of("kde_plasma", "cinnamon");

    BrowserKind(final String program) {
        this.program = program;
    }

    /** The program's id. */
    public String program() {
        return program;
    }

    /** Whether it speaks HTTPS: Mosaik, of the Vintage, came before it and knows no such protocol. */
    public boolean speaksHttps() {
        return this != MOSAIK;
    }

    /** How much of a page's own look it knows: no colour in Mosaik, no style until Fireferret. */
    public WebLook knows() {
        return switch (this) {
            case MOSAIK -> WebLook.WORDS;
            case NETSCOPE, EXPEDITION -> WebLook.COLOURS;
            case FIREFERRET, CHROMO, SAFARO, LEDGE -> WebLook.STYLES;
        };
    }

    /** The look it is drawn in on a desktop whose pictures are {@code iconSet}'s. */
    public BrowserLayout.Look look(final String iconSet) {
        return switch (this) {
            case MOSAIK -> BrowserLayout.Look.MOSAIK;
            case NETSCOPE -> BrowserLayout.Look.NETSCOPE;
            case EXPEDITION -> BrowserLayout.Look.EXPEDITION;
            case FIREFERRET -> "gnome".equals(iconSet) ? BrowserLayout.Look.FIREFERRET_GNOME
                    : MODERN_LINUX.contains(iconSet) ? BrowserLayout.Look.FIREFERRET
                    : BrowserLayout.Look.FIREFERRET_CLASSIC;
            case CHROMO -> BrowserLayout.Look.CHROMO;
            case SAFARO -> "quinceos_30".equals(iconSet) ? BrowserLayout.Look.SAFARO_GLASS
                    : BrowserLayout.Look.SAFARO;
            case LEDGE -> "frames_12".equals(iconSet) ? BrowserLayout.Look.LEDGE_AUTOPILOT : BrowserLayout.Look.LEDGE;
        };
    }
}
