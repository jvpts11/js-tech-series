/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Frames XP's task pane, down the left of a folder window: a blue column of boxes, each with its title on a pale bar,
 * the tasks of the place as links (System Tasks, or File and Folder Tasks), the Other Places to go to, and Details of
 * what is chosen. A link that is too long for the pane wraps, as XP's did.
 */
@PaletteHolder
final class TaskPane {

    /**
     * {@code jsc:app/task_pane}: the column's top and bottom, a box title's bar from its pale end to its blue one, the
     * title's ink, a box's body, its edge, a link's ink and a fact's.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/task_pane",
            new Colours(0xFF7BA2E7, 0xFF6375D6, 0xFFFFFFFF, 0xFFC6D3F7, 0xFF215DC6, 0xFFD6DFF7, 0xFFFFFFFF,
                    0xFF215DC6, 0xFF000000));
    private static final int PAD = 4;
    private static final int TITLE_H = 12;
    private static final int LINE_H = 10;

    private final List<Hit> hits = new ArrayList<>();

    /** A task or a place the pane links to: its words and what a click on them does. */
    record Link(String label, Runnable action) {
    }

    /** One box of the pane: its title, its links, then its facts, the first of them its title line. */
    record Box(String title, List<Link> links, List<String> facts) {
    }

    /* Where a link was drawn, for a click. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** Draws the boxes down the column at {@code (x, y)}, {@code w} wide and {@code h} tall. */
    void draw(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
              final List<Box> boxes, final int mouseX, final int mouseY) {
        hits.clear();
        final Colours c = PALETTE.get();
        g.fillGradient(x, y, x + w, y + h, c.top(), c.bottom());
        Draw.pushScissor(g, x, y, x + w, y + h);
        int by = y + PAD;
        final int bx = x + PAD;
        final int bw = w - PAD * 2;
        for (final Box box : boxes) {
            // The title's bar runs from white at its left to the pale blue at its right.
            for (int i = 0; i < bw; i++) {
                g.fill(bx + i, by, bx + i + 1, by + TITLE_H, mix(c.titleLeft(), c.titleRight(), i, bw));
            }
            Draw.text(g, font, Texts.clip(font, box.title(), bw - 6), bx + 3, by + 2, c.titleInk());
            by += TITLE_H;
            // The body is measured first, so it is laid down before the words go on it.
            int bodyH = 4 + box.facts().size() * LINE_H;
            for (final Link link : box.links()) {
                bodyH += wrap(font, link.label(), bw - 6).size() * LINE_H;
            }
            g.fill(bx, by, bx + bw, by + bodyH, c.body());
            Draw.outline(g, bx, by - 1, bw, bodyH + 1, c.edge());
            int ly = by + 2;
            for (final Link link : box.links()) {
                final List<String> rows = wrap(font, link.label(), bw - 6);
                final int lh = rows.size() * LINE_H;
                final boolean over = mouseX >= bx && mouseX < bx + bw && mouseY >= ly && mouseY < ly + lh;
                for (int r = 0; r < rows.size(); r++) {
                    Draw.text(g, font, rows.get(r), bx + 3, ly + 1 + r * LINE_H, c.link());
                    if (over) {
                        g.fill(bx + 3, ly + 9 + r * LINE_H, bx + 3 + font.width(rows.get(r)), ly + 10 + r * LINE_H,
                                c.link());
                    }
                }
                hits.add(new Hit(bx, ly, bw, lh, link.action()));
                ly += lh;
            }
            for (final String fact : box.facts()) {
                Draw.text(g, font, Texts.clip(font, fact, bw - 6), bx + 3, ly + 1, c.fact());
                ly += LINE_H;
            }
            by += bodyH + PAD;
        }
        Draw.popScissor(g);
    }

    /** Runs the link under the point; false when there is none. */
    boolean click(final double mx, final double my) {
        for (final Hit hit : hits) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    /* The words broken into lines no wider than {@code width}, a word too long for one line on its own. */
    private static List<String> wrap(final Font font, final String words, final int width) {
        final List<String> rows = new ArrayList<>();
        String row = "";
        for (final String word : words.split(" ")) {
            final String trial = row.isEmpty() ? word : row + " " + word;
            if (row.isEmpty() || font.width(trial) <= width) {
                row = trial;
            } else {
                rows.add(row);
                row = word;
            }
        }
        rows.add(Texts.clip(font, row, width));
        return rows;
    }

    /* The colour {@code i} of {@code n} of the way from {@code a} to {@code b}. */
    private static int mix(final int a, final int b, final int i, final int n) {
        final float f = n <= 1 ? 0F : (float) i / (n - 1);
        // The first colour's alpha, the three channels mixed below it.
        int out = (a >>> 24) << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            final int ca = (a >> shift) & 0xFF;
            final int cb = (b >> shift) & 0xFF;
            out |= Math.round(ca + (cb - ca) * f) << shift;
        }
        return out;
    }

    /** The pane's colours, as the documentation above names them. */
    private record Colours(int top, int bottom, int titleLeft, int titleRight, int titleInk, int body, int edge,
                           int link, int fact) {
    }
}
