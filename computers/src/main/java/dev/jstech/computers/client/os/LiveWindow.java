/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A window of Mint's live desktop as the installer draws one on its own glass. The desktop behind it is shown there at
 * three quarters of its size, so what stands in front of it is drawn in the desktop's own pixels and made as small.
 */
public final class LiveWindow {

    /** How large the live desktop is on the installer's glass. */
    public static final float TIMES = 0.75F;
    /** How tall a window's bar is, in the desktop's pixels. */
    public static final int BAR = 16;
    private static final int BUTTON = 11;
    /* Where the three buttons begin, from the window's right edge: minimise, maximise, close. */
    private static final int MINIMISE = 42;
    private static final int MAXIMISE = 29;
    private static final int CLOSE = 16;
    private static final OsSkin SKIN = OsSkin.unix(UnixInk.of(UnixInk.Desk.CINNAMON, HardwareEra.STANDARD,
            UnixTheme.MINT, false, 0));

    private LiveWindow() {
    }

    /** Draws the window's shadow, its body and its bar; {@code front} for the one in front. */
    public static void draw(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                            final String title, final boolean front) {
        SKIN.windowShadow(g, x, y, w, h);
        SKIN.windowFrame(g, x, y, w, h, BAR, SKIN.leastInset());
        SKIN.titleBar(g, x, y, w, BAR, front, 0, 0);
        SKIN.title(g, font, x, y, w, title, "", null, front);
        final int by = y + (BAR - BUTTON) / 2;
        SKIN.windowControl(g, font, x + w - MINIMISE, by, BUTTON, BUTTON, OsSkin.Control.MINIMIZE, false, false);
        SKIN.windowControl(g, font, x + w - MAXIMISE, by, BUTTON, BUTTON, OsSkin.Control.MAXIMIZE, false, false);
        SKIN.windowControl(g, font, x + w - CLOSE, by, BUTTON, BUTTON, OsSkin.Control.CLOSE, false, false);
    }

    /** Draws it on a glass whose corner is at {@code (glassX, glassY)}, where the live desktop is made smaller. */
    public static void onGlass(final GuiGraphics g, final Font font, final int glassX, final int glassY, final int x,
                               final int y, final int w, final int h, final String title, final boolean front) {
        g.pose().pushPose();
        g.pose().translate(glassX, glassY, 0.0F);
        g.pose().scale(TIMES, TIMES, 1.0F);
        draw(g, font, x, y, w, h, title, front);
        g.pose().popPose();
    }

    static int closeX(final int x, final int w) {
        return x + w - CLOSE;
    }

    static int closeSide() {
        return BUTTON;
    }
}
