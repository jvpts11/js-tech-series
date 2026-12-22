/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

/**
 * How OpenSouk looks (computers/docs/design/teracoin.md, "OpenSouk"): a light market page in its teal and sand, its
 * awning for a mark, white cards on a pale ground, a coloured badge for each kind of listing, gold stars.
 */
@PaletteHolder
public final class SoukLook {

    /** The heading's size, and the small notes'. */
    static final float BIG = 4f / 3f;
    static final float SMALL = 0.75f;
    static final int HEADER_H = 29;
    static final int BUTTON_H = 17;
    static final int FIELD_H = 15;
    static final int MARGIN = 12;
    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "web/opensouk",
            new Colours(0xFF0F7B6C, 0xFFF3E3C3, 0xFF7A5A32, 0xFFF7F7F5, 0xFFFFFFFF, 0xFFE2E2DD, 0xFF1F2328,
                    0xFF6A6F76, 0xFFE8A317, 0xFFD5D5D0, 0xFF2F6FB0, 0xFF7A4FB3, 0xFFB0602F, 0xFFF1F1EE, 0xFFEEF6F4,
                    0xFFBFE0D9, 0xFF1E8E3E, 0xFFB06000, 0xFFC42B1C, 0xFFE3E3DE, 0xFFE8F3F1));
    private static final String[] FILE_ICON = {"######..", "#....##.", "#.....##", "#......#", "#......#",
        "#......#", "#......#", "########"};
    private static final String[] HAND = {"..##....", ".####...", ".#####..", ".######.", "..######", "...#####",
        "....###.", ".....#.."};
    private static final String[] STAR = {"..#..", ".###.", "#####", ".###.", "##.##"};
    private static final String[] GLASS = {".###..", "#...#.", "#...#.", "#...#.", ".###..", "....##"};

    private SoukLook() {
    }

    /** OpenSouk's mark: a market awning of four stripes, teal and sand, scalloped, on two poles. */
    public static void logo(final GuiGraphics g, final int x, final int y) {
        final Colours c = c();
        for (int i = 0; i < 4; i++) {
            final int color = i % 2 == 0 ? c.souk() : c.sand();
            g.fill(x + i * 4, y, x + i * 4 + 4, y + 7, color);
            g.fill(x + i * 4 + 1, y + 7, x + i * 4 + 3, y + 9, color);
        }
        g.fill(x + 1, y + 9, x + 2, y + 15, c.pole());
        g.fill(x + 13, y + 9, x + 14, y + 15, c.pole());
    }

    /** The green of what is vouched for or done, as a page of OpenSouk draws it. */
    public static int green() {
        return c().green();
    }

    /** The amber of what waits or is not vouched for. */
    public static int amber() {
        return c().amber();
    }

    static Colours c() {
        return PALETTE.get();
    }

    /** The badge of a listing's kind ({@code SoukSite.Kind}'s ordinal) at {@code (x, y)}; its width. */
    static int badge(final GuiGraphics g, final Font font, final int kind, final int x, final int y) {
        final Colours c = c();
        final String label = GameText.resolve(kind == 0 ? SoukTexts.BADGE_ITEM : kind == 1 ? SoukTexts.BADGE_FILE
                : SoukTexts.BADGE_OTHER);
        final int w = Math.round(font.width(label) * SMALL) + 7;
        g.fill(x, y, x + w, y + 9, kind == 0 ? c.item() : kind == 1 ? c.file() : c.other());
        Draw.textScaled(g, font, label, x + 3, y + 2, c.card(), SMALL);
        return w;
    }

    /** The picture of a listing centred on {@code (cx, cy)}, {@code size} across: its item, or its kind's sign. */
    static void picture(final GuiGraphics g, final int kind, final Optional<StorageKey> item, final int cx,
                        final int cy, final int size) {
        final Colours c = c();
        if (kind == 0 && item.isPresent() && item.get().isItem()) {
            final float scale = size / 16f;
            g.pose().pushPose();
            g.pose().translate(cx - size / 2f, cy - size / 2f, 0);
            g.pose().scale(scale, scale, 1f);
            DesktopItems.item(g, item.get().stack(1), 0, 0);
            g.pose().popPose();
            return;
        }
        final int k = Math.max(1, size / 8);
        pattern(g, kind == 1 ? FILE_ICON : HAND, cx - 4 * k, cy - 4 * k, k, kind == 1 ? c.file() : c.other());
    }

    /** Five stars at {@code (x, y)}, the first {@code tenths / 10} lit, rounded. */
    static void stars(final GuiGraphics g, final int x, final int y, final int tenths) {
        final Colours c = c();
        final int lit = Math.round(tenths / 10f);
        for (int i = 0; i < 5; i++) {
            pattern(g, STAR, x + i * 6, y, 1, i < lit ? c.starOn() : c.starOff());
        }
    }

    /** A magnifying glass, the search box's sign. */
    static void glass(final GuiGraphics g, final int x, final int y) {
        pattern(g, GLASS, x, y, 1, c().dim());
    }

    /** A button: filled teal with white words, or white with a teal edge; its box. */
    static void button(final GuiGraphics g, final Font font, final String label, final int x, final int y,
                       final int w, final int h, final boolean filled) {
        final Colours c = c();
        g.fill(x, y, x + w, y + h, filled ? c.souk() : c.card());
        Draw.outline(g, x, y, w, h, c.souk());
        final String shown = Texts.clip(font, label, w - 6);
        Draw.text(g, font, shown, x + (w - font.width(shown)) / 2, y + (h - 8) / 2, filled ? c.card() : c.souk());
    }

    /** A card: white with its edge. */
    static void card(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = c();
        g.fill(x, y, x + w, y + h, c.card());
        Draw.outline(g, x, y, w, h, c.edge());
    }

    /** A box to tick at {@code (x, y)}, ticked or not. */
    static void tick(final GuiGraphics g, final int x, final int y, final boolean ticked) {
        final Colours c = c();
        g.fill(x, y, x + 8, y + 8, c.card());
        Draw.outline(g, x, y, 8, 8, c.dim());
        if (ticked) {
            g.fill(x + 2, y + 2, x + 6, y + 6, c.souk());
        }
    }

    /**
     * A field to type in: its words, or its hint dim when empty, a dot for each letter of a password, and the caret
     * when it is the one typed into.
     */
    static void field(final GuiGraphics g, final Font font, final SoukField field, final int x, final int y,
                      final int w, final String hint, final boolean caret) {
        final Colours c = c();
        g.fill(x, y, x + w, y + FIELD_H, c.card());
        Draw.outline(g, x, y, w, FIELD_H, field.focused() ? c.souk() : c.edge());
        final String text = field.shown();
        if (text.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, hint, w - 10), x + 5, y + 4, c.dim());
        } else {
            final String clipped = clipEnd(font, text, w - 10);
            Draw.text(g, font, clipped, x + 5, y + 4, c.ink());
            if (field.focused() && caret) {
                final int cx = x + 5 + font.width(clipped);
                g.fill(cx, y + 3, cx + 1, y + 12, c.ink());
            }
        }
        if (text.isEmpty() && field.focused() && caret) {
            g.fill(x + 5, y + 3, x + 6, y + 12, c.ink());
        }
    }

    /** Words wrapped to {@code w} from {@code (x, y)}, in lines {@code step} apart; the height they take. */
    static int paragraph(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                         final int w, final int step, final int color) {
        final List<FormattedCharSequence> lines = font.split(Component.literal(text), Math.max(20, w));
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, font, lines.get(i), x, y + i * step, color);
        }
        return lines.size() * step;
    }

    /** {@code text} cut from its start so its end shows in {@code width}. */
    static String clipEnd(final Font font, final String text, final int width) {
        if (font.width(text) <= width) {
            return text;
        }
        int from = 0;
        while (from < text.length() && font.width("..." + text.substring(from)) > width) {
            from++;
        }
        return "..." + text.substring(from);
    }

    /** An address as a line shows it: its first six letters, then its last four. */
    static String shortAddress(final String address) {
        return address.length() > 14 ? address.substring(0, 8) + "..." + address.substring(address.length() - 4)
                : address;
    }

    private static void pattern(final GuiGraphics g, final String[] rows, final int x, final int y, final int k,
                                final int color) {
        for (int r = 0; r < rows.length; r++) {
            for (int col = 0; col < rows[r].length(); col++) {
                if (rows[r].charAt(col) == '#') {
                    g.fill(x + col * k, y + r * k, x + col * k + k, y + r * k + k, color);
                }
            }
        }
    }

    /**
     * OpenSouk's colours: its teal, the awning's sand and its poles' wood, the page's ground, the cards and their
     * edges, the ink and the dim ink, the lit and the unlit stars, the badges of items, files and anything else, the
     * search box, the note box and its edge, the green of what is done, the amber of what waits, the red of a dispute,
     * the slider's track and the row picked.
     */
    record Colours(int souk, int sand, int pole, int ground, int card, int edge, int ink, int dim, int starOn,
                   int starOff, int item, int file, int other, int search, int noteGround, int noteEdge, int green,
                   int amber, int red, int track, int picked) {
    }
}
