/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.glasses;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.glasses.GlassesDesktopPayload;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The desktop a pair of augmented reality glasses holds in the air (computers/docs/design/peripherals.md): smaller than
 * a monitor's glass, with the world round it and behind its edges, in the glasses' own thin cyan frame with the name of
 * the computer over it.
 */
@PaletteHolder
public final class GlassesWindow {

    /** How much of a monitor's glass it is as wide and as tall as. */
    private static final double SHARE = 0.84;
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "glasses/window",
            new Colours(0xFF78EBFF, 0x9604121C));
    private static final int HEAD = 12;
    private static final int EDGE = 2;
    @Nullable
    private static GlassesDesktopPayload shown;

    private GlassesWindow() {
    }

    /** The desktop about to open is held in the air. */
    public static void opening(final GlassesDesktopPayload payload) {
        shown = payload;
    }

    /** Whether the desktop of {@code host} is held in the air. */
    public static boolean shows(final IHostAddress host) {
        return shown != null && shown.host().equals(host);
    }

    /** The desktop of {@code host} was closed. */
    public static void closed(final IHostAddress host) {
        if (shows(host)) {
            shown = null;
        }
    }

    /** What {@code length} of a monitor's glass is in the air. */
    public static int smaller(final int length) {
        return (int) Math.round(length * SHARE);
    }

    /** Draws the frame round the desktop, {@code w} by {@code h} at {@code (x, y)}, with the computer's name. */
    public static void frame(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                             final int h) {
        final Colours c = COLOURS.get();
        g.fill(x - EDGE, y - HEAD, x + w + EDGE, y + h + EDGE, c.ground());
        g.renderOutline(x - EDGE, y - HEAD, w + EDGE * 2, h + HEAD + EDGE, c.line());
        if (shown != null) {
            final String title = GameText.resolve(GlassesTexts.REMOTE_CONTROL.with(shown.name()));
            Draw.text(g, font, font.plainSubstrByWidth(title, w - 4), x + 2, y - HEAD + 2, c.line());
        }
    }

    /** The window's colours: its frame and its words, and what is behind them. */
    private record Colours(int line, int ground) {
    }
}
