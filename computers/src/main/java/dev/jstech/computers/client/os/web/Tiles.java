/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * How a browser's own pages offer the network's sites (computers/docs/design/internet.md): the modern ones' new tabs
 * as tiles, each a square with its first letter and its name under it, and the older ones' as links. Only the sites
 * that answer are offered, by what each calls itself.
 */
@TextHolder
public final class Tiles {

    /** In place of the sites on a network where no server has a page. */
    public static final TextKey NO_SITES = TextKey.of("jsc.browser.no_sites",
            "No server of this network has a page yet. Put one up and it shows here.");
    private static final int SIZE = 52;
    private static final int GAP = 8;
    private static final int NONE_W = 230;

    private Tiles() {
    }

    /** Draws the tiles of the first {@code count} sites in a row centred on {@code cx}; what can be clicked. */
    static List<PageButton> draw(final GuiGraphics g, final Font font, final int cx, final int y,
                                 final List<BrowserEngine.Site> sites, final int count, final int face, final int ink,
                                 final int accent) {
        if (sites.isEmpty()) {
            ChromeKit.wrapped(g, font, GameText.resolve(NO_SITES), cx - NONE_W / 2, y + 8, NONE_W, ink);
            return List.of();
        }
        final List<BrowserEngine.Site> shown = sites.subList(0, Math.min(count, sites.size()));
        final int total = shown.size() * SIZE + (shown.size() - 1) * GAP;
        int x = cx - total / 2;
        final List<PageButton> out = new ArrayList<>();
        for (final BrowserEngine.Site site : shown) {
            final BrowserLayout.Box box = new BrowserLayout.Box(x, y, SIZE, SIZE);
            g.fill(x, y, x + SIZE, y + SIZE, face);
            g.fill(x + SIZE / 2 - 8, y + 8, x + SIZE / 2 + 8, y + 24, accent);
            Draw.textCentered(g, font, site.name().substring(0, 1), x + SIZE / 2, y + 12, face);
            ChromeKit.fitted(g, font, site.name(), x + Math.max(2, (SIZE - font.width(site.name())) / 2),
                    y + SIZE - 14, SIZE - 4, ink);
            out.add(new PageButton(box, PageButton.Action.OPEN, site.url()));
            x += SIZE + GAP;
        }
        return out;
    }

    /**
     * Writes the sites as underlined links, a line each from ({@code x}, {@code y}) down to {@code foot}, or that there
     * is none, adding what can be clicked to {@code out}; where the next line goes.
     */
    static int links(final GuiGraphics g, final Font font, final int x, final int y, final int wide, final int foot,
                     final List<BrowserEngine.Site> sites, final int link, final int ink,
                     final List<PageButton> out) {
        if (sites.isEmpty()) {
            return ChromeKit.wrapped(g, font, GameText.resolve(NO_SITES), x, y, wide, ink);
        }
        int at = y;
        for (final BrowserEngine.Site site : sites) {
            if (at + 10 > foot) {
                break;
            }
            final String word = Texts.clip(font, site.name(), wide);
            Draw.text(g, font, word, x, at, link);
            g.fill(x, at + 9, x + font.width(word), at + 10, link);
            out.add(new PageButton(new BrowserLayout.Box(x, at, font.width(word), 10), PageButton.Action.OPEN,
                    site.url()));
            at += 14;
        }
        return at;
    }
}
