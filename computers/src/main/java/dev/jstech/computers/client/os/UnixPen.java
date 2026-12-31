/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.machine.MachineArt;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The hand GNOME, KDE Plasma and Cinnamon are drawn with: plates in the theme's colours, or of frosted glass where the
 * theme is of glass, the line that marks what is in front, plain in the accent or a run of light, and icons with their
 * names under them.
 */
final class UnixPen extends ShellPen {

    private final UnixInk ink;

    /* The wallpaper out of focus behind the desktop being drawn, and its size; everything is drawn on one thread. */
    @Nullable
    private static WallpaperFrost.Frost frost;
    private static int screenW = 1;
    private static int screenH = 1;

    private static final int HOVER = 0x3C;

    UnixPen(final GuiGraphics g, final Font font, final UnixInk ink, @Nullable final List<Hit> hits,
            final int mouseX, final int mouseY) {
        super(g, font, hits, mouseX, mouseY);
        this.ink = ink;
    }

    /** Says that {@code desktop} is what is drawn from here on, so its glass shows its own wallpaper. */
    static void begin(final DesktopState desktop, final UnixInk ink) {
        frost = ink.glass() ? WallpaperFrost.of(desktop) : null;
        screenW = Math.max(1, desktop.view().width());
        screenH = Math.max(1, desktop.view().height());
    }

    UnixInk ink() {
        return this.ink;
    }

    UnixInk.Colours colours() {
        return this.ink.colours();
    }

    /** A plate in {@code ground}, over what is behind it out of focus where the theme is of glass. */
    void plate(final float x, final float y, final float w, final float h, final int ground) {
        if (this.ink.glass()) {
            this.frosted(frost, screenW, screenH, x, y, w, h, ground, this.colours().solid());
        } else {
            this.rect(x, y, w, h, ground);
        }
    }

    /** The same with its shadow under it. */
    void plate(final float x, final float y, final float w, final float h, final int ground, final int shadow) {
        this.rect(x + 2, y + 4, w, h, shadow);
        this.plate(x, y, w, h, ground);
    }

    /** What marks what is in front: a line of the accent, or the Exa's run of light. */
    void light(final float x, final float y, final float w, final float h) {
        if (this.ink.glass()) {
            this.run(x, y, w, h, this.ink.lit(0.0), this.ink.lit(1.0));
        } else {
            this.rect(x, y, w, h, this.colours().accent());
        }
    }

    /** A button filled with what marks things. */
    void lit(final float x, final float y, final float w, final float h) {
        this.light(x, y, w, h);
    }

    /** An icon of the set {@code look} with its middle at {@code cx}, its name under it. */
    void named(@Nullable final ResourceLocation program, final String look, final String name, final float cx,
               final float y, final float side, final float room, final int colour) {
        this.icon(program, look, cx - side / 2, y, side);
        this.textMid(this.cut(name, room, SMALL), cx, y + side + 3.6F, colour, SMALL);
    }

    /** What lies over a thing the pointer is on, on a light ground and a dark one alike: a little of the quiet ink. */
    int hover() {
        return MachineArt.alpha(this.colours().dim(), HOVER);
    }
}
