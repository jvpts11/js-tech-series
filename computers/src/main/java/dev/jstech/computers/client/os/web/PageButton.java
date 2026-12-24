/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;

/**
 * Something to click on a page a browser draws itself, its error and start pages (computers/docs/design/internet.md):
 * Try Again, going on to a site anyway, a dialog's OK, a link of the start page.
 *
 * @param box    where it is, in the desktop's pixels
 * @param action what it does
 * @param url    where it leads, for {@link Action#OPEN}
 */
public record PageButton(BrowserLayout.Box box, Action action, String url) {

    /** A button that leads nowhere but does its action. */
    public static PageButton of(final BrowserLayout.Box box, final Action action) {
        return new PageButton(box, action, "");
    }

    /** What a page's button does. */
    public enum Action {
        /** Asks for the page again. */
        TRY_AGAIN,
        /** Goes on to a site whose certificate cannot be trusted, the page then not secure. */
        PROCEED,
        /** Goes back to the page before. */
        GO_BACK,
        /** Opens the URL it carries. */
        OPEN,
        /** Shows or hides the details of what went wrong. */
        DETAILS,
        /** Gives the typing to the address, which a start page's own search box hands it to. */
        TYPE,
        /** Goes to what is typed in the address, as a start page's own Search button does. */
        SEARCH,
        /** Closes the dialog, leaving the page as it was. */
        DISMISS
    }
}
