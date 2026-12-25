/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.os.media.EjectButton;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class IoModuleLayoutTest {

    @Test
    void of_layoutsEveryStyleWithinItsFrontAndApart() {
        for (final MainframeStyle style : MainframeStyle.values()) {
            final IoModuleLayout layout = IoModuleLayout.of(style);
            final List<FrontArea> parts = new ArrayList<>(layout.bays());
            parts.addAll(layout.ports());
            parts.add(layout.peripheral());
            for (int i = 0; i < parts.size(); i++) {
                final FrontArea part = parts.get(i);
                assertTrue(part.left() >= 0 && part.top() >= 0 && part.right() <= EjectButton.FRONT
                        && part.bottom() <= IoModuleLayout.HEIGHT && part.left() < part.right()
                        && part.top() < part.bottom(), style + " " + part);
                for (int j = i + 1; j < parts.size(); j++) {
                    assertFalse(overlap(part, parts.get(j)), style + " " + part + " " + parts.get(j));
                }
            }
        }
    }

    @Test
    void ejectButton_liesInItsBezel() {
        for (final MainframeStyle style : MainframeStyle.values()) {
            final IoModuleLayout layout = IoModuleLayout.of(style);
            for (int bay = 0; bay < layout.bays().size(); bay++) {
                final FrontArea bezel = layout.bays().get(bay);
                final EjectButton button = layout.ejectButton(bay, BayDriveSpec.Kind.CD);
                assertTrue(button.left() >= bezel.left() && button.right() <= bezel.right()
                        && button.top() >= bezel.top() && button.bottom() <= bezel.bottom(), style + " " + button);
            }
        }
    }

    @Test
    void of_givesEachStyleItsPorts() {
        assertEquals(0, IoModuleLayout.of(MainframeStyle.STARFLARE).ports().size());
        assertEquals(2, IoModuleLayout.of(MainframeStyle.HYPERDOME).ports().size());
        assertEquals(4, IoModuleLayout.of(MainframeStyle.EXA).ports().size());
    }

    private static boolean overlap(final FrontArea a, final FrontArea b) {
        return a.left() < b.right() && b.left() < a.right() && a.top() < b.bottom() && b.top() < a.bottom();
    }
}
