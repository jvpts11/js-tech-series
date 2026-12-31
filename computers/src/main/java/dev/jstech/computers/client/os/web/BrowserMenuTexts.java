/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the browsers' menus offer, and what they answer (computers/docs/design/internet.md). */
@TextHolder
public final class BrowserMenuTexts {

    static final TextKey NEW_TAB = TextKey.of("jsc.browser.item.new_tab", "New Tab");
    static final TextKey NEW_WINDOW = TextKey.of("jsc.browser.item.new_window", "New Window");
    static final TextKey OPEN_LOCATION = TextKey.of("jsc.browser.item.open_location", "Open Location...");
    static final TextKey SAVE_PAGE = TextKey.of("jsc.browser.item.save_page", "Save Page As...");
    static final TextKey PRINT = TextKey.of("jsc.browser.item.print", "Print...");
    static final TextKey CLOSE_TAB = TextKey.of("jsc.browser.item.close_tab", "Close Tab");
    static final TextKey CLOSE_WINDOW = TextKey.of("jsc.browser.item.close_window", "Close Window");
    static final TextKey CUT = TextKey.of("jsc.browser.item.cut", "Cut");
    static final TextKey COPY = TextKey.of("jsc.browser.item.copy", "Copy");
    static final TextKey PASTE = TextKey.of("jsc.browser.item.paste", "Paste");
    static final TextKey SELECT_ALL = TextKey.of("jsc.browser.item.select_all", "Select All");
    static final TextKey SOURCE = TextKey.of("jsc.browser.item.source", "Page Source");
    static final TextKey SECURITY = TextKey.of("jsc.browser.item.security", "Security of This Page");
    static final TextKey BOOKMARK = TextKey.of("jsc.browser.item.bookmark", "Bookmark This Page");
    static final TextKey FORGET_BOOKMARK = TextKey.of("jsc.browser.item.forget_bookmark", "Remove This Bookmark");
    static final TextKey ADD_FAVORITE = TextKey.of("jsc.browser.item.add_favorite", "Add to Favorites");
    static final TextKey FORGET_FAVORITE = TextKey.of("jsc.browser.item.forget_favorite",
            "Remove from Favorites");
    static final TextKey SEARCH_WEB = TextKey.of("jsc.browser.item.search_web", "Search the Web");
    static final TextKey NAVIGATOR = TextKey.of("jsc.browser.item.navigator", "Navigator");
    static final TextKey HISTORY = TextKey.of("jsc.browser.item.history", "History");
    static final TextKey BOOKMARKS = TextKey.of("jsc.browser.item.bookmarks", "Bookmarks");
    static final TextKey NOTHING_BEHIND = TextKey.of("jsc.browser.item.nothing_behind", "No page seen yet");
    static final TextKey OPEN_LINK_TAB = TextKey.of("jsc.browser.item.open_link_tab", "Open Link in New Tab");
    static final TextKey OPEN_LINK_WINDOW = TextKey.of("jsc.browser.item.open_link_window",
            "Open Link in New Window");
    static final TextKey COPY_LINK = TextKey.of("jsc.browser.item.copy_link", "Copy Link");
    static final TextKey COPY_ADDRESS = TextKey.of("jsc.browser.item.copy_address", "Copy Address");
    static final TextKey HELP = TextKey.of("jsc.browser.item.help", "Help");
    static final TextKey ABOUT = TextKey.of("jsc.browser.item.about", "About %s");

    static final TextKey SECURE = TextKey.of("jsc.browser.security.secure",
            "The connection to %s is encrypted, and an authority this computer trusts issued its certificate.");
    static final TextKey UNTRUSTED = TextKey.of("jsc.browser.security.untrusted",
            "The connection to %s is encrypted, but its certificate cannot be trusted: it may be somebody else.");
    static final TextKey PLAIN = TextKey.of("jsc.browser.security.plain",
            "The connection to %s is not encrypted: what is sent there can be read on the way.");
    static final TextKey NO_PAGE = TextKey.of("jsc.browser.security.no_page", "No page is open.");

    static final TextKey HTML = TextKey.of("jsc.browser.save.html", "Web page");
    static final TextKey SAVE_TITLE = TextKey.of("jsc.browser.save.title", "Save Page As");
    static final TextKey TOO_LONG = TextKey.of("jsc.browser.save.too_long",
            "The page is too long for one file: %s letters, and a file holds %s.");

    private BrowserMenuTexts() {
    }
}
