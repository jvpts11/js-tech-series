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
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The tiles the modern browsers' new tabs and favourites show (computers/docs/design/internet.md): the network's
 * sites by the names the ready-made ones are put on, each a square with its first letter and its name under it.
 */
@TextHolder
public final class Tiles {

    static final TextKey MIRROR = TextKey.of("jsc.browser.tile.mirror", "Mirror");
    static final TextKey STATUS = TextKey.of("jsc.browser.tile.status", "Status");
    static final TextKey SHOP = TextKey.of("jsc.browser.tile.shop", "Shop");
    static final TextKey WIKI = TextKey.of("jsc.browser.tile.wiki", "Wiki");
    static final TextKey BOARD = TextKey.of("jsc.browser.tile.board", "Board");
    /** The network's sites as the tiles name them, and where each leads; a portable's favourites list the same. */
    public static final List<Tile> SITES = List.of(new Tile(MIRROR, "http://mirror/"),
            new Tile(STATUS, "http://status/"), new Tile(SHOP, "http://shop/"), new Tile(WIKI, "http://wiki/"),
            new Tile(BOARD, "http://board/"));
    private static final int SIZE = 52;
    private static final int GAP = 8;

    private Tiles() {
    }

    /** A site's tile: its name and where it leads. */
    public record Tile(TextKey name, String url) {
    }

    /** Draws {@code count} of the sites' tiles in a row centred on {@code cx}; what can be clicked. */
    static List<PageButton> draw(final GuiGraphics g, final Font font, final int cx, final int y, final int count,
                                 final int face, final int ink, final int accent) {
        final List<Tile> shown = SITES.subList(0, Math.min(count, SITES.size()));
        final int total = shown.size() * SIZE + (shown.size() - 1) * GAP;
        int x = cx - total / 2;
        final List<PageButton> out = new ArrayList<>();
        for (final Tile tile : shown) {
            final BrowserLayout.Box box = new BrowserLayout.Box(x, y, SIZE, SIZE);
            g.fill(x, y, x + SIZE, y + SIZE, face);
            g.fill(x + SIZE / 2 - 8, y + 8, x + SIZE / 2 + 8, y + 24, accent);
            final String name = GameText.resolve(tile.name());
            Draw.textCentered(g, font, name.substring(0, 1), x + SIZE / 2, y + 12, face);
            ChromeKit.fitted(g, font, name, x + Math.max(2, (SIZE - font.width(name)) / 2), y + SIZE - 14, SIZE - 4,
                    ink);
            out.add(new PageButton(box, PageButton.Action.OPEN, tile.url()));
            x += SIZE + GAP;
        }
        return out;
    }
}
