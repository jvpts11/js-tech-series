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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DroidixStyleTest {

    @Test
    void parse_readsBackWhatWasKept() {
        final DroidixStyle style = DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.DUSK)
                .withLight(DroidixStyle.Light.EMBER).withNightLight(DroidixStyle.NightLight.ON).withBarHides(true)
                .withWidget(DroidixStyle.Kind.HEAT, 300, 40).withoutWidget(DroidixStyle.Kind.CRAFT);
        assertEquals(style, DroidixStyle.parse(style.encoded()));
    }

    @Test
    void parse_ofNothingIsWhatAMachineStartsWith() {
        assertEquals(DroidixStyle.DEFAULT, DroidixStyle.parse(""));
        assertEquals(DroidixStyle.DEFAULT, DroidixStyle.parse(null));
        assertEquals(DroidixStyle.DEFAULT, DroidixStyle.parse("Desert;hatch,tiles"));
    }

    @Test
    void parse_leavesOutWhatItCannotRead() {
        final DroidixStyle read = DroidixStyle.parse("light;nothing;dusk;stay;clock@10@x,network@7@9,moon@1@1");
        assertEquals(DroidixStyle.Theme.LIGHT, read.theme());
        assertEquals(DroidixStyle.Light.FIRST, read.light());
        assertEquals(List.of(new DroidixStyle.Widget(DroidixStyle.Kind.NETWORK, 7, 9)), read.widgets());
    }

    @Test
    void parse_keepsADeskWithNoWidgetsEmpty() {
        DroidixStyle bare = DroidixStyle.DEFAULT;
        for (final DroidixStyle.Kind kind : DroidixStyle.Kind.values()) {
            bare = bare.withoutWidget(kind);
        }
        assertTrue(DroidixStyle.parse(bare.encoded()).widgets().isEmpty());
    }

    @Test
    void darkAt_followsTheSunWhenAsked() {
        final DroidixStyle dusk = DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.DUSK);
        assertFalse(dusk.darkAt(12));
        assertTrue(dusk.darkAt(18));
        assertTrue(dusk.darkAt(5));
        assertTrue(DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.DARK).darkAt(12));
        assertFalse(DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.LIGHT).darkAt(23));
    }

    @Test
    void withWidget_movesTheOneThereIs() {
        final DroidixStyle moved = DroidixStyle.DEFAULT.withWidget(DroidixStyle.Kind.CLOCK, 5, 6);
        assertEquals(DroidixStyle.DEFAULT.widgets().size(), moved.widgets().size());
        assertEquals(new DroidixStyle.Widget(DroidixStyle.Kind.CLOCK, 5, 6), moved.widget(DroidixStyle.Kind.CLOCK));
        assertNull(moved.withoutWidget(DroidixStyle.Kind.CLOCK).widget(DroidixStyle.Kind.CLOCK));
    }

    @Test
    void encoded_isNeverLongerThanTheWireTakes() {
        DroidixStyle most = DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.LIGHT)
                .withLight(DroidixStyle.Light.WALLPAPER).withNightLight(DroidixStyle.NightLight.DUSK);
        for (final DroidixStyle.Kind kind : DroidixStyle.Kind.values()) {
            most = most.withWidget(kind, 99_999, 99_999);
        }
        assertTrue(most.encoded().length() <= DroidixStyle.MOST_LETTERS, most.encoded());
    }
}
