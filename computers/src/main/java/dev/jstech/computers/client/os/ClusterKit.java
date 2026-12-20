/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BAR_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_TEXT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FIELD_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HEADER_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HEADER_TEXT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_SCALE;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.ClusterSectionsLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * How the Cluster Manager's tabs draw, in the window's content coordinates: its colours, text, titles, header bands,
 * chosen rows, bars, buttons and fields as its window is drawn (computers/docs/design/servers-and-racks.md), and the
 * places a click lands on, kept while a frame is drawn.
 */
@PaletteHolder
final class ClusterKit {

    private final List<Hit> hits = new ArrayList<>();
    private final List<TextField> fields = new ArrayList<>();
    private GuiGraphics g;
    private Font font;
    private int x0;
    private int y0;

    /* The window's own look, not the system's: drawn the same on every desktop. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/cluster_manager",
            new Colours(0xFF000000, 0xFF6C6C6C, 0xFFDADBDC, 0xFF0078D7, 0xFFFFFFFF, 0xFFF0F0F0, 0xFFE5F3FF, 0xFFCCE8FF,
                    0xFF1E8E3E, 0xFFB06000, 0xFFC5221F, 0xFFE6E6E6, 0xFFFAFAFA, 0xFFFFF4F2));
    /* A chosen row's band, from its text's top: three screen px above it, seventeen under. */
    private static final int SELECT_ABOVE = ClusterSectionsLayout.len(3);
    private static final int SELECT_H = ClusterSectionsLayout.len(20);

    /** Starts a frame drawn at {@code x0, y0}, the places to click on forgotten. */
    void begin(final GuiGraphics graphics, final Font f, final int left, final int top) {
        this.g = graphics;
        this.font = f;
        this.x0 = left;
        this.y0 = top;
        hits.clear();
        fields.clear();
    }

    Colours c() {
        return PALETTE.get();
    }

    Font font() {
        return font;
    }

    int left() {
        return x0;
    }

    int top() {
        return y0;
    }

    void fill(final int x, final int y, final int w, final int h, final int color) {
        g.fill(x0 + x, y0 + y, x0 + x + w, y0 + y + h, color);
    }

    void outline(final int x, final int y, final int w, final int h, final int color) {
        g.renderOutline(x0 + x, y0 + y, w, h, color);
    }

    void hline(final int x, final int right, final int y, final int color) {
        g.fill(x0 + x, y0 + y, x0 + right, y0 + y + 1, color);
    }

    void text(final String s, final int x, final int y, final int color) {
        Draw.text(g, font, s, x0 + x, y0 + y, color);
    }

    void text(final TextKey key, final int x, final int y, final int color) {
        text(GameText.resolve(key), x, y, color);
    }

    void textRight(final String s, final int right, final int y, final int color) {
        text(s, right - font.width(s), y, color);
    }

    /** A title, the text a third larger. */
    void title(final String s, final int x, final int y) {
        Texts.scaled(g, font, s, x0 + x, y0 + y, TITLE_SCALE, c().ink());
    }

    int titleWidth(final String s) {
        return Math.round(font.width(s) * TITLE_SCALE);
    }

    int width(final String s) {
        return font.width(s);
    }

    String clip(final String s, final int w) {
        return Texts.clip(font, s, w);
    }

