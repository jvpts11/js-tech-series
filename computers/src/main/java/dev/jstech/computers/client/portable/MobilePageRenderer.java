/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.os.web.FormState;
import dev.jstech.computers.client.os.web.LookPaint;
import dev.jstech.computers.client.os.web.PagePictures;
import dev.jstech.computers.client.os.web.PageStyle;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.css.Style;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A page as a portable's browser draws it (computers/docs/design/internet.md): the browsers' one layout, measured and
 * drawn on the portable's canvas in the small type a phone fits a page in, its headings larger, and with the look a
 * page gives itself.
 */
final class MobilePageRenderer implements IPageMetrics {

    private final MobileCanvas c;
    private final PageStyle style;
    private final PagePictures pictures;

    /* The font of a page's words, as the canvas sizes it, and the room a line takes over its words. */
    private static final float BODY = MobileCanvas.SMALL;
    private static final float GLYPH = 9.0F;
    private static final float LEADING = 2.0F;
    private static final float HALF = 2.0F;
    private static final String HEADER = "header";
    /* The room around a field's words, and a field's height. */
    private static final int FIELD_PAD = 3;
    private static final int FIELD_H = 10;
    private static final int AREA_H = 28;
    private static final int BOX = 7;
    private static final int MOST_FIELD = 110;

    MobilePageRenderer(final MobileCanvas c, final PageStyle style, final PagePictures pictures) {
        this.c = c;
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
        return (int) Math.ceil(c.width(text, BODY * size) + (span.bold() ? BODY * size / HALF : 0));
    }

    @Override
    public int lineAt(final float size) {
        return (int) Math.ceil(GLYPH * BODY * size / HALF + LEADING);
    }

    @Override
    public int fieldWidth(final WebInline.Field field) {
        return switch (field.kind()) {
            case CHECKBOX -> BOX;
            case SUBMIT -> (int) Math.ceil(c.width(field.value(), BODY)) + 2 * FIELD_PAD + 2;
            case SELECT -> (int) Math.ceil(field.options().stream().mapToDouble(o -> c.width(o, BODY)).max()
                    .orElse(16)) + 12;
            default -> Math.min(MOST_FIELD, field.size() * 4 + 6);
        };
    }

    @Override
    public int fieldHeight(final WebInline.Field field) {
        return switch (field.kind()) {
            case TEXTAREA -> AREA_H;
            case CHECKBOX -> BOX;
            default -> FIELD_H;
        };
    }

    @Override
    public Size picture(final String src) {
        return pictures.size(src);
    }

    /**
     * Draws the page in the box at {@code (x, y)}, {@code w} by {@code h}, its words {@code pad} in from its sides and
     * top, scrolled down by {@code scroll}.
     */
    void draw(final PageLayout.Laid laid, final float x, final float y, final float w, final float h, final float pad,
              final int scroll, final FormState form, final boolean caretOn) {
        c.rect(x, y, w, h, style.ground());
        c.clipped(x, y, w, h, () -> {
            c.on(x, y, g -> LookPaint.ground(g, laid.ground(), pictures, 0, 0, (int) Math.ceil(w),
                    (int) Math.ceil(h), 0, -scroll));
            for (final PageLayout.Piece piece : laid.pieces()) {
                final float py = y + pad + piece.y() - scroll;
                if (py <= y + h && py + piece.height() >= y) {
                    piece(piece, x + pad + piece.x(), py, form, caretOn);
                }
            }
        });
    }

    private void piece(final PageLayout.Piece piece, final float x, final float y, final FormState form,
                       final boolean caretOn) {
        switch (piece.role()) {
            case TEXT -> text(piece, x, y);
            case MARKER -> {
                final int ink = inkOf(piece.look(), style.ink());
                if (piece.text().isEmpty()) {
                    c.rect(x, y + 3, 2, 2, ink);
                } else {
                    c.text(piece.text(), x, y + 1, ink, BODY * sizeOf(piece.look()));
                }
            }
            case RULE -> c.rect(x, y, piece.width(), 1, style.rule());
            case FIELD -> field(piece, x, y, form, caretOn);
            case PICTURE -> picture(piece, x, y);
            case PRE -> c.text(piece.text(), x, y + 1, style.ink(), BODY);
            case CELL -> {
                if (HEADER.equals(piece.text())) {
                    c.rect(x, y, piece.width(), piece.height(), style.header());
                }
                outline(x, y, piece.width(), piece.height(), style.rule());
            }
            case BOX -> box(piece.look(), x, y, piece.width(), piece.height());
        }
    }

    private void text(final PageLayout.Piece piece, final float x, final float y) {
        final WebInline.Span span = (WebInline.Span) piece.inline();
        final Style look = piece.look();
        final float size = BODY * (look == null ? style.scale(piece.heading()) : look.words().size());
        final int usual = span.link() ? style.link() : piece.heading() > 0 ? style.heading() : style.ink();
        final int colour = inkOf(look, usual);
        final float top = y + piece.height() - LEADING - GLYPH * size / HALF;
        final boolean bold = span.bold() || piece.heading() > 0;
        if (look != null && look.painted()) {
            box(look, x, y, piece.width(), piece.height());
        }
        if (look != null && look.words().shadow() != 0) {
            c.text(piece.text(), x + 0.5F, top + 0.5F, look.words().shadow(), size, Align.LEFT, bold);
        }
        c.text(piece.text(), x, top, colour, size, Align.LEFT, bold);
        final Style.Underline line = look == null ? Style.Underline.USUAL : look.words().underline();
        if (line == Style.Underline.ALWAYS || line == Style.Underline.USUAL && span.link()) {
            c.rect(x, top + GLYPH * size / HALF, piece.width(), 0.5F, colour);
        }
    }

