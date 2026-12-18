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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The page a modern browser draws for what went wrong (computers/docs/design/internet.md), as Chromo's and Ledge's
 * are: a picture, a large heading, what happened in a line or two, the error's code, and its buttons, the last one
 * filled.
 */
final class ModernPages {

    private ModernPages() {
    }

    /** The page's colours: its ground, heading, words, the accent its main button is filled with, a button's edge. */
    record Look(int ground, int ink, int dim, int accent, int edge, int onAccent) {
    }

    /** A button of the page and what it does. */
    record Choice(String label, PageButton.Action action) {
    }

    /** Draws the page on {@code page}; its buttons. */
    static List<PageButton> draw(final GuiGraphics g, final Font font, final BrowserLayout.Box page, final Look look,
                                 final String[] icon, final int iconColour, final String heading,
                                 final List<String> lines, final String code, final List<Choice> choices) {
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), look.ground());
        final int x = page.x() + Math.min(80, page.width() / 6);
        final int width = page.width() - (x - page.x()) - 30;
        ChromeKit.glyph(g, icon, x, page.y() + 24, 4, iconColour);
        Draw.textScaled(g, font, heading, x, page.y() + 64, look.ink(), 1.5f);
        int y = page.y() + 86;
        for (final String line : lines) {
            y = ChromeKit.wrapped(g, font, line, x, y, width, look.dim()) + 2;
        }
        if (!code.isEmpty()) {
            Draw.text(g, font, code, x, y + 4, look.dim());
            y += 16;
        }
        final List<PageButton> out = new ArrayList<>();
        int bx = x;
        for (int i = 0; i < choices.size(); i++) {
            final Choice choice = choices.get(i);
            final boolean main = i == choices.size() - 1;
            final BrowserLayout.Box box = new BrowserLayout.Box(bx, y + 10, font.width(choice.label()) + 16, 15);
            if (main) {
                g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), look.accent());
            } else {
                ChromeKit.field(g, box, look.ground(), look.edge());
            }
            Draw.text(g, font, choice.label(), box.x() + 8, box.y() + 4, main ? look.onAccent() : look.accent());
            out.add(PageButton.of(box, choice.action()));
            bx += box.width() + 8;
        }
        return out;
    }
}
