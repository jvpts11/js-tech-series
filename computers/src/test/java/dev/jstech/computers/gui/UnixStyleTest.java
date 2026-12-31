/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UnixStyleTest {

    private static final int ORANGE = 0xE95420;

    @Test
    void encoded_isReadBackAsItWas() {
        final UnixStyle style = UnixStyle.DEFAULT.withTheme(UnixTheme.UBUNTU).withTone(UnixStyle.Tone.SUN)
                .withAccent(ORANGE).withIcons(UnixTheme.PLAIN).withPanel(UnixTheme.TWILIGHT)
                .withPointer(UnixTheme.OXYGEN).withWarm(true);
        assertEquals(style, UnixStyle.parse(style.encoded()));
        assertEquals(UnixStyle.DEFAULT, UnixStyle.parse(UnixStyle.DEFAULT.encoded()));
    }

    @Test
    void parse_takesWhatCannotBeReadForWhatTheSystemCameWith() {
        assertEquals(UnixStyle.DEFAULT, UnixStyle.parse(null));
        assertEquals(UnixStyle.DEFAULT, UnixStyle.parse("ubuntu;dark"));
        assertEquals(UnixStyle.DEFAULT, UnixStyle.parse("nobody's;never;zz;?;?;?"));
    }

    @Test
    void encoded_neverRunsPastItsLimit() {
        for (final UnixTheme theme : UnixTheme.values()) {
            final UnixStyle style = new UnixStyle(theme, UnixStyle.Tone.THEME, ORANGE, theme, theme, theme, true);
            assertTrue(style.encoded().length() <= UnixStyle.MOST_LETTERS, style.encoded());
        }
    }

    @Test
    void darkAt_followsTheThemeUntilATonePicksOne() {
        assertTrue(UnixStyle.DEFAULT.darkAt(12, "debian"));
        assertFalse(UnixStyle.DEFAULT.darkAt(12, "fedora"));
        assertFalse(UnixStyle.DEFAULT.withTone(UnixStyle.Tone.LIGHT).darkAt(12, "debian"));
        final UnixStyle sun = UnixStyle.DEFAULT.withTone(UnixStyle.Tone.SUN);
        assertTrue(sun.darkAt(5, "fedora"));
        assertFalse(sun.darkAt(6, "fedora"));
        assertTrue(sun.darkAt(18, "fedora"));
    }
}
