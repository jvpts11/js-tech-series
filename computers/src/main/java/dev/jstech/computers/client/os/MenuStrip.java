/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * A window's menu bar, File, Edit, View and the rest, as the file managers of the desktops that had one drew it: the
 * titles in a row, the one under the pointer lit. A title opens its menu, read when it opens so it offers what can be
 * done right then.
 */
final class MenuStrip {

    private final List<Menu> menus;
    /* Where each title was drawn, left and right, in the order of the menus. */
    private final List<int[]> spans = new ArrayList<>();
    private int top;
    private int height;

    MenuStrip(final List<Menu> menus) {
        this.menus = List.copyOf(menus);
    }

    /** One menu of the bar: its title and what it offers when it opens. */
    record Menu(TextKey title, Supplier<List<ContextMenu.Item>> items) {
    }

    /** Draws the titles from {@code (x, y)} in a band {@code h} tall, the one under the pointer lit. */
    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
              final int h, final int mouseX, final int mouseY) {
        spans.clear();
        top = y;
        height = h;
        g.fill(x, y, x + w, y + h, skin.windowBg());
        int tx = x + 2;
        for (final Menu menu : menus) {
            final String title = GameText.resolve(menu.title());
            final int tw = font.width(title) + 8;
            if (mouseX >= tx && mouseX < tx + tw && mouseY >= y && mouseY < y + h) {
                g.fill(tx, y, tx + tw, y + h, skin.listSelect());
            }
            Draw.text(g, font, title, tx + 4, y + (h - 8) / 2, skin.text());
            spans.add(new int[] {tx, tx + tw});
            tx += tw;
        }
    }

    /** The menu whose title is under the point, or null. */
    @Nullable
    Menu at(final double mx, final double my) {
        if (my < top || my >= top + height) {
            return null;
        }
        for (int i = 0; i < spans.size(); i++) {
            if (mx >= spans.get(i)[0] && mx < spans.get(i)[1]) {
                return menus.get(i);
            }
        }
        return null;
    }

    /** Whether the point is on the bar at all. */
    boolean contains(final double my) {
        return my >= top && my < top + height;
    }

    /** Where the title of {@code menu} starts, so its menu drops from under it. */
    int leftOf(final Menu menu) {
        final int index = menus.indexOf(menu);
        return index < 0 || index >= spans.size() ? 0 : spans.get(index)[0];
    }

    /** Where the bar ends, so a menu drops from under it. */
    int bottom() {
        return top + height;
    }
}
