/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.DesktopItems;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.core.client.gui.component.Draw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Draws a laid-out page in a browser's window (computers/docs/design/internet.md), in the browser's style: its text,
 * links underlined, headings larger, list marks, rules, tables with their frames, form fields as the player filled
 * them, and pictures, an {@code item:} picture being the game's own picture of that item. It measures the same way
 * for {@link PageLayout}, with the game's type.
 */
final class PageRenderer implements IPageMetrics {

    private final Font font;
    private final PageStyle style;

    /* A picture with no picture to draw is a box with its alt text; an item is drawn at least this big. */
    private static final int ITEM = 16;
    private static final String ITEM_SCHEME = "item:";

    PageRenderer(final Font font, final PageStyle style) {
        this.font = font;
        this.style = style;
    }

    @Override
    public int width(final String text, final WebInline.Span span, final int heading) {
        return Math.round(font.width(styled(text, span)) * style.scale(heading));
    }

    @Override
    public int lineHeight(final int heading) {
        return (int) Math.ceil(11 * style.scale(heading));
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

    /** Draws the page on {@code box}, scrolled down by {@code scroll}, the fields as {@code form} holds them. */
    void draw(final GuiGraphics g, final PageLayout.Laid laid, final BrowserLayout.Box box, final int scroll,
              final FormState form, final boolean caretOn) {
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), style.ground());
        Draw.pushScissor(g, box.x(), box.y(), box.x() + box.width(), box.y() + box.height());
        final int ox = box.x() + 6;
        final int oy = box.y() + 5 - scroll;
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
            case FIELD -> field(g, (WebInline.Field) piece.inline(), x, y, piece.width(), piece.height(), form,
                    caretOn);
            case PICTURE -> picture(g, (WebInline.Picture) piece.inline(), x, y, piece.width(), piece.height());
            case PRE -> Draw.text(g, font, piece.text(), x, y + 1, style.ink());
            case CELL -> cell(g, piece, x, y);
        }
    }

    private void text(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        final WebInline.Span span = (WebInline.Span) piece.inline();
        final float scale = style.scale(piece.heading());
        final int colour = span.link() ? style.link() : piece.heading() > 0 ? style.heading() : style.ink();
        final int top = y + piece.height() - Math.round(9 * scale);
        g.pose().pushPose();
        g.pose().translate(x, top, 0);
        g.pose().scale(scale, scale, 1.0f);
        Draw.text(g, font, styled(piece.text(), span), 0, 0, colour);
        g.pose().popPose();
        if (span.link()) {
            final int under = top + Math.round(9 * scale);
            g.fill(x, under, x + piece.width(), under + 1, style.link());
        }
    }

    private void marker(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        if (piece.text().isEmpty()) {
            g.fill(x, y + 4, x + 3, y + 7, style.ink());
        } else {
            Draw.text(g, font, piece.text(), x, y + 1, style.ink());
        }
    }

    private void cell(final GuiGraphics g, final PageLayout.Piece piece, final int x, final int y) {
        if ("header".equals(piece.text())) {
            g.fill(x, y, x + piece.width(), y + piece.height(), style.header());
        }
        Draw.outline(g, x, y, piece.width(), piece.height(), style.rule());
    }

    private void field(final GuiGraphics g, final WebInline.Field field, final int x, final int y, final int w,
                       final int h, final FormState form, final boolean caretOn) {
        switch (field.kind()) {
            case CHECKBOX -> {
                g.fill(x, y, x + w, y + h, style.fieldFace());
                Draw.outline(g, x, y, w, h, style.fieldEdge());
                if (form.ticked(field)) {
                    g.fill(x + 2, y + 2, x + w - 2, y + h - 2, style.ink());
                }
            }
            case SUBMIT -> {
                g.fill(x, y, x + w, y + h, style.button());
                Draw.outline(g, x, y, w, h, style.fieldEdge());
                Draw.textCentered(g, font, field.value(), x + w / 2, y + 2, style.ink());
            }
            case SELECT -> {
                g.fill(x, y, x + w, y + h, style.fieldFace());
                Draw.outline(g, x, y, w, h, style.fieldEdge());
                Draw.text(g, font, form.value(field), x + 3, y + 2, style.ink());
                for (int i = 0; i < 3; i++) {
                    g.fill(x + w - 9 + i, y + 5 + i, x + w - 4 - i, y + 6 + i, style.dim());
                }
            }
            case PASSWORD -> {
                g.fill(x, y, x + w, y + h, style.fieldFace());
                Draw.outline(g, x, y, w, h, style.fieldEdge());
                final int dots = Math.min(form.value(field).length(), (w - 6) / 5);
                for (int i = 0; i < dots; i++) {
                    g.fill(x + 4 + i * 5, y + 5, x + 7 + i * 5, y + 8, style.ink());
                }
                if (form.typing() == field && caretOn) {
                    g.fill(x + 4 + dots * 5, y + 2, x + 5 + dots * 5, y + h - 2, style.ink());
                }
            }
            default -> {
                g.fill(x, y, x + w, y + h, style.fieldFace());
                Draw.outline(g, x, y, w, h, style.fieldEdge());
                final String fits = font.plainSubstrByWidth(form.value(field), w - 6, true);
                Draw.text(g, font, fits, x + 3, y + 2, style.ink());
                if (form.typing() == field && caretOn) {
                    final int at = x + 3 + font.width(fits);
                    g.fill(at, y + 2, at + 1, y + h - 2, style.ink());
                }
            }
        }
    }

    private void picture(final GuiGraphics g, final WebInline.Picture picture, final int x, final int y,
                         final int w, final int h) {
        if (picture.src().startsWith(ITEM_SCHEME)) {
            final ResourceLocation id = ResourceLocation.tryParse(picture.src().substring(ITEM_SCHEME.length()));
            final Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) {
                final float scale = Math.max(1.0f, Math.min(w, h) / (float) ITEM);
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().scale(scale, scale, 1.0f);
                DesktopItems.item(g, new ItemStack(item), 0, 0);
                g.pose().popPose();
                return;
            }
        }
        Draw.outline(g, x, y, w, h, style.rule());
        Draw.text(g, font, font.plainSubstrByWidth(picture.alt(), w - 4), x + 2, y + 2, style.dim());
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
