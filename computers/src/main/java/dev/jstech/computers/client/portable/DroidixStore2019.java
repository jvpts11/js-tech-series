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
 * The Droidix Store of 2019 (computers/docs/design/wireless.md): white and round, green words, a banner for one app
 * over what suits the network, what players made under it, and a page whose icon shrinks inside a ring while the app
 * comes. In dark mode it is dark, as the rest of its system.
 */
@PaletteHolder
final class DroidixStore2019 {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_2019",
            new Colours(0xFFFFFFFF, 0xFF202124, 0xFFE8EAED, 0xFF8A9096, 0xFF0A8A4A, 0xFF4AC88A, 0xFFEEF1F4, 0xFF24262A,
                    0xFFDFE2E6, 0xFF3C4046, 0xFF8A6CF0, 0xFF3A1C98, 0xFFE0D8FF, 0xFF4A2CB0, 0xFFC8CCD2, 0xFFFFF4E0,
                    0xFF8A5A10, 0xFFECEEF1, 0xFFA8AEB4, 0xFF5AF0E8, 0xFFFFD24A, 0xFFFF7A5A, 0xFF30343A));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;
    private static final float ICON = 22;
    private static final float ROW = 27;
    private static final float BANNER = 58;
    private static final float SIDE = 6;
    private static final int OPAQUE = 0xFF << 24;
    private static final List<Tab> TABS = List.of(Tab.OWN_APPS, Tab.GAMES, Tab.PLAYERS);
    private static final TextKey[] WORDS = {StoreWords.FOR_YOU, StoreWords.GAMES, StoreWords.PLAYERS};

    private DroidixStore2019() {
    }

    /** Draws the store under its status bar, from {@code top}; dark at {@code night}. */
    static void paint(final MobileCanvas c, final MobileFrame f, final float top, final IAppKit kit,
                      final HomeGrid.IPainter icons, final boolean night) {
        final Item open = StoreDraw.open(f);
        final Tones t = tones(night);
        if (open == null) {
            front(c, f, top, icons, t);
        } else {
            page(c, f, open, top, icons, t);
        }
        c.rounded(c.width() / 2.0F - 18, c.height() - 4, 36, 2, 1, t.ink(), null);
        if (open != null) {
            StoreSheets.paint(c, f, open, kit, icons, true, night);
        }
    }

    private static void front(final MobileCanvas c, final MobileFrame f, final float top,
                              final HomeGrid.IPainter icons, final Tones t) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        c.rounded(SIDE, top + 1, w - 2 * SIDE, 13, 6, t.field(), null);
        final boolean empty = at.search().isEmpty();
        final float wide = c.text(empty && !at.focused() ? StoreWords.say(StoreWords.SEARCH_APPS) : at.search(), 14,
                top + 4, empty ? k.soft() : t.ink(), S, Align.LEFT, false, w - 34);
        if (at.focused()) {
            c.rect(14 + (empty ? 0 : wide) + 0.5F, top + 3.5F, 0.5F, 7, t.green());
        }
        c.press(SIDE, top, w - 2 * SIDE, 15, MobileTap.run(at::focus));
        final float each = w / TABS.size();
        for (int n = 0; n < TABS.size(); n++) {
            final boolean on = at.tab() == TABS.get(n) && empty;
            c.text(StoreWords.say(WORDS[n]), (n + 0.5F) * each, top + 19, on ? t.green() : k.soft(), S, Align.CENTRE,
                    false, each - 4);
            if (on) {
                c.rect(n * each + SIDE, top + 27, each - 2 * SIDE, 1.5F, t.green());
            }
            StoreDraw.press(c, n * each, top + 15, each, 14, StoreDraw.to(f, TABS.get(n)));
        }
        c.rect(0, top + 28.5F, w, 0.5F, t.line());
        StoreDraw.scrolled(c, f, top + 29, c.height() - 7, from -> at.tab() == Tab.OWN_APPS && empty
                ? forYou(c, f, from + 4, icons, t) : list(c, f, StoreShelf.items(f, at), from + 5, icons, t));
    }

    private static float forYou(final MobileCanvas c, final MobileFrame f, final float from,
                                final HomeGrid.IPainter icons, final Tones t) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final List<Item> items = StoreShelf.items(f, StoreDraw.at(f));
        float y = from;
        final Item shown = items.stream().filter(item -> item.does() != Does.NEWER).findFirst().orElse(null);
        if (shown != null) {
            banner(c, f, shown, y, icons);
            y += BANNER + 6;
        }
        final String note = StoreShelf.note(f);
        if (!note.isEmpty() || !f.mirror()) {
            y = StoreDraw.para(c, note.isEmpty() ? StoreWords.say(MobileTexts.MIRROR_OUT_OF_REACH) : note, SIDE, y,
                    w - 2 * SIDE, t.green(), S, StoreDraw.SMALL_STEP, 3) + 3;
        }
        c.text(StoreWords.say(StoreWords.FOR_YOUR_NETWORK), SIDE, y, t.ink(), N, Align.LEFT, true, w - 2 * SIDE);
        y += 12;
        final int across = Math.max(1, (int) ((w - SIDE) / ROW));
        // The columns share the whole width, so the names under them have all the room there is.
        final float pitch = (w - SIDE) / across;
        for (int n = 0; n < items.size(); n++) {
            final Item item = items.get(n);
            final float x = SIDE + n % across * pitch;
            final float iy = y + (float) (n / across) * 41;
            tile(c, item, x, iy, ICON, icons, t);
            c.text(item.label(), x, iy + 24, t.ink(), T, Align.LEFT, false, pitch - 2);
            c.text(item.does() == Does.OPEN ? StoreWords.say(StoreWords.INSTALLED) : item.does() == Does.NEWER
                    ? StoreWords.say(StoreWords.NEWER) : StoreWords.size(item.kilobytes()), x, iy + 31, k.soft(), T,
                    Align.LEFT, false, pitch - 2);
            StoreDraw.press(c, x - 1, iy, pitch, 38, StoreDraw.page(f, item));
        }
        y += (float) ((items.size() + across - 1) / across) * 41 + 3;
        final List<Item> made = StoreShelf.all(f).stream().filter(Item::byPlayer).toList();
        if (made.isEmpty()) {
            return y;
        }
        c.text(StoreWords.say(StoreWords.MADE_BY_PLAYERS), SIDE, y, t.ink(), N, Align.LEFT, true, w - 2 * SIDE);
        return list(c, f, made, y + 12, icons, t);
    }

    /* The banner: one app over a violet ground with its blocks, and its button. */
    private static void banner(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                               final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width() - 2 * SIDE;
        c.rounded(SIDE, y, w, BANNER, 6, k.violetFoot(), null);
        final int bands = 10;
        for (int n = 0; n < bands; n++) {
            final float share = (float) n / bands;
            c.clipped(SIDE, y + BANNER * share, w, BANNER / bands + 0.5F, () -> c.rounded(SIDE, y, w, BANNER, 6,
                    OPAQUE | MachineArt.mix(k.violetTop(), k.violetFoot(), share), null));
        }
        final float[][] blocks = {{0.8F, 40}, {0.62F, 46}, {0.46F, 44}};
        final int[] inks = {k.gold(), k.coral(), k.aqua()};
        for (int n = 0; n < blocks.length; n++) {
            c.rect(SIDE + w * blocks[n][0], y + blocks[n][1], 8, 5, inks[n]);
            c.rect(SIDE + w * blocks[n][0] + 3, y + blocks[n][1] + 4, 8, 5, inks[n]);
        }
        icons.icon(c, item.glyph(), SIDE + w - 32, y + 8, 26);
        c.text(item.name(), 12, y + 6, k.white(), N, Align.LEFT, true, w - 42);
        StoreDraw.para(c, item.about(), 12, y + 18, w - 44, k.lilac(), S, 8, 2);
        final String word = StoreWords.say(switch (item.does()) {
            case OPEN -> StoreWords.OPEN;
            case UPDATE -> StoreWords.UPDATE;
            case COMING -> StoreWords.CANCEL;
            default -> StoreWords.INSTALL;
        });
        final float bw = Math.max(30, c.width(word, S) + 10);
        StoreDraw.press(c, SIDE, y, w, BANNER, StoreDraw.page(f, item));
        c.rounded(12, y + 39, bw, 11, 5, k.white(), null);
        c.text(word, 12 + bw / 2, y + 41.5F, k.violet(), S, Align.CENTRE, false);
        StoreDraw.press(c, 12, y + 37, bw, 15, StoreShelf.tap(f, item));
    }

    private static float list(final MobileCanvas c, final MobileFrame f, final List<Item> items, final float from,
                              final HomeGrid.IPainter icons, final Tones t) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        float y = from;
        for (final Item item : items) {
            StoreDraw.press(c, 0, y, w, ROW, StoreDraw.page(f, item));
            tile(c, item, SIDE, y, ICON, icons, t);
            final float bw = button(c, f, item, y + 6, t);
            final float room = w - 33 - bw - 8;
            c.text(item.name(), 33, y + 3, t.ink(), S, Align.LEFT, false, room);
            c.text(StoreWords.say(StoreWords.KIND_AND_SIZE.with(item.byPlayer() ? item.maker()
                    : StoreWords.say(item.kind().word()), StoreWords.size(item.kilobytes()))), 33, y + 12, k.soft(), T,
                    Align.LEFT, false, room);
            y += ROW;
        }
        if (items.isEmpty()) {
            y = StoreDraw.para(c, StoreWords.nothing(StoreDraw.at(f), f.mirror()), SIDE + 2, y + 2, w - 16, k.soft(), S,
                    StoreDraw.SMALL_STEP, 4);
        }
        if (StoreDraw.at(f).tab() == Tab.PLAYERS) {
            y = card(c, StoreWords.say(StoreWords.GOT_A_FILE), y + 3, t.field(), t.ink());
        }
        return y;
    }

    /* An app's icon, smaller inside a ring of how much has come while it is on its way. */
    private static void tile(final MobileCanvas c, final Item item, final float x, final float y, final float size,
                             final HomeGrid.IPainter icons, final Tones t) {
        if (item.does() != Does.COMING) {
            icons.icon(c, item.glyph(), x, y, size);
            return;
        }
        final float r = size / 2;
        c.ring(x + r, y + r, r, 1, t.line());
        c.arc(x + r, y + r, r, 1.5F, item.share(), t.green());
        icons.icon(c, item.glyph(), x + size / 6, y + size / 6, size * 2 / 3);
    }

    private static float button(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                                final Tones t) {
        final Colours k = COLOURS.get();
        final float right = c.width() - SIDE;
        final String word = StoreWords.say(switch (item.does()) {
            case OPEN -> StoreWords.OPEN;
            case UPDATE -> StoreWords.UPDATE;
            case COMING -> StoreWords.CANCEL;
            case NEWER -> StoreWords.NEWER;
            default -> StoreWords.INSTALL;
        });
        if (item.does() == Does.NEWER) {
            c.text(word, right, y + 3, k.soft(), T, Align.RIGHT, false);
            return c.width(word, T);
        }
        final float bw = Math.max(29, c.width(word, S) + 8);
        c.rounded(right - bw, y, bw, 11, 5, t.ground(), k.buttonEdge());
        c.text(word, right - bw / 2, y + 2.5F, t.green(), S, Align.CENTRE, false);
        StoreDraw.press(c, right - bw - 2, y - 3, bw + 4, 17, StoreShelf.tap(f, item));
        return bw;
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final HomeGrid.IPainter icons, final Tones t) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.glyph(StoreDraw.ARROW, 6, top + 4, t.ink(), 1);
        c.press(0, top, 24, 14, MobileTap.BACK);
        StoreDraw.scrolled(c, f, top + 13, c.height() - 7, from -> {
            float y = from + 1;
            tile(c, item, SIDE, y, 1.5F * ICON, icons, t);
            c.text(item.name(), 44, y + 2, t.ink(), N, Align.LEFT, true, w - 48);
            c.text(item.byPlayer() ? StoreWords.say(StoreWords.BY.with(item.maker()))
                    : StoreWords.say(item.kind().word()), 44, y + 14, t.green(), S, Align.LEFT, false, w - 48);
            c.text(item.does() == Does.COMING ? StoreWords.say(StoreWords.PERCENT_OF.with(
                    Math.round(item.share() * 100), StoreWords.size(item.kilobytes())))
                    : item.byPlayer() ? StoreWords.say(StoreWords.MADE_HERE) : StoreWords.from(item), 44, y + 23,
                    k.soft(), T, Align.LEFT, false, w - 48);
            StoreDraw.facts(c, 0, y + 40, w, new String[][] {
                {StoreWords.size(item.kilobytes()), StoreWords.say(StoreWords.SIZE)},
                {item.version(), StoreWords.say(StoreWords.VERSION)},
                {item.byPlayer() ? Integer.toString(item.phones()) : StoreWords.needs(item),
                    StoreWords.say(item.byPlayer() ? StoreWords.PHONES : StoreWords.NEEDS)}}, t.ink(), k.soft(),
                    t.line());
            buttons(c, f, item, y + 60, t);
            y += 81;
            if (!item.byPlayer()) {
                StoreDraw.pictures(c, item, SIDE, y, 48, 78, 5, t.line());
                y += 82;
            }
            c.text(StoreWords.say(item.byPlayer() ? StoreWords.ITS_MAKER : StoreWords.ABOUT_THIS_APP), SIDE, y,
                    t.ink(), N, Align.LEFT, true, w - 2 * SIDE);
            y = StoreDraw.para(c, item.byPlayer() ? StoreWords.say(StoreWords.SAYS.with(item.maker(), item.about()))
                    : item.about(), SIDE, y + 12, w - 2 * SIDE, k.soft(), S, StoreDraw.SMALL_STEP, 8) + 3;
            if (!item.news().isEmpty()) {
                c.text(StoreWords.say(StoreWords.WHATS_NEW), SIDE, y, t.ink(), N, Align.LEFT, true);
                y = StoreDraw.para(c, item.news(), SIDE, y + 12, w - 2 * SIDE, k.soft(), S, StoreDraw.SMALL_STEP, 4)
                        + 3;
            }
            return item.byPlayer() ? card(c, StoreWords.say(StoreWords.NOT_CHECKED), y, k.warm(), k.warmInk()) : y;
        });
    }

    /* The page's buttons: one across it, or two side by side, Cancel while the app comes, Uninstall once it is on. */
    private static void buttons(final MobileCanvas c, final MobileFrame f, final Item item, final float y,
                                final Tones t) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float half = w / 2 - 9;
        final UUID device = StoreDraw.device(f);
        if (item.does() == Does.NEWER) {
            c.text(StoreWords.say(StoreWords.NEWER), w / 2, y + 4, k.soft(), S, Align.CENTRE, false);
            return;
        }
        if (item.does() == Does.COMING) {
            c.rounded(SIDE, y, half, 15, 4, t.ground(), k.buttonEdge());
            c.text(StoreWords.say(StoreWords.CANCEL), SIDE + half / 2, y + 4.5F, t.green(), S, Align.CENTRE, false);
            StoreDraw.press(c, SIDE, y, half, 15, StoreShelf.tap(f, item));
            c.rounded(w / 2 + 3, y, half, 15, 4, k.off(), null);
            c.text(StoreWords.say(StoreWords.OPEN), w / 2 + 3 + half / 2, y + 4.5F, k.offInk(), S, Align.CENTRE, false);
            return;
        }
        final String word = StoreWords.say(item.does() == Does.OPEN ? StoreWords.OPEN
                : item.does() == Does.UPDATE ? StoreWords.UPDATE : StoreWords.INSTALL);
        final boolean two = item.removable() && device != null;
        if (two) {
            c.rounded(SIDE, y, half, 15, 4, t.ground(), k.buttonEdge());
            c.text(StoreWords.say(StoreWords.UNINSTALL), SIDE + half / 2, y + 4.5F, t.green(), S, Align.CENTRE, false,
                    half - 4);
            c.press(SIDE, y, half, 15, StoreShelf.uninstall(device, item));
        }
        final float x = two ? w / 2 + 3 : SIDE;
        final float bw = two ? half : w - 2 * SIDE;
        c.rounded(x, y, bw, 15, 4, k.green(), null);
        c.text(word, x + bw / 2, y + 3.5F, k.white(), N, Align.CENTRE, false, bw - 6);
        StoreDraw.press(c, x, y, bw, 15, StoreShelf.tap(f, item));
    }

    private static float card(final MobileCanvas c, final String words, final float y, final int fill,
                              final int ink) {
        final float w = c.width();
        final int lines = c.wrap(words, w - 20, T).size();
        c.rounded(SIDE, y, w - 2 * SIDE, lines * StoreDraw.TINY_STEP + 7, 4, fill, null);
        return StoreDraw.para(c, words, 10, y + 4, w - 20, ink, T, StoreDraw.TINY_STEP, lines) + 5;
    }

    private static Tones tones(final boolean night) {
        final Colours k = COLOURS.get();
        return night ? new Tones(k.nightGround(), k.nightInk(), k.greenNight(), k.nightLine(), k.nightLine())
                : new Tones(k.white(), k.ink(), k.green(), k.field(), k.line());
    }

    /** What changes with dark mode. */
    private record Tones(int ground, int ink, int green, int field, int line) {
    }

    /** The store's colours, as the palette above names them. */
    private record Colours(int white, int ink, int nightInk, int soft, int green, int greenNight, int field,
                           int nightGround, int line, int nightLine, int violetTop, int violetFoot, int lilac,
                           int violet, int buttonEdge, int warm, int warmInk, int off, int offInk, int aqua, int gold,
                           int coral, int homeBar) {
    }
}
