/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The browsers' menus (computers/docs/design/internet.md): the ones along the top of the browsers that have a menu bar,
 * the one behind the dots or the lines of the newer ones, and the one the right button opens on a page. Each entry does
 * what it says, read as the menu opens so what cannot be done right then is grey.
 */
final class BrowserMenus {

    /* The most pages of the history a menu lists. */
    private static final int MOST_BEHIND = 12;
    private static final int MOST_LETTERS = 40;

    private BrowserMenus() {
    }

    /** A menu of a browser's bar. */
    enum Title {
        FILE(BrowserTexts.MENU_FILE),
        EDIT(BrowserTexts.MENU_EDIT),
        VIEW(BrowserTexts.MENU_VIEW),
        GO(BrowserTexts.MENU_GO),
        HISTORY(BrowserTexts.MENU_HISTORY),
        COMMUNICATOR(BrowserTexts.MENU_COMMUNICATOR),
        BOOKMARKS(BrowserTexts.MENU_BOOKMARKS),
        FAVORITES(BrowserTexts.MENU_FAVORITES),
        TOOLS(BrowserTexts.MENU_TOOLS),
        HELP(BrowserTexts.MENU_HELP);

        private final TextKey words;

        Title(final TextKey words) {
            this.words = words;
        }

        TextKey words() {
            return words;
        }
    }

    /** What the menu {@code title} of {@code app}'s bar offers now. */
    static List<ContextMenu.Item> of(final BrowserApp app, final Title title) {
        return switch (title) {
            case FILE -> file(app);
            case EDIT -> edit(app);
            case VIEW -> view(app);
            case GO, HISTORY -> gone(app);
            case COMMUNICATOR -> communicator(app);
            case BOOKMARKS -> bookmarks(app, false);
            case FAVORITES -> bookmarks(app, true);
            case TOOLS -> tools(app);
            case HELP -> help(app);
        };
    }

    /** What is behind the dots or the lines at the end of a newer browser's toolbar. */
    static List<ContextMenu.Item> dots(final BrowserApp app) {
        final boolean page = app.onPage();
        return List.of(item(BrowserMenuTexts.NEW_TAB, "Ctrl+T", true, () -> app.newTab("")),
                item(BrowserMenuTexts.NEW_WINDOW, "Ctrl+N", true, () -> app.newWindow("")),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(say(BrowserMenuTexts.HISTORY), behind(app)),
                ContextMenu.Item.submenu(say(BrowserMenuTexts.BOOKMARKS), bookmarks(app, false)),
                ContextMenu.Item.separator(),
                item(BrowserMenuTexts.PRINT, "Ctrl+P", page, app::printPage),
                item(BrowserMenuTexts.SAVE_PAGE, "Ctrl+S", page, app::savePage),
                item(BrowserMenuTexts.SOURCE, "Ctrl+U", page, app::showSource),
                ContextMenu.Item.separator(),
                item(BrowserMenuTexts.HELP, "", true, app::help),
                about(app),
                ContextMenu.Item.separator(),
                item(BrowserMenuTexts.CLOSE_WINDOW, "", true, app::closeWindow));
    }

