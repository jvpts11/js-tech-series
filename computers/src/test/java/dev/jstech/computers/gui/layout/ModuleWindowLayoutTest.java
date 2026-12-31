/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.List;
import org.junit.jupiter.api.Test;

final class ModuleWindowLayoutTest {

    /* The game's screen at its smallest, where a window has to fit whole. */
    private static final int LEAST_SCREEN_H = 270;

    @Test
    void layout_isCleanForEveryKind() {
        for (final MainframeModuleKind kind : MainframeModuleKind.values()) {
            final GuiLayout layout = ModuleWindowLayout.layout(kind);
            assertEquals(List.of(), layout.overlaps(), kind + " overlaps");
            assertEquals(List.of(), layout.outOfBounds(), kind + " goes out of its window");
            assertTrue(layout.height() <= LEAST_SCREEN_H, kind + " is " + layout.height() + " tall");
        }
    }

    @Test
    void parts_seatsEveryPlaceTheModuleHas() {
        for (final MainframeModuleKind kind : MainframeModuleKind.values()) {
            if (kind.places() > 0) {
                assertEquals(kind.places(), ModuleWindowLayout.parts(kind).size(), kind.path());
            }
        }
        assertEquals(6, ModuleWindowLayout.parts(MainframeModuleKind.IO).size(), "two bays and four ports");
    }

    @Test
    void placeX_standsEitherSideOfTheMainframeWithinTheRow() {
        for (int place = 1; place <= 5; place++) {
            final int left = ModuleWindowLayout.placeX(true, place);
            final int right = ModuleWindowLayout.placeX(false, place);
            assertTrue(left >= ModuleWindowLayout.ROW_X, "place " + place + " on the left");
            assertTrue(right + ModuleWindowLayout.PLACE_W <= ModuleWindowLayout.ROW_X + ModuleWindowLayout.ROW_W,
                    "place " + place + " on the right");
        }
    }
}
