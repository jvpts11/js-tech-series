/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BAR_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_GAP;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_LEAST;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_PAD;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FIELD_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HEADER_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HEADER_TEXT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_SCALE;

import dev.jstech.computers.gui.layout.ClusterSectionsLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

/**
 * How the Cluster Manager's tabs draw, in the window's content coordinates: its text, titles, header bands, chosen
 * rows and bars where the program puts them (computers/docs/design/servers-and-racks.md), in the colours of the desktop
 * it is on and with that system's own tabs, buttons and fields, and the places a click lands on, kept while a frame is
 * drawn.
 */
final class ClusterKit {

    private final List<Hit> hits = new ArrayList<>();
    private final CutWords cut = new CutWords();
    private GuiGraphics g;
    private Font font;
    private OsSkin skin = OsSkin.fallback();
    private Colours colours = Colours.of(this.skin);
    private int x0;
    private int y0;
    private int pointerX;
    private int pointerY;

    /* A chosen row's band, from its text's top: three screen px above it, seventeen under. */
    private static final int SELECT_ABOVE = ClusterSectionsLayout.len(3);
    private static final int SELECT_H = ClusterSectionsLayout.len(20);
    /* A list's bar, in the margin past its right end, and the shortest its thumb is. */
    private static final int GRIP_W = 3;
    private static final int GRIP_LEAST = 8;

    /**
     * Starts a frame drawn at {@code left, top} as {@code worn} has it, the pointer at {@code mouseX, mouseY} of the
     * desktop, the places to click on forgotten.
     */
    void begin(final GuiGraphics graphics, final Font f, final OsSkin worn, final int left, final int top,
               final int mouseX, final int mouseY) {
        this.g = graphics;
        this.font = f;
        this.skin = worn;
        this.colours = Colours.of(worn);
        this.x0 = left;
        this.y0 = top;
        this.pointerX = mouseX;
        this.pointerY = mouseY;
        hits.clear();
        cut.clear();
    }

    Colours c() {
        return colours;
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

    /**
     * The bar of a list whose rows are not all shown, in the margin past its right end {@code right}: {@code shown} of
     * {@code all} from the one numbered {@code first}, {@code to} told where it is dragged. Nothing for a list shown
     * whole.
     */
    void grip(final int right, final int y, final int tall, final int first, final int shown, final int all,
              final IntConsumer to) {
        if (shown <= 0 || all <= shown) {
            return;
        }
        final int thumb = Math.max(GRIP_LEAST, tall * shown / all);
        final int at = y + (tall - thumb) * first / (all - shown);
        fill(right + 1, y, GRIP_W, tall, c().track());
        fill(right + 1, at, GRIP_W, thumb, c().dim());
        ScrollGrips.upright(g, x0 + right, y0 + y, GRIP_W + 2, tall, y0 + at, thumb, all - shown, to);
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

    /** {@code s} in the {@code w} it has; one that does not fit is cut, and said whole under the cursor. */
    void words(final String s, final int x, final int y, final int w, final int color) {
        cut.draw(g, font, s, x0 + x, y0 + y, w, color);
    }

    /** How many lines {@code s} breaks into in {@code w}. */
    int lines(final String s, final int w) {
        return font.split(FormattedText.of(s), w).size();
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

    /** One of the strip's tabs, as the system draws them. */
    void tab(final int x, final int w, final int h, final String label, final boolean active) {
        skin.tab(g, font, x0 + x, y0, w, h, label, active);
    }

    /** How wide the button of {@code label} is: as wide as its words, and never a sliver. */
    int buttonWidth(final String label) {
        return Math.max(BUTTON_LEAST, font.width(label) + 2 * BUTTON_PAD);
    }

    /**
     * A button as the system draws one, as wide as its words; one that cannot be pressed now is drawn dim and takes no
     * click. Gives where the next one beside it starts.
     */
    int button(final int x, final int y, final String label, final boolean primary, final boolean enabled,
               final Runnable action) {
        final int w = buttonWidth(label);
        final boolean over = enabled && pointerX >= x0 + x && pointerX < x0 + x + w && pointerY >= y0 + y
                && pointerY < y0 + y + BUTTON_H;
        skin.button(g, font, x0 + x, y0 + y, w, BUTTON_H, enabled ? label : "", over, false, primary && enabled);
        if (enabled) {
            hits.add(new Hit(x0 + x, y0 + y, w, BUTTON_H, action));
        } else {
            text(label, x + (w - font.width(label)) / 2, y + (BUTTON_H - 7) / 2, c().dim());
        }
        return x + w + BUTTON_GAP;
    }

    /** The same button, ending at {@code right}; gives where the one before it ends. */
    int buttonTo(final int right, final int y, final String label, final boolean primary, final boolean enabled,
                 final Runnable action) {
        final int x = right - buttonWidth(label);
        button(x, y, label, primary, enabled, action);
        return x - BUTTON_GAP;
    }

    /** A text field placed and shown. */
    void field(final TextField field, final int x, final int y, final int w) {
        field.setVisible(true);
        field.setBounds(x0 + x, y0 + y, w, FIELD_H);
    }

    /** Whether something to click on is there. */
    boolean over(final double mx, final double my) {
        return hitAt(mx, my) != null;
    }

    /** Runs what is under a click; whether anything was. */
    boolean click(final double mx, final double my) {
        final Hit hit = hitAt(mx, my);
        if (hit == null) {
            return false;
        }
        hit.action().run();
        return true;
    }

    /** The whole of the words cut under the cursor, or empty where none are. */
    String tipAt(final double mx, final double my) {
        return cut.at(mx, my);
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

    /* What a click at {@code mx, my} lands on, the last drawn on top; null for nothing. */
    @Nullable
    private Hit hitAt(final double mx, final double my) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                return hit;
            }
        }
        return null;
    }

    /* A place a click lands on, in screen coordinates. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /**
     * The window's colours on one desktop: the words, the lesser ones, the lines, the system's accent, the page, what
     * stands beside it and along its edges, a table's head, a chosen row, what is well, what wants the eye and what is
     * wrong, the empty part of a bar, and the card of a machine running hot.
     */
    record Colours(int ink, int dim, int line, int blue, int white, int tab, int header, int selected, int green,
                   int amber, int red, int track, int side, int hot) {

        /* How much of the page's ground each tint keeps. */
        private static final double CHOSEN = 0.78;
        private static final double FAINT = 0.9;

        static Colours of(final OsSkin skin) {
            final NetManagerPalette.Colours signs = NetManagerPalette.get();
            final int page = skin.fieldBg();
            return new Colours(skin.text(), skin.dim(), skin.edge(), skin.accent(), page, skin.windowBg(),
                    PagePen.mix(skin.accent(), page, FAINT), PagePen.mix(skin.accent(), page, CHOSEN), signs.good(),
                    signs.warn(), signs.bad(), PagePen.mix(skin.text(), page, FAINT), skin.windowBg(),
                    PagePen.mix(signs.bad(), page, FAINT));
        }
    }
}
