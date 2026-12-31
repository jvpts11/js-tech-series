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
import dev.jstech.computers.client.portable.StoreShelf.Item;
import dev.jstech.computers.client.portable.StoreState.Sheet;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.computers.portable.store.StoreNeed;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.UUID;

/**
 * What a store asks over an app's page before the app is on its way (computers/docs/design/wireless.md): what it may
 * use of the device, on the Droidix since 2014, and that there is no room for it, in the words of the system's own
 * questions. The qOS of 2017 has a sheet of its own for the room.
 */
@PaletteHolder
final class StoreSheets {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_sheets",
            new Colours(0xFFFFFFFF, 0x88000000, 0xFF212121, 0xFF757575, 0xFFDCDCDC, 0xFF689F38, 0xFF0A8A4A, 0xFF24262A,
                    0xFFE8EAED));
    private static final float T = StoreDraw.TINY;
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;
    private static final String[] PLACE = {".XXX.", "X...X", "X.X.X", "X...X", ".XXX.", "..X..", "..X.."};
    private static final String[] NETWORK = {"..XXX..", ".X...X.", "...X...", ".......", "...X..."};
    private static final String[] CAMERA = {".XXX.", "XXXXX", "XX.XX", "XXXXX"};

    private StoreSheets() {
    }

    /** Draws what is asked over the page of {@code item}, when anything is. */
    static void paint(final MobileCanvas c, final MobileFrame f, final Item item, final IAppKit kit,
                      final HomeGrid.IPainter icons, final boolean round, final boolean night) {
        final StoreState at = StoreDraw.at(f);
        if (at.sheet() == Sheet.NO_ROOM) {
            noRoom(c, f, item, kit);
        } else if (at.sheet() == Sheet.ASKS) {
            asks(c, f, item, icons, round, night);
        }
    }

    /** Says in {@code kit}'s own question that {@code item} does not fit, and where room is made for it. */
    static void noRoom(final MobileCanvas c, final MobileFrame f, final Item item, final IAppKit kit) {
        final long left = StoreShelf.megabytes(f.model(), Math.max(0L,
                PortableStorage.capacity(f.model()) - f.room().all()));
        kit.dialog(c, StoreWords.say(StoreWords.NO_ROOM), StoreWords.say(StoreWords.NO_ROOM_SAYS.with(item.name(),
                StoreWords.size(item.kilobytes()), StoreWords.megabytes(left))),
                new IAppKit.Entry(StoreWords.say(StoreWords.NOT_NOW), MobileTap.BACK),
                new IAppKit.Entry(StoreWords.say(StoreWords.FREE_UP.with(StoreWords.megabytes(
                        StoreShelf.missing(f, item)))), MobileTap.SETTINGS));
    }

    private static void asks(final MobileCanvas c, final MobileFrame f, final Item item, final HomeGrid.IPainter icons,
                             final boolean round, final boolean night) {
        final Colours k = COLOURS.get();
        final int ground = night ? k.nightCard() : k.white();
        final int ink = night ? k.nightInk() : k.ink();
        final int accent = round ? k.green() : k.lime();
        final float w = c.width();
        final float wide = Math.min(w - 18, 150);
        final float x = (w - wide) / 2;
        final float h = 56 + item.needs().size() * 22;
        final float y = (c.height() - h) / 2;
        c.forgetPresses();
        c.rect(0, 0, w, c.height(), k.dim());
        c.press(0, 0, w, c.height(), MobileTap.BACK);
        c.rounded(x, y, wide, h, round ? 6 : 1, ground, null);
        c.press(x, y, wide, h, MobileTap.run(() -> {
        }));
        icons.icon(c, item.glyph(), x + 5, y + 5, 22);
        c.text(item.name(), x + 30, y + 7, ink, N, Align.LEFT, false, wide - 34);
        c.text(StoreWords.say(StoreWords.NEEDS_ACCESS), x + 30, y + 17, k.soft(), S, Align.LEFT, false, wide - 34);
        c.rect(x, y + 30, wide, 0.5F, k.line());
        float at = y + 36;
        for (final StoreNeed need : item.needs()) {
            c.glyph(switch (need) {
                case PLACE -> PLACE;
                case WIFI -> NETWORK;
                case CAMERA -> CAMERA;
            }, x + 6, at + 1, accent, 1.5F);
            c.text(StoreWords.say(need.asked()), x + 22, at, ink, S, Align.LEFT, false, wide - 26);
            c.text(StoreWords.say(need.why()), x + 22, at + 9, k.soft(), T, Align.LEFT, false, wide - 26);
            at += 22;
        }
        final UUID device = StoreDraw.device(f);
        final String yes = StoreWords.say(StoreWords.ACCEPT_CAPS);
        final float yesW = Math.max(32, c.width(yes, S) + 10);
        final float foot = y + h - 17;
        c.rounded(x + wide - yesW - 5, foot, yesW, 13, round ? 6 : 1, accent, null);
        c.text(yes, x + wide - 5 - yesW / 2, foot + 3.5F, k.white(), S, Align.CENTRE, false);
        if (device != null) {
            c.press(x + wide - yesW - 5, foot, yesW, 13, MobileTap.run(() -> {
                StoreDraw.at(f).sheet(Sheet.NONE);
                StoreShelf.send(device, item, false);
            }));
        }
        final String no = StoreWords.say(StoreWords.CANCEL_CAPS);
        final float noW = c.width(no, S);
        c.text(no, x + wide - yesW - 13 - noW, foot + 3.5F, k.soft(), S);
        c.press(x + wide - yesW - 18 - noW, foot, noW + 10, 13, MobileTap.BACK);
    }

    /** The question's colours, as the palette above names them. */
    private record Colours(int white, int dim, int ink, int soft, int line, int lime, int green, int nightCard,
                           int nightInk) {
    }
}
