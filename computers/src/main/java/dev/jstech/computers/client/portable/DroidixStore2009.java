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
import dev.jstech.computers.portable.PortableTexts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;

/**
 * The Droidix Store of 2009 (computers/docs/design/wireless.md): black with its green line, three green doors over the
 * list, the first of it lit in orange, and an app's page in tabs with its one button along the foot. What is on its
 * way is told in the shade, as everything that went on in it was.
 */
@PaletteHolder
final class DroidixStore2009 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2009",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF101214, 0xFF3A4046, 0xFF1C2024, 0xFFA4C83A, 0xFF8AB82A, 0xFF5A7E14,
                    0xFFC4E46A, 0xFF9AA4A0, 0xFFF8B43A, 0xFFD8860A, 0xFF201400, 0xFF5A3C00, 0xFF1A1E20, 0xFF8A949A,
                    0xFFC87A5A, 0xFFD8DCD8, 0xFFA8AEA8, 0xFF4A5054, 0xFF2A2E32, 0xFFC4CACC, 0xFFD8DCDE, 0xFF5A6266,
                    0xFFC4C8C8, 0xFFF4F6F6, 0xFF7A8082, 0xFFD4D8DA, 0xFFFFD05A, 0xFFF0980A, 0xFFA8B0B4, 0xFF7A8286));
    private static final float S = MobileCanvas.SMALL;
    private static final float ICON = 22;
    private static final float ROW = 31;
    private static final float FOOT = 22;
    private static final List<Tab> DOORS = List.of(Tab.OWN_APPS, Tab.GAMES, Tab.MINE);
    private static final TextKey[] WORDS = {StoreWords.APPS, StoreWords.GAMES, StoreWords.MINE};
    private static final TextKey[] PARTS = {StoreWords.ABOUT, StoreWords.NEEDS, StoreWords.MORE};
    private static final String[] GAME = {".X.....X.", "XXX...X.X", ".X.....X.", "XXXXXXXXX", "XX.....XX"};
    private static final String[] COMING = {"..XX..", "..XX..", "XXXXXX", ".XXXX.", "..XX..", "XXXXXX"};

    private DroidixStore2009() {
    }

    /** Draws the store under its status bar, from {@code top}. */
    static void paint(final MobileCanvas c, final MobileFrame f, final float top, final IAppKit kit,
                      final HomeGrid.IPainter icons) {
        c.rect(0, top, c.width(), c.height() - top, COLOURS.get().ground());
        final Item open = StoreDraw.open(f);
        if (open == null) {
            front(c, f, top, icons);
            return;
        }
        page(c, f, open, top, icons);
        StoreSheets.paint(c, f, open, kit, icons, false, true);
    }

    private static void front(final MobileCanvas c, final MobileFrame f, final float top,
                              final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        c.gradient(0, top, w, 17, k.barTop(), k.barFoot());
        c.rect(0, top + 16, w, 1.5F, k.lime());
        icons.icon(c, HomeTile.STORE, 2, top - 1, 18);
        if (at.focused() || !at.search().isEmpty()) {
            final float wide = c.text(at.search(), 23, top + 5, k.white(), S, Align.LEFT, false, w - 40);
            if (at.focused()) {
                c.rect(23 + wide + 0.5F, top + 4, 0.5F, 7, k.lime());
            }
        } else {
            c.text(StoreWords.say(PortableTexts.DROIDIX_STORE), 22, top + 5, k.white(), S, Align.LEFT, true, w - 38);
        }
        c.glyph(MobileGlyphs.SEARCH, w - 10, top + 6, k.white(), 1);
        c.press(20, top, w - 20, 17, MobileTap.run(at::focus));
        final float each = (w - 4) / DOORS.size();
        for (int n = 0; n < DOORS.size(); n++) {
            final float x = 3 + n * each;
            final boolean on = at.tab() == DOORS.get(n);
            c.gradient(x, top + 20, each - 2, 24, on ? k.doorLit() : k.doorTop(), k.doorFoot());
            c.rect(x, top + 20, each - 2, 1, k.doorLit());
            final float cx = x + (each - 2) / 2;
            if (n == 1) {
                c.glyph(GAME, cx - 9, top + 24, k.white(), 2);
            } else {
                icons.icon(c, n == 0 ? "settings" : "files", cx - 7.5F, top + 20.5F, 15);
            }
            c.text(StoreWords.say(WORDS[n]), cx, top + 36, k.white(), S, Align.CENTRE, false, each - 4);
            StoreDraw.press(c, x, top + 20, each - 2, 24, StoreDraw.to(f, DOORS.get(n)));
        }
        final String note = StoreShelf.note(f);
        c.text(!note.isEmpty() ? note : StoreWords.say(f.mirror() ? StoreWords.NEW_ON_MIRROR
                : MobileTexts.MIRROR_OUT_OF_REACH), 4, top + 47, k.said(), S, Align.LEFT, false, w - 8);
        float y = top + 56;
        final List<Item> items = StoreShelf.items(f, at);
        final int rows = Math.max(1, (int) ((c.height() - y) / ROW));
        final int from = StoreDraw.firstRow(f, items.size(), rows);
        for (int n = from; n < items.size() && n < from + rows; n++) {
            row(c, f, items.get(n), y, n == 0, icons);
            y += ROW;
        }
        if (items.isEmpty()) {
            StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), 6, y + 6, w - 12, k.dim(), S, StoreDraw.SMALL_STEP,
                    4);
        }
    }

    private static void row(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                            final boolean lit, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (lit) {
            c.gradient(0, y, w, ROW, k.litTop(), k.litFoot());
        } else {
            c.rect(0, y, w, ROW, k.row());
            c.rect(0, y, w, 0.5F, k.barTop());
        }
        icons.icon(c, item.glyph(), 3, y + 4.5F, ICON);
        final float room = w - 32;
        c.text(item.name(), 28, y + 5, lit ? k.litInk() : k.white(), S, Align.LEFT, true, room);
        c.text(StoreWords.say(StoreWords.KIND_AND_SIZE.with(item.byPlayer() ? item.maker()
                : StoreWords.say(item.kind().word()), StoreWords.size(item.kilobytes()))), 28, y + 13.5F,
                lit ? k.litSoft() : k.dim(), S, Align.LEFT, false, room);
        final String said = switch (item.does()) {
            case GET -> StoreWords.say(StoreWords.FREE_CAPS);
            case OPEN -> StoreWords.say(StoreWords.INSTALLED);
            case UPDATE -> StoreWords.say(StoreWords.UPDATE);
            case COMING -> StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100)));
            case NEWER -> StoreWords.say(StoreWords.NEWER);
        };
        c.text(said, 28, y + 21.5F, lit ? k.litInk() : item.does() == Does.NEWER ? k.newer() : k.lime(), S, Align.LEFT,
                false, room);
        StoreDraw.press(c, 0, y, w, ROW, StoreDraw.page(f, item));
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        final float foot = c.height() - FOOT;
        c.gradient(0, top, w, 36, k.barTop(), k.barFoot());
        c.rect(0, top + 35, w, 1.5F, k.lime());
        icons.icon(c, item.glyph(), 3, top + 1, 1.5F * ICON);
        c.text(item.name(), 38, top + 5, k.white(), S, Align.LEFT, true, w - 42);
        c.text(item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), 38, top + 14, k.said(), S,
                Align.LEFT, false, w - 42);
        c.text(StoreWords.say(item.installed() ? StoreWords.INSTALLED : StoreWords.FREE_CAPS), 38, top + 23, k.lime(),
                S);
        final float each = (w - 2) / PARTS.length;
        for (int n = 0; n < PARTS.length; n++) {
            final int part = n;
            final boolean on = at.part() == n;
            c.gradient(1 + n * each, top + 39, each - 1, 13, on ? k.partTop() : k.offTop(),
                    on ? k.partFoot() : k.offFoot());
            c.text(StoreWords.say(PARTS[n]), 1 + (n + 0.5F) * each, top + 42, on ? k.black() : k.partInk(), S,
                    Align.CENTRE, false, each - 3);
            c.press(1 + n * each, top + 39, each - 1, 13, MobileTap.run(() -> at.part(part)));
        }
        c.rect(0, top + 52, w, 1, k.partFoot());
        StoreDraw.scrolled(c, f, top + 53, foot, y -> part(c, f, item, at.part(), y + 3, foot));
        button(c, f, item, foot);
    }

    private static float part(final MobileCanvas c, final MobileFrame f, final Item item, final int part,
                              final float from, final float foot) {
        final Colours k = COLOURS.get();
        final float room = c.width() - 10;
        float y = from;
        switch (part) {
            case 0 -> {
                y = StoreDraw.para(c, item.about(), 5, y, room, k.words(), S, 7.8F, 9);
                c.text(StoreWords.say(StoreWords.VERSION_OF.with(item.version())) + "    "
                        + StoreWords.size(item.kilobytes()), 5, y + 1, k.dim(), S, Align.LEFT, false, room);
                y += 11;
                if (!item.byPlayer()) {
                    final float h = Math.max(60, foot - y - 4);
                    StoreDraw.pictures(c, item, 5, y, 47, h, 5, k.frame());
                    y += h;
                }
            }
            case 1 -> y = StoreDraw.para(c, StoreWords.allNeeds(item.needs()), 5, y, room, k.words(), S, 7.8F, 6);
            default -> {
                y = StoreDraw.para(c, item.byPlayer() ? StoreWords.say(StoreWords.BY.with(item.maker()))
                        : item.news().isEmpty() ? StoreWords.say(StoreWords.FIRST_VERSION) : item.news(), 5, y, room,
                        k.words(), S, 7.8F, 6);
                c.text(StoreWords.say(StoreWords.ON_PHONES.of(item.phones())), 5, y + 2, k.dim(), S);
                y += 14;
                final UUID device = StoreDraw.device(f);
                if (item.removable() && item.does() != Does.COMING && device != null) {
                    final String word = StoreWords.say(StoreWords.UNINSTALL);
                    c.text(word, 5, y, k.lime(), S);
                    c.press(2, y - 3, c.width(word, S) + 8, 13, StoreShelf.uninstall(device, item));
                    y += 12;
                }
            }
        }
        return y + 2;
    }

    /* The one button along the foot of a page; while the app comes, the bar of how much has. */
    private static void button(final MobileCanvas c, final MobileFrame f, final Item item, final float y) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, y, w, FOOT, k.foot());
        if (item.does() == Does.COMING) {
            bar(c, 6, y + 4, w - 12, item.share());
            c.text(StoreWords.say(StoreWords.CANCEL), w / 2, y + 13, k.black(), S, Align.CENTRE, false);
            StoreDraw.press(c, 0, y, w, FOOT, StoreShelf.tap(f, item));
            return;
        }
        final String word = StoreWords.say(switch (item.does()) {
            case UPDATE -> StoreWords.UPDATE;
            case OPEN -> StoreWords.OPEN;
            case NEWER -> StoreWords.NEWER;
            default -> StoreWords.INSTALL;
        });
        c.rounded(16, y + 4, w - 32, 14, 2, k.button(), k.buttonEdge());
        c.text(word, w / 2, y + 7.5F, item.does() == Does.NEWER ? k.shadeSoft() : k.black(), MobileCanvas.NORMAL,
                Align.CENTRE, false, w - 38);
        StoreDraw.press(c, 16, y + 4, w - 32, 14, StoreShelf.tap(f, item));
    }

    private static void bar(final MobileCanvas c, final float x, final float y, final float w, final float share) {
        final Colours k = COLOURS.get();
        c.rect(x, y, w, 7, k.shadeSoft());
        c.rect(x + 0.5F, y + 0.5F, w - 1, 6, k.track());
        c.gradient(x + 0.5F, y + 0.5F, (w - 1) * share, 6, k.orangeTop(), k.orangeFoot());
    }

    /**
     * What is on its way, told in the shade from {@code y}: a row each, with its bar and how much has come; returns
     * where the shade's own alerts begin.
     */
    static float ongoing(final MobileCanvas c, final MobileFrame f, final float y) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        float at = y;
        for (final Item item : StoreShelf.all(f)) {
            if (item.does() != Does.COMING) {
                continue;
            }
            if (at == y) {
                c.text(StoreWords.say(StoreWords.ONGOING), 4, at, k.dim(), S);
                at += 9;
            }
            c.rect(0, at, w, 36, k.white());
            c.rect(0, at, w, 0.5F, k.shadeLine());
            c.glyph(COMING, 5, at + 5, k.doorFoot(), 1.5F);
            final String percent = StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100)));
            c.text(percent, w - 4, at + 4, k.frame(), S, Align.RIGHT, false);
            c.text(item.name(), 18, at + 4, k.black(), S, Align.LEFT, true, w - 28 - c.width(percent, S));
            bar(c, 18, at + 14, w - 24, item.share());
            c.text(StoreWords.say(StoreWords.SO_FAR.with(StoreWords.size(item.coming().got()),
                    StoreWords.size(item.kilobytes()))), 18, at + 25, k.frame(), S, Align.LEFT, false, w - 24);
            c.press(0, at, w, 36, MobileTap.STORE);
            at += 37;
        }
        return at == y ? y : at + 2;
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int black, int ground, int barTop, int barFoot, int lime, int doorTop,
                           int doorFoot, int doorLit, int said, int litTop, int litFoot, int litInk, int litSoft,
                           int row, int dim, int newer, int partTop, int partFoot, int offTop, int offFoot,
                           int partInk, int words, int frame, int foot, int button, int buttonEdge, int track,
                           int orangeTop, int orangeFoot, int shadeLine, int shadeSoft) {
    }
}