    /** What the right button opens on a page: on {@code link} when the pointer is on one, else on the page itself. */
    static List<ContextMenu.Item> onPage(final BrowserApp app, @Nullable final String link) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        if (link != null) {
            if (app.tabbed()) {
                out.add(item(BrowserMenuTexts.OPEN_LINK_TAB, "", true, () -> app.newTab(link)));
            }
            out.add(item(BrowserMenuTexts.OPEN_LINK_WINDOW, "", true, () -> app.newWindow(link)));
            out.add(item(BrowserMenuTexts.COPY_LINK, "", true, () -> app.copy(link)));
            return out;
        }
        out.addAll(travel(app));
        out.add(ContextMenu.Item.separator());
        out.add(mark(app, false));
        out.add(item(BrowserMenuTexts.COPY_ADDRESS, "", app.onPage(), () -> app.copy(app.engine().url())));
        out.add(item(BrowserMenuTexts.SAVE_PAGE, "Ctrl+S", app.onPage(), app::savePage));
        out.add(item(BrowserMenuTexts.PRINT, "Ctrl+P", app.onPage(), app::printPage));
        out.add(ContextMenu.Item.separator());
        out.add(item(BrowserMenuTexts.SOURCE, "Ctrl+U", app.onPage(), app::showSource));
        return out;
    }

    private static List<ContextMenu.Item> file(final BrowserApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        if (app.tabbed()) {
            out.add(item(BrowserMenuTexts.NEW_TAB, "Ctrl+T", true, () -> app.newTab("")));
        }
        out.add(item(BrowserMenuTexts.NEW_WINDOW, "Ctrl+N", true, () -> app.newWindow("")));
        out.add(item(BrowserMenuTexts.OPEN_LOCATION, "Ctrl+L", true, app.engine()::retypeAddress));
        out.add(ContextMenu.Item.separator());
        out.add(item(BrowserMenuTexts.SAVE_PAGE, "Ctrl+S", app.onPage(), app::savePage));
        out.add(item(BrowserMenuTexts.PRINT, "Ctrl+P", app.onPage(), app::printPage));
        out.add(ContextMenu.Item.separator());
        if (app.tabbed()) {
            out.add(item(BrowserMenuTexts.CLOSE_TAB, "Ctrl+W", true, app::closeTab));
        }
        out.add(item(BrowserMenuTexts.CLOSE_WINDOW, "", true, app::closeWindow));
        return out;
    }

    private static List<ContextMenu.Item> edit(final BrowserApp app) {
        final boolean typing = app.typedLine() != null;
        final boolean selected = typing && app.typedLine().hasSelection();
        return List.of(item(BrowserMenuTexts.CUT, "Ctrl+X", selected, app::cut),
                item(BrowserMenuTexts.COPY, "Ctrl+C", selected, app::copySelected),
                item(BrowserMenuTexts.PASTE, "Ctrl+V", typing, app::paste),
                ContextMenu.Item.separator(),
                item(BrowserMenuTexts.SELECT_ALL, "Ctrl+A", typing, () -> app.typedLine().selectAll()));
    }

    private static List<ContextMenu.Item> view(final BrowserApp app) {
        return List.of(item(BrowserTexts.RELOAD, "Ctrl+R", app.engine().phase() != BrowserView.Phase.START,
                        app.engine()::reload),
                item(BrowserTexts.STOP, "Esc", app.engine().phase() == BrowserView.Phase.LOADING, app.engine()::stop),
                ContextMenu.Item.separator(),
                item(BrowserMenuTexts.SOURCE, "Ctrl+U", app.onPage(), app::showSource),
                item(BrowserMenuTexts.SECURITY, "", true, app::security));
    }

    private static List<ContextMenu.Item> gone(final BrowserApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>(travel(app));
        out.add(item(BrowserTexts.HOME, "Alt+Home", true, () -> app.engine().go(BrowserEngine.HOME)));
        out.add(ContextMenu.Item.separator());
        out.addAll(behind(app));
        return out;
    }

    private static List<ContextMenu.Item> communicator(final BrowserApp app) {
        return List.of(item(BrowserMenuTexts.NAVIGATOR, "Ctrl+N", true, () -> app.newWindow("")),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(say(BrowserMenuTexts.BOOKMARKS), bookmarks(app, false)),
                ContextMenu.Item.submenu(say(BrowserMenuTexts.HISTORY), behind(app)),
                item(BrowserMenuTexts.SECURITY, "", true, app::security));
    }

    private static List<ContextMenu.Item> tools(final BrowserApp app) {
        return List.of(item(BrowserMenuTexts.SEARCH_WEB, "", true, () -> app.engine().search("")),
                item(BrowserMenuTexts.SOURCE, "Ctrl+U", app.onPage(), app::showSource),
                item(BrowserMenuTexts.SECURITY, "", true, app::security));
    }

    private static List<ContextMenu.Item> help(final BrowserApp app) {
        return List.of(item(BrowserMenuTexts.HELP, "F1", true, app::help), ContextMenu.Item.separator(), about(app));
    }

    private static ContextMenu.Item about(final BrowserApp app) {
        return new ContextMenu.Item(GameText.resolve(BrowserMenuTexts.ABOUT.with(app.programName())), true,
                app::about);
    }

    private static List<ContextMenu.Item> travel(final BrowserApp app) {
        return List.of(item(BrowserTexts.BACK, "Alt+Left", app.engine().canGoBack(), app.engine()::back),
                item(BrowserTexts.FORWARD, "Alt+Right", app.engine().canGoForward(), app.engine()::forward),
                item(BrowserTexts.RELOAD, "Ctrl+R", app.engine().phase() != BrowserView.Phase.START,
                        app.engine()::reload));
    }

    /* The pages gone back from, the last first; one line that says so when there is none. */
    private static List<ContextMenu.Item> behind(final BrowserApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final String url : app.engine().behind()) {
            if (!BrowserEngine.HOME.equals(url) && out.size() < MOST_BEHIND) {
                out.add(new ContextMenu.Item(shortened(url), true, () -> app.engine().go(url)));
            }
        }
        if (out.isEmpty()) {
            out.add(item(BrowserMenuTexts.NOTHING_BEHIND, "", false, () -> { }));
        }
        return out;
    }

    /* The pages kept, and under them the network's own sites, which every browser comes knowing. */
    private static List<ContextMenu.Item> bookmarks(final BrowserApp app, final boolean favorites) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(mark(app, favorites));
        out.add(ContextMenu.Item.separator());
        for (final BrowserBookmarks.Bookmark one : app.bookmarks().all()) {
            out.add(new ContextMenu.Item(shortened(one.title()), true, () -> app.engine().go(one.url())));
        }
        if (!app.bookmarks().all().isEmpty()) {
            out.add(ContextMenu.Item.separator());
        }
        for (final BrowserEngine.Site site : app.engine().sites(System.currentTimeMillis())) {
            out.add(new ContextMenu.Item(shortened(site.name()), true, () -> app.engine().go(site.url())));
        }
        return out;
    }

    private static ContextMenu.Item mark(final BrowserApp app, final boolean favorites) {
        final boolean kept = app.onPage() && app.bookmarks().has(app.engine().url());
        final TextKey words = favorites ? kept ? BrowserMenuTexts.FORGET_FAVORITE : BrowserMenuTexts.ADD_FAVORITE
                : kept ? BrowserMenuTexts.FORGET_BOOKMARK : BrowserMenuTexts.BOOKMARK;
        return item(words, "Ctrl+D", app.onPage(), app::bookmark);
    }

    private static String shortened(final String words) {
        return words.length() <= MOST_LETTERS ? words : words.substring(0, MOST_LETTERS - 3) + "...";
    }

    private static ContextMenu.Item item(final TextKey words, final String keys, final boolean can,
                                         final Runnable does) {
        return ContextMenu.Item.keyed(say(words), keys, can, does);
    }

    private static String say(final TextKey words) {
        return GameText.resolve(words);
    }
}
