/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.SplashLogos;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.effect.EffectCurves;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How Droidix comes up on the PC (computers/docs/design/operating-systems.md): as on its telephones, at the glass's
 * size, the droid over the word with a light running through its letters, and Doodle's name at the foot.
 */
@PaletteHolder
public final class DroidixSplash {

    /** Droidix's, {@code jsc:boot/droidix}: the ground from top to foot, the word unlit and lit, and the small line. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/droidix",
            new Colours(0xFF000000, 0xFF000E0C, 0xFF2C3E36, 0xFF3DDC84, 0xFF6C7A74));

    private static final ResourceLocation DROID =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/mobile/droid.png");
    private static final ResourceLocation WORD = SplashKit.splash("droidix_name");
    private static final ResourceLocation DOODLE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/house/doodle_mark_dark.png");
    private static final int DROID_TEX_W = 12;
    private static final int DROID_TEX_H = 9;
    /* The light: how far to each side it reaches, how long one pass takes, and the width of the word drawn at once. */
    private static final int REACH = 45;
    private static final int PASS_TICKS = 36;
    private static final int COLUMN = 2;
    private static final int GAP = 5;

    private DroidixSplash() {
    }

    /** Its start, or its close: the droid, and what it is doing. */
    public static void draw(final SplashFrame f) {
        final Colours c = PALETTE.get();
        final GuiGraphics g = f.g();
        g.fillGradient(f.x(), f.y(), f.x() + f.w(), f.y() + f.h(), c.top(), c.foot());
        SplashKit.picture(g, DROID, f.centre() - StartScreenLayout.DROID_W / 2, f.y() + StartScreenLayout.DROID_Y,
                StartScreenLayout.DROID_W, StartScreenLayout.DROID_H, DROID_TEX_W, DROID_TEX_H);
        if (f.going()) {
            Draw.textCentered(g, f.font(), GameText.resolve(SplashTexts.SHUTTING_DOWN.text()), f.centre(),
                    f.y() + StartScreenLayout.WORD_Y, c.small());
            return;
        }
        word(f, c);
        final String by = GameText.resolve(SplashTexts.POWERED_BY.text());
        final int left = f.centre() - (TextWall.width(f.font(), by) + GAP + StartScreenLayout.HOUSE_W) / 2;
        TextWall.draw(g, f.font(), by, left, f.y() + StartScreenLayout.POWERED_Y, c.small());
        SplashKit.picture(g, DOODLE, left + TextWall.width(f.font(), by) + GAP, f.y() + StartScreenLayout.HOUSE_Y,
                StartScreenLayout.HOUSE_W, StartScreenLayout.HOUSE_H, StartScreenLayout.HOUSE_W,
                StartScreenLayout.HOUSE_H);
    }

    /** The foot of its ground, for what melts out of it. */
    public static int ground() {
        return PALETTE.get().foot();
    }

    /*
     * The word, a column of it at a time in the colour the light gives it there. The light starts and ends off the
     * word, so one pass runs into the next; with motion reduced there is none, and the word stands lit.
     */
    private static void word(final SplashFrame f, final Colours c) {
        final int w = StartScreenLayout.WORD_W;
        final int x = f.centre() - w / 2;
        final int y = f.y() + StartScreenLayout.WORD_Y;
        final boolean still = MotionClock.reduced();
        final double at = f.loop() % PASS_TICKS / PASS_TICKS * (w + 2 * REACH) - REACH;
        for (int u = 0; u < w; u += COLUMN) {
            final double near = still ? 1.0 : Math.max(0.0, 1.0 - Math.abs(u - at) / REACH);
            SplashLogos.part(f.g(), WORD, x, y, w, StartScreenLayout.WORD_H, u, Math.min(COLUMN, w - u),
                    EffectCurves.blend(c.unlit(), c.lit(), near));
        }
    }

    /** Droidix's colours, as the palette above names them. */
    private record Colours(int top, int foot, int unlit, int lit, int small) {
    }
}
