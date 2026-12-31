/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.BootSplashArt;
import dev.jstech.computers.client.MonitorScreenTexts;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How Frames 12 comes up (computers/docs/design/operating-systems.md): its four panes lit one after another, the
 * circles of its wallpaper going out from them and the ring of dots under them, and then the sign-in Frames 10 began,
 * over the wallpaper. Its first start greets the machine in the panes' place, and it closes behind the same mark.
 */
@PaletteHolder
public final class Frames12Splash {

    /** Frames 12's, {@code jsc:boot/frames_12}: the dark, the circles at their brightest, the ink, its softer line. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/frames_12",
            new Colours(0xFF050A18, 0x6E2878DC, 0xFFFFFFFF, 0xFFC8D6EA, 0xFF0E3C64));

    private static final ResourceLocation WALL = SplashKit.wallpaper("exa");
    private static final ResourceLocation PANES = SplashKit.splash("frames_12_panes");
    private static final int PANE_COUNT = 4;
    private static final int PANE_TEX = 84;
    /* How many ticks each pane takes to light, and when the ring joins them. */
    private static final float PANE_TICKS = 6.0F;
    private static final int RING_AFTER = 22;
    /* The circles: how many, how long one takes to go out, from where, how far, and how thick. */
    private static final int CIRCLES = 3;
    private static final double CIRCLE_TICKS = 48.0;
    private static final int CIRCLE_FROM = 35;
    private static final int CIRCLE_GOES = 165;
    private static final int CIRCLE_THICK = 3;
    /* The room the circles leave round words, and round the turning ring from its middle. */
    private static final int QUIET = 6;
    private static final int QUIET_RING = 14;
    private static final float SIGN_IN_FROM = 0.73F;
    private static final float SIGNED_IN = 0.78F;

    private Frames12Splash() {
    }

    /** Its start, or its close. */
    public static void draw(final SplashFrame f) {
        final Colours c = PALETTE.get();
        final boolean greeting = !f.title().isEmpty() && !f.going();
        if (!f.going() && !greeting && f.at() >= SIGN_IN_FROM) {
            signIn(f, c);
            SplashKit.giveWay(f, c.dark(), f.between(SIGN_IN_FROM, SIGNED_IN));
            return;
        }
        final GuiGraphics g = f.g();
        f.fill(c.dark());
        circles(f, c, greeting);
        if (greeting) {
            SplashKit.words(g, f.font(), f.title(), f.centre(), f.y() + StartScreenLayout.MARK_Y + 10, 3.0F, c.ink());
        } else {
            mark(f, f.going() ? PANE_COUNT : f.ticks() / PANE_TICKS);
        }
        if (f.going() || greeting || f.ticks() > RING_AFTER) {
            SplashKit.dots(g, f.centre(), f.y() + StartScreenLayout.MARK_RING_Y, f.loop(), c.ink());
        }
        if (!f.subtitle().isEmpty()) {
            Draw.textCentered(g, f.font(), f.subtitle(), f.centre(), f.y() + StartScreenLayout.MARK_LINE_Y, c.soft());
        }
    }

    /** Its wallpaper as one colour, for what melts out of it. */
    public static int ground() {
        return PALETTE.get().wall();
    }

