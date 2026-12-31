/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.MobileArt.IconStyle;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.core.client.machine.MachineArt;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The icons of the apps made by players, drawn from the colour and the twelve by twelve drawing each comes with
 * (computers/docs/design/wireless.md), in the style of the device's system: on qOS a rounded tile of its colour with
 * the drawing in white; on Droidix a pale tile edged and drawn in its colour; on Frames Pocket the drawing alone, on a
 * square of its colour.
 */
final class OwnIcons {

    /** What the glyph of an app made by a player starts with, its package's name after it. */
    static final String MARK = "own:";

    private static final int OPAQUE = 0xFF << 24;
    private static final int WHITE = 0xFFFFFF;
    private static final int BLACK = 0x000000;
    /* An app no longer known is grey. */
    private static final int GREY = 0x8A8A90;
    /* How much lighter and darker than its colour the two ends of a tile are, and how pale Droidix's is. */
    private static final double LIGHTER = 0.16;
    private static final double DARKER = 0.2;
    private static final double PALE = 0.8;
    /* How much of an icon its drawing takes, and how round its corners are. */
    private static final float DRAWN = 0.62F;
    private static final float ROUND = 0.2F;
    private static final int HALVES = 2;

    private OwnIcons() {
    }

    /** The glyph of the app {@code id}. */
    static String glyph(final String id) {
        return MARK + id;
    }

    /** The colour of the icon of the app {@code id}, without its alpha; grey for one no longer known. */
    static int colour(final String id) {
        final AppCard card = OwnAppViews.card(id);
        return card == null ? GREY : card.colour();
    }

    /** Draws the icon {@code glyph} names in {@code style}; false when it is no player's. */
    static boolean draw(final MobileCanvas c, final IconStyle style, final String glyph, final float x, final float y,
                        final float size) {
        if (!glyph.startsWith(MARK)) {
            return false;
        }
        draw(c, style, OwnAppViews.card(glyph.substring(MARK.length())), x, y, size);
        return true;
    }

    /** Draws the icon of {@code card}, or a grey one for an app no longer known. */
    static void draw(final MobileCanvas c, final IconStyle style, @Nullable final AppCard card, final float x,
                     final float y, final float size) {
        final int colour = card == null ? GREY : card.colour();
        final List<String> drawing = card == null ? AppFacts.FIRST_ICON : card.icon();
        switch (style) {
            case DROIDIX_2009, DROIDIX_2014, DROIDIX_2019 -> {
                c.rounded(x, y, size, size, size * ROUND, OPAQUE | MachineArt.mix(colour, WHITE, PALE),
                        OPAQUE | colour);
                squares(c, drawing, x, y, size, OPAQUE | colour);
            }
            case FRAMES_POCKET -> {
                c.rect(x, y, size, size, OPAQUE | colour);
                squares(c, drawing, x, y, size, OPAQUE | WHITE);
            }
            default -> {
                tile(c, x, y, size, colour);
                squares(c, drawing, x, y, size, OPAQUE | WHITE);
            }
        }
    }

    /* A rounded tile of its colour, lighter at its top and darker at its foot. */
    private static void tile(final MobileCanvas c, final float x, final float y, final float size, final int colour) {
        c.rounded(x, y, size, size, size * ROUND, OPAQUE | MachineArt.mix(colour, BLACK, DARKER), null);
        c.clipped(x, y, size, size * 0.7F, () -> c.rounded(x, y, size, size, size * ROUND, OPAQUE | colour, null));
        c.clipped(x, y, size, size * 0.35F, () -> c.rounded(x, y, size, size, size * ROUND,
                OPAQUE | MachineArt.mix(colour, WHITE, LIGHTER), null));
    }

    /* The drawing in the middle of an icon, each square ending where the next begins whatever the icon's size. */
    private static void squares(final MobileCanvas c, final List<String> rows, final float x, final float y,
                                final float size, final int argb) {
        final float all = size * DRAWN;
        final float in = (size - all) / 2;
        for (int j = 0; j < AppFacts.ICON; j++) {
            final float top = edge(y + in, all, j);
            final float foot = edge(y + in, all, j + 1);
            for (int i = 0; i < AppFacts.ICON; i++) {
                if (rows.get(j).charAt(i) == 'X') {
                    final float left = edge(x + in, all, i);
                    c.rect(left, top, edge(x + in, all, i + 1) - left, foot - top, argb);
                }
            }
        }
    }

    /* Where the square numbered {@code n} starts, on the grid of half pixels. */
    private static float edge(final float from, final float all, final int n) {
        return (float) Math.round((from + all * n / AppFacts.ICON) * HALVES) / HALVES;
    }
}
