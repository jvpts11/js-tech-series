/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.core.client.gui.component.TypedText;
import java.util.List;

/**
 * What a browser's chrome draws round the page (computers/docs/design/internet.md): the address it shows, the page's
 * title and where it is, the padlock, its tabs, and the status line's words.
 *
 * @param address    the address field's text
 * @param line       the same as it is typed in, with its caret and what is selected of it
 * @param typing     whether the address field has the typing
 * @param title      the page's title, the window's and the tab's
 * @param phase      how far the page is
 * @param refusal    why no page came, {@link HttpRefusal#NONE} while one did
 * @param details    whether the page for why none came shows its details
 * @param host       the computer the page is from, which the error pages name
 * @param security   how safe the page is, for the padlock
 * @param canBack    whether there is a page to go back to
 * @param canForward whether there is one to go forward to
 * @param bookmarked whether the page is among the bookmarks
 * @param status     what the status line says
 * @param search     what is typed in the box of a browser that has one beside its address, for searching
 * @param searching  whether that box has the typing
 * @param tabs       what each tab is called, in their order
 * @param tab        which of them is in front
 * @param mouseX     the cursor, for what is under it, from the window's content corner
 * @param mouseY     the cursor
 * @param sites      the network's sites that answer, which the start page offers; empty anywhere else
 */
public record BrowserView(String address, TypedText line, boolean typing, String title, Phase phase,
                          HttpRefusal refusal, boolean details, String host, Security security, boolean canBack,
                          boolean canForward, boolean bookmarked, String status, TypedText search, boolean searching,
                          List<String> tabs, int tab, int mouseX, int mouseY, List<BrowserEngine.Site> sites) {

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
