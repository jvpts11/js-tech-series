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
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The Frames Marketplace (computers/docs/design/wireless.md): deep blue, each program in a hexagon, the one picked lit,
 * the soft keys opening it and searching; its page; and, with a memory card in the device, the question of where the
 * program goes, which goes on to say how much of it is copied.
 */
@PaletteHolder
final class PocketMarket {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/marketplace",
            new Colours(0xFFFFFFFF, 0xFF0E4A6A, 0xFF04121E, 0xFFD8F0FF, 0xFF8AC4E0, 0xFF3A9AC8, 0xFF1A5A8A, 0xFFA8E0FF,
                    0x50FFFFFF, 0x24FFFFFF, 0x38FFFFFF, 0xFFB8DCF0, 0xFFFFD24A, 0xFFE4F2FA, 0xFF5A9AB8, 0x70000000,
                    0xFF0A1A28, 0xFFF4F6F8, 0xFF2C5C8A, 0xFF143A5E, 0xFF1C2430, 0xFF3A5A7A, 0xFF1A6AB8, 0xFF5A6A7A,
                    0xFF8A98A8, 0xFF7AD46A, 0xFF2F9A2A));
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;
    private static final float LARGE = 3.0F;
    private static final float ROW = 31;
    private static final float ICON = 16;
    private static final double SIXTH = Math.PI / 3;

    private PocketMarket() {
    }

    /** Draws the store between the title bar's foot and the soft keys'; says what the soft keys do. */
    static Keys paint(final MobileCanvas c, final MobileFrame f, final float top, final float foot,
                      final HomeGrid.IPainter icons, final IAppKit kit) {
        final Colours k = COLOURS.get();
        c.gradient(0, top, c.width(), foot - top, k.groundTop(), k.groundFoot());
        final Item open = StoreDraw.open(f);
        if (open == null) {
            return list(c, f, top, foot, icons);
        }
        page(c, f, open, top, foot, icons);
        final Sheet sheet = StoreDraw.at(f).sheet();
        if (sheet == Sheet.WHERE) {
            return where(c, f, open, top, foot);
        }
        if (sheet == Sheet.NO_ROOM) {
            StoreSheets.noRoom(c, f, open, kit);
        }
        return new Keys(switch (open.does()) {
            case OPEN -> StoreWords.say(StoreWords.OPEN);
            case UPDATE -> StoreWords.say(StoreWords.UPDATE);
            case COMING -> StoreWords.say(StoreWords.CANCEL);
            case NEWER -> StoreWords.say(StoreWords.NEWER);
            case GET -> StoreWords.say(StoreWords.INSTALL);
        }, StoreShelf.tap(f, open), StoreWords.say(StoreWords.BACK), MobileTap.BACK);
    }

    private static Keys list(final MobileCanvas c, final MobileFrame f, final float top, final float foot,
                             final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final float w = c.width();
        final List<Item> items = StoreShelf.items(f, at);
        c.text(StoreWords.say(StoreWords.MARKETPLACE), 6, top + 5, k.name(), LARGE, Align.LEFT, false, w - 12);
        final String note = StoreShelf.note(f);
        if (at.focused() || !at.search().isEmpty()) {
            c.rect(6, top + 19, w - 12, 10, k.white());
            final float wide = c.text(at.search(), 9, top + 21, k.ink(), S, Align.LEFT, false, w - 24);
            if (at.focused()) {
                c.rect(9 + wide + 0.5F, top + 20.5F, 0.5F, 7, k.ink());
            }
        } else {
            c.text(!note.isEmpty() ? note : f.mirror() ? StoreWords.say(StoreWords.PROGRAMS.of(items.size(),
                    MobileParts.network(f), items.size())) : StoreWords.say(MobileTexts.MIRROR_OUT_OF_REACH), 7,
                    top + 20, k.soft(), S, Align.LEFT, false, w - 14);
        }
        float y = top + 32;
        final int rows = Math.max(1, (int) ((foot - y) / ROW));
        final int from = StoreDraw.firstRow(f, items.size(), rows);
        // The first shown is the one picked until another is touched, as the soft key opens the one picked.
        final int chosen = Math.clamp(at.part(), from, Math.max(from, Math.min(items.size(), from + rows) - 1));
        for (int n = from; n < items.size() && n < from + rows; n++) {
            final int row = n;
            final Item item = items.get(n);
            final boolean lit = n == chosen;
            if (lit) {
                c.gradient(3, y, w - 6, 29, k.litTop(), k.litFoot());
                c.rect(3, y, w - 6, 1, k.litEdge());
            }
            hexagon(c, 21, y + 14.5F, 13, lit ? k.hexLit() : k.hexDim());
            final float icon = item.byPlayer() ? 0.8F * ICON : ICON;
            icons.icon(c, item.glyph(), 21 - icon / 2, y + 14.5F - icon / 2, icon);
            c.text(item.name(), 40, y + 5, k.white(), N, Align.LEFT, false, w - 46);
            c.text(StoreWords.say(StoreWords.KIND_AND_SIZE.with(item.byPlayer() ? item.maker()
                    : StoreWords.say(item.kind().word()), says(item))), 40, y + 17, k.says(), S, Align.LEFT, false,
                    w - 46);
            c.press(3, y, w - 6, 29, lit && StoreDraw.page(f, item) != null ? StoreDraw.page(f, item)
                    : MobileTap.run(() -> at.part(row)));
            y += ROW;
        }
        if (items.isEmpty()) {
            StoreDraw.para(c, StoreWords.nothing(at, f.mirror()), 8, y, w - 16, k.says(), S, StoreDraw.SMALL_STEP, 4);
        }
        return new Keys(StoreWords.say(StoreWords.OPEN), items.isEmpty() ? null : StoreDraw.page(f, items.get(chosen)),
                StoreWords.say(StoreWords.SEARCH), StoreDraw.to(f, Tab.SEARCH));
    }

    private static String says(final Item item) {
        return switch (item.does()) {
            case OPEN -> StoreWords.say(StoreWords.INSTALLED);
            case UPDATE -> StoreWords.say(StoreWords.UPDATE);
            case NEWER -> StoreWords.say(StoreWords.NEWER);
            case COMING -> StoreWords.say(StoreWords.PERCENT.with(Math.round(item.share() * 100)));
            case GET -> StoreWords.size(item.kilobytes());
        };
    }

    private static void page(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                             final float foot, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        StoreDraw.scrolled(c, f, top, foot, from -> {
            hexagon(c, 25, from + 25, 21, k.hexPage());
            // A player's own icon is a whole square, so it stands smaller to keep inside the hexagon.
            final float icon = item.byPlayer() ? 1.6F * ICON : 2 * ICON;
            icons.icon(c, item.glyph(), 25 - icon / 2, from + 25 - icon / 2, icon);
            final float room = w - 56;
            c.text(item.name(), 52, from + 7, k.white(), N, Align.LEFT, true, room);
            c.text(item.byPlayer() ? item.maker() : StoreWords.say(item.kind().word()), 52, from + 18, k.soft(), S,
                    Align.LEFT, false, room);
            c.text(StoreWords.say(StoreWords.VERSION_OF.with(item.version())) + "    "
                    + StoreWords.size(item.kilobytes()), 52, from + 26, k.says(), S, Align.LEFT, false, room);
            if (item.does() == Does.COMING) {
                c.rect(52, from + 36, room, 6, k.edge());
                c.gradient(52.5F, from + 36.5F, (room - 1) * item.share(), 5, k.greenTop(), k.greenFoot());
            } else {
                c.text(StoreWords.say(item.installed() ? StoreWords.INSTALLED : StoreWords.FREE), 52, from + 35,
                        k.gold(), S);
            }
            float y = StoreDraw.para(c, item.about(), 6, from + 51, w - 12, k.words(), S, 8, 8) + 4;
            final float x = item.byPlayer() ? 6 : 66;
            if (!item.byPlayer()) {
                StorePreviews.of(item.app()).stream().findFirst().ifPresent(picture -> StoreDraw.picture(c, picture, 6,
                        pictureY(from, c, item), 52, 76, k.edge()));
            }
            c.text(StoreWords.say(StoreWords.NEEDS), x, y + 2, k.soft(), S);
            final float ny = StoreDraw.para(c, StoreWords.allNeeds(item.needs()), x, y + 11, w - x - 6, k.white(), S, 8,
                    3);
            c.text(StoreWords.say(StoreWords.FROM), x, ny + 5, k.soft(), S);
            c.text(item.byPlayer() ? item.maker() : StoreWords.say(StoreWords.MIRROR), x, ny + 14, k.white(), S,
                    Align.LEFT, false, w - x - 6);
            y = Math.max(ny + 26, item.byPlayer() ? 0 : y + 80);
            final UUID device = StoreDraw.device(f);
            if (item.removable() && item.does() != Does.COMING && device != null) {
                final String word = StoreWords.say(StoreWords.UNINSTALL);
                c.text(word, x, ny + 27, k.gold(), S);
                c.press(x - 3, ny + 24, c.width(word, S) + 8, 12, StoreShelf.uninstall(device, item));
                y = Math.max(y, ny + 38);
            }
            return y;
        });
    }

    /* Where a program's picture stands: under its words, which take as many lines as they need. */
    private static float pictureY(final float from, final MobileCanvas c, final Item item) {
        return from + 55 + Math.min(8, c.wrap(item.about(), c.width() - 12, S).size()) * 8;
    }

    /*
     * Where the program goes: the device's own storage or its memory card, with what each has free; once it is chosen,
     * how much has been copied.
     */
    private static Keys where(final MobileCanvas c, final MobileFrame f, final Item item, final float top,
                              final float foot) {
        final Colours k = COLOURS.get();
        final StoreState at = StoreDraw.at(f);
        final UUID device = StoreDraw.device(f);
        final float w = c.width();
        c.forgetPresses();
        c.rect(0, top, w, foot - top, k.veil());
        final float y = top + 30;
        c.rect(7, y, w - 14, 106, k.frame());
        c.rect(8, y + 1, w - 16, 104, k.box());
        c.gradient(8, y + 1, w - 16, 13, k.headTop(), k.headFoot());
        c.text(StoreWords.say(StoreWords.INSTALL_NAMED.with(item.name())), 12, y + 4, k.white(), N, Align.LEFT, false,
                w - 24);
        c.text(StoreWords.say(StoreWords.CHOOSE_WHERE), 13, y + 19, k.ink(), N, Align.LEFT, false, w - 26);
        final boolean coming = item.does() == Does.COMING;
        final long[] left = left(f);
        for (int n = 0; n < 2; n++) {
            final boolean card = n == 1;
            final float ry = y + 33 + n * 20;
            c.ring(19, ry + 5, 5, 1, k.ring());
            if (at.card() == card) {
                c.disc(19, ry + 5, 2.6F, k.dot());
            }
            c.text(StoreWords.say(card ? StoreWords.STORAGE_CARD : StoreWords.DEVICE), 29, ry, k.ink(), N, Align.LEFT,
                    false, w - 42);
            c.text(StoreWords.say(StoreWords.LEFT.with(StoreWords.megabytes(left[n]))), 29, ry + 10, k.dim(), S,
                    Align.LEFT, false, w - 42);
            if (!coming) {
                c.press(8, ry - 2, w - 16, 19, MobileTap.run(() -> at.card(card)));
            }
        }
        if (coming) {
            c.rect(13, y + 78, w - 26, 9, k.barEdge());
            c.rect(13.5F, y + 78.5F, w - 27, 8, k.white());
            // Blocks, as every bar of Frames filled in its day.
            final int blocks = (int) ((w - 30) / 6.6F);
            for (int n = 0; n < Math.round(blocks * item.share()); n++) {
                c.gradient(15 + n * 6.6F, y + 80, 5.4F, 5, k.greenTop(), k.greenFoot());
            }
            c.text(StoreWords.say(StoreWords.COPYING.with(Math.round(item.share() * 100))), 13, y + 91, k.dim(), S);
            return new Keys(StoreWords.say(StoreWords.HIDE), MobileTap.BACK, StoreWords.say(StoreWords.CANCEL),
                    device == null ? null : StoreShelf.cancel(device, item));
        }
        if (item.installed()) {
            // It is here: the question is over.
            at.sheet(Sheet.NONE);
        }
        return new Keys(StoreWords.say(StoreWords.INSTALL), device == null ? null
                : MobileTap.run(() -> StoreShelf.send(device, item, at.card())), StoreWords.say(StoreWords.CANCEL),
                MobileTap.BACK);
    }

    /*
     * What is free on the device itself and on its memory card, in megabytes. What a device keeps fills its own
     * storage first, as its system's own room does, and the card with what is left over.
     */
    private static long[] left(final MobileFrame f) {
        final PortableModel model = f.model();
        final long free = StoreShelf.megabytes(model, Math.max(0L, PortableStorage.capacity(model) - f.room().all()));
        final long card = Math.min(free, model.cardMb());
        return new long[] {free - card, card};
    }

    /* A hexagon standing on its point, {@code r} from its middle to its corners. */
    private static void hexagon(final MobileCanvas c, final float cx, final float cy, final float r, final int argb) {
        final float half = (float) (r * Math.cos(SIXTH / 2));
        for (float dy = -r; dy < r; dy += 0.5F) {
            final float far = Math.abs(dy + 0.25F);
            final float wide = far <= r / 2 ? half : half * (r - far) / (r / 2);
            c.rect(cx - wide, cy + dy, 2 * wide, 0.5F, argb);
        }
    }

    /** What the soft keys say and do. */
    record Keys(String left, @Nullable MobileTap leftTap, String right, @Nullable MobileTap rightTap) {
    }

    /** The Marketplace's colours, as the palette above names them. */
    private record Colours(int white, int groundTop, int groundFoot, int name, int soft, int litTop, int litFoot,
                           int litEdge, int hexLit, int hexDim, int hexPage, int says, int gold, int words, int edge,
                           int veil, int frame, int box, int headTop, int headFoot, int ink, int ring, int dot,
                           int dim, int barEdge, int greenTop, int greenFoot) {
    }
}
