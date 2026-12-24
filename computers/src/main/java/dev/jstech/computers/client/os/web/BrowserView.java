/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.internet.HttpRefusal;

/**
 * What a browser's chrome draws from (computers/docs/design/internet.md): the address as typed or as the page came,
 * the page's title, how far the page is, why none came, how safe it is, and the window's own state for the browsers
 * that draw their frame.
 *
 * @param address        the address field's text
 * @param typing         whether the address field has the typing
 * @param title          the page's title, the window's and the tab's
 * @param phase          how far the page is
 * @param refusal        why no page came, {@link HttpRefusal#NONE} while one did
 * @param details        whether the page for why none came shows its details
 * @param host           the computer the page is from, which the error pages name
 * @param security       how safe the page is, for the padlock
 * @param canBack        whether there is a page to go back to
 * @param canForward     whether there is one to go forward to
 * @param status         what the status line says
 * @param focused        whether the window is the one in front
 * @param pressedControl which of the window's buttons is held down, for a browser that draws its frame
 * @param mouseX         the cursor, for what is under it
 * @param mouseY         the cursor
 */
public record BrowserView(String address, boolean typing, String title, Phase phase, HttpRefusal refusal,
                          boolean details, String host, Security security, boolean canBack, boolean canForward,
                          String status, boolean focused, int pressedControl, int mouseX, int mouseY) {

    /** How far a page is. */
    public enum Phase {
        /** The browser's own start page. */
        START,
        /** Asked for, not come yet. */
        LOADING,
        /** Come. */
        PAGE,
        /** None came: the browser draws its own page for why. */
        REFUSED
    }

    /** How safe a page is, for the padlock. */
    public enum Security {
        /** Plain HTTP. */
        PLAIN,
        /** HTTPS from a server this computer trusts: the padlock. */
        SECURE,
        /** HTTPS the player went on to anyway: "Not secure". */
        NOT_SECURE
    }
}
