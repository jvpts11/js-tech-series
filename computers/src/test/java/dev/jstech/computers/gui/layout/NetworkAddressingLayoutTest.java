/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class NetworkAddressingLayoutTest {

    /* Fix address, Release and Rename at the widths a longer translation takes. */
    private static final int[] BUTTONS = {66, 50, 58};
    /* The most computers the tab is sent, and the most names a domain shows. */
    private static final int MOST_ROWS = 128;
    private static final int MOST_NAMES = 64;
    /* The most forwarding rules a gateway holds. */
    private static final int MOST_RULES = 32;
    /* The most certificates a network's book holds, and so the page lists. */
    private static final int MOST_CERTIFICATES = 64;

    @Test
    void addresses_isCleanAtTheDefaultWidthWithEveryComputerItCanSend() {
        final GuiLayout layout = NetworkAddressingLayout.addresses(page(NetworkServicesLayout.DEFAULT_CONTENT_W),
                MOST_ROWS, BUTTONS);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void addresses_isCleanAtTheNarrowestWindow() {
        final GuiLayout layout = NetworkAddressingLayout.addresses(page(NetworkServicesLayout.MIN_CONTENT_W), 2,
                BUTTONS);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void dns_isCleanWithTheFormTheBannerAndEveryName() {
        final GuiLayout layout = NetworkAddressingLayout.dns(page(NetworkServicesLayout.DEFAULT_CONTENT_W), 17, true,
                true, MOST_NAMES);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void dns_isCleanAtTheNarrowestWindowWithNothingSet() {
        final GuiLayout layout = NetworkAddressingLayout.dns(page(NetworkServicesLayout.MIN_CONTENT_W), 1, false,
                false, 0);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void ports_isCleanWithEveryRuleAndTheForm() {
        final GuiLayout layout = NetworkAddressingLayout.ports(page(NetworkServicesLayout.DEFAULT_CONTENT_W),
                MOST_RULES, true);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void ports_isCleanAtTheNarrowestWindowWithNoRule() {
        final GuiLayout layout = NetworkAddressingLayout.ports(page(NetworkServicesLayout.MIN_CONTENT_W), 0, false);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void certificates_isCleanWithEveryCertificateTheBookHolds() {
        final GuiLayout layout = NetworkAddressingLayout.certificates(page(NetworkServicesLayout.DEFAULT_CONTENT_W),
                MOST_CERTIFICATES);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void certificates_isCleanAtTheNarrowestWindowWithNoCertificate() {
        final GuiLayout layout = NetworkAddressingLayout.certificates(page(NetworkServicesLayout.MIN_CONTENT_W), 0);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void issueDialog_isClean() {
        final GuiLayout layout = NetworkAddressingLayout.issueDialog();

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void setupDialog_isClean() {
        final GuiLayout layout = NetworkAddressingLayout.setupDialog();

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void issueDialog_fitsInTheNarrowestTab() {
        assertTrue(NetworkAddressingLayout.ISSUE_W <= NetworkServicesLayout.MIN_CONTENT_W,
                "the Issue dialog is wider than the narrowest tab");
    }

    private static int page(final int contentW) {
        return contentW - NetworkAddressingLayout.PAGE_X;
    }
}