    private void field(final PageLayout.Piece piece, final float x, final float y, final FormState form,
                       final boolean caretOn) {
        final WebInline.Field field = (WebInline.Field) piece.inline();
        final Style look = piece.look();
        final float w = piece.width();
        final float h = piece.height();
        final int ink = inkOf(look, style.ink());
        final float size = BODY * sizeOf(look);
        final float top = field.kind() == WebInline.Field.Kind.TEXTAREA ? y + 2
                : y + (h - (GLYPH - 1) * size / HALF) / HALF;
        face(look, field.kind() == WebInline.Field.Kind.SUBMIT ? style.button() : style.fieldFace(), x, y, w, h);
        switch (field.kind()) {
            case SUBMIT -> c.text(field.value(), x + w / 2, top, ink, size, Align.CENTRE, look != null
                    && look.words().bold());
            case CHECKBOX -> {
                if (form.ticked(field)) {
                    c.rect(x + 1.5F, y + 1.5F, w - 3, h - 3, ink);
                }
            }
            case SELECT -> {
                c.text(c.fit(form.value(field), w - 10, size), x + FIELD_PAD, top, ink, size);
                c.glyph(MobileArt.DROP, x + w - 7, y + h / 2 - 1.5F, style.dim(), 1);
            }
            case PASSWORD -> {
                final int dots = (int) Math.min(form.value(field).length(), (w - 6) / 3);
                for (int i = 0; i < dots; i++) {
                    c.rect(x + FIELD_PAD + i * 3, y + h / 2 - 1, 2, 2, ink);
                }
                if (form.typing() == field && caretOn) {
                    c.rect(x + FIELD_PAD + dots * 3, y + 1.5F, 0.5F, h - 3, ink);
                }
            }
            case TEXTAREA -> lines(form.value(field), x + FIELD_PAD, y + 2, w - 2 * FIELD_PAD, h - HALF, ink, size,
                    form.typing() == field && caretOn);
            default -> {
                final String fits = tail(form.value(field).replace('\n', ' '), w - 2 * FIELD_PAD, size);
                c.text(fits, x + FIELD_PAD, top, ink, size);
                if (form.typing() == field && caretOn) {
                    c.rect(x + FIELD_PAD + c.width(fits, size), top - 0.5F, 0.5F, GLYPH * size / HALF, ink);
                }
            }
        }
    }

    /* The text of a field of several lines, wrapped, the last of them that fit when it is being typed at its end. */
    private void lines(final String text, final float x, final float y, final float w, final float h, final int ink,
                       final float size, final boolean caret) {
        final List<String> all = new ArrayList<>();
        for (final String line : text.split("\n", -1)) {
            final List<String> wrapped = c.wrap(line, w, size);
            all.addAll(wrapped.isEmpty() ? List.of("") : wrapped);
        }
        final float line = GLYPH * size / HALF + 1;
        final int fit = Math.max(1, (int) (h / line));
        final int from = caret ? Math.max(0, all.size() - fit) : 0;
        for (int i = from; i < all.size() && i - from < fit; i++) {
            c.text(all.get(i), x, y + (i - from) * line, ink, size);
        }
        if (caret) {
            c.rect(x + c.width(all.getLast(), size), y + (Math.min(all.size(), fit) - 1) * line, 0.5F, line - 1, ink);
        }
    }

    /* The face and the edges of a field, the page's own when it gives it any. */
    private void face(@Nullable final Style look, final int face, final float x, final float y, final float w,
                      final float h) {
        final boolean own = look != null && look.painted();
        if (!own || !look.box().ground().painted()) {
            c.rect(x, y, w, h, face);
        }
        if (own) {
            box(look, x, y, w, h);
        } else {
            outline(x, y, w, h, style.fieldEdge());
        }
    }

    private void picture(final PageLayout.Piece piece, final float x, final float y) {
        final WebInline.Picture picture = (WebInline.Picture) piece.inline();
        final Style look = piece.look();
        float left = x;
        float top = y;
        int w = piece.width();
        int h = piece.height();
        if (look != null) {
            box(look, x, y, w, h);
            left += look.box().border().left() + look.box().padding().left();
            top += look.box().border().top() + look.box().padding().top();
            w -= look.box().across();
            h -= look.box().down();
        }
        final int wide = w;
        final int tall = h;
        final boolean[] drawn = new boolean[1];
        c.on(left, top, g -> drawn[0] = pictures.draw(g, picture.src(), 0, 0, wide, tall));
        if (!drawn[0]) {
            outline(left, top, w, h, style.rule());
            c.text(c.fit(picture.alt(), w - 4, BODY), left + 2, top + 2, style.dim(), BODY);
        }
    }

    private void box(final Style look, final float x, final float y, final float w, final float h) {
        c.on(x, y, g -> LookPaint.box(g, look, pictures, 0, 0, (int) w, (int) h));
    }

    private void outline(final float x, final float y, final float w, final float h, final int colour) {
        c.rect(x, y, w, 0.5F, colour);
        c.rect(x, y + h - 0.5F, w, 0.5F, colour);
        c.rect(x, y, 0.5F, h, colour);
        c.rect(x + w - 0.5F, y, 0.5F, h, colour);
    }

    /* The end of {@code text} that fits {@code wide}: a field shows what is being typed, its start scrolled away. */
    private String tail(final String text, final float wide, final float size) {
        int from = 0;
        while (from < text.length() && c.width(text.substring(from), size) > wide) {
            from++;
        }
        return text.substring(from);
    }

    private static int inkOf(@Nullable final Style look, final int usual) {
        return look == null || look.words().ink() == 0 ? usual : look.words().ink();
    }

    private static float sizeOf(@Nullable final Style look) {
        return look == null ? 1.0F : look.words().size();
    }
}
