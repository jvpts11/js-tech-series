/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.css.Style;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.logic.TextEditState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a laid-out page in a browser's window (computers/docs/design/internet.md): its text, links underlined,
 * headings larger, list marks, rules, tables with their frames, form fields as the player filled them, and pictures.
 * What the page says of how a piece looks counts over the browser's style, which gives every other its look. It
 * measures the same way for {@link PageLayout}, with the game's type.
 */
public final class PageRenderer implements IPageMetrics {

    private final Font font;
    private final PageStyle style;
    private final PagePictures pictures;

    /** The room round a page that says nothing of how it looks: at its left, over it, and at both its sides. */
    static final int LEFT = 6;
    static final int TOP = 5;
    static final int SIDES = 14;
    private static final int LINE = 11;
    private static final int GLYPH = 9;
    /* What is selected in a field, washed in the ink of its words. */
    private static final int RGB = (1 << 24) - 1;
    private static final int SELECTED = 80 << 24;

    /** One that draws with {@code font} as {@code style} says, the page's pictures in {@code pictures}. */
    public PageRenderer(final Font font, final PageStyle style, final PagePictures pictures) {
        this.font = font;
        this.style = style;
        this.pictures = pictures;
    }

    @Override
    public int width(final String text, final WebInline.Span span, final int heading) {
        return widthAt(text, span, style.scale(heading));
    }

    @Override
    public int lineHeight(final int heading) {
        return lineAt(style.scale(heading));
    }

    @Override
    public int widthAt(final String text, final WebInline.Span span, final float size) {
        return (int) Math.ceil(font.width(styled(text, span)) * size);
    }

    @Override
    public int lineAt(final float size) {
        return (int) Math.ceil(LINE * size);
    }

    @Override
    public int fieldWidth(final WebInline.Field field) {
        return switch (field.kind()) {
            case CHECKBOX -> 9;
            case SUBMIT -> font.width(field.value()) + 12;
            case SELECT -> field.options().stream().mapToInt(font::width).max().orElse(20) + 16;
            default -> Math.min(220, field.size() * 5 + 8);
        };
    }

    @Override
    public int fieldHeight(final WebInline.Field field) {
        return field.kind() == WebInline.Field.Kind.TEXTAREA ? 36 : field.kind() == WebInline.Field.Kind.CHECKBOX
                ? 9 : 12;
    }

    @Override
    public Size picture(final String src) {
        return pictures.size(src);
    }

