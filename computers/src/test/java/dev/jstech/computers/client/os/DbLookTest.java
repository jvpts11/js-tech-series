/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.ColorContrast;
import java.util.List;
import org.junit.jupiter.api.Test;

class DbLookTest {

    private static final double READS = 4.5;
    private static final double SEEN = 2.0;

    @Test
    void words_readOnEveryGroundTheyAreWrittenOn() {
        for (final DbLook.Colours c : both()) {
            reads(c.ink(), c.page());
            reads(c.ink(), c.side());
            reads(c.ink(), c.strip());
            reads(c.dim(), c.page());
            reads(c.dim(), c.side());
            reads(c.dim(), c.strip());
            reads(c.onAccent(), c.accent());
            reads(c.onPick(), c.pick());
            reads(c.noteInk(), c.note());
            reads(c.bad(), c.page());
        }
    }

    @Test
    void signs_standOutOfTheTree() {
        for (final DbLook.Colours c : both()) {
            for (final int sign : List.of(c.database(), c.engine(), c.folder(), c.table(), c.column(), c.view(),
                    c.procedure(), c.job(), c.role(), c.good(), c.warn(), c.pull())) {
                assertTrue(ColorContrast.ratio(sign, c.side()) >= SEEN, Integer.toHexString(sign));
            }
        }
    }

    private static List<DbLook.Colours> both() {
        return List.of(DbLook.NEXTGRE.declared(), DbLook.YOURIQL.declared());
    }

    private static void reads(final int ink, final int ground) {
        assertTrue(ColorContrast.ratio(ink, ground) >= READS, Integer.toHexString(ink) + " on "
                + Integer.toHexString(ground) + ": " + ColorContrast.ratio(ink, ground));
    }
}
