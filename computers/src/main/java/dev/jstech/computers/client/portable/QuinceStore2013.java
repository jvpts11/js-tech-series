/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.client.portable.StoreShelf.Does;
import dev.jstech.computers.client.portable.StoreShelf.Item;
import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;

/**
 * The Quince Store of 2013 (computers/docs/design/wireless.md): flat, white and blue. A list of apps under its search,
 * an app found by the search as a card with its pictures, and its page in three parts: its pictures, what it needs,
 * and what is new in it.
 */
@PaletteHolder
final class QuinceStore2013 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2013",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF8A8A90, 0xFF007AFF, 0xFFF0F0F4, 0xFFE4E4EA, 0xFFF8F8FA, 0xFFC4C6CC,
                    0xFFD0D0D6, 0xFFD8DCE4, 0xFF3A3A40));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float ICON = 22;
    private static final float ROW = 27;
    private static final float FOOT = 20;
    private static final float CARD = 134;
    private static final List<Tab> TABS = List.of(Tab.OWN_APPS, Tab.GAMES, Tab.PLAYERS, Tab.UPDATES, Tab.SEARCH);
    private static final TextKey[] WORDS = {StoreWords.TODAY, StoreWords.GAMES, StoreWords.APPS, StoreWords.UPDATES,
        StoreWords.SEARCH};
    private static final String[][] MARKS = {StoreDraw.STAR, StoreDraw.PAD, StoreDraw.TILES, StoreDraw.DOWN,
        MobileGlyphs.SEARCH};
    private static final TextKey[] PARTS = {StoreWords.DETAILS, StoreWords.NEEDS, StoreWords.MORE};

    private QuinceStore2013() {
    }

    /** Draws the store under its status bar, from {@code top}. */
    static void paint(final MobileCanvas c, final MobileFrame f, final float top, final HomeGrid.IPainter icons) {
        final Item open = StoreDraw.open(f);
        if (open == null) {
            list(c, f, top, icons);
        } else {
            page(c, f, open, top, icons);
        }
        tabs(c, f);
    }

    private static void list(final MobileCanvas c, final MobileFrame f, final float top,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        final float foot = c.height() - FOOT;
        final boolean searching = at.tab() == Tab.SEARCH || !at.search().isEmpty();
        search(c, at, top);
        final List<Item> items = StoreShelf.items(f, at);
        float y = top + 16;
        final String note = StoreShelf.note(f);
        final String said = !note.isEmpty() ? note : !f.mirror() ? StoreWords.say(MobileTexts.MIRROR_OUT_OF_REACH)
                : searching ? StoreWords.say(StoreWords.FOUND.of(items.size()))
                : StoreWords.say(WORDS[Math.max(0, TABS.indexOf(at.tab()))]);
        c.text(said, w / 2, y + 1.5F, k.soft(), T, Align.CENTRE, false, w - 8);
        y += 9;
        if (searching && !at.search().isEmpty() && !items.isEmpty()) {
            cards(c, f, items, y, foot, icons);
            return;
        }
        final int rows = Math.max(1, (int) ((foot - y) / ROW));
        final int from = StoreDraw.firstRow(f, items.size(), rows);
        for (int n = from; n < items.size() && n < from + rows; n++) {
            row(c, f, items.get(n), y, icons);
            y += ROW;
        }
        if (items.isEmpty()) {
            StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), 8, y + 6, w - 16, k.soft(), S, StoreDraw.SMALL_STEP,
                    4);
        }
    }

    private static void row(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                            final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        StoreDraw.press(c, 0, y, w, ROW, StoreDraw.page(f, item));
        icons.icon(c, item.glyph(), 5, y + 2, ICON);
        final float bw = button(c, f, item, w - 5, y + 8, true);
        final float room = w - 36 - bw;
        c.text(item.name(), 31, y + 4, k.black(), S, Align.LEFT, true, room);
        c.text(item.does() == Does.UPDATE && !item.news().isEmpty() ? item.news()
                : item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), 31, y + 13, k.soft(), S,
                Align.LEFT, false, room);
        c.rect(31, y + ROW - 1, w - 31, 0.5F, k.line());
    }

    /* What a search found, a card each: its name, its button and its pictures. */
    private static void cards(final MobileCanvas c, final MobileFrame f, final List<Item> items, final float top,
                              final float foot, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, top, w, foot - top, k.ground());
        StoreDraw.scrolled(c, f, top, foot, from -> {
            float y = from + 3;
            for (final Item item : items) {
                final boolean shows = !item.byPlayer();
                final float h = shows ? CARD : 40;
                c.rect(4, y, w - 8, h - 4, k.white());
                StoreDraw.press(c, 4, y, w - 8, h - 4, StoreDraw.page(f, item));
                icons.icon(c, item.glyph(), 8, y + 4, ICON);
                c.text(item.name(), 34, y + 5, k.black(), S, Align.LEFT, true, w - 44);
                c.text(item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), 34, y + 14, k.soft(), S,
                        Align.LEFT, false, w - 76);
                button(c, f, item, w - 8, y + 18, true);
                if (shows) {
                    final float py = y + 32;
                    c.clipped(4, py, w - 8, h - 38, () -> StoreDraw.pictures(c, item, 8, py, 52, h - 40, 4, k.frame()));
                }
                y += h;
            }
            return y;
        });
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        final float foot = c.height() - FOOT;
        c.rect(0, top, w, 14, k.bar());
        c.rect(0, top + 14, w, 0.5F, k.line());
        c.glyph(MobileGlyphs.BACK, 4, top + 4.5F, k.blue(), 1);
        final String back = StoreWords.say(WORDS[Math.max(0, TABS.indexOf(at.tab()))]);
        c.text(back, 10, top + 4, k.blue(), S);
        c.press(0, top, 20 + c.width(back, S), 14, MobileTap.BACK);
        StoreDraw.scrolled(c, f, top + 14.5F, foot, from -> {
            final float y = from + 4;
            icons.icon(c, item.glyph(), 5, y, 2 * ICON);
            final float room = w - 58;
            c.text(item.name(), 54, y + 2, k.black(), S, Align.LEFT, true, room);
            c.text(item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), 54, y + 11, k.soft(), S,
                    Align.LEFT, false, room);
            c.text(StoreWords.say(StoreWords.VERSION_OF.with(item.version())), 54, y + 19, k.soft(), S, Align.LEFT,
                    false, room);
            if (item.does() == Does.COMING) {
                StoreDraw.ring(c, 61, y + 37, item.share(), k.track(), k.blue());
                StoreDraw.press(c, 52, y + 28, 18, 18, StoreShelf.tap(f, item));
                c.text(StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100))), 72, y + 34, k.soft(),
                        S);
            } else {
                button(c, f, item, 54, y + 31, false);
            }
            final float ty = y + 49;
            final float each = (w - 12) / PARTS.length;
            c.rounded(6, ty, w - 12, 10, 2, k.white(), k.blue());
            for (int n = 0; n < PARTS.length; n++) {
                final int part = n;
                final boolean on = at.part() == n;
                if (on) {
                    c.rect(6 + n * each, ty, each, 10, k.blue());
                }
                c.text(StoreWords.say(PARTS[n]), 6 + (n + 0.5F) * each, ty + 2, on ? k.white() : k.blue(), S,
                        Align.CENTRE, false, each - 2);
                c.press(6 + n * each, ty - 1, each, 12, MobileTap.run(() -> at.part(part)));
            }
            return part(c, f, item, at.part(), ty + 14);
        });
    }

    /* The part of the page chosen, from {@code y}; returns where it ends. */
    private static float part(final MobileCanvas c, final MobileFrame f, final Item item, final int part,
                              final float y) {
        final Colours k = COLOURS.get();
        final float room = c.width() - 12;
        float at = y;
        switch (part) {
            case 0 -> {
                if (!item.byPlayer()) {
                    StoreDraw.pictures(c, item, 6, at, 46, 78, 4, k.frame());
                    at += 82;
                }
                at = StoreDraw.para(c, item.about(), 6, at, room, k.ink(), S, StoreDraw.SMALL_STEP, 9);
            }
            case 1 -> {
                at = fact(c, StoreWords.NEEDS, StoreWords.allNeeds(item.needs()), at);
                at = fact(c, StoreWords.SIZE, StoreWords.size(item.kilobytes()), at);
                at = fact(c, StoreWords.FROM, item.byPlayer() ? item.maker() : StoreWords.say(StoreWords.MIRROR), at);
            }
            default -> {
                c.text(StoreWords.say(StoreWords.WHATS_NEW), 6, at, k.black(), S, Align.LEFT, true);
                at = StoreDraw.para(c, item.byPlayer() ? StoreWords.say(StoreWords.SAYS.with(item.maker(),
                        item.about())) : item.news().isEmpty() ? StoreWords.say(StoreWords.FIRST_VERSION) : item.news(),
                        6, at + 9, room, k.ink(), S, StoreDraw.SMALL_STEP, 6) + 3;
                c.text(StoreWords.say(StoreWords.ON_PHONES.of(item.phones())), 6, at, k.soft(), S);
                at += 11;
                final UUID device = StoreDraw.device(f);
                if (item.removable() && item.does() != Does.COMING && device != null) {
                    final String word = StoreWords.say(StoreWords.UNINSTALL);
                    c.text(word, 6, at, k.blue(), S);
                    c.press(2, at - 2, c.width(word, S) + 8, 12, StoreShelf.uninstall(device, item));
                    at += 12;
                }
            }
        }
        return at + 4;
    }

    private static float fact(final MobileCanvas c, final TextKey word, final String said, final float y) {
        final Colours k = COLOURS.get();
        c.text(StoreWords.say(word), 6, y, k.soft(), S);
        final float x = 12 + c.width(StoreWords.say(word), S);
        c.text(said, c.width() - 6, y, k.black(), S, Align.RIGHT, false, c.width() - 6 - x);
        c.rect(6, y + 9, c.width() - 6, 0.5F, k.line());
        return y + 13;
    }

    /*
     * An app's button, a thin blue frame round its word; its right edge at {@code x} when {@code right}, else its
     * left. How wide it is.
     */
    private static float button(final MobileCanvas c, final MobileFrame f, final Item item, final float x,
                                final float y, final boolean right) {
        final Colours k = COLOURS.get();
        if (item.does() == Does.COMING) {
            StoreDraw.ring(c, right ? x - 8 : x + 8, y + 5, item.share(), k.track(), k.blue());
            StoreDraw.press(c, right ? x - 17 : x - 1, y - 4, 18, 18, StoreShelf.tap(f, item));
            return 17;
        }
        final String word = StoreWords.say(switch (item.does()) {
            case UPDATE -> StoreWords.UPDATE_CAPS;
            case OPEN -> StoreWords.OPEN_CAPS;
            case NEWER -> StoreWords.NEWER;
            default -> StoreWords.GET;
        });
        if (item.does() == Does.NEWER) {
            c.text(word, x, y + 3, k.soft(), T, right ? Align.RIGHT : Align.LEFT, false);
            return c.width(word, T) + 2;
        }
        final float w = Math.max(24, c.width(word, S) + 8);
        final float left = right ? x - w : x;
        c.rounded(left, y, w, 10, 2, k.white(), k.blue());
        c.text(word, left + w / 2, y + 2, k.blue(), S, Align.CENTRE, false);
        StoreDraw.press(c, left - 2, y - 3, w + 4, 16, StoreShelf.tap(f, item));
        return w;
    }

    private static void search(final MobileCanvas c, final StoreState at, final float y) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, y, w, 15, k.field());
        final String cancel = at.focused() ? StoreWords.say(StoreWords.CANCEL) : "";
        final float side = cancel.isEmpty() ? 0 : c.width(cancel, S) + 5;
        c.rounded(4, y + 2, w - 8 - side, 11, 3, k.white(), null);
        final boolean empty = at.search().isEmpty();
        final float wide = c.text(empty && !at.focused() ? StoreWords.say(StoreWords.SEARCH_THE_MIRROR) : at.search(),
                9, y + 4.5F, empty ? k.soft() : k.black(), S, Align.LEFT, false, w - 20 - side);
        if (at.focused()) {
            c.rect(9 + (empty ? 0 : wide) + 0.5F, y + 4, 0.5F, 7, k.blue());
            c.text(cancel, w - 3, y + 4.5F, k.blue(), S, Align.RIGHT, false);
            c.press(w - side - 4, y, side + 4, 15, MobileTap.run(at::leaveSearch));
        }
        c.press(4, y, w - 8 - side, 15, MobileTap.run(at::focus));
    }

    private static void tabs(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        flat(c, f, c.height() - FOOT, TABS, WORDS, MARKS, new int[] {k.bar(), k.line(), k.blue(), k.soft()});
    }

    /**
     * The flat tabs along the foot from {@code y}, as the qOS has had them since 2013: {@code inks} is their ground,
     * the line over them, the one chosen and the others.
     */
    static void flat(final MobileCanvas c, final MobileFrame f, final float y, final List<Tab> tabs,
                     final TextKey[] words, final String[][] marks, final int[] inks) {
        final float w = c.width();
        final Tab on = StoreDraw.at(f).tab();
        c.rect(0, y, w, c.height() - y, inks[0]);
        c.rect(0, y, w, 0.5F, inks[1]);
        final float each = w / tabs.size();
        for (int n = 0; n < tabs.size(); n++) {
            final int ink = tabs.get(n) == on ? inks[2] : inks[3];
            c.glyph(marks[n], (n + 0.5F) * each - MobileGlyphs.width(marks[n]) / 2.0F, y + 3.5F, ink, 1);
            c.text(StoreWords.say(words[n]), (n + 0.5F) * each, y + 11.5F, ink, T, Align.CENTRE, false, each - 1);
            StoreDraw.press(c, n * each, y, each, 20, StoreDraw.to(f, tabs.get(n)));
        }
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int black, int soft, int blue, int field, int ground, int bar, int line,
                           int frame, int track, int ink) {
    }
}
