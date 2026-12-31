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
import dev.jstech.computers.client.portable.StoreState.Sheet;
import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The Quince Store of 2017 (computers/docs/design/wireless.md): Today with its app of the day on a card and what suits
 * the network under it, an app's page with its facts and its pictures, the updates each with what is new in it, and
 * the sheet that says what fills a device with no room left.
 */
@PaletteHolder
final class QuinceStore2017 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2017",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF8E8E93, 0xFF007AFF, 0xFFEEF0F5, 0xFFD8D8DE, 0xFFF8F8FA, 0xFFC4C6CC,
                    0xFFFFB04A, 0xFFD8480A, 0xFFFFE0A8, 0xFFFFF0D8, 0x00A03404, 0xFFA03404, 0xFF6A6A70, 0xFF30343A,
                    0xFFD8DCE4, 0x78000000, 0xFFF6F6FA, 0xFF5A5A60, 0xFFE0E0E6, 0xFFFF9500, 0xFF34C759, 0xFFAF52DE,
                    0xFF4A4A50));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;
    private static final float LARGE = 3.0F;
    private static final float ICON = 22;
    private static final float ROW = 27;
    private static final float FOOT = 26;
    private static final float CARD_H = 106;
    private static final float SIDE = 8;
    private static final List<Tab> TABS = List.of(Tab.OWN_APPS, Tab.GAMES, Tab.PLAYERS, Tab.UPDATES, Tab.SEARCH);
    private static final TextKey[] WORDS = {StoreWords.TODAY, StoreWords.GAMES, StoreWords.APPS, StoreWords.UPDATES,
        StoreWords.SEARCH};
    private static final String[][] MARKS = {StoreDraw.STAR, StoreDraw.PAD, StoreDraw.TILES, StoreDraw.DOWN,
        MobileGlyphs.SEARCH};

    private QuinceStore2017() {
    }

    /** Draws the store under its status bar, from {@code top}. */
    static void paint(final MobileCanvas c, final MobileFrame f, final float top, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final Item open = StoreDraw.open(f);
        final float foot = c.height() - FOOT;
        if (open != null) {
            page(c, f, open, top, foot, icons);
        } else {
            StoreDraw.scrolled(c, f, top, foot, from -> switch (at.tab()) {
                case OWN_APPS -> today(c, f, from, icons);
                case UPDATES -> updates(c, f, from, icons);
                default -> list(c, f, at, from, icons);
            });
        }
        QuinceStore2013.flat(c, f, foot, TABS, WORDS, MARKS, new int[] {k.bar(), k.barLine(), k.blue(), k.soft()});
        c.rounded(c.width() / 2.0F - 18, c.height() - 4, 36, 2, 1, k.black(), null);
        if (open != null && at.sheet() == Sheet.NO_ROOM) {
            noRoom(c, f, open);
        }
    }

    private static float today(final MobileCanvas c, final MobileFrame f, final float from,
                               final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.text(StoreWords.say(StoreWords.DAY.with(f.day())), SIDE, from + 2, k.soft(), T);
        c.text(StoreWords.say(StoreWords.TODAY), SIDE, from + 8, k.black(), LARGE, Align.LEFT, true);
        float y = from + 26;
        final List<Item> items = StoreShelf.items(f, StoreDraw.at(f));
        final Item card = ofTheDay(items, f.day());
        if (card != null) {
            card(c, f, card, y, icons);
            y += CARD_H + 6;
        }
        final String note = StoreShelf.note(f);
        if (!note.isEmpty() || !f.mirror()) {
            y = StoreDraw.para(c, note.isEmpty() ? StoreWords.say(MobileTexts.MIRROR_OUT_OF_REACH) : note, SIDE, y,
                    w - 2 * SIDE, k.blue(), S, StoreDraw.SMALL_STEP, 3) + 3;
        }
        c.text(StoreWords.say(StoreWords.FOR_YOUR_NETWORK), SIDE, y, k.black(), N, Align.LEFT, true, w - 2 * SIDE);
        y += 12;
        for (final Item item : items) {
            if (item != card) {
                y = row(c, f, item, y, icons);
            }
        }
        return y;
    }

    /* The app the card of the day is for: one not here yet, another each day; any when all of them are. */
    private static Item ofTheDay(final List<Item> items, final long day) {
        final List<Item> choices = new ArrayList<>(items.stream().filter(item -> item.does() == Does.GET).toList());
        if (choices.isEmpty()) {
            choices.addAll(items.stream().filter(item -> item.does() != Does.NEWER).toList());
        }
        return choices.isEmpty() ? null : choices.get((int) Math.floorMod(day, (long) choices.size()));
    }

    private static void card(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width() - 12;
        c.rounded(6, y, w, CARD_H, 8, k.cardFoot(), null);
        // The gradient inside the card's round corners, a band at a time.
        final int bands = 16;
        for (int n = 0; n < bands; n++) {
            final float by = y + CARD_H * n / bands;
            c.clipped(6, by, w, CARD_H / bands + 0.5F, () -> c.rounded(6, y, w, CARD_H, 8,
                    MachineArt.alpha(MachineArt.mix(k.cardTop(), k.cardFoot(), (by - y) / CARD_H), 0xFF), null));
        }
        if (item.app() == MobileApp.SOUNDFOUNDRY) {
            final float cx = 6 + w * 0.56F;
            StorePreviews.vinyl(c, cx, y + 53, 30, k.label());
            c.line(cx + 32, y + 26, cx + 31, y + 46, 3, k.arm());
            c.line(cx + 31, y + 46, cx + 13, y + 58, 3, k.arm());
            c.disc(cx + 32, y + 26, 5, k.arm());
        } else {
            icons.icon(c, item.glyph(), 6 + w / 2 - ICON, y + 28, 2 * ICON);
        }
        c.gradient(6, y + 78, w, 20, k.veilTop(), k.veilFoot());
        c.clipped(6, y + 98, w, 8, () -> c.rounded(6, y, w, CARD_H, 8, k.veilFoot(), null));
        c.text(StoreWords.say(StoreWords.APP_OF_THE_DAY), 12, y + 6, k.arm(), T, Align.LEFT, false, w - 12);
        c.text(item.name(), 12, y + 13, k.white(), N, Align.LEFT, true, w - 12);
        final List<String> says = c.wrap(item.about(), w - 14, S);
        for (int n = 0; n < Math.min(2, says.size()); n++) {
            c.text(n == 1 && says.size() > 2 ? c.fit(says.get(n) + " " + says.get(2), w - 14, S) : says.get(n), 12,
                    y + 87 + n * 8, k.white(), S);
        }
        StoreDraw.press(c, 6, y, w, CARD_H, StoreDraw.page(f, item));
    }

    private static float list(final MobileCanvas c, final MobileFrame f, final StoreState at, final float from,
                              final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.text(StoreWords.say(WORDS[Math.max(0, TABS.indexOf(at.tab()))]), SIDE, from + 4, k.black(), LARGE, Align.LEFT,
                true);
        float y = from + 22;
        if (at.tab() == Tab.SEARCH) {
            c.rounded(SIDE - 2, y, w - 2 * SIDE + 4, 12, 4, k.tint(), null);
            c.glyph(MobileGlyphs.SEARCH, SIDE + 3, y + 3.5F, k.soft(), 1);
            final boolean empty = at.search().isEmpty();
            final float wide = c.text(empty ? StoreWords.say(StoreWords.SEARCH_APPS) : at.search(), SIDE + 12, y + 3,
                    empty ? k.soft() : k.black(), S, Align.LEFT, false, w - 40);
            if (at.focused()) {
                c.rect(SIDE + 12 + (empty ? 0 : wide) + 0.5F, y + 2.5F, 0.5F, 7, k.blue());
            }
            c.press(SIDE - 2, y, w - 2 * SIDE + 4, 12, MobileTap.run(at::focus));
            y += 17;
        }
        final List<Item> items = StoreShelf.items(f, at);
        for (final Item item : items) {
            y = row(c, f, item, y, icons);
        }
        if (items.isEmpty()) {
            y = StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), SIDE, y + 3, w - 2 * SIDE, k.soft(), S,
                    StoreDraw.SMALL_STEP, 4);
        }
        return y;
    }

    private static float row(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        StoreDraw.press(c, 0, y, w, ROW, StoreDraw.page(f, item));
        icons.icon(c, item.glyph(), SIDE, y, ICON);
        final float room = w - 34 - 6 - button(c, f, item, y + 6);
        c.text(item.name(), 34, y + 3, k.black(), S, Align.LEFT, false, room);
        c.text(item.byPlayer() ? item.maker() : StoreWords.why(item), 34, y + 12, k.soft(), T, Align.LEFT, false, room);
        return y + ROW;
    }

    /* The round button at a row's end, from {@code y}; how wide it is, its room on both sides with it. */
    private static float button(final MobileCanvas c, final MobileFrame f, final Item item, final float y) {
        final Colours k = COLOURS.get();
        final float right = c.width() - 6;
        if (item.does() == Does.COMING) {
            StoreDraw.ring(c, right - 9, y + 5, item.share(), k.track(), k.blue());
            StoreDraw.press(c, right - 18, y - 4, 18, 18, StoreShelf.tap(f, item));
            return 20;
        }
        final String word = StoreWords.say(switch (item.does()) {
            case UPDATE -> StoreWords.UPDATE_CAPS;
            case OPEN -> StoreWords.OPEN_CAPS;
            case NEWER -> StoreWords.NEWER;
            default -> StoreWords.GET;
        });
        if (item.does() == Does.NEWER) {
            c.text(word, right, y + 2.5F, k.soft(), T, Align.RIGHT, false);
            return c.width(word, T) + 3;
        }
        final float size = item.does() == Does.GET ? S : T;
        final float bw = Math.max(26, c.width(word, size) + 9);
        c.rounded(right - bw, y, bw, 10, 5, k.tint(), null);
        c.text(word, right - bw / 2, y + (size == T ? 2.6F : 2), k.blue(), size, Align.CENTRE, false);
        StoreDraw.press(c, right - bw - 2, y - 3, bw + 4, 16, StoreShelf.tap(f, item));
        return bw + 3;
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final float foot, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final String back = StoreWords.say(WORDS[Math.max(0, TABS.indexOf(StoreDraw.at(f).tab()))]);
        c.glyph(MobileGlyphs.BACK, 6, top + 3.5F, k.blue(), 1);
        c.text(back, 12, top + 3, k.blue(), S);
        c.press(0, top, 20 + c.width(back, S), 13, MobileTap.BACK);
        StoreDraw.scrolled(c, f, top + 13, foot, from -> {
            final float y = from + 2;
            final float room = w - 57 - 6;
            icons.icon(c, item.glyph(), 7, y, 2 * ICON);
            c.text(item.name(), 57, y + 2, k.black(), S, Align.LEFT, true, room);
            c.text(item.byPlayer() ? StoreWords.say(StoreWords.BY.with(item.maker()))
                    : StoreWords.say(item.kind().word()), 57, y + 11, k.soft(), S, Align.LEFT, false, room);
            get(c, f, item, 57, y + 32);
            float at = y + 50;
            c.rect(7, at, w - 14, 0.5F, k.line());
            final String third = item.byPlayer() ? Integer.toString(item.phones()) : StoreWords.needs(item);
            StoreDraw.facts(c, 0, at + 5, w, new String[][] {
                {StoreWords.size(item.kilobytes()), StoreWords.say(StoreWords.SIZE)},
                {item.version(), StoreWords.say(StoreWords.VERSION)},
                {third, StoreWords.say(item.byPlayer() ? StoreWords.PHONES : StoreWords.NEEDS)}},
                    k.fact(), k.soft(), k.line());
            at += 24;
            c.rect(7, at, w - 14, 0.5F, k.line());
            at += 4;
            if (!item.byPlayer()) {
                c.text(StoreWords.say(StoreWords.PREVIEW), 7, at, k.black(), N, Align.LEFT, true);
                StoreDraw.pictures(c, item, 7, at + 12, 48, 82, 5, k.line());
                at += 98;
            }
            at = StoreDraw.para(c, item.about(), 7, at, w - 14, k.ink(), S, StoreDraw.SMALL_STEP, 8) + 4;
            if (!item.news().isEmpty()) {
                c.text(StoreWords.say(StoreWords.WHATS_NEW), 7, at, k.black(), N, Align.LEFT, true);
                at = StoreDraw.para(c, item.news(), 7, at + 11, w - 14, k.ink(), S, StoreDraw.SMALL_STEP, 4) + 4;
            }
            if (item.byPlayer()) {
                at = StoreDraw.para(c, StoreWords.say(StoreWords.NOT_CHECKED), 7, at, w - 14, k.soft(), T,
                        StoreDraw.TINY_STEP, 4) + 4;
            }
            return at;
        });
    }

    private static void get(final MobileCanvas c, final MobileFrame f, final Item item, final float x,
                            final float y) {
        final Colours k = COLOURS.get();
        if (item.does() == Does.COMING) {
            StoreDraw.ring(c, x + 7, y + 5, item.share(), k.track(), k.blue());
            StoreDraw.press(c, x - 2, y - 4, 18, 18, StoreShelf.tap(f, item));
            c.text(StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100))), x + 18, y + 2, k.soft(), S);
            return;
        }
        if (item.does() == Does.NEWER) {
            c.text(StoreWords.say(StoreWords.NEWER), x, y + 3, k.soft(), S, Align.LEFT, false, c.width() - x - 6);
            return;
        }
        final String word = StoreWords.say(item.does() == Does.UPDATE ? StoreWords.UPDATE_CAPS
                : item.does() == Does.OPEN ? StoreWords.OPEN_CAPS : StoreWords.GET);
        final float bw = Math.max(30, c.width(word, S) + 10);
        c.rounded(x, y, bw, 12, 6, k.blue(), null);
        c.text(word, x + bw / 2, y + 3, k.white(), S, Align.CENTRE, false);
        StoreDraw.press(c, x - 1, y - 2, bw + 2, 16, StoreShelf.tap(f, item));
        final UUID device = StoreDraw.device(f);
        if (item.removable() && device != null) {
            final float bx = c.width() - 14;
            c.glyph(MobileGlyphs.TRASH, bx, y + 3.5F, k.blue(), 1);
            c.press(bx - 6, y - 3, 18, 18, StoreShelf.uninstall(device, item));
        }
    }

    /* The updates out, each with its versions and what is new, and all of them at one touch. */
    private static float updates(final MobileCanvas c, final MobileFrame f, final float from,
                                 final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.text(StoreWords.say(StoreWords.UPDATES), SIDE, from + 4, k.black(), LARGE, Align.LEFT, true);
        float y = from + 22;
        c.rect(SIDE, y, w - 2 * SIDE, 0.5F, k.line());
        final List<Item> items = StoreShelf.items(f, StoreDraw.at(f));
        if (items.isEmpty()) {
            return StoreDraw.para(c, StoreWords.nothing(StoreDraw.at(f), f.mirror()), SIDE, y + 6, w - 2 * SIDE,
                    k.soft(), S, StoreDraw.SMALL_STEP, 4);
        }
        final String all = StoreWords.say(StoreWords.UPDATE_ALL);
        final float allW = c.width(all, S);
        c.text(StoreWords.say(StoreWords.AVAILABLE), SIDE, y + 4, k.black(), N, Align.LEFT, true, w - allW - 22);
        c.text(all, w - 7, y + 5.5F, k.blue(), S, Align.RIGHT, false);
        final UUID device = StoreDraw.device(f);
        if (device != null && f.mirror()) {
            c.press(w - allW - 10, y + 1, allW + 10, 14, MobileTap.run(() -> items.stream()
                    .filter(item -> item.does() == Does.UPDATE).forEach(item -> StoreShelf.send(device, item, false))));
        }
        y += 16;
        for (final Item item : items) {
            StoreDraw.press(c, 0, y, w, 37, StoreDraw.page(f, item));
            icons.icon(c, item.glyph(), SIDE, y, ICON);
            final float room = w - 40 - button(c, f, item, y + 6);
            c.text(item.name(), 34, y + 2, k.black(), S, Align.LEFT, true, room);
            c.text(StoreWords.say(StoreWords.OLD_TO_NEW.with(item.older(), item.version(),
                    StoreWords.size(item.kilobytes()))), 34, y + 11, k.soft(), T, Align.LEFT, false, room);
            c.text(item.byPlayer() ? item.about() : item.news(), SIDE, y + 26, k.news(), T, Align.LEFT, false,
                    w - 2 * SIDE);
            c.rect(SIDE, y + 35, w - 2 * SIDE, 0.5F, k.line());
            y += 39;
        }
        return y;
    }

    /* The sheet over a page whose app does not fit: how much it lacks, what fills the device, and where to free it. */
    private static void noRoom(final MobileCanvas c, final MobileFrame f, final Item item) {
        final Colours k = COLOURS.get();
        final PortableModel model = f.model();
        final PortableStorage.Room room = f.room();
        final float w = c.width();
        final float h = 152;
        final float y = c.height() - h - 5;
        c.forgetPresses();
        c.rect(0, 0, w, c.height(), k.dim());
        c.press(0, 0, w, c.height(), MobileTap.BACK);
        c.rounded(4, y, w - 8, h, 9, k.sheet(), null);
        c.press(4, y, w - 8, h, MobileTap.run(() -> {
        }));
        c.text(StoreWords.say(StoreWords.NO_ROOM), w / 2, y + 7, k.black(), N, Align.CENTRE, true, w - 20);
        final long all = PortableStorage.capacity(model);
        final long left = StoreShelf.megabytes(model, Math.max(0L, all - room.all()));
        StoreDraw.para(c, StoreWords.say(StoreWords.NO_ROOM_SAYS.with(item.name(), StoreWords.size(item.kilobytes()),
                StoreWords.megabytes(left))), 12, y + 18, w - 24, k.says(), StoreDraw.TINY, StoreDraw.TINY_STEP, 3);
        final TextKey[] words = {StoreWords.ITEMS_KEPT, StoreWords.PICTURES, StoreWords.APPS, StoreWords.SONGS};
        final long[] takes = {room.items(), room.pictures(), room.apps(), room.songs()};
        final int[] inks = {k.orange(), k.blue(), k.green(), k.violet()};
        c.rounded(12, y + 38, w - 24, 7, 3, k.barGround(), null);
        float x = 12;
        for (int n = 0; n < words.length; n++) {
            final float part = all <= 0L ? 0 : (w - 24) * takes[n] / all;
            c.rect(x, y + 38, Math.min(part, w - 12 - x), 7, inks[n]);
            x += part;
            final float ry = y + 50 + n * 13;
            c.rect(12, ry + 1, 5, 5, inks[n]);
            c.text(StoreWords.say(words[n]), 20, ry + 0.5F, k.black(), S, Align.LEFT, false, w / 2 - 20);
            c.text(StoreWords.megabytes(StoreShelf.megabytes(model, takes[n])), w - 12, ry + 0.5F, k.soft(), S,
                    Align.RIGHT, false);
            c.rect(20, ry + 10, w - 32, 0.5F, k.line());
        }
        c.rounded(12, y + 107, w - 24, 15, 7, k.blue(), null);
        c.text(StoreWords.say(StoreWords.FREE_UP.with(StoreWords.megabytes(StoreShelf.missing(f, item)))), w / 2,
                y + 111, k.white(), N, Align.CENTRE, false, w - 32);
        c.press(12, y + 107, w - 24, 15, MobileTap.SETTINGS);
        c.text(StoreWords.say(StoreWords.NOT_NOW), w / 2, y + 130, k.blue(), N, Align.CENTRE, false);
        c.press(12, y + 125, w - 24, 18, MobileTap.BACK);
        c.rounded(w / 2 - 18, c.height() - 4, 36, 2, 1, k.black(), null);
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int black, int soft, int blue, int tint, int line, int bar, int barLine,
                           int cardTop, int cardFoot, int label, int arm, int veilTop, int veilFoot, int fact, int ink,
                           int track, int dim, int sheet, int says, int barGround, int orange, int green, int violet,
                           int news) {
    }
}
