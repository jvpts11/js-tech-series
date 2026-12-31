/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.core.client.gui.component.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

/** The strokes the drawn firmwares of the makers share: text a little under the font's size, buttons and pictures. */
final class HousePen {

    /** The size those screens write at, against the font's own. */
    static final float SIZE = 0.85f;

    private HousePen() {
    }

    static void text(final SetupCanvas c, final String text, final int x, final int y, final int room,
                     final int color) {
        c.sized(cut(c, text, room), x, y, color, SIZE);
    }

    static void right(final SetupCanvas c, final String text, final int right, final int y, final int room,
                      final int color) {
        final String shown = cut(c, text, room);
        c.sized(shown, right - width(c, shown), y, color, SIZE);
    }

    static void middle(final SetupCanvas c, final String text, final int middle, final int y, final int room,
                       final int color) {
        final String shown = cut(c, text, room);
        c.sized(shown, middle - width(c, shown) / 2, y, color, SIZE);
    }

    /** The same in bold, from {@code x}. */
    static void bold(final SetupCanvas c, final String text, final int x, final int y, final int color,
                     final float size) {
        final GuiGraphics g = c.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(size, size, 1.0f);
        Draw.text(g, c.font(), Component.literal(text).withStyle(ChatFormatting.BOLD), 0, 0, color);
        g.pose().popPose();
    }

    static int width(final SetupCanvas c, final String text) {
        return Math.round(c.width(text) * SIZE);
    }

    /** How wide it comes out in bold. */
    static int boldWidth(final SetupCanvas c, final String text, final float size) {
        return Math.round(c.font().width(Component.literal(text).withStyle(ChatFormatting.BOLD)) * size);
    }

    /** A button with its word in the middle, which does what it is for when it is clicked. */
    static void button(final SetupCanvas c, final String word, final int x, final int y, final int w, final int h,
                       final Look look, final Runnable pressed) {
        c.box(x, y, w, h, look.ground(), look.edge());
        middle(c, word, x + w / 2, y + (h - 6) / 2, w - 4, look.ink());
        c.answers(x, y, w, h, pressed);
    }

    /** A picture {@code w} by {@code h} pixels, drawn {@code scale} times its size with its top left at (x, y). */
    static void picture(final SetupCanvas c, final ResourceLocation picture, final int w, final int h, final float x,
                        final float y, final float scale) {
        final GuiGraphics g = c.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        Draw.blended(() -> g.blit(picture, 0, 0, 0.0f, 0.0f, w, h, w, h));
        g.pose().popPose();
    }

    private static String cut(final SetupCanvas c, final String text, final int room) {
        return c.cut(text, (int) (room / SIZE));
    }

    /** A button's colours: its ground, the line round it and its word. */
    record Look(int ground, int edge, int ink) {
    }
}
