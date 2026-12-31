/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * The menus over the Control Panel of the Frames that had them: File and Edit as every folder's, View with what the
 * face can show, and in Frames XP Favorites with the player's folders and Tools with the programs of the trade.
 */
final class SettingsMenus {

    static final int HEIGHT = PageMenus.HEIGHT;

    private SettingsMenus() {
    }

    /** Frames 95's, over its folder of icons. */
    static List<MenuStrip.Menu> ninetyFive(final SettingsApp window, final boolean told, final Runnable tell) {
        return List.of(file(window), edit(), new MenuStrip.Menu(FilesTexts.MENU_VIEW, () -> List.of(
                marked(SettingsTexts.STATUS_BAR, told, tell), ContextMenu.Item.separator(),
                item(FilesTexts.REFRESH, window.machine()::ask))), help());
    }

    /** Frames XP's, over its categories or its icons. */
    static List<MenuStrip.Menu> xp(final SettingsApp window, final boolean classic, final Runnable turn) {
        return List.of(file(window), edit(), new MenuStrip.Menu(FilesTexts.MENU_VIEW, () -> List.of(
                item(classic ? SettingsTexts.CATEGORY_VIEW : SettingsTexts.CLASSIC_VIEW, turn),
                ContextMenu.Item.separator(), item(FilesTexts.REFRESH, window.machine()::ask))),
                new MenuStrip.Menu(FilesTexts.MENU_FAVORITES, () -> List.of(
                        item(ExplorerHome.MY_COMPUTER, () -> DesktopScreen.requestOpen("jsc:files")),
                        item(FilesTexts.MY_DOCUMENTS, SettingsMenus::documents))),
                new MenuStrip.Menu(FilesTexts.MENU_TOOLS, () -> List.of(
                        item(SystemPropertiesApp.OPEN_DEVICES, () -> DesktopScreen.requestOpen("jsc:device_manager")),
                        item(SystemPropertiesApp.OPEN_BACKUPS,
                                () -> DesktopScreen.requestOpen("jsc:backup_console")))), help());
    }

    /** Draws a bar of menus in small letters; a title drops its menu under it. */
    static void draw(final PagePen pen, final SettingsHands hands, final int x, final int y, final int w,
                     final List<MenuStrip.Menu> menus) {
        pen.fill(x, y, w, HEIGHT, pen.skin().windowBg());
        PageMenus.draw(pen, hands.list(), x, y, w, HEIGHT, menus, false);
    }

    private static MenuStrip.Menu file(final SettingsApp window) {
        return new MenuStrip.Menu(FilesTexts.MENU_FILE, () -> List.of(
                new ContextMenu.Item(PagePen.say(SettingsTexts.OPEN), window.last() != null,
                        () -> window.open(window.last(), 0)),
                ContextMenu.Item.separator(), item(FilesTexts.CLOSE, window::shut)));
    }

    /** What a folder's Edit has, none of it for a folder of settings: they are nobody's to cut or to paste. */
    private static MenuStrip.Menu edit() {
        return new MenuStrip.Menu(FilesTexts.MENU_EDIT, () -> List.of(off(SettingsTexts.UNDO),
                ContextMenu.Item.separator(), off(FilesTexts.CUT), off(FilesTexts.COPY), off(FilesTexts.PASTE)));
    }

    private static MenuStrip.Menu help() {
        return new MenuStrip.Menu(FilesTexts.MENU_HELP, () -> List.of(
                item(SettingsTexts.HELP, () -> DesktopScreen.requestOpen("jsc:help")),
                item(FilesTexts.ABOUT_SYSTEM, () -> DesktopScreen.requestOpen("jsc:system_properties"))));
    }

    private static void documents() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().openFolder(desktop.homeDir());
        }
    }

    private static ContextMenu.Item item(final TextKey name, final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), true, does);
    }

    private static ContextMenu.Item off(final TextKey name) {
        return new ContextMenu.Item(PagePen.say(name), false, () -> { });
    }

    private static ContextMenu.Item marked(final TextKey name, final boolean on, final Runnable does) {
        return ContextMenu.Item.ticked(PagePen.say(name), "", on, true, does);
    }
}
