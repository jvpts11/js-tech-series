/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.gui.layout.WifiPopupLayout.Geometry;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Look;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Part;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Row;
import java.util.List;
import org.junit.jupiter.api.Test;

class WifiPopupLayoutTest {

    @Test
    void list_isCleanForEveryLookAndCount() {
        for (final Look look : Look.values()) {
            for (int networks = 0; networks <= WifiPopupLayout.MOST_SHOWN + 2; networks++) {
                for (int opened = -1; opened < Math.min(networks, 2); opened++) {
                    for (final boolean keying : new boolean[] {false, true}) {
                        final Geometry geo = WifiPopupLayout.list(look, networks, opened, keying);
                        final String what = look + " " + networks + " opened " + opened + " keying " + keying;
                        assertTrue(geo.toGuiLayout().isClean(), () -> what + ": " + geo.toGuiLayout().overlaps()
                                + " " + geo.toGuiLayout().outOfBounds());
                    }
                }
            }
        }
    }

    @Test
    void list_neverListsMoreThanItShows() {
        for (final Look look : Look.values()) {
            assertTrue(WifiPopupLayout.list(look, 20, -1, false).rows().size() <= WifiPopupLayout.MOST_SHOWN,
                    look::name);
        }
    }

    @Test
    void list_keepsEachRowInsideItsPicker() {
        for (final Look look : Look.values()) {
            final Geometry geo = WifiPopupLayout.list(look, WifiPopupLayout.MOST_SHOWN, 0, true);
            for (final Row row : geo.rows()) {
                final Rect r = row.bounds();
                assertTrue(r.x() >= 0 && r.y() >= 0 && r.right() <= geo.width() && r.bottom() <= geo.height(),
                        () -> look + " row " + r + " outside " + geo.width() + "x" + geo.height());
            }
        }
    }

    @Test
    void list_asksThePasswordInTheRowOnlyWhereTheSystemDid() {
        for (final Look look : Look.values()) {
            // Quince OS 9's AirPort lists its networks in its Choose network pop-up, not in rows of its own.
            if (look == Look.AIRPORT_CLASSIC) {
                continue;
            }
            final Row opened = WifiPopupLayout.list(look, 3, 0, true).rows().getFirst();
            assertEquals(look.inlineKey(), opened.field().present(), look::name);
        }
    }

    @Test
    void list_opensTheRowPickedWithItsConnect() {
        for (final Look look : List.of(Look.SEVEN, Look.TEN, Look.ELEVEN, Look.KDE4, Look.PLASMA)) {
            final List<Row> rows = WifiPopupLayout.list(look, 3, 1, false).rows();
            assertTrue(rows.get(1).connect().present(), look::name);
            assertFalse(rows.get(0).connect().present(), look::name);
        }
    }

    @Test
    void dialog_isCleanWhereTheSystemAskedInADialog() {
        for (final Look look : Look.values()) {
            if (look.inlineKey()) {
                continue;
            }
            final WifiPopupLayout.Dialog d = WifiPopupLayout.dialog(look);
            assertTrue(d.toGuiLayout().isClean(), () -> look + ": " + d.toGuiLayout().overlaps());
            assertTrue(d.field().present() && d.ok().present() && d.cancel().present(), look::name);
        }
    }

    @Test
    void dialog_asksTheKeyTwiceOnlyOnXp() {
        for (final Look look : Look.values()) {
            assertEquals(look == Look.XP, WifiPopupLayout.dialog(look).confirm().present(), look::name);
        }
    }

    @Test
    void systemMenu_holdsSelectNetworkTheSwitchAndTheSettings() {
        final Geometry menu = WifiPopupLayout.systemMenu();
        for (final Part part : List.of(Part.WIFI_ROW, Part.SELECT, Part.RADIO, Part.SETTINGS)) {
            assertTrue(menu.part(part).present(), part::name);
        }
        assertTrue(menu.toGuiLayout().isClean());
    }

    @Test
    void chooserRows_dropUnderTheAirPortPopUp() {
        final Geometry airport = WifiPopupLayout.list(Look.AIRPORT_CLASSIC, 3, -1, false);
        final List<Rect> rows = WifiPopupLayout.chooserRows(airport, 3);
        assertEquals(3, rows.size());
        assertEquals(airport.part(Part.CHOOSER).bottom() + 1, rows.getFirst().y());
    }
}
