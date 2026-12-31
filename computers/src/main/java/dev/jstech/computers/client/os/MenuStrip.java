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
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * A window's menu bar, File, Edit, View and the rest, as the file managers of the desktops that had one drew it: the
 * titles in a row, the one under the pointer lit. A title opens its menu, read when it opens so it offers what can be
 * done right then.
 */
public final class MenuStrip {

    private final List<Menu> menus;
    /* Where each title was drawn, left and right, in the order of the menus. */
    private final List<int[]> spans = new ArrayList<>();
    /* Whether the last menu, Help, stands at the bar's right end, as a Motif bar sets it. */
    private final boolean helpRight;
    /* Whether its titles are in small letters on the window's own ground, as a later desktop's are. */
    private boolean small;
    private int top;
    private int height;

    MenuStrip(final List<Menu> menus) {
        this(menus, false);
    }

    /** A bar whose last menu stands at its right end when {@code helpRight}, as CDE's Motif bars put Help. */
    MenuStrip(final List<Menu> menus, final boolean helpRight) {
        this.menus = List.copyOf(menus);
        this.helpRight = helpRight;
    }

    /** One menu of the bar: its title, what it offers when it opens, and whether the bar shows it right now. */
    public record Menu(TextKey title, Supplier<List<ContextMenu.Item>> items, BooleanSupplier shown) {

        /** A menu the bar always shows. */
        public Menu(final TextKey title, final Supplier<List<ContextMenu.Item>> items) {
            this(title, items, () -> true);
        }
    }

    /** Writes the titles in small letters on whatever ground is there, or as the older bars had them. */
    void setSmall(final boolean value) {
        small = value;
    }

    /** Draws the titles from {@code (x, y)} in a band {@code h} tall, the one under the pointer lit. */
    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
              final int h, final int mouseX, final int mouseY) {
        spans.clear();
        top = y;
        height = h;
        if (!small) {
            g.fill(x, y, x + w, y + h, skin.windowBg());
        }
        int tx = x + (small ? 0 : 2);
        for (int i = 0; i < menus.size(); i++) {
            final Menu menu = menus.get(i);
            if (!menu.shown().getAsBoolean()) {
                // A menu the window has no use for right now takes no room; its span stays empty.
                spans.add(new int[] {tx, tx});
                continue;
            }
            final String title = GameText.resolve(menu.title());
            final int tw = (small ? Math.round(font.width(title) * Texts.SMALL) : font.width(title)) + 8;
            if (helpRight && i == menus.size() - 1) {
                tx = Math.max(tx, x + w - 2 - tw);
            }
            if (mouseX >= tx && mouseX < tx + tw && mouseY >= y && mouseY < y + h) {
                g.fill(tx, y, tx + tw, y + h, skin.listSelect());
            }
            if (small) {
                Texts.small(g, font, title, tx + 4, y + h / 2 - 3, skin.text());
            } else {
                Draw.text(g, font, title, tx + 4, y + (h - 8) / 2, skin.text());
            }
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