    /** Draws the page on {@code box}, scrolled down by {@code scroll}, the fields as {@code form} holds them. */
    void draw(final GuiGraphics g, final PageLayout.Laid laid, final BrowserLayout.Box box, final boolean dressed,
              final int scroll, final FormState form, final boolean caretOn) {
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), style.ground());
        Draw.pushScissor(g, box.x(), box.y(), box.x() + box.width(), box.y() + box.height());
        LookPaint.ground(g, laid.ground(), pictures, box.x(), box.y(), box.width(), box.height(), box.x(),
                box.y() - scroll);
        final int ox = box.x() + (dressed ? 0 : LEFT);
        final int oy = box.y() + (dressed ? 0 : TOP) - scroll;
        for (final PageLayout.Piece piece : laid.pieces()) {
            final int y = oy + piece.y();
            if (y > box.y() + box.height() || y + piece.height() < box.y()) {
                continue;
            }
            drawPiece(g, piece, ox + piece.x(), y, form, caretOn);
        }
        Draw.popScissor(g);
    }

    private void drawPiece(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y,
                           final FormState form, final boolean caretOn) {
        switch (piece.role()) {
            case TEXT -> text(g, piece, x, y);
            case MARKER -> marker(g, piece, x, y);
            case RULE -> {
                g.fill(x, y, x + piece.width(), y + 1, style.rule());
                g.fill(x, y + 1, x + piece.width(), y + 2, lighter(style.ground()));
            }
            case FIELD -> field(g, piece, x, y, form, caretOn);
            case PICTURE -> picture(g, piece, x, y);
            case PRE -> Draw.text(g, font, piece.text(), x, y + 1, style.ink());
            case CELL -> cell(g, piece, x, y);
            case BOX -> LookPaint.box(g, piece.look(), pictures, x, y, piece.width(), piece.height());
        }
    }

    private void text(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        final WebInline.Span span = (WebInline.Span) piece.inline();
        final Style look = piece.look();
        final float scale = look == null ? style.scale(piece.heading()) : look.words().size();
        final int usual = span.link() ? style.link() : piece.heading() > 0 ? style.heading() : style.ink();
        final int colour = look == null || look.words().ink() == 0 ? usual : look.words().ink();
        final int top = y + piece.height() - Math.round(GLYPH * scale);
        final Component words = styled(piece.text(), span);
        if (look != null && look.painted()) {
            LookPaint.box(g, look, pictures, x - 1, y, piece.width() + 2, piece.height());
        }
        if (look != null && look.words().shadow() != 0) {
            written(g, words, x + 1, top + 1, scale, look.words().shadow());
        }
        written(g, words, x, top, scale, colour);
        final Style.Underline line = look == null ? Style.Underline.USUAL : look.words().underline();
        if (line == Style.Underline.ALWAYS || line == Style.Underline.USUAL && span.link()) {
            final int under = top + Math.round(GLYPH * scale);
            g.fill(x, under, x + piece.width(), under + 1, colour);
        }
    }

    private void written(final GuiGraphics g, final Component words, final int x, final int y, final float scale,
                         final int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1.0f);
        Draw.text(g, font, words, 0, 0, colour);
        g.pose().popPose();
    }

    private void marker(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        final int ink = inkOf(piece.look(), style.ink());
        final float scale = piece.look() == null ? 1.0f : piece.look().words().size();
        if (piece.text().isEmpty()) {
            final int middle = y + Math.round(4 * scale);
            g.fill(x, middle, x + 3, middle + 3, ink);
        } else {
            Draw.textScaled(g, font, piece.text(), x, y + 1, ink, scale);
        }
    }

    private void cell(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        if ("header".equals(piece.text())) {
            g.fill(x, y, x + piece.width(), y + piece.height(), style.header());
        }
        Draw.outline(g, x, y, piece.width(), piece.height(), style.rule());
    }

    /* The face and the edges of a field, the page's own when it gives it any. */
    private void face(final GuiGraphics g, @Nullable final Style look, final int face, final int x, final int y,
                      final int w, final int h) {
        final boolean own = look != null && look.painted();
        if (!own || !look.box().ground().painted()) {
            g.fill(x, y, x + w, y + h, face);
        }
        if (own) {
            LookPaint.box(g, look, pictures, x, y, w, h);
        } else {
            Draw.outline(g, x, y, w, h, style.fieldEdge());
        }
    }

    private void field(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y,
                       final FormState form, final boolean caretOn) {
        final WebInline.Field field = (WebInline.Field) piece.inline();
        final Style look = piece.look();
        final int w = piece.width();
        final int h = piece.height();
        final int ink = inkOf(look, style.ink());
        final float scale = look == null ? 1.0f : look.words().size();
        final int top = field.kind() == WebInline.Field.Kind.TEXTAREA ? y + 2
                : y + Math.round((h - (GLYPH - 1) * scale) / 2.0f);
        face(g, look, field.kind() == WebInline.Field.Kind.SUBMIT ? style.button() : style.fieldFace(), x, y, w, h);
        switch (field.kind()) {
            case CHECKBOX -> {
                if (form.ticked(field)) {
                    g.fill(x + 2, y + 2, x + w - 2, y + h - 2, ink);
                }
            }
            case SUBMIT -> {
                final Component words = styled(field.value(), new WebInline.Span("", look != null
                        && look.words().bold(), false, false, ""));
                written(g, words, x + Math.round((w - font.width(words) * scale) / 2.0f), top, scale, ink);
            }
            case SELECT -> {
                Draw.textScaled(g, font, form.value(field), x + 3, top, ink, scale);
                final int middle = y + h / 2;
                for (int i = 0; i < 3; i++) {
                    g.fill(x + w - 9 + i, middle - 1 + i, x + w - 4 - i, middle + i, style.dim());
                }
            }
            case PASSWORD -> {
                final int dots = Math.min(form.value(field).length(), (w - 6) / 5);
                for (int i = 0; i < dots; i++) {
                    g.fill(x + 4 + i * 5, y + h / 2 - 1, x + 7 + i * 5, y + h / 2 + 2, ink);
                }
                if (form.typing() == field && caretOn) {
                    final int before = Math.min(form.line().caret(), dots) * 5;
                    g.fill(x + 3 + before, y + 2, x + 4 + before, y + h - 2, ink);
                }
            }
            case TEXTAREA -> lines(g, form.value(field), x + 3, y + 2, w - 6, h - 4, ink, scale,
                    form.typing() == field ? form.line() : null, caretOn);
            default -> {
                if (form.typing() == field) {
                    new TypedText(form.line()).draw(g, font, x + 3, top, w - 6, scale, ink, caretOn);
                } else {
                    Draw.textScaled(g, font, font.plainSubstrByWidth(form.value(field).replace('\n', ' '),
                            (int) ((w - 6) / scale)), x + 3, top, ink, scale);
                }
            }
        }
    }

    /*
     * The text of a field of several lines, wrapped: its first lines, or, while it is {@code typed} in, those round
     * its caret, with what is selected washed in the ink.
     */
    private void lines(final GuiGraphics g, final String text, final int x, final int y, final int w, final int h,
                       final int ink, final float scale, @Nullable final TextEditState typed, final boolean blinks) {
        final int line = Math.max(1, Math.round((GLYPH + 1) * scale));
        final List<int[]> all = wrapped(text, (int) (w / scale));
        final int fit = Math.max(1, h / line);
        int here = 0;
        while (typed != null && here < all.size() - 1 && typed.caret() >= all.get(here + 1)[0]) {
            here++;
        }
        final int from = Math.max(0, here - fit + 1);
        for (int i = from; i < all.size() && i - from < fit; i++) {
            final int[] span = all.get(i);
            final int top = y + (i - from) * line;
            if (typed != null && typed.hasSelection()) {
                final int first = Math.max(span[0], typed.selectionStart());
                final int last = Math.min(span[1], typed.selectionEnd());
                if (last > first) {
                    g.fill(x + Math.round(font.width(text.substring(span[0], first)) * scale), top - 1,
                            x + Math.round(font.width(text.substring(span[0], last)) * scale), top + line - 1,
                            ink & RGB | SELECTED);
                }
            }
            Draw.textScaled(g, font, text.substring(span[0], span[1]), x, top, ink, scale);
            if (typed != null && blinks && i == here) {
                final int before = Math.max(span[0], Math.min(span[1], typed.caret()));
                final int at = x + Math.round(font.width(text.substring(span[0], before)) * scale);
                g.fill(at, top - 1, at + 1, top + Math.round(GLYPH * scale), ink);
            }
        }
    }

    /* Where each line of {@code text} begins and ends once it is wrapped {@code width} wide, between its words. */
    private List<int[]> wrapped(final String text, final int width) {
        final List<int[]> out = new ArrayList<>();
        int from = 0;
        while (from <= text.length()) {
            final int broken = text.indexOf('\n', from);
            final int end = broken < 0 ? text.length() : broken;
            int at = from;
            do {
                int fits = at + font.plainSubstrByWidth(text.substring(at, end), width).length();
                if (fits < end) {
                    final int space = text.lastIndexOf(' ', fits);
                    fits = space > at ? space + 1 : Math.max(at + 1, fits);
                }
                out.add(new int[] {at, fits});
                at = fits;
            } while (at < end);
            from = end + 1;
        }
        return out;
    }

    private void picture(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        final WebInline.Picture picture = (WebInline.Picture) piece.inline();
        final Style look = piece.look();
        int left = x;
        int top = y;
        int w = piece.width();
        int h = piece.height();
        if (look != null) {
            LookPaint.box(g, look, pictures, x, y, w, h);
            left += look.box().border().left() + look.box().padding().left();
            top += look.box().border().top() + look.box().padding().top();
            w -= look.box().across();
            h -= look.box().down();
        }
        if (!pictures.draw(g, picture.src(), left, top, w, h)) {
            Draw.outline(g, left, top, w, h, style.rule());
            Draw.text(g, font, font.plainSubstrByWidth(picture.alt(), w - 4), left + 2, top + 2, style.dim());
        }
    }

    private static int inkOf(@Nullable final Style look, final int usual) {
        return look == null || look.words().ink() == 0 ? usual : look.words().ink();
    }

    private static Component styled(final String text, final WebInline.Span span) {
        Component out = Component.literal(text);
        if (span.bold()) {
            out = out.copy().withStyle(ChatFormatting.BOLD);
        }
        if (span.italic()) {
            out = out.copy().withStyle(ChatFormatting.ITALIC);
        }
        return out;
    }

    private static int lighter(final int colour) {
        final int r = Math.min(255, ((colour >> 16) & 0xFF) + 40);
        final int gr = Math.min(255, ((colour >> 8) & 0xFF) + 40);
        final int b = Math.min(255, (colour & 0xFF) + 40);
        // The same alpha, the channels lifted.
        return (colour >>> 24 << 24) | (r << 16) | (gr << 8) | b;
    }
}
