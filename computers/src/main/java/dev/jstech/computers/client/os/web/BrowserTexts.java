/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;

/**
 * The words every browser shares (computers/docs/design/internet.md): its buttons' labels, its menus, what its status
 * line says, its window's title. Each browser's own pages keep their words in its chrome.
 */
@TextHolder
public final class BrowserTexts {

    /** The status line while a page is asked for. */
    public static final TextKey CONNECTING = TextKey.of("jsc.browser.connecting", "Connecting to %s...");
    /** The status line once it came. */
    public static final TextKey DONE = TextKey.of("jsc.browser.done", "Done");
    /** The window's title: the page's, then the browser's. */
    public static final TextKey WINDOW_TITLE = TextKey.of("jsc.browser.window_title", "%s - %s");
    /** A tab with no page in it. */
    public static final TextKey NEW_TAB = TextKey.of("jsc.browser.new_tab", "New Tab");
    /** Netscope's and Expedition's status line's zone. */
    public static final TextKey INTERNET = TextKey.of("jsc.browser.internet", "Internet");
    /** The address bar's label in Expedition. */
    public static final TextKey ADDRESS = TextKey.of("jsc.browser.address", "Address");
    /** The Go button. */
    public static final TextKey GO = TextKey.of("jsc.browser.go", "Go");
    /** The buttons the browsers' own pages and dialogs share. */
    public static final TextKey OK = TextKey.of("jsc.browser.ok", "OK");
    public static final TextKey CONTINUE = TextKey.of("jsc.browser.continue", "Continue");
    public static final TextKey CANCEL = TextKey.of("jsc.browser.cancel", "Cancel");
    public static final TextKey YES = TextKey.of("jsc.browser.yes", "Yes");
    public static final TextKey NO = TextKey.of("jsc.browser.no", "No");
    public static final TextKey TRY_AGAIN = TextKey.of("jsc.browser.try_again", "Try Again");
    public static final TextKey GO_BACK = TextKey.of("jsc.browser.go_back", "Go back");
    public static final TextKey DETAILS = TextKey.of("jsc.browser.details", "Details");
    public static final TextKey HIDE_DETAILS = TextKey.of("jsc.browser.hide_details", "Hide details");
    public static final TextKey ADVANCED = TextKey.of("jsc.browser.advanced", "Advanced");
    /** The search engine the modern browsers' start pages search with. */
    public static final TextKey DOODLE = TextKey.of("jsc.browser.doodle", "Doodle");
    /** Chromo's word for a page over HTTPS it was told to go on to. */
    public static final TextKey NOT_SECURE = TextKey.of("jsc.browser.not_secure", "Not secure");
    /** The menus of the browsers that have a menu bar, each a word of its own. */
    public static final TextKey MENU_FILE = TextKey.of("jsc.browser.menu.file", "File");
    public static final TextKey MENU_EDIT = TextKey.of("jsc.browser.menu.edit", "Edit");
    public static final TextKey MENU_VIEW = TextKey.of("jsc.browser.menu.view", "View");
    public static final TextKey MENU_GO = TextKey.of("jsc.browser.menu.go", "Go");
    public static final TextKey MENU_COMMUNICATOR = TextKey.of("jsc.browser.menu.communicator", "Communicator");
    public static final TextKey MENU_HELP = TextKey.of("jsc.browser.menu.help", "Help");
    public static final TextKey MENU_FAVORITES = TextKey.of("jsc.browser.menu.favorites", "Favorites");
    public static final TextKey MENU_TOOLS = TextKey.of("jsc.browser.menu.tools", "Tools");
    public static final TextKey MENU_HISTORY = TextKey.of("jsc.browser.menu.history", "History");
    public static final TextKey MENU_BOOKMARKS = TextKey.of("jsc.browser.menu.bookmarks", "Bookmarks");
    public static final TextKey MENU_OPTIONS = TextKey.of("jsc.browser.menu.options", "Options");
    public static final TextKey MENU_NAVIGATE = TextKey.of("jsc.browser.menu.navigate", "Navigate");
    public static final TextKey MENU_ANNOTATE = TextKey.of("jsc.browser.menu.annotate", "Annotate");
    public static final TextKey MENU_WINDOW = TextKey.of("jsc.browser.menu.window", "Window");

    public static final TextKey BACK = TextKey.of("jsc.browser.button.back", "Back");
    public static final TextKey FORWARD = TextKey.of("jsc.browser.button.forward", "Forward");
    public static final TextKey HOME = TextKey.of("jsc.browser.button.home", "Home");
    public static final TextKey RELOAD = TextKey.of("jsc.browser.button.reload", "Reload");
    public static final TextKey OPEN = TextKey.of("jsc.browser.button.open", "Open");
    public static final TextKey SAVE_AS = TextKey.of("jsc.browser.button.save_as", "Save As");
    public static final TextKey CLONE = TextKey.of("jsc.browser.button.clone", "Clone");
    public static final TextKey CLOSE = TextKey.of("jsc.browser.button.close", "Close");
    public static final TextKey SEARCH = TextKey.of("jsc.browser.button.search", "Search");
    public static final TextKey PRINT = TextKey.of("jsc.browser.button.print", "Print");
    public static final TextKey SECURITY = TextKey.of("jsc.browser.button.security", "Security");
    public static final TextKey STOP = TextKey.of("jsc.browser.button.stop", "Stop");
    public static final TextKey REFRESH = TextKey.of("jsc.browser.button.refresh", "Refresh");
    public static final TextKey LOCATION = TextKey.of("jsc.browser.location", "Location:");
    public static final TextKey TITLE_FIELD = TextKey.of("jsc.browser.title_field", "Title:");
    public static final TextKey URL_FIELD = TextKey.of("jsc.browser.url_field", "URL:");

    /* The layout knows each label by a name; the words drawn are the game's language's. */
    private static final Map<String, TextKey> LABELS = Map.ofEntries(Map.entry("back", BACK),
            Map.entry("forward", FORWARD), Map.entry("home", HOME), Map.entry("reload", RELOAD),
            Map.entry("open", OPEN), Map.entry("save_as", SAVE_AS), Map.entry("clone", CLONE),
            Map.entry("close", CLOSE), Map.entry("search", SEARCH), Map.entry("print", PRINT),
            Map.entry("security", SECURITY), Map.entry("stop", STOP), Map.entry("location", LOCATION));

    private BrowserTexts() {
    }

    /** A button's or a field's label by the name the layout knows it by, in the game's language. */
    public static String label(final String word) {
        final TextKey key = LABELS.get(word);
        return key == null ? word : GameText.resolve(key);
    }
}
