/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.computers.gui.UnixStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

/**
 * A Unix desktop in little, wearing a theme: its wallpaper, its bar and a window of files, in the colours it would
 * have. It is what a theme is picked by.
 */
final class DeskThumb {

    /** How large one is drawn at its whole size. */
    static final int W = 128;
    static final int H = 85;

    private static final int WINDOW_X = 26;
    private static final int WINDOW_Y = 20;
    private static final int WINDOW_W = 74;
    private static final int WINDOW_H = 42;
    private static final int HEAD_H = 8;
    private static final int SIDE_W = 19;
    private static final int DOCK_W = 11;
    private static final int BAR_H = 10;
    private static final float HAIR = 0.67F;
    private static final double SHADE = 0.45;
    private static final double FAINT = 0.06;

    private DeskThumb() {
    }

    /** Draws the desktop the window is on wearing {@code style}, its corner at a point and {@code times} its size. */
    static void draw(final PagePen pen, final int x, final int y, final float times, final DesktopState desktop,
                     final UnixStyle style) {
        final UnixInk ink = desktop.prefs().inkFor(style);
        final UnixInk.Colours c = ink.colours();
        final GuiGraphics g = pen.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(times, times, 1.0F);
        UnixWalls.of(ink, desktop.prefs().lookEra()).swatch(g, 0, 0, W, H);
        final boolean dock = ink.ubuntu() && ink.desk() == UnixInk.Desk.GNOME;
        window(g, ink, c, WINDOW_X + (dock ? HEAD_H : 0));
        if (ink.desk() == UnixInk.Desk.GNOME) {
            topBar(g, c, dock);
        } else {
            footBar(g, ink, c);
        }
        g.flush();
        g.pose().popPose();
    }

    private static void window(final GuiGraphics g, final UnixInk ink, final UnixInk.Colours c, final int x) {
        final int y = WINDOW_Y;
        final int ground = solid(c.solid());
        final int written = solid(c.ink());
        final int head = solid(c.head());
        rect(g, x + 1, y + 2, WINDOW_W, WINDOW_H, PagePen.mix(solid(c.bar()), 0xFF << 24, SHADE));
        rect(g, x, y, WINDOW_W, WINDOW_H, ground);
        rect(g, x, y, WINDOW_W, HEAD_H, head);
        if (ink.desk() == UnixInk.Desk.PLASMA) {
            rect(g, x, y + HEAD_H - HAIR, WINDOW_W, HAIR, solid(c.accent()));
        }
        final int buttons = ink.desk() == UnixInk.Desk.GNOME ? 1 : 3;
        for (int i = 0; i < buttons; i++) {
            final boolean marked = i == 0 && (ink.desk() == UnixInk.Desk.CINNAMON || ink.ubuntu());
            rect(g, x + WINDOW_W - 7 - i * 6, y + 2.33F, 3.67F, 3.67F, marked ? solid(c.accent())
                    : PagePen.mix(head, solid(c.headInk()), SHADE));
        }
        rect(g, x, y + HEAD_H, SIDE_W, WINDOW_H - HEAD_H, PagePen.mix(ground, written, FAINT));
        rect(g, x + 1.33F, y + 16, 16.33F, 5, solid(c.accent()));
        for (int i = 0; i < 4; i++) {
            rect(g, x + 3, y + 11 + i * 6.6F, 10, 1.67F, i == 1 ? solid(ink.onAccent())
                    : PagePen.mix(ground, written, SHADE));
        }
        final int folder = solid(c.accent());
        for (int i = 0; i < 6; i++) {
            final float fx = x + 25 + i % 3 * 16;
            final float fy = y + 13 + i / 3 * 15;
            rect(g, fx, fy, 5, 2, PagePen.mix(folder, 0xFF << 24, 0.15));
            rect(g, fx, fy + 1.33F, 10, 6.67F, folder);
            rect(g, fx + 1, fy + 10, 8, 1, PagePen.mix(ground, written, SHADE));
        }
    }

    private static void topBar(final GuiGraphics g, final UnixInk.Colours c, final boolean dock) {
        final int bar = solid(c.bar());
        final int written = solid(c.barInk());
        final int quiet = PagePen.mix(written, bar, SHADE);
        rect(g, 0, 0, W, 7, bar);
        rect(g, 4, 2.33F, 8, 2.33F, written);
        rect(g, 14, 2.33F, 2.33F, 2.33F, quiet);
        rect(g, W / 2.0F - 9, 2.67F, 18, 1.67F, written);
        for (int i = 0; i < 3; i++) {
            rect(g, W - 16 + i * 5, 2.33F, 3, 2.33F, quiet);
        }
        if (dock) {
            rect(g, 0, 7, DOCK_W, H - 7, PagePen.mix(bar, solid(c.accent()), 0.12));
            for (int i = 0; i < 5; i++) {
                rect(g, 2.67F, 11 + i * 9, 5.67F, 5.67F, i == 0 ? solid(c.accent()) : quiet);
            }
        }
    }

    private static void footBar(final GuiGraphics g, final UnixInk ink, final UnixInk.Colours c) {
        final boolean floats = ink.desk() == UnixInk.Desk.PLASMA;
        final int bar = solid(c.bar());
        final int written = solid(c.barInk());
        final float x = floats ? 3 : 0;
        final float w = floats ? W - 6 : W;
        final float y = H - BAR_H - (floats ? 3 : 0);
        rect(g, x, y, w, BAR_H, bar);
        rect(g, x + 2, y + 1.67F, 6.67F, 6.67F, solid(c.accent()));
        for (int i = 0; i < 3; i++) {
            rect(g, x + 13 + i * 9, y + 2.33F, 5.33F, 5.33F, PagePen.mix(written, bar, SHADE));
        }
        for (int i = 0; i < 3; i++) {
            rect(g, x + w - 34 + i * 5, y + 3.67F, 3, 2.67F, written);
        }
        rect(g, x + w - 16, y + 4, 13, 2, written);
    }

    /** A plate's colour with nothing seen through it: a thumb has nothing under it but its own wallpaper. */
    private static int solid(final int colour) {
        return 0xFF << 24 | colour;
    }

    private static void rect(final GuiGraphics g, final float x, final float y, final float w, final float h,
                             final int colour) {
        final Matrix4f pose = g.pose().last().pose();
        final VertexConsumer into = g.bufferSource().getBuffer(RenderType.gui());
        into.addVertex(pose, x, y, 0).setColor(colour);
        into.addVertex(pose, x, y + h, 0).setColor(colour);
        into.addVertex(pose, x + w, y + h, 0).setColor(colour);
        into.addVertex(pose, x + w, y, 0).setColor(colour);
    }
}
