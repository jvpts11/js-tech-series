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
import dev.jstech.computers.portable.store.StoreKind;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;

/**
 * The Quince Store of the first qPhone (computers/docs/design/wireless.md): glossy blue bars, striped rows each with
 * its price on a button and an arrow to its page, the page with its green button, and black tabs along the foot.
 */
@PaletteHolder
final class QuinceStore2007 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2007",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFFB4C2D8, 0xFF8EA2C0, 0xFF7E94B8, 0xFF6A84AC, 0xFF2C3A54, 0xFF4A6696,
                    0xFFE8ECF2, 0xFFC4CCD8, 0xFF5A78A8, 0xFFF4F6F9, 0xFF4A5A78, 0xFFF1F3F7, 0xFF8A909C, 0xFF6A707C,
                    0xFF9AA8C4, 0xFF7A88A8, 0xFF5A6888, 0xFF9A9EA8, 0xFFC8CCD4, 0xFFC0C8D6, 0xFF6A7488, 0xFF7AD46A,
                    0xFF2F9A2A, 0xFF1C6A1A, 0xFF8A94A8, 0xFF2A2F38, 0xFF4A4A4C, 0xFF26262A, 0xFF0A0A0C, 0xFF7AB8FF,
                    0xFFA0A0A4, 0x30FFFFFF, 0xFF9AA0AC));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float ROW = 29;
    private static final float ICON = 22;
    private static final float FOOT = 23;
    private static final float WORDS_X = 30;
    private static final String[] ARROW = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final String[] TOP = {"....X", "..X.X", "X.X.X", "X.X.X"};
    private static final List<Tab> TABS = List.of(Tab.OWN_APPS, Tab.KINDS, Tab.TOP, Tab.SEARCH, Tab.UPDATES);
    private static final TextKey[] WORDS = {StoreWords.FEATURED, StoreWords.CATEGORIES, StoreWords.TOP,
        StoreWords.SEARCH, StoreWords.UPDATES};
    private static final String[][] MARKS = {StoreDraw.STAR, StoreDraw.TILES, TOP, MobileGlyphs.SEARCH,
        StoreDraw.DOWN};

    private QuinceStore2007() {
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
        c.rect(0, top, w, c.height() - top, k.white());
        final int tab = TABS.indexOf(at.tab());
        final String title = at.kind() != null ? StoreWords.say(at.kind().word())
                : StoreWords.say(WORDS[Math.max(0, tab)]);
        float y = glossy(c, top, title, at.kind() == null ? null : StoreWords.say(StoreWords.CATEGORIES));
        if (at.tab() == Tab.SEARCH) {
            y = search(c, f, at, y);
        } else if (at.tab() == Tab.OWN_APPS || at.tab() == Tab.UPDATES) {
            y = said(c, f, y);
        }
        if (at.tab() == Tab.KINDS && at.kind() == null) {
            kinds(c, f, y);
            return;
        }
        final List<Item> items = StoreShelf.items(f, at);
        final int rows = Math.max(1, (int) ((foot - y) / ROW));
        final int from = StoreDraw.firstRow(f, items.size(), rows);
        for (int n = from; n < items.size() && n < from + rows; n++) {
            row(c, f, items.get(n), n, y, icons);
            y += ROW;
        }
        if (items.isEmpty()) {
            StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), 8, y + 8, w - 16, k.kind(), S, StoreDraw.SMALL_STEP,
                    4);
        }
    }

    private static void row(final MobileCanvas c, final MobileFrame f, final Item item, final int n, final float y,
                            final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, y, w, ROW, n % 2 == 0 ? k.striped() : k.white());
        StoreDraw.press(c, 0, y, w, ROW, StoreDraw.page(f, item));
        icons.icon(c, item.glyph(), 4, y + 3.5F, ICON);
        final String word = StoreWords.say(switch (item.does()) {
            case GET -> StoreWords.FREE_CAPS;
            case UPDATE -> StoreWords.UPDATE_CAPS;
            case OPEN -> StoreWords.OPEN_CAPS;
            case COMING -> StoreWords.CANCEL_CAPS;
            case NEWER -> StoreWords.NEWER;
        });
        final float bw = c.width(word, T) + 7;
        final float room = w - WORDS_X - bw - 16;
        c.text(item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), WORDS_X, y + 3, k.kind(), T,
                Align.LEFT, false, room);
        c.text(item.name(), WORDS_X, y + 9, k.black(), S, Align.LEFT, true, room);
        c.text(item.does() == Does.COMING ? StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100)))
                : StoreWords.size(item.kilobytes()), WORDS_X, y + 18, k.size(), S);
        if (item.does() == Does.NEWER) {
            c.text(word, w - 12, y + 12.5F, k.kind(), T, Align.RIGHT, false);
        } else {
            final boolean pale = item.does() == Does.OPEN || item.does() == Does.COMING;
            c.rounded(w - 12 - bw, y + 10, bw, 9, 2, pale ? k.pale() : k.price(), k.priceEdge());
            c.text(word, w - 12 - bw / 2, y + 12.5F, pale ? k.priceInk() : k.white(), T, Align.CENTRE, false);
            StoreDraw.press(c, w - 14 - bw, y + 6, bw + 4, 17, StoreShelf.tap(f, item));
        }
        c.glyph(ARROW, w - 7, y + 12, k.arrow(), 1);
        c.rect(0, y + ROW - 0.5F, w, 0.5F, k.line());
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float foot = c.height() - FOOT;
        final int tab = Math.max(0, TABS.indexOf(StoreDraw.at(f).tab()));
        final float y0 = glossy(c, top, StoreWords.say(StoreWords.INFO), StoreWords.say(WORDS[tab]));
        c.rect(0, y0, w, foot - y0, k.white());
        StoreDraw.scrolled(c, f, y0, foot, y -> {
            c.gradient(0, y, w, 54, k.pale(), k.pageFoot());
            icons.icon(c, item.glyph(), 5, y + 5, 2 * ICON);
            final float room = w - 58;
            c.text(StoreWords.say(item.kind().word()), 54, y + 6, k.word(), S, Align.LEFT, false, room);
            c.text(item.name(), 54, y + 14, k.black(), S, Align.LEFT, true, room);
            c.text(StoreWords.say(StoreWords.VERSION_OF.with(item.version())), 54, y + 23, k.tabInk(), S, Align.LEFT,
                    false, room);
            button(c, f, item, 54, y + 34, room);
            float at = y + 54;
            c.rect(0, at, w, 1, k.rule());
            at = StoreDraw.para(c, item.about(), 5, at + 5, w - 10, k.ink(), S, StoreDraw.SMALL_STEP, 9) + 1;
            c.rect(5, at, w - 10, 0.5F, k.line());
            at += 3;
            final String from = item.byPlayer() ? item.maker() : StoreWords.say(StoreWords.MIRROR);
            at = fact(c, StoreWords.SIZE, StoreWords.size(item.kilobytes()), at);
            at = fact(c, StoreWords.FROM, from, at);
            at = fact(c, StoreWords.NEEDS, StoreWords.allNeeds(item.needs()), at);
            if (item.removable() && item.does() != Does.COMING) {
                at = uninstall(c, f, item, at + 2);
            }
            StoreDraw.pictures(c, item, 5, at + 4, 52, 76, 6, k.frame());
            return item.byPlayer() ? at + 4 : at + 84;
        });
    }

    /* The page's button: green to install, a bar that fills while the app comes, blue to open. */
    private static void button(final MobileCanvas c, final MobileFrame f, final Item item, final float x, final float y,
                               final float room) {
        final Colours k = COLOURS.get();
        if (item.does() == Does.NEWER) {
            c.text(StoreWords.say(StoreWords.NEWER), x, y + 3, k.word(), S, Align.LEFT, false, room);
            return;
        }
        final float w = Math.min(48, room);
        if (item.does() == Does.COMING) {
            c.rounded(x, y + 1, w, 9, 4, k.white(), k.priceEdge());
            c.rect(x + 2, y + 3, (w - 4) * item.share(), 5, k.tabOn());
            StoreDraw.press(c, x, y, w, 12, StoreShelf.tap(f, item));
            c.text(StoreWords.say(StoreWords.CANCEL), x, y + 13, k.word(), T);
            return;
        }
        final boolean opens = item.does() == Does.OPEN;
        c.rounded(x, y, w, 12, 3, opens ? k.tabOn() : k.greenFoot(), opens ? k.barEdge() : k.greenEdge());
        c.gradient(x + 1, y + 1, w - 2, 5, opens ? k.barTop() : k.greenTop(), opens ? k.barLow() : k.greenFoot());
        c.text(StoreWords.say(opens ? StoreWords.OPEN_CAPS : item.does() == Does.UPDATE ? StoreWords.UPDATE_CAPS
                : StoreWords.INSTALL_CAPS), x + w / 2, y + 3, k.white(), S, Align.CENTRE, false, w - 4);
        StoreDraw.press(c, x, y, w, 12, StoreShelf.tap(f, item));
    }

    private static float fact(final MobileCanvas c, final TextKey word, final String said, final float y) {
        final Colours k = COLOURS.get();
        c.text(StoreWords.say(word), 34, y, k.word(), S, Align.RIGHT, false, 32);
        c.text(said, 38, y, k.black(), S, Align.LEFT, false, c.width() - 42);
        return y + 8;
    }

    private static float uninstall(final MobileCanvas c, final MobileFrame f, final Item item, final float y) {
        final Colours k = COLOURS.get();
        final UUID device = StoreDraw.device(f);
        if (device == null) {
            return y;
        }
        final String word = StoreWords.say(StoreWords.UNINSTALL);
        final float w = c.width(word, S) + 10;
        c.rounded(5, y, w, 11, 2, k.pale(), k.priceEdge());
        c.text(word, 5 + w / 2, y + 2.5F, k.priceInk(), S, Align.CENTRE, false);
        c.press(5, y, w, 11, StoreShelf.uninstall(device, item));
        return y + 13;
    }

    /* The kinds of app, each a row to its own list. */
    private static void kinds(final MobileCanvas c, final MobileFrame f, final float top) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        float y = top;
        for (final StoreKind kind : StoreKind.values()) {
            if (y + 18 > c.height() - FOOT) {
                return;
            }
            c.text(StoreWords.say(kind.word()), 8, y + 5, k.black(), MobileCanvas.NORMAL, Align.LEFT, true);
            c.glyph(ARROW, w - 7, y + 6, k.arrow(), 1);
            c.rect(0, y + 17.5F, w, 0.5F, k.line());
            StoreDraw.press(c, 0, y, w, 18, StoreDraw.changes(f, session -> session.store().kind(kind)));
            y += 18;
        }
    }

    /* The bar under the title: what was last done in the store, or its two halves, New and what it says. */
    private static float said(final MobileCanvas c, final MobileFrame f, final float y) {
        final Colours k = COLOURS.get();
        final String note = StoreShelf.note(f);
        c.gradient(0, y, c.width(), 13, k.subTop(), k.subFoot());
        c.text(!note.isEmpty() ? note : StoreWords.say(f.mirror() ? StoreWords.NEW_ON_MIRROR
                : MobileTexts.MIRROR_OUT_OF_REACH), c.width() / 2.0F, y + 3.5F, k.tabInk(), S, Align.CENTRE, false,
                c.width() - 8);
        return y + 13;
    }

    private static float search(final MobileCanvas c, final MobileFrame f, final StoreState at, final float y) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.gradient(0, y, w, 16, k.subTop(), k.subFoot());
        c.rounded(4, y + 2.5F, w - 8, 11, 5, k.white(), k.priceEdge());
        c.glyph(MobileGlyphs.SEARCH, 9, y + 5.5F, k.arrow(), 1);
        final boolean empty = at.search().isEmpty();
        final float wide = c.text(empty ? StoreWords.say(StoreWords.SEARCH_THE_MIRROR) : at.search(), 18, y + 5,
                empty ? k.arrow() : k.black(), S, Align.LEFT, false, w - 28);
        if (at.focused()) {
            c.rect(18 + (empty ? 0 : wide) + 0.5F, y + 4.5F, 0.5F, 7, k.tab());
        }
        c.press(4, y, w - 8, 16, MobileTap.run(at::focus));
        return y + 16;
    }

    /* The glossy bar of a page: its title, and the way back on a button of its own. */
    private static float glossy(final MobileCanvas c, final float y, final String title, final String back) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.gradient(0, y, w, 9, k.barTop(), k.barMid());
        c.gradient(0, y + 9, w, 9, k.barLow(), k.barFoot());
        c.rect(0, y + 18, w, 1, k.barEdge());
        float left = 4;
        if (back != null) {
            final float bw = Math.min(40, c.width(back, S) + 10);
            c.rounded(3, y + 3, bw, 12, 3, k.back(), k.barEdge());
            c.text(back, 3 + bw / 2, y + 6, k.white(), S, Align.CENTRE, false, bw - 6);
            c.press(0, y, bw + 8, 18, MobileTap.BACK);
            left = bw + 6;
        }
        c.text(title, left + (w - left) / 2, y + 4.5F, k.white(), MobileCanvas.NORMAL, Align.CENTRE, true,
                w - left - 4);
        return y + 19;
    }

    private static void tabs(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final Tab on = StoreDraw.at(f).tab();
        final float w = c.width();
        final float y = c.height() - FOOT;
        c.gradient(0, y, w, 12, k.footTop(), k.footMid());
        c.rect(0, y + 12, w, FOOT - 12, k.footLow());
        final float each = w / TABS.size();
        for (int n = 0; n < TABS.size(); n++) {
            final boolean lit = TABS.get(n) == on;
            if (lit) {
                c.rounded(n * each + 1, y + 1.5F, each - 2, 20, 3, k.footLit(), null);
            }
            final String[] mark = MARKS[n];
            c.glyph(mark, (n + 0.5F) * each - MobileGlyphs.width(mark), y + 3, lit ? k.tabOn() : k.tabOff(), 2);
            c.text(StoreWords.say(WORDS[n]), (n + 0.5F) * each, y + 15.5F, lit ? k.white() : k.tabOff(), T,
                    Align.CENTRE, false, each + 3);
            StoreDraw.press(c, n * each, y, each, FOOT, StoreDraw.to(f, TABS.get(n)));
        }
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int black, int barTop, int barMid, int barLow, int barFoot, int barEdge, int back,
                           int subTop, int subFoot, int tab, int pale, int tabInk, int striped, int kind, int size,
                           int price, int priceEdge, int priceInk, int arrow, int line, int pageFoot, int word,
                           int greenTop, int greenFoot, int greenEdge, int rule, int ink, int footTop, int footMid,
                           int footLow, int tabOn, int tabOff, int footLit, int frame) {
    }
}
