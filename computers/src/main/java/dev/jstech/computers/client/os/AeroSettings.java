/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * Frames 7's Control Panel: the way to where one is along the top, with a search beside it, the categories in green
 * with a link to each thing in them, and the page of one with the others down its side.
 */
@PaletteHolder
final class AeroSettings extends SettingsFace {

    /** Whether the first page has large icons rather than categories. */
    private boolean icons;

    private static final int TOP_H = 22;
    private static final int SIDE_W = 100;
    private static final int COLUMN_LEAST = 160;
    private static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    private static final String[] FORWARD = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/aero_settings",
            new Colours(0xFF1A3A7A, 0xFF1E8A3A, 0xFF1A5AB8, 0xFF2A6AB0, 0xFF9AB0C4, 0xFFFFFFFF, 0xFFF0F5FA));

    AeroSettings(final SettingsApp window) {
        super(window);
    }

    @Override
    int[] size() {
        return new int[] {392, 262};
    }

    @Override
    boolean hasHome() {
        return true;
    }

    @Override
    int partOf(final SettingsOutline.Entry entry, final SettingsSubject subject) {
        return place(entry, subject);
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final SettingsOutline.Entry open = this.window.entry();
        this.road(pen, c, x, y, w, open);
        final int top = y + TOP_H;
        final int tall = h - TOP_H;
        pen.fill(x, top, w, tall, pen.page());
        pen.outline(x, top, w, tall, pen.line());
        if (open == null) {
            this.categories(pen, c, x, top, w, tall);
            return;
        }
        final List<SettingsOutline.Part> parts = parts(open);
        final int chosen = Math.min(this.window.part(), parts.size() - 1);
        pen.fill(x + 1, top + 1, SIDE_W, tall - 2, c.beside());
        pen.fill(x + SIDE_W + 1, top + 1, 1, tall - 2, pen.line());
        this.link(pen, c, "home", SettingsTexts.CONTROL_HOME, x + 8, top + 9, SIDE_W - 12, false, this.window::home);
        int at = top + 26;
        for (int i = 0; i < parts.size(); i++) {
            final int nth = i;
            this.link(pen, c, "part." + parts.get(i).subject().serializedName(), parts.get(i).name(), x + 8, at,
                    SIDE_W - 12, i == chosen, () -> this.window.open(open, nth));
            at += 13;
        }
        at += 6;
        for (final SettingsOutline.Entry other : this.entries()) {
            if (other != open && at + 10 < top + tall) {
                this.link(pen, c, "entry." + other.id(), other.name(), x + 8, at, SIDE_W - 12, false,
                        () -> this.window.open(other, 0));
                at += 12;
            }
        }
        pen.title(pen.cut(PagePen.say(parts.get(chosen).subject().title()), w - SIDE_W - 30), x + SIDE_W + 14, top + 9,
                c.head());
        this.page(pen, x + SIDE_W + 14, top + 26, w - SIDE_W - 22, tall - 30, open.id() + "." + chosen, "",
                List.of(parts.get(chosen)), false);
    }

    /** The categories two by two, each with its links. */
    private void categories(final PagePen pen, final Colours c, final int x, final int y, final int w, final int h) {
        Texts.scaled(pen.graphics(), pen.font(), PagePen.say(SettingsTexts.ADJUST_SETTINGS), x + 14, y + 11, 1.0F,
                c.head());
        final String way = PagePen.say(this.icons ? SettingsTexts.BY_ICONS : SettingsTexts.BY_CATEGORY);
        final int wayX = x + w - 14 - pen.smallW(way);
        pen.small(way, wayX, y + 12, c.link());
        pen.smallTo(PagePen.say(SettingsTexts.VIEW_BY), wayX - 5, y + 12, pen.ink());
        pen.spot("view", wayX - 2, y + 9, pen.smallW(way) + 4, 12, () -> this.icons = !this.icons);
        final List<SettingsOutline.Entry> entries = this.entries().stream().filter(this::finds).toList();
        if (this.icons) {
            this.icons(pen, c, entries, x + 10, y + 28, w - 16, h - 32);
            return;
        }
        final int columns = w >= 2 * COLUMN_LEAST + 28 ? 2 : 1;
        final int cell = (w - 24) / columns;
        final int step = Math.min(54, Math.max(34, (h - 34) / Math.max(1, (entries.size() + columns - 1) / columns)));
        for (int i = 0; i < entries.size(); i++) {
            final SettingsOutline.Entry entry = entries.get(i);
            final int cx = x + 14 + i % columns * cell;
            final int cy = y + 30 + i / columns * step;
            if (cy + 22 > y + h) {
                break;
            }
            icon(pen, entry.icon(), cx, cy, 24);
            final int room = cell - 40;
            int line = cy;
            for (final String name : pen.lines(PagePen.say(entry.name()), room)) {
                pen.small(name, cx + 32, line, c.category());
                if (pen.over(cx + 32, line - 2, pen.smallW(name), 10)) {
                    pen.fill(cx + 32, line + 7, pen.smallW(name), 1, c.category());
                }
                pen.spot("entry." + entry.id(), cx, line - 2, 32 + pen.smallW(name), 11,
                        () -> this.window.open(entry, 0));
                line += 10;
            }
            final List<SettingsOutline.Part> parts = parts(entry);
            for (int j = 0; j < parts.size() && line + 9 <= cy + step; j++) {
                final int nth = j;
                this.link(pen, c, "part." + parts.get(j).subject().serializedName(), parts.get(j).name(), cx + 32,
                        line + 1, room, false, () -> this.window.open(entry, nth));
                line += 10;
            }
        }
    }

    /** The same entries as large icons, their names under them. */
    private void icons(final PagePen pen, final Colours c, final List<SettingsOutline.Entry> entries, final int x,
                       final int y, final int w, final int h) {
        final int cell = 86;
        final int columns = Math.max(1, w / cell);
        this.scrolling(pen, "icons", x, y, w, h, from -> {
            for (int i = 0; i < entries.size(); i++) {
                final SettingsOutline.Entry entry = entries.get(i);
                final int cx = x + i % columns * cell;
                final int cy = from + 2 + i / columns * 56;
                final boolean over = pen.over(cx, cy, cell - 4, 52);
                if (over) {
                    pen.fill(cx, cy, cell - 4, 52, c.beside());
                }
                icon(pen, entry.icon(), cx + (cell - 4) / 2.0F - 12, cy + 3, 24);
                int line = cy + 31;
                for (final String name : pen.lines(PagePen.say(entry.name()), cell - 8)) {
                    pen.smallMid(name, cx + (cell - 4) / 2, line, c.category());
                    line += 9;
                }
                pen.spot("entry." + entry.id(), cx, cy, cell - 4, 52, () -> this.window.open(entry, 0));
            }
            return from + 2 + (entries.size() + columns - 1) / columns * 56;
        });
    }

    private void link(final PagePen pen, final Colours c, final String id, final TextKey name,
                      final int x, final int y, final int room, final boolean here, final Runnable pressed) {
        final String words = pen.cut(PagePen.say(name), room);
        pen.small(words, x, y, here ? pen.ink() : c.link());
        if (!here && pen.over(x, y - 1, pen.smallW(words), 9)) {
            pen.fill(x, y + 7, pen.smallW(words), 1, c.link());
        }
        pen.spot(id, x, y - 1, pen.smallW(words) + 2, 10, pressed);
    }

    /** The way back and forth, where one is, and the search. */
    private void road(final PagePen pen, final Colours c, final int x, final int y, final int w,
                      final SettingsOutline.Entry open) {
        for (int i = 0; i < 2; i++) {
            final boolean can = i == 0 ? open != null : open == null && this.window.last() != null;
            for (int row = -6; row <= 6; row++) {
                final int half = (int) Math.sqrt(49 - row * row);
                pen.fill(x + 9 + i * 15 - half, y + 9 + row, half * 2, 1, can ? c.round() : c.roundOff());
            }
            pen.glyph(i == 0 ? BACK : FORWARD, x + 8 + i * 15, y + 7, c.sign());
        }
        pen.spot("back", x + 2, y + 2, 14, 14, this.window::home);
        pen.spot("forward", x + 17, y + 2, 14, 14, () -> {
            if (open == null && this.window.last() != null) {
                this.window.open(this.window.last(), 0);
            }
        });
        final int find = 90;
        final int wide = w - 36 - find - 6;
        pen.skin().field(pen.graphics(), x + 36, y + 2, wide, 15, false);
        final String home = PagePen.say(SettingsTexts.CONTROL_PANEL_TITLE);
        pen.glyph(FORWARD, x + 42, y + 7, pen.dim());
        pen.small(home, x + 49, y + 6, pen.ink());
        pen.spot("road.home", x + 40, y + 2, pen.smallW(home) + 12, 15, this.window::home);
        if (open != null) {
            final int next = x + 49 + pen.smallW(home) + 6;
            pen.glyph(FORWARD, next, y + 7, pen.dim());
            pen.small(pen.cut(PagePen.say(open.name()), x + 36 + wide - next - 10), next + 7, y + 6, pen.ink());
        }
        this.window.search().render(pen, x + w - find, y + 3, find);
    }

    /** A page's title, a category, a link, the round buttons lit and not and their signs, and what stands beside. */
    private record Colours(int head, int category, int link, int round, int roundOff, int sign, int beside) {
    }
}
