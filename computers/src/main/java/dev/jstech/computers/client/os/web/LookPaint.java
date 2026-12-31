/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.PixTexture;
import dev.jstech.computers.internet.web.css.Style;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Paints what a page's own look asks for besides its words (computers/docs/design/internet.md): the ground of a box, in
 * a colour, a gradient or a picture laid over it, and its edges. A computer's browsers and a portable's paint alike.
 */
public final class LookPaint {

    private LookPaint() {
    }

    /** A box's ground and its edges. */
    public static void box(final GuiGraphics g, final Style style, final PagePictures pictures, final int x,
                           final int y, final int w, final int h) {
        ground(g, style.box().ground(), pictures, x, y, w, h, x, y);
        final Style.Sides wide = style.box().border();
        final Style.Sides inks = style.box().edges();
        g.fill(x, y, x + w, y + wide.top(), inks.top());
        g.fill(x, y + h - wide.bottom(), x + w, y + h, inks.bottom());
        g.fill(x, y + wide.top(), x + wide.left(), y + h - wide.bottom(), inks.left());
        g.fill(x + w - wide.right(), y + wide.top(), x + w, y + h - wide.bottom(), inks.right());
    }

    /** A ground, its picture laid from the corner at {@code (fromX, fromY)} when it is repeated. */
    public static void ground(final GuiGraphics g, final Style.Ground ground, final PagePictures pictures, final int x,
                              final int y, final int w, final int h, final int fromX, final int fromY) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (ground.colour() == ground.foot()) {
            g.fill(x, y, x + w, y + h, ground.colour());
        } else if (ground.across()) {
            for (int i = 0; i < w; i++) {
                g.fill(x + i, y, x + i + 1, y + h, between(ground.colour(), ground.foot(), i, w - 1));
            }
        } else {
            g.fillGradient(x, y, x + w, y + h, ground.colour(), ground.foot());
        }
        if (ground.picture().isEmpty()) {
            return;
        }
        final PixTexture sent = pictures.sent(ground.picture());
        if (sent != null && ground.tiled()) {
            sent.tile(g, x, y, w, h, fromX, fromY);
        } else if (sent != null) {
            covered(g, sent, x, y, w, h);
        } else {
            pictures.draw(g, ground.picture(), x, y, w, h);
        }
    }

    /* A picture over the whole of a box in its own shape, what does not fit left out at both ends. */
    private static void covered(final GuiGraphics g, final PixTexture sent, final int x, final int y, final int w,
                                final int h) {
        final float scale = Math.max(w / (float) sent.width(), h / (float) sent.height());
        final int partW = Math.clamp(Math.round(w / scale), 1, sent.width());
        final int partH = Math.clamp(Math.round(h / scale), 1, sent.height());
        g.blit(sent.id(), x, y, w, h, (sent.width() - partW) / 2, (sent.height() - partH) / 2, partW, partH,
                sent.width(), sent.height());
    }

    private static int between(final int from, final int to, final int at, final int last) {
        int out = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            final int a = from >>> shift & 0xFF;
            final int b = to >>> shift & 0xFF;
            out |= a + (b - a) * at / Math.max(1, last) << shift;
        }
        return out;
    }
}
