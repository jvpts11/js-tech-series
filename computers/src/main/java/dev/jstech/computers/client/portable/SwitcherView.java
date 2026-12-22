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
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The apps last open on a portable, side by side as cards (computers/docs/design/wireless.md), each a live picture of
 * where it was left: dragged from side to side, a card opens its app again, and one thrown up off the screen closes
 * it. qOS's cards of 2013 stand apart with their icons under them; those of 2017 lie one over the other; Droidix's
 * have their icons at the top and a word that closes them all.
 */
@PaletteHolder
@TextHolder
final class SwitcherView {

    private static final TextKey NONE = TextKey.of("jsc.mobile.switcher.none", "No apps open");
    private static final TextKey CLOSE_ALL = TextKey.of("jsc.mobile.switcher.close_all", "Close all");
    /** What is behind the cards, and their names. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/switcher",
            new Colours(0x8C000000, 0xFFFFFFFF, 0x50000000));
    private static final float CARD = 0.62F;
    private static final float ICON = 12;

    private SwitcherView() {
    }

    /** Draws the cards of {@code f}'s device over what is already drawn, as {@code style} has them. */
    static void paint(final MobileCanvas c, final MobileFrame f, final IMobileLook look, final Style style,
                      final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        c.rect(0, 0, w, h, k.veil());
        // A touch beside the cards goes home, as it did on the real ones.
        c.press(0, 0, w, h, MobileTap.HOME);
        final MobileSession session = f.session();
        final List<OpenApp> apps = session == null ? List.of() : session.recent().stream()
                .filter(app -> app.byPlayer() ? f.owned().stream().anyMatch(own -> own.card().id().equals(app.own()))
                        : app.app().partOfTheSystem() || f.installed().contains(app.app())).toList();
        if (session == null || apps.isEmpty()) {
            c.text(MobileTexts.say(NONE), w / 2, h / 2, k.words(), MobileCanvas.SMALL, Align.CENTRE, false);
            return;
        }
        final float cardW = w * CARD;
        final float cardH = h * CARD;
        final float pitch = style == Style.OVERLAPPED ? cardW * 0.55F : cardW + 10;
        final MobileScroll scroll = session.scrolling();
        scroll.limit((apps.size() - 1) * pitch, !MotionClock.reduced());
        final float at = scroll.at(MotionClock.now());
        final float y = (h - cardH) / 2 + (style == Style.NAMED_UNDER ? -6 : 6);
        // The last one open is on top, the others behind it to its left where they lie one over the other.
        for (int n = apps.size() - 1; n >= 0; n--) {
            final OpenApp app = apps.get(n);
            final float x = (w - cardW) / 2 - n * pitch + at;
            if (x > w || x + cardW < 0) {
                continue;
            }
            card(c, f, look, new Card(app, x, y, cardW, cardH), k);
            final HomeTile tile = HomeTile.of(app, f);
            final boolean under = style == Style.NAMED_UNDER;
            final float iconY = under ? y + cardH + 5 : y - ICON - 4;
            icons.icon(c, tile.glyph(), under ? x + cardW / 2 - ICON / 2 : x, iconY, ICON);
            c.text(c.fit(tile.label(), cardW - ICON - 4, MobileCanvas.SMALL), under ? x + cardW / 2 : x + ICON + 4,
                    under ? iconY + ICON + 3 : iconY + 3, k.words(), MobileCanvas.SMALL,
                    under ? Align.CENTRE : Align.LEFT, false);
        }
        if (style == Style.CLOSED_TOGETHER) {
            final String word = MobileTexts.say(CLOSE_ALL);
            final float wide = c.width(word, MobileCanvas.SMALL) + 14;
            c.rounded(w / 2 - wide / 2, h - 22, wide, 13, 6, k.pill(), null);
            c.text(word, w / 2, h - 18.5F, k.words(), MobileCanvas.SMALL, Align.CENTRE, false);
            c.press(w / 2 - wide / 2, h - 22, wide, 13, MobileTap.run(() -> {
                session.forgetAll();
                session.tap(MobileTap.HOME, PacketDistributor::sendToServer);
            }));
        }
    }

    /* A card: its app as it was left, small, opening it again; thrown up by a finger that starts on it. */
    private static void card(final MobileCanvas c, final MobileFrame f, final IMobileLook look, final Card card,
                             final Colours k) {
        c.rounded(card.x() - 1.5F, card.y() - 1.5F, card.w() + 3, card.h() + 3, 4, k.pill(), null);
        c.into(card.x(), card.y(), card.w(), card.h(), () -> look.paint(c, f.on(MobilePage.APP, card.app())));
        c.press(card.x(), card.y(), card.w(), card.h(), MobileTap.open(card.app()));
    }

    /** How a look's cards stand. */
    enum Style {
        /** Apart, each with its icon and its name under it. */
        NAMED_UNDER,
        /** One over the other, each with its icon and its name at its top. */
        OVERLAPPED,
        /** Apart, named at the top, with a word that closes them all. */
        CLOSED_TOGETHER
    }

    /* A card's app, and where it stands. */
    private record Card(OpenApp app, float x, float y, float w, float h) {
    }

    /** The cards' colours, as the palette above names them. */
    private record Colours(int veil, int words, int pill) {
    }
}