    /** {@code s} broken into lines no wider than {@code w}, drawn {@code pitch} apart; how many lines. */
    int paragraph(final String s, final int x, final int y, final int w, final int pitch, final int color) {
        final List<FormattedCharSequence> lines = font.split(FormattedText.of(s), w);
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, font, lines.get(i), x0 + x, y0 + y + i * pitch, color);
        }
        return lines.size();
    }

    /** A table's header band from screen y {@code screenY}, its labels dim at their columns. */
    void header(final int x, final int right, final int screenY, final int[] columns, final List<TextKey> labels) {
        final int y = ClusterSectionsLayout.y(screenY);
        fill(x, y, right - x, HEADER_H, c().header());
        for (int i = 0; i < columns.length && i < labels.size(); i++) {
            text(labels.get(i), columns[i], y + HEADER_TEXT, c().dim());
        }
    }

    /** The chosen row's band behind a row whose text is at {@code rowY}. */
    void chosen(final int x, final int right, final int rowY) {
        fill(x, rowY - SELECT_ABOVE, right - x, SELECT_H, c().selected());
    }

    /** A row a click chooses, its text at {@code rowY}. */
    void row(final int x, final int right, final int rowY, final Runnable pick) {
        hits.add(new Hit(x0 + x, y0 + rowY - SELECT_ABOVE, right - x, SELECT_H, pick));
    }

    /** A bar {@code permille} thousandths full. */
    void bar(final int x, final int y, final int w, final int permille, final int color) {
        fill(x, y, w, BAR_H, c().track());
        outline(x, y, w, BAR_H, c().line());
        final int share = Math.max(0, Math.min(1000, permille));
        fill(x + 1, y + 1, (w - 2) * share / 1000, BAR_H - 2, color);
    }

    /** A button; one that cannot be pressed now is drawn dim and takes no click. */
    void button(final int x, final int y, final int w, final String label, final boolean primary,
                final boolean enabled, final Runnable action) {
        final Colours c = c();
        fill(x, y, w, BUTTON_H, primary && enabled ? c.blue() : c.white());
        outline(x, y, w, BUTTON_H, primary && enabled ? c.blue() : c.line());
        final int ink = !enabled ? c.dim() : primary ? c.white() : c.ink();
        text(label, x + (w - font.width(label)) / 2, y + BUTTON_TEXT, ink);
        if (enabled) {
            hits.add(new Hit(x0 + x, y0 + y, w, BUTTON_H, action));
        }
    }

    /** A text field placed and shown; its frame is drawn after the fields are. */
    void field(final TextField field, final int x, final int y, final int w) {
        field.setVisible(true);
        field.setBounds(x0 + x, y0 + y, w, FIELD_H);
        fields.add(field);
    }

    /** The shown fields' frames, as the window draws them, over the system's own. */
    void fieldFrames() {
        for (final TextField field : fields) {
            if (field.visible()) {
                g.renderOutline(field.x(), field.y(), field.width(), field.height(), c().line());
            }
        }
    }

    /** Forgets the places to click on drawn so far: a dialog over them takes every click. */
    void clearHits() {
        hits.clear();
    }

    /** Runs what is under a click; whether anything was. The last drawn is on top. */
    boolean click(final double mx, final double my) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    /** The middle of the place to click whose top-left corner is nearest {@code x, y} in content coordinates. */
    int[] centerNear(final int x, final int y) {
        Hit best = null;
        long bestD = Long.MAX_VALUE;
        for (final Hit hit : hits) {
            final long dx = hit.x() - (x0 + x);
            final long dy = hit.y() - (y0 + y);
            if (dx * dx + dy * dy < bestD) {
                bestD = dx * dx + dy * dy;
                best = hit;
            }
        }
        return best == null ? new int[] {x0 + x, y0 + y} : new int[] {best.x() + best.w() / 2, best.y() + best.h() / 2};
    }

    /** A size in MB as the window says it: MB under a thousand, GB with one decimal past it. */
    static String size(final int megabytes) {
        if (megabytes < 1000) {
            return GameText.resolve(ClusterSectionTexts.MEGABYTES.with(megabytes));
        }
        return GameText.resolve(ClusterSectionTexts.GIGABYTES.with(String.format(Locale.ROOT, "%.1f",
                megabytes / 1000.0)));
    }

    /** Words joined as a sentence lists them: "a, b and c", with {@code last} between the last two. */
    static String list(final List<String> words, final TextKey last) {
        if (words.isEmpty()) {
            return "";
        }
        if (words.size() == 1) {
            return words.getFirst();
        }
        final String head = String.join(", ", words.subList(0, words.size() - 1));
        return GameText.resolve(last.with(head, words.getLast()));
    }

    /* A place a click lands on, in screen coordinates. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** The window's colours. */
    record Colours(int ink, int dim, int line, int blue, int white, int tab, int header, int selected, int green,
                   int amber, int red, int track, int side, int hot) {
    }
}
