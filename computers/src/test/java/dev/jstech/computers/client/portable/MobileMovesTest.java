/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** How a portable's pages move under a finger: pages down, and a home's pages side by side. */
class MobileMovesTest {

    private static final double REST = 5_000.0;

    @Test
    void scroll_thrown_runsOnThenStopsAtTheEnd() {
        final MobileScroll scroll = new MobileScroll();
        scroll.limit(100.0F, false);
        scroll.hold(200.0, 0.0);
        scroll.drag(180.0, 10.0);
        scroll.letGo(12.0, true);

        final float thrown = settled(scroll, 12.0);
        assertTrue(thrown > 20.0F, "it runs on past where the finger left it, to " + thrown);
        assertTrue(thrown <= 100.0F, "and never past its end");
    }

    @Test
    void scroll_pastItsEnd_springsBackWhereItsSystemDoes() {
        final MobileScroll scroll = new MobileScroll();
        scroll.limit(50.0F, true);
        scroll.hold(0.0, 0.0);
        scroll.drag(60.0, 20.0);

        assertTrue(scroll.at(20.0) < 0.0F, "pulled down past its top, it goes past it");
        scroll.letGo(200.0, true);
        assertEquals(0.0F, settled(scroll, 200.0));
    }

    @Test
    void scroll_withoutMotion_staysWhereItWasLeft() {
        final MobileScroll scroll = new MobileScroll();
        scroll.limit(100.0F, false);
        scroll.hold(50.0, 0.0);
        scroll.drag(20.0, 10.0);
        scroll.letGo(11.0, false);

        assertEquals(30.0F, scroll.at(REST));
    }

    @Test
    void scroll_wheel_goesARowANotch() {
        final MobileScroll scroll = new MobileScroll();
        scroll.limit(40.0F, true);
        scroll.turn(2);

        assertEquals(2, scroll.rows(0.0));
        scroll.turn(5);
        assertEquals(40.0F, scroll.at(1.0));
    }

    @Test
    void pager_draggedFarEnough_goesOnToTheNextPage() {
        final MobilePager pager = new MobilePager();
        pager.of(3);
        pager.hold(0.9, 0.0);
        pager.drag(0.4, 400.0);
        pager.letGo(410.0, true);

        assertEquals(1, pager.page());
        assertTrue(pager.moving(), "it is on its way there");
        assertEquals(1.0F, pager.at(REST));
    }

    @Test
    void pager_hardlyMoved_goesBack() {
        final MobilePager pager = new MobilePager();
        pager.of(3);
        pager.show(1);
        pager.hold(0.5, 0.0);
        pager.drag(0.4, 1_000.0);
        pager.letGo(1_001.0, true);

        assertEquals(1, pager.page());
        assertEquals(1.0F, pager.at(REST));
    }

    @Test
    void pager_pastTheLast_staysOnIt() {
        final MobilePager pager = new MobilePager();
        pager.of(2);
        pager.show(1);
        pager.hold(0.9, 0.0);
        pager.drag(0.1, 100.0);
        pager.letGo(101.0, true);

        assertEquals(1, pager.page());
        assertEquals(1.0F, pager.at(REST));
    }

    /* Where it comes to rest, looked at frame by frame as a screen does. */
    private static float settled(final MobileScroll scroll, final double from) {
        float at = 0.0F;
        for (double now = from; now < from + REST; now += 16.0) {
            at = scroll.at(now);
        }
        return at;
    }
}
