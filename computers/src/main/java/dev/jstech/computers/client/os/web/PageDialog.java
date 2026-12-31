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
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * The dialog the browsers of the Vintage and the Legacy put up over the page for what went wrong
 * (computers/docs/design/internet.md): its title bar, its picture, its lines, its buttons, as Mosaik, Netscope and
 * Expedition show them.
 */
final class PageDialog {

    private PageDialog() {
    }

    /** The colours a dialog is drawn in: its face and edges, its title bar and the words on it, its ink. */
    record Look(int face, int light, int dark, int title, int titleInk, int ink) {
    }

    /** A button of the dialog, and what it does. */
    record Choice(String label, PageButton.Action action) {
    }

    /** Draws the dialog in the middle of {@code page}; its buttons, to be clicked. */
    static List<PageButton> draw(final GuiGraphics g, final Font font, final BrowserLayout.Box page, final Look look,
                                 final String title, final String[] icon, final int iconColour,
                                 final List<String> lines, final List<Choice> choices) {
        int wide = font.width(title) + 40;
        for (final String line : lines) {
            wide = Math.max(wide, font.width(line) + 52);
        }
        // the buttons stand at the dialog's foot, right-aligned, six pixels apart
        int buttons = -6;
        for (final Choice choice : choices) {
            buttons += font.width(choice.label()) + 14 + 6;
        }
        wide = Math.min(page.width() - 8, Math.max(wide, buttons + 24));
        // A sentence longer than the page is broken over as many lines as it takes, and the dialog is as tall as them.
        final List<FormattedCharSequence> rows = new ArrayList<>();
        for (final String line : lines) {
            rows.addAll(font.split(Component.literal(line), Math.max(20, wide - 46)));
        }
        final int high = 26 + 10 * rows.size() + 22;
        final int x = page.x() + (page.width() - wide) / 2;
        final int y = page.y() + Math.max(4, (page.height() - high) / 2);
        ChromeKit.bevel(g, new BrowserLayout.Box(x, y, wide, high), look.face(), look.light(), look.dark(), true);
        g.fill(x + 2, y + 2, x + wide - 2, y + 13, look.title());
        Draw.text(g, font, title, x + 5, y + 4, look.titleInk());
        ChromeKit.glyph(g, icon, x + 9, y + 20, 2, iconColour);
        int ly = y + 20;
        for (final FormattedCharSequence row : rows) {
            Draw.text(g, font, row, x + 40, ly, look.ink());
            ly += 10;
        }
        final List<PageButton> out = new ArrayList<>();
        int bx = x + wide - 6 - buttons;
        for (final Choice choice : choices) {
            final int bw = font.width(choice.label()) + 14;
            final BrowserLayout.Box box = new BrowserLayout.Box(bx, y + high - 17, bw, 13);
            ChromeKit.bevel(g, box, look.face(), look.light(), look.dark(), true);
            Draw.textCentered(g, font, choice.label(), bx + bw / 2, y + high - 14, look.ink());
            out.add(PageButton.of(box, choice.action()));
            bx += bw + 6;
        }
        return out;
    }
}