    private static void mark(final SplashFrame f, final float lit) {
        final GuiGraphics g = f.g();
        final int side = StartScreenLayout.PANE;
        final int step = side + StartScreenLayout.PANE_GAP;
        final int left = f.centre() - (step + side) / 2;
        final int top = f.y() + StartScreenLayout.MARK_Y;
        for (int n = 0; n < PANE_COUNT; n++) {
            final float shown = Math.max(0.0F, Math.min(1.0F, lit - n));
            if (shown <= 0.0F) {
                continue;
            }
            final int pane = n;
            g.setColor(1.0F, 1.0F, 1.0F, shown);
            Draw.blended(() -> g.blit(PANES, left + pane % 2 * step, top + pane / 2 * step, side, side,
                    pane * PANE_TEX, 0.0F, PANE_TEX, PANE_TEX, PANE_TEX * PANE_COUNT, PANE_TEX));
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /*
     * Circles going out from the mark, each fading as it goes, a row of the glass at a time. They break round the ring
     * and the line under it, and round the greeting, so nothing that is read has a stroke running through it.
     */
    private static void circles(final SplashFrame f, final Colours c, final boolean greeting) {
        final int cy = f.y() + StartScreenLayout.MARK_Y + StartScreenLayout.PANE + StartScreenLayout.PANE_GAP / 2;
        final int ringTop = f.y() + StartScreenLayout.MARK_RING_Y - QUIET_RING;
        final int lineTop = f.y() + StartScreenLayout.MARK_LINE_Y - QUIET;
        final int lineFoot = f.y() + StartScreenLayout.MARK_LINE_Y + f.font().lineHeight + QUIET;
        final int lineHalf = f.subtitle().isEmpty() ? 0 : f.font().width(f.subtitle()) / 2 + QUIET;
        final int titleTop = f.y() + StartScreenLayout.MARK_Y + 10 - QUIET;
        final int titleFoot = titleTop + 3 * f.font().lineHeight + 2 * QUIET;
        final int titleHalf = greeting ? 3 * f.font().width(f.title()) / 2 + QUIET : 0;
        for (int n = 0; n < CIRCLES; n++) {
            final double t = (f.loop() / CIRCLE_TICKS + n / (double) CIRCLES) % 1.0;
            final double outer = CIRCLE_FROM + t * CIRCLE_GOES;
            final double inner = outer - CIRCLE_THICK;
            final int colour = SplashKit.faded(c.circle(), (float) (1.0 - t));
            final int from = Math.max(f.y(), (int) Math.ceil(cy - outer));
            final int to = Math.min(f.y() + f.h() - 1, (int) Math.floor(cy + outer));
            for (int y = from; y <= to; y++) {
                final double dy = y - cy;
                final int wide = (int) Math.round(Math.sqrt(outer * outer - dy * dy));
                final int hollow = Math.abs(dy) >= inner ? 0 : (int) Math.round(Math.sqrt(inner * inner - dy * dy));
                final int quiet = y >= lineTop && y < lineFoot ? lineHalf
                        : y >= ringTop && y < lineTop ? QUIET_RING : y >= titleTop && y < titleFoot ? titleHalf : 0;
                final int clear = Math.max(hollow, quiet);
                span(f, f.centre() - wide, f.centre() - clear, y, colour);
                span(f, f.centre() + clear, f.centre() + wide, y, colour);
            }
        }
    }

    private static void span(final SplashFrame f, final int from, final int to, final int y, final int colour) {
        final int left = Math.max(f.x(), from);
        final int right = Math.min(f.x() + f.w(), to);
        if (right > left) {
            f.g().fill(left, y, right, y + 1, colour);
        }
    }

    private static void signIn(final SplashFrame f, final Colours c) {
        final GuiGraphics g = f.g();
        SplashKit.ground(f, WALL);
        final int side = StartScreenLayout.SIGN_PICTURE;
        BootSplashArt.account(g, f.centre() - side / 2, f.y() + StartScreenLayout.SIGN_PICTURE_Y, side);
        SplashKit.words(g, f.font(), f.who().hostName(), f.centre(), f.y() + StartScreenLayout.SIGN_NAME_Y, 1.5F,
                c.ink());
        Draw.textCentered(g, f.font(), GameText.resolve(MonitorScreenTexts.WELCOME_TITLE), f.centre(),
                f.y() + StartScreenLayout.SIGN_WORD_Y, c.ink());
        SplashKit.dots(g, f.centre(), f.y() + StartScreenLayout.SIGN_RING_Y, f.loop(), c.ink());
    }

    /** Frames 12's colours, as the palette above names them, and its wallpaper as one colour. */
    private record Colours(int dark, int circle, int ink, int soft, int wall) {
    }
}
