/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.writing.RichText;
import dev.jstech.computers.writing.TextStyle;

/** The notes the manuals' pictures and the tests show an editor with. */
final class EditorExamples {

    private static final String PLAN = "Quarry, Day 128\n\nNorth shaft goes down to y 14.\nRails first, then the lamps.\n\n"
            + "  64 rails       41 made\n  16 powered     done\n  32 torches     in the chest\n\n"
            + "Ask Kai about the second cart.\nTrain to Old Iron at 12:10.\n";
    private static final String HERE = "/home/dev/Documents/";
    /** Where the rails stand on it, which a picture of the search has found. */
    static final int FROM = PLAN.indexOf("rails       41");
    static final int TO = FROM + "rails".length();
    private static final int HEAD = PLAN.indexOf('\n');

    private EditorExamples() {
    }

    /** Opens the notes, and in an editor of several pages a few more beside them. */
    static void fill(final EditorPages pages, final boolean rich, final boolean single) {
        if (rich) {
            pages.example(HERE + "plan.rtf", PLAN, RichText.of(PLAN, TextStyle.PLAIN).styled(0, HEAD,
                    one -> one.withBold(true).withSize(24).withColour(EditorFace.letterColours().getFirst())));
            return;
        }
        pages.example(HERE + "plan.txt", PLAN, null);
        // What was written since it was opened, and of that what was saved, for the marks beside the lines.
        pages.exampleWas(PLAN.replace("41 made", "12 made").replace("     done", "     not yet"),
                PLAN.replace("41 made", "12 made"));
        if (!single) {
            pages.example(HERE + "to buy.txt", "coal\nredstone\n", null);
            pages.example(HERE + "rails.sgs", "class Rails\n", null);
            pages.switchTo(0);
        }
    }
}
