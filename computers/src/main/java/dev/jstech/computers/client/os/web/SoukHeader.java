/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * OpenSouk's header, on every page: its mark and name, the search box, Sell something, and the account signed in
 * with its orders, or Sign in.
 */
final class SoukHeader {

    private static final int SEARCH_X = 113;
    private static final int SELL_W = 77;
    private static final int BOX_H = 16;
    /** The widest an account's name is shown in the header, cut past it. */
    private static final int MOST_NAME_W = 80;

    private SoukHeader() {
    }

    static void draw(final SoukPage page, final GuiGraphics g, final Font font, final int x, final int y,
                     final int w) {
        final SoukLook.Colours c = SoukLook.c();
        g.fill(x, y, x + w, y + SoukLook.HEADER_H, c.card());
        g.fill(x, y + SoukLook.HEADER_H - 1, x + w, y + SoukLook.HEADER_H, c.edge());
        SoukLook.logo(g, x + 12, y + 7);
        Draw.textScaled(g, font, GameText.resolve(SoukTexts.SITE), x + 33, y + 9, c.souk(), SoukLook.BIG);
        page.hit("home", x + 10, y + 4, 95, 20, () -> page.go("/"));
        final int right = x + w;
        // Laid from the right: Orders, the account's name, then the Sell button; the search box takes what is left.
        final String orders = GameText.resolve(SoukTexts.ORDERS);
        final int ox = right - 6 - font.width(orders);
        final String name = page.signedIn() ? Texts.clip(font, page.view().account(), MOST_NAME_W) : "";
        final int nx = ox - 6 - font.width(name);
        final int sellX = page.signedIn() ? Math.min(right - 157, nx - 6 - SELL_W) : right - 157;
        final int searchW = Math.max(60, sellX - 10 - (x + SEARCH_X));
        final SoukField search = page.field("search", 64, false);
        g.fill(x + SEARCH_X, y + 7, x + SEARCH_X + searchW, y + 7 + BOX_H, c.search());
        Draw.outline(g, x + SEARCH_X, y + 7, searchW, BOX_H, search.focused() ? c.souk() : c.edge());
        SoukLook.glass(g, x + SEARCH_X + 6, y + 12);
        final String typed = search.text();
        if (typed.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SoukTexts.SEARCH), searchW - 26), x + SEARCH_X + 19,
                    y + 11, c.dim());
        } else {
            final String shown = SoukLook.clipEnd(font, typed, searchW - 26);
            Draw.text(g, font, shown, x + SEARCH_X + 19, y + 11, c.ink());
            if (search.focused() && page.caret()) {
                final int cx = x + SEARCH_X + 19 + font.width(shown);
                g.fill(cx, y + 10, cx + 1, y + 19, c.ink());
            }
        }
        page.hit("search", x + SEARCH_X, y + 7, searchW, BOX_H, () -> {
        });
        page.onEnter("search", () -> page.search(search.text()));
        SoukLook.button(g, font, GameText.resolve(SoukTexts.SELL), sellX, y + 7, SELL_W, BOX_H, true);
        page.hit("sell", sellX, y + 7, SELL_W, BOX_H, () -> page.go(page.signedIn() ? "/sell" : "/join"));
        if (page.signedIn()) {
            Draw.text(g, font, orders, ox, y + 11, c.ink());
            page.hit("orders", ox - 2, y + 7, font.width(orders) + 4, BOX_H, () -> page.go("/orders"));
            Draw.text(g, font, name, nx, y + 11, c.ink());
            page.hit("account", nx - 2, y + 7, font.width(name) + 4, BOX_H, () -> page.go("/account"));
        } else {
            final String signIn = GameText.resolve(SoukTexts.SIGN_IN);
            final int sx = sellX + SELL_W + 12;
            Draw.text(g, font, signIn, sx, y + 11, c.souk());
            page.hit("signin", sx - 2, y + 7, font.width(signIn) + 4, BOX_H, () -> page.go("/signin"));
        }
    }
}
