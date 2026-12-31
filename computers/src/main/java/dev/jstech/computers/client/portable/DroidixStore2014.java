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
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;

/**
 * The Droidix Store of 2014 (computers/docs/design/wireless.md): paper on paper under a green bar, its apps on cards,
 * and an app's page under a cover in the app's own colour, its facts in three discs.
 */
@PaletteHolder
final class DroidixStore2014 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2014",
            new Colours(0xFFFFFFFF, 0xFFE8EAEC, 0xFF517C2C, 0xFF689F38, 0xFF5A6266, 0xFF8A9094, 0xFFDCEBC8, 0xFF30343A,
                    0x30000000, 0x40000000, 0xFF212121, 0xFF757575, 0xFFDCDCDC, 0xFF43A047, 0xFF1E88E5, 0xFFFB8C00,
                    0xFF424242));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;
    private static final float ICON = 20;
    private static final float CARD_H = 58;
    private static final float COVER = 62;
    private static final int OPAQUE = 0xFF << 24;
    private static final String[] MENU = {"XXXXXXX", ".......", "XXXXXXX", ".......", "XXXXXXX"};
    private static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};
    private static final List<Tab> TABS = List.of(Tab.OWN_APPS, Tab.TOP, Tab.PLAYERS);
    private static final TextKey[] WORDS = {StoreWords.HOME, StoreWords.CHARTS, StoreWords.PLAYERS};

    private DroidixStore2014() {
    }

    /** Draws the store under its status bar, from {@code top}; {@code bar} draws the bar again over a cover. */
    static void paint(final MobileCanvas c, final MobileFrame f, final float top, final IAppKit kit,
                      final HomeGrid.IPainter icons, final Runnable bar) {
        final Colours k = COLOURS.get();
        final Item open = StoreDraw.open(f);
        if (open == null) {
            c.rect(0, 0, c.width(), top, k.barDark());
            bar.run();
            front(c, f, top, icons);
            return;
        }
        page(c, f, open, top, icons);
        bar.run();
        StoreSheets.paint(c, f, open, kit, icons, false, false);
    }

    private static void front(final MobileCanvas c, final MobileFrame f, final float top,
                              final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        c.rect(0, top, w, c.height() - top, k.ground());
        c.rect(0, top, w, 33, k.green());
        c.rect(4, top + 3, w - 8, 14, k.white());
        c.glyph(MENU, 8, top + 7.5F, k.icon(), 1);
        final boolean empty = at.search().isEmpty();
        final float wide = c.text(empty && !at.focused() ? StoreWords.say(StoreWords.SEARCH_THE_STORE) : at.search(),
                21, top + 7, empty ? k.hint() : k.ink(), S, Align.LEFT, false, w - 30);
        if (at.focused()) {
            c.rect(21 + (empty ? 0 : wide) + 0.5F, top + 6, 0.5F, 7, k.green());
        }
        c.press(4, top + 3, w - 8, 14, MobileTap.run(at::focus));
        final float each = w / TABS.size();
        for (int n = 0; n < TABS.size(); n++) {
            final boolean on = at.tab() == TABS.get(n) && empty;
            c.text(StoreWords.say(WORDS[n]), (n + 0.5F) * each, top + 23.5F, on ? k.white() : k.tab(), S, Align.CENTRE,
                    false, each - 4);
            if (on) {
                c.rect(n * each, top + 31, each, 2, k.white());
            }
            StoreDraw.press(c, n * each, top + 18, each, 15, StoreDraw.to(f, TABS.get(n)));
        }
        StoreDraw.scrolled(c, f, top + 33, c.height(), from -> {
            float y = from + 6;
            final String note = StoreShelf.note(f);
            if (!note.isEmpty() || !f.mirror()) {
                y = StoreDraw.para(c, note.isEmpty() ? StoreWords.say(MobileTexts.MIRROR_OUT_OF_REACH) : note, 5, y,
                        w - 10, k.barDark(), S, StoreDraw.SMALL_STEP, 3) + 3;
            }
            final List<Item> items = StoreShelf.items(f, at);
            if (items.isEmpty()) {
                return StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), 5, y, w - 10, k.hint(), S,
                        StoreDraw.SMALL_STEP, 4);
            }
            if (at.tab() != Tab.OWN_APPS || !empty) {
                return cards(c, f, items, y, icons);
            }
            y = head(c, f, StoreWords.FOR_YOUR_NETWORK, y, Tab.TOP);
            y = cards(c, f, items, y, icons);
            final List<Item> made = StoreShelf.all(f).stream().filter(Item::byPlayer).toList();
            if (!made.isEmpty()) {
                y = head(c, f, StoreWords.NEW_FROM_PLAYERS, y + 2, Tab.PLAYERS);
                y = cards(c, f, made.subList(0, Math.min(3, made.size())), y, icons);
            }
            return y;
        });
    }

    /* A heading of the front page, and the way to all of its kind. */
    private static float head(final MobileCanvas c, final MobileFrame f, final TextKey words, final float y,
                              final Tab all) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final String more = StoreWords.say(StoreWords.MORE_CAPS);
        final float mw = Math.max(23, c.width(more, T) + 8);
        c.text(StoreWords.say(words), 5, y + 1, k.ink(), S, Align.LEFT, true, w - mw - 14);
        c.rect(w - mw - 4, y - 1.5F, mw, 11, k.green());
        c.text(more, w - 4 - mw / 2, y + 1.5F, k.white(), T, Align.CENTRE, false);
        StoreDraw.press(c, w - mw - 6, y - 3, mw + 6, 14, StoreDraw.to(f, all));
        return y + 12;
    }

    /* The apps on cards, as many to a row as the glass has room for. */
    private static float cards(final MobileCanvas c, final MobileFrame f, final List<Item> items, final float top,
                               final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final int across = Math.max(3, (int) (w / 46));
        final float cw = (w - 4 - across * 4) / across;
        for (int n = 0; n < items.size(); n++) {
            final Item item = items.get(n);
            final float x = 4 + n % across * (cw + 4);
            final float y = top + (float) (n / across) * (CARD_H + 4);
            c.rect(x + 0.5F, y + 1, cw, CARD_H, k.shadow());
            c.rect(x, y, cw, CARD_H, k.white());
            icons.icon(c, item.glyph(), x + (cw - 1.5F * ICON) / 2, y + 3, 1.5F * ICON);
            c.text(item.label(), x + 2, y + 36, k.ink(), S, Align.LEFT, false, cw - 3);
            c.text(item.byPlayer() ? item.maker() : StoreWords.why(item), x + 2, y + 43.5F, k.hint(), T, Align.LEFT,
                    false, cw - 3);
            if (item.does() == Does.COMING) {
                c.rect(x + 2, y + 53, cw - 4, 2, k.line());
                c.rect(x + 2, y + 53, (cw - 4) * item.share(), 2, k.green());
            } else {
                c.text(StoreWords.say(switch (item.does()) {
                    case OPEN -> StoreWords.INSTALLED;
                    case UPDATE -> StoreWords.UPDATE_CAPS;
                    case NEWER -> StoreWords.NEWER;
                    default -> StoreWords.FREE_CAPS;
                }), x + cw - 2, y + 51, item.does() == Does.NEWER ? k.hint() : k.green(), T, Align.RIGHT, false,
                        cw - 4);
            }
            StoreDraw.press(c, x, y, cw, CARD_H, StoreDraw.page(f, item));
        }
        return top + (float) ((items.size() + across - 1) / across) * (CARD_H + 4) + 2;
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, 0, w, c.height(), k.white());
        StoreDraw.scrolled(c, f, 0, c.height(), from -> {
            cover(c, item, from, icons);
            c.rect(4, from + COVER - 7, w - 8, 14, k.white());
            c.rect(4, from + COVER - 7.5F, w - 8, 0.5F, k.edge());
            float y = from + COVER - 2;
            c.text(item.name(), 9, y, k.title(), N, Align.LEFT, true, w - 18);
            c.text(item.byPlayer() ? StoreWords.say(StoreWords.BY.with(item.maker()))
                    : StoreWords.say(item.kind().word()), 9, y + 11, k.green(), S, Align.LEFT, false, w - 18);
            get(c, f, item, y + 20);
            y += 38;
            c.rect(9, y, w - 18, 0.5F, k.line());
            disc(c, w / 6, y + 13, k.size(), StoreWords.size(item.kilobytes()), StoreWords.SIZE);
            disc(c, w / 2, y + 13, k.needs(), StoreWords.needs(item), StoreWords.NEEDS);
            disc(c, w * 5 / 6, y + 13, k.from(), item.byPlayer() ? Integer.toString(item.phones())
                    : StoreWords.say(StoreWords.MIRROR), item.byPlayer() ? StoreWords.PHONES : StoreWords.FROM);
            c.rect(9, y + 33, w - 18, 0.5F, k.line());
            y = StoreDraw.para(c, item.about(), 9, y + 36, w - 18, k.words(), S, 7.4F, 8) + 2;
            if (!item.byPlayer()) {
                StoreDraw.pictures(c, item, 9, y, 46, 74, 5, k.line());
                y += 78;
            }
            if (!item.news().isEmpty()) {
                c.text(StoreWords.say(StoreWords.WHATS_NEW), 9, y, k.title(), S, Align.LEFT, true);
                y = StoreDraw.para(c, item.news(), 9, y + 9, w - 18, k.words(), S, 7.4F, 4) + 2;
            }
            if (item.byPlayer()) {
                y = StoreDraw.para(c, StoreWords.say(StoreWords.NOT_CHECKED), 9, y, w - 18, k.soft(), T,
                        StoreDraw.TINY_STEP, 4) + 2;
            }
            return y + 4;
        });
        c.glyph(StoreDraw.ARROW, 5, top + 5, k.white(), 1);
        c.press(0, top, 24, 16, MobileTap.BACK);
    }

    /* The cover: the app's own colour as a wall of blocks, its icon large before it. */
    private static void cover(final MobileCanvas c, final Item item, final float y, final HomeGrid.IPainter icons) {
        final int colour = item.app() == null ? OPAQUE | OwnIcons.colour(item.id()) : MobileArt.colour(item.app());
        final int dark = OPAQUE | MachineArt.mix(colour, 0, 0.34);
        final double[] shades = {0.0, 0.06, -0.07, 0.0, 0.1, -0.04, 0.03};
        for (int i = 0; i * 10 < c.width(); i++) {
            for (int j = 0; j * 9 < COVER; j++) {
                final double shade = shades[(i * 5 + j * 3 + i * j) % shades.length];
                c.rect(i * 10, y + j * 9, 10, Math.min(9, COVER - j * 9), OPAQUE | MachineArt.mix(dark,
                        shade < 0 ? 0 : 0xFFFFFF, Math.abs(shade)));
            }
        }
        icons.icon(c, item.glyph(), c.width() / 2.0F - 22, y + 9, 44);
    }

    private static void get(final MobileCanvas c, final MobileFrame f, final Item item, final float y) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (item.does() == Does.COMING) {
            c.rect(9, y + 6, w - 32, 2, k.line());
            c.rect(9, y + 6, (w - 32) * item.share(), 2, k.green());
            c.text(StoreWords.say(StoreWords.SO_FAR.with(StoreWords.size(item.coming().got()),
                    StoreWords.size(item.kilobytes()))), 9, y + 11, k.soft(), T);
            c.glyph(CROSS, w - 17, y + 4.5F, k.soft(), 1);
            StoreDraw.press(c, w - 22, y, 16, 15, StoreShelf.tap(f, item));
            return;
        }
        final String word = StoreWords.say(switch (item.does()) {
            case UPDATE -> StoreWords.UPDATE_CAPS;
            case OPEN -> StoreWords.OPEN_CAPS;
            case NEWER -> StoreWords.NEWER;
            default -> StoreWords.INSTALL_CAPS;
        });
        final float bw = Math.max(36, c.width(word, S) + 8);
        final UUID device = StoreDraw.device(f);
        float room = w - bw - 22;
        if (item.removable() && device != null) {
            final String off = StoreWords.say(StoreWords.UNINSTALL);
            c.text(off, 9, y + 4, k.green(), S, Align.LEFT, false, room);
            c.press(5, y, Math.min(room, c.width(off, S)) + 8, 13, StoreShelf.uninstall(device, item));
            room = 0;
        }
        if (room > 0) {
            c.text(StoreWords.say(StoreWords.VERSION_OF.with(item.version())), 9, y + 4, k.soft(), S, Align.LEFT, false,
                    room);
        }
        if (item.does() == Does.NEWER) {
            c.text(word, w - 9, y + 4, k.soft(), S, Align.RIGHT, false);
            return;
        }
        c.rect(w - 9 - bw, y, bw, 13, k.green());
        c.text(word, w - 9 - bw / 2, y + 3.5F, k.white(), S, Align.CENTRE, false);
        StoreDraw.press(c, w - 9 - bw, y, bw, 13, StoreShelf.tap(f, item));
    }

    private static void disc(final MobileCanvas c, final float cx, final float cy, final int argb, final String fact,
                             final TextKey word) {
        final Colours k = COLOURS.get();
        c.disc(cx, cy, 9.5F, argb);
        c.text(fact, cx, cy - 2.4F, k.white(), T, Align.CENTRE, false, 17);
        c.text(StoreWords.say(word), cx, cy + 12, k.soft(), T, Align.CENTRE, false);
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int ground, int barDark, int green, int icon, int hint, int tab, int ink,
                           int shadow, int edge, int title, int soft, int line, int size, int needs, int from,
                           int words) {
    }
}
