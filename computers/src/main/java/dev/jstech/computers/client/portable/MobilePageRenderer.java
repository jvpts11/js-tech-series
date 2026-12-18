/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.os.web.FormState;
import dev.jstech.computers.client.os.web.PageStyle;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A page as a portable's browser draws it (computers/docs/design/internet.md): the browsers' one layout, measured and
 * drawn on the portable's canvas in the small type a phone fits a page in, its headings larger.
 */
final class MobilePageRenderer implements IPageMetrics {

    private final MobileCanvas c;
    private final PageStyle style;

    /* The font of a page's words, as the canvas sizes it, and the room a line takes over its words. */
    private static final float BODY = MobileCanvas.SMALL;
    private static final float GLYPH = 9.0F;
    private static final float LEADING = 2.0F;
    private static final float HALF = 2.0F;
    private static final int ITEM = 16;
    private static final String ITEM_SCHEME = "item:";
    private static final String HEADER = "header";
    /* The room around a field's words, and a field's height. */
    private static final int FIELD_PAD = 3;
    private static final int FIELD_H = 10;
    private static final int AREA_H = 28;
    private static final int BOX = 7;
    private static final int MOST_FIELD = 110;

    MobilePageRenderer(final MobileCanvas c, final PageStyle style) {
        this.c = c;
        this.style = style;
    }

    @Override
    public int width(final String text, final WebInline.Span span, final int heading) {
        return (int) Math.ceil(c.width(text, size(heading)) + (span.bold() ? size(heading) / HALF : 0));
    }

    @Override
    public int lineHeight(final int heading) {
        return (int) Math.ceil(GLYPH * size(heading) / HALF + LEADING);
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

    /**
     * Draws the page in the box at {@code (x, y)}, {@code w} by {@code h}, its words {@code pad} in from its sides and
     * top, scrolled down by {@code scroll}.
     */
    void draw(final PageLayout.Laid laid, final float x, final float y, final float w, final float h, final float pad,
              final int scroll, final FormState form, final boolean caretOn) {
        c.rect(x, y, w, h, style.ground());
        c.clipped(x, y, w, h, () -> {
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
                if (piece.text().isEmpty()) {
                    c.rect(x, y + 3, 2, 2, style.ink());
                } else {
                    c.text(piece.text(), x, y + 1, style.ink(), BODY);
                }
            }
            case RULE -> c.rect(x, y, piece.width(), 1, style.rule());
            case FIELD -> field((WebInline.Field) piece.inline(), x, y, piece.width(), piece.height(), form,
                    caretOn);
            case PICTURE -> picture((WebInline.Picture) piece.inline(), x, y, piece.width(), piece.height());
            case PRE -> c.text(piece.text(), x, y + 1, style.ink(), BODY);
            case CELL -> {
                if (HEADER.equals(piece.text())) {
                    c.rect(x, y, piece.width(), piece.height(), style.header());
                }
                outline(x, y, piece.width(), piece.height(), style.rule());
            }
        }
    }

    private void text(final PageLayout.Piece piece, final float x, final float y) {
        final WebInline.Span span = (WebInline.Span) piece.inline();
        final float size = size(piece.heading());
        final int colour = span.link() ? style.link() : piece.heading() > 0 ? style.heading() : style.ink();
        final float top = y + piece.height() - LEADING - GLYPH * size / HALF;
        c.text(piece.text(), x, top, colour, size, Align.LEFT, span.bold() || piece.heading() > 0);
        if (span.link()) {
            c.rect(x, top + GLYPH * size / HALF, piece.width(), 0.5F, style.link());
        }
    }

    private void field(final WebInline.Field field, final float x, final float y, final float w, final float h,
                       final FormState form, final boolean caretOn) {
        if (field.kind() == WebInline.Field.Kind.SUBMIT) {
            c.rect(x, y, w, h, style.button());
            outline(x, y, w, h, style.fieldEdge());
            c.text(field.value(), x + w / 2, y + 2, style.ink(), BODY, Align.CENTRE, false);
            return;
        }
        c.rect(x, y, w, h, style.fieldFace());
        outline(x, y, w, h, style.fieldEdge());
        switch (field.kind()) {
            case CHECKBOX -> {
                if (form.ticked(field)) {
                    c.rect(x + 1.5F, y + 1.5F, w - 3, h - 3, style.ink());
                }
            }
            case SELECT -> {
                c.text(c.fit(form.value(field), w - 10, BODY), x + FIELD_PAD, y + 2, style.ink(), BODY);
                c.glyph(MobileArt.DROP, x + w - 7, y + 3.5F, style.dim(), 1);
            }
            case PASSWORD -> {
                final int dots = (int) Math.min(form.value(field).length(), (w - 6) / 3);
                for (int i = 0; i < dots; i++) {
                    c.rect(x + FIELD_PAD + i * 3, y + 4, 2, 2, style.ink());
                }
                if (form.typing() == field && caretOn) {
                    c.rect(x + FIELD_PAD + dots * 3, y + 1.5F, 0.5F, h - 3, style.ink());
                }
            }
            default -> {
                final String fits = tail(form.value(field), w - 2 * FIELD_PAD);
                c.text(fits, x + FIELD_PAD, y + 2, style.ink(), BODY);
                if (form.typing() == field && caretOn) {
                    final float at = x + FIELD_PAD + c.width(fits, BODY);
                    c.rect(at, y + 1.5F, 0.5F, h - 3, style.ink());
                }
            }
        }
    }

    private void picture(final WebInline.Picture picture, final float x, final float y, final float w,
                         final float h) {
        if (picture.src().startsWith(ITEM_SCHEME)) {
            final ResourceLocation id = ResourceLocation.tryParse(picture.src().substring(ITEM_SCHEME.length()));
            final Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) {
                c.item(new ItemStack(item), x, y, Math.max(ITEM / HALF, Math.min(w, h)));
                return;
            }
        }
        outline(x, y, w, h, style.rule());
        c.text(c.fit(picture.alt(), w - 4, BODY), x + 2, y + 2, style.dim(), BODY);
    }

    private void outline(final float x, final float y, final float w, final float h, final int colour) {
        c.rect(x, y, w, 0.5F, colour);
        c.rect(x, y + h - 0.5F, w, 0.5F, colour);
        c.rect(x, y, 0.5F, h, colour);
        c.rect(x + w - 0.5F, y, 0.5F, h, colour);
    }

    /* The end of {@code text} that fits {@code wide}: a field shows what is being typed, its start scrolled away. */
    private String tail(final String text, final float wide) {
        int from = 0;
        while (from < text.length() && c.width(text.substring(from), BODY) > wide) {
            from++;
        }
        return text.substring(from);
    }

    private float size(final int heading) {
        return BODY * style.scale(heading);
    }
}
