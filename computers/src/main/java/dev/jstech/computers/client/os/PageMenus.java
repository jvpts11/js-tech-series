/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import java.util.List;

/** A bar of menus drawn in small letters over a program's pages; a title drops its menu under it. */
final class PageMenus {

    static final int HEIGHT = 13;
    private static final int AIR = 8;

    private PageMenus() {
    }

    /**
     * Draws the bar. The title whose menu is down stays lit, and with one down the pointer opens the next by going to
     * its title, as every bar of menus does.
     *
     * @param list      the menu that drops, which the window draws over the rest
     * @param helpRight whether the last stands at the bar's right end, as a Motif bar sets its Help
     * @return where the titles end
     */
    static int draw(final PagePen pen, final ContextMenu list, final int x, final int y, final int w, final int h,
                    final List<MenuStrip.Menu> menus, final boolean helpRight) {
        final int[] left = new int[menus.size()];
        final int[] wide = new int[menus.size()];
        int at = x + 2;
        int down = -1;
        for (int i = 0; i < menus.size(); i++) {
            wide[i] = pen.smallW(PagePen.say(menus.get(i).title())) + AIR;
            if (helpRight && i == menus.size() - 1) {
                at = Math.max(at, x + w - 2 - wide[i]);
            }
            left[i] = at;
            at += wide[i];
            final int[] from = pen.inWindow(left[i], y + h);
            if (list.isOpen() && list.x() == from[0] && list.y() == from[1]) {
                down = i;
            }
        }
        for (int i = 0; i < menus.size(); i++) {
            final MenuStrip.Menu menu = menus.get(i);
            final int[] from = pen.inWindow(left[i], y + h);
            final boolean over = pen.over(left[i], y, wide[i], h);
            if (over && down >= 0 && down != i) {
                drop(list, menu.items().get(), from[0], from[1]);
                down = i;
            }
            final boolean lit = down < 0 ? over : down == i;
            if (lit) {
                pen.fill(left[i], y, wide[i], h, pen.skin().listSelect());
            }
            pen.small(PagePen.say(menu.title()), left[i] + AIR / 2, y + (h - 6) / 2,
                    lit ? pen.skin().listRowText(true) : pen.ink());
            pen.spot("menu." + i, left[i], y, wide[i], h, () -> drop(list, menu.items().get(), from[0], from[1]));
        }
        return at;
    }

    /** Drops a menu at a point of the window, kept inside the desktop. */
    static void drop(final ContextMenu list, final List<ContextMenu.Item> items, final int x, final int y) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            list.open(items, x, y, 0, 0, desktop.view().width(), desktop.view().height());
        }
    }
}
