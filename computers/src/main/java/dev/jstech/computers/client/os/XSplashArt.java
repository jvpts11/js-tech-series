/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.client.splash.SplashFrame;
import dev.jstech.computers.client.splash.SplashKit;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * What the two X desktops with no plate of CDE's show between the system's last line and themselves
 * (computers/docs/design/operating-systems.md): OpenWindows its banner over the backdrop, Sun's mark, its version and
 * its copyright, with OPEN LOOK's stopwatch for a pointer; and CTWM, which has nothing of the kind, the X server under
 * it, the root woven black and white with the X pointer in its middle, until CTWM paints the root and puts its own two
 * panels up.
 */
@PaletteHolder
public final class XSplashArt {

    /** The banner's, {@code jsc:splash/openwindows}: its shadow, line, light, shade, face, paper, ink and dim. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "splash/openwindows",
            new Colours(0x6E000000, 0xFF000000, 0xFFFFFFFF, 0xFF808080, 0xFFCCCCCC, 0xFFFCFCFC, 0xFF000000,
                    0xFF404040, 0xFF5F7F9F, 0xFF3A5F8A));

    private static final ResourceLocation SLATE = SplashKit.wallpaper("openwindows");
    private static final ResourceLocation ROOT = SplashKit.wallpaper("ctwm");
    private static final ResourceLocation WEAVE = SplashKit.splash("ground/x_weave");
    private static final ResourceLocation POINTER = SplashKit.splash("x_cursor");
    private static final ResourceLocation STOPWATCH = SplashKit.splash("open_look_busy");
    private static final ResourceLocation SUN =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/house/sun_mark.png");
    private static final int SUN_TEX_W = 94;
    private static final int SUN_TEX_H = 22;
    private static final int POINTER_SIZE = 15;
    private static final int STOPWATCH_FRAMES = 8;
    private static final int STOPWATCH_TICKS = 4;
    /* The banner's words, as the product carried them: data, not player text. */
    private static final String NAME = "OpenWindows";
    private static final String VERSION = "Version 3.5.1";
    private static final String COPYRIGHT = "Copyright (C) 1983-1996 Sun Mesosystems, Inc.";
    private static final String RIGHTS = "All Rights Reserved";

    private static final float BANNER_FROM = 0.14F;
    private static final float BANNER_TO = 0.86F;
    private static final float ROOT_FROM = 0.50F;
    private static final float WORKSPACES_FROM = 0.62F;
    private static final float ICONS_FROM = 0.76F;
    /* How much smaller than its own pixels a desktop is drawn on the glass, which its panels are here too. */
    private static final float DESKTOP_SCALE = 0.75F;

    private XSplashArt() {
    }

    /** OpenWindows coming up. */
    public static void openWindows(final SplashFrame f) {
        final Colours c = PALETTE.get();
        final GuiGraphics g = f.g();
        SplashKit.ground(f, SLATE);
        if (f.at() >= BANNER_FROM && f.at() < BANNER_TO) {
            banner(f, c);
        }
        SplashKit.frame(g, STOPWATCH, f.x() + StartScreenLayout.BUSY_X, f.y() + StartScreenLayout.BUSY_Y,
                StartScreenLayout.BUSY, (int) ((long) (f.loop() / STOPWATCH_TICKS) % STOPWATCH_FRAMES),
                STOPWATCH_FRAMES);
    }

    /** X coming up, and CTWM after it. */
    public static void ctwm(final SplashFrame f) {
        final GuiGraphics g = f.g();
        final boolean painted = f.at() >= ROOT_FROM;
        SplashKit.ground(f, painted ? ROOT : WEAVE);
        if (f.at() >= WORKSPACES_FROM) {
            g.pose().pushPose();
            g.pose().translate(f.x(), f.y(), 0);
            g.pose().scale(DESKTOP_SCALE, DESKTOP_SCALE, 1.0F);
            CtwmShell.starting(g, f.font(), Math.round(f.w() / DESKTOP_SCALE), f.at() >= ICONS_FROM);
            g.pose().popPose();
        }
        SplashKit.picture(g, POINTER, f.centre() - POINTER_SIZE / 2, f.y() + f.h() / 2 - POINTER_SIZE / 2,
                POINTER_SIZE, POINTER_SIZE, POINTER_SIZE, POINTER_SIZE);
    }

    /** OpenWindows' slate as one colour, for what melts out of it. */
    public static int slate() {
        return PALETTE.get().slate();
    }

    /** CTWM's root, the same. */
    public static int root() {
        return PALETTE.get().root();
    }

    private static void banner(final SplashFrame f, final Colours c) {
        final GuiGraphics g = f.g();
        final int x = f.x() + StartScreenLayout.BANNER_X;
        final int y = f.y() + StartScreenLayout.BANNER_Y;
        final int right = x + StartScreenLayout.BANNER_W;
        final int foot = y + StartScreenLayout.BANNER_H;
        g.fill(x + 3, y + 3, right + 3, foot + 3, c.shadow());
        g.fill(x, y, right, foot, c.line());
        g.fill(x + 1, y + 1, right - 1, foot - 1, c.light());
        g.fill(x + 2, y + 2, right - 1, foot - 1, c.shade());
        g.fill(x + 2, y + 2, right - 2, foot - 2, c.face());
        g.fill(x + 7, y + 7, right - 7, foot - 7, c.shade());
        g.fill(x + 8, y + 8, right - 7, foot - 7, c.light());
        g.fill(x + 8, y + 8, right - 8, foot - 8, c.paper());
        final int cx = f.centre();
        SplashKit.picture(g, SUN, cx - StartScreenLayout.SUN_W / 2, y + StartScreenLayout.SUN_Y,
                StartScreenLayout.SUN_W, StartScreenLayout.SUN_H, SUN_TEX_W, SUN_TEX_H);
        SplashKit.words(g, f.font(), NAME, cx, y + StartScreenLayout.BANNER_NAME_Y, 2.0F, c.ink());
        SplashKit.words(g, f.font(), VERSION, cx, y + StartScreenLayout.BANNER_VERSION_Y, 1.0F, c.ink());
        TextWall.centered(g, f.font(), COPYRIGHT, cx, y + StartScreenLayout.BANNER_SMALL_Y, c.dim());
        TextWall.centered(g, f.font(), RIGHTS, cx,
                y + StartScreenLayout.BANNER_SMALL_Y + StartScreenLayout.BANNER_SMALL_STEP, c.dim());
    }

    /** The banner's colours, as the palette above names them, and the two backdrops each as one colour. */
    private record Colours(int shadow, int line, int light, int shade, int face, int paper, int ink, int dim, int slate,
                           int root) {
    }
}
