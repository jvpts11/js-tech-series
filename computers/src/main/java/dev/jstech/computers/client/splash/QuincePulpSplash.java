/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.QuinceFirmwarePages;
import dev.jstech.computers.client.SplashLogos;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.core.effect.EffectCurves;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How Quince OS X comes up in Pulp, on the Legacy and the Transition, and its Server with it
 * (computers/docs/design/quince.md): the fruit on the grey with its spinner, then the striped panel over the blue, its
 * letter, the gel bar really telling how far along it is, and what is starting under it, the Server's own services
 * last.
 */
@PaletteHolder
public final class QuincePulpSplash {

    /**
     * Pulp's, {@code jsc:boot/quince_pulp}: the grey the fruit stands on; the bar's edge and its trough from the light
     * of its middle to its rims; the gel from its top to its waist and from there to its foot, and the light of the
     * bands going along it; the words, the spinner over the blue, and that blue as one colour.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/quince_pulp",
            new Colours(0xFFC9C9CC, 0xFF8C8C8C, 0xFFC8C8C8, 0xFFF4F4F4, 0xFFC4E2FC, 0xFF70B0F0, 0xFF3A8CE4,
                    0xFF96D6FC, 0x24FFFFFF, 0xFF5A5E68, 0xFFFFFFFF, 0xFF174C9C));

    private static final ResourceLocation WATER = SplashKit.wallpaper("quince_pulp");
    private static final ResourceLocation PANEL = SplashKit.splash("quince_pulp_panel");
    private static final ResourceLocation LETTER = SplashKit.splash("quince_os_x_mark");
    private static final ResourceLocation NAME = SplashKit.splash("quince_os_x_name");
    private static final ResourceLocation SERVER_NAME = SplashKit.splash("quince_os_x_server_name");
    private static final int NAME_W = 92;
    private static final int SERVER_NAME_W = 143;
    private static final int PANEL_TEX_W = 484;
    private static final int PANEL_TEX_H = 394;

    /* When the fruit gives way to the panel, how long that takes, and when the bar is full. */
    private static final float PANEL_FROM = 0.20F;
    private static final float PANEL_IN = 0.25F;
    private static final float FULL = 0.95F;
    /* The gel's bands: how wide a light one and a dark one are together, and how many ticks one moves a pixel in. */
    private static final int BAND = 16;
    /* The row of the gel its waist is at. */
    private static final int WAIST = 3;

    private QuincePulpSplash() {
    }

    /** Its start, or its close: the desktop gone from the blue, and the spinner. */
    public static void draw(final SplashFrame f, final boolean server) {
        final Colours c = PALETTE.get();
        if (f.going()) {
            SplashKit.ground(f, WATER);
            SplashKit.spokes(f.g(), f.centre(), f.y() + f.h() / 2, f.loop(), c.overBlue());
            return;
        }
        if (f.at() < PANEL_FROM) {
            QuinceFirmwarePages.start(f.g(), f.x(), f.y(), QuinceStart.EFI, HardwareEra.TRANSITION, f.ticks(), 1);
            return;
        }
        SplashKit.ground(f, WATER);
        final float done = f.between(PANEL_IN, FULL);
        final List<Text> starting = server ? List.of(SplashTexts.STARTING.with(f.who().systemName()),
                SplashTexts.WAITING_FOR_DISKS.text(), SplashTexts.STARTING_NETWORK.text(),
                SplashTexts.STARTING_IQL.text(), SplashTexts.STARTING_AUTOMATION.text())
                : List.of(SplashTexts.STARTING.with(f.who().systemName()), SplashTexts.WAITING_FOR_DISKS.text(),
                        SplashTexts.STARTING_NETWORK.text(), SplashTexts.STARTING_SHARING.text(),
                        SplashTexts.STARTING_LOGIN.text());
        panel(f, c, server, done, starting.get(Math.min(starting.size() - 1, (int) (done * starting.size()))));
        SplashKit.giveWay(f, c.grey(), f.between(PANEL_FROM, PANEL_IN));
    }

    /** The blue as one colour, for what melts out of it. */
    public static int ground() {
        return PALETTE.get().blue();
    }

    private static void panel(final SplashFrame f, final Colours c, final boolean server, final float done,
                              final Text starting) {
        final GuiGraphics g = f.g();
        final int x = f.x() + StartScreenLayout.PULP_X;
        final int y = f.y() + StartScreenLayout.PULP_Y;
        final int air = StartScreenLayout.PULP_AIR;
        SplashKit.picture(g, PANEL, x - air, y - air, StartScreenLayout.PULP_W + 2 * air,
                StartScreenLayout.PULP_H + 2 * air, PANEL_TEX_W, PANEL_TEX_H);
        final int cx = x + StartScreenLayout.PULP_W / 2;
        SplashLogos.at(g, LETTER, cx - StartScreenLayout.LETTER_W / 2, y + StartScreenLayout.LETTER_Y,
                StartScreenLayout.LETTER_W, StartScreenLayout.LETTER_H);
        final int nameW = server ? SERVER_NAME_W : NAME_W;
        SplashLogos.at(g, server ? SERVER_NAME : NAME, cx - nameW / 2, y + StartScreenLayout.PULP_NAME_Y, nameW,
                StartScreenLayout.PULP_NAME_H);
        gel(g, c, x + StartScreenLayout.GEL_X, y + StartScreenLayout.GEL_Y, done, f.loop());
        TextWall.centered(g, f.font(), GameText.resolve(starting), cx, y + StartScreenLayout.PULP_WORDS_Y, c.words());
    }

    /* Pulp's bar: a sunk trough, and in it the gel with its light bands leaning and going along it. */
    private static void gel(final GuiGraphics g, final Colours c, final int x, final int y, final float done,
                            final double loop) {
        final int w = StartScreenLayout.GEL_W;
        final int h = StartScreenLayout.GEL_H;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.edge());
        final int to = Math.round(w * done);
        final int gone = (int) ((long) loop % BAND);
        for (int row = 0; row < h; row++) {
            final float down = row / (h - 1.0F);
            g.fill(x, y + row, x + w, y + row + 1, EffectCurves.blend(c.troughLight(), c.trough(),
                    Math.min(1.0F, Math.abs(down - 0.35F) * 1.5F)));
            if (to <= 0) {
                continue;
            }
            g.fill(x, y + row, x + to, y + row + 1, row < WAIST
                    ? EffectCurves.blend(c.gelTop(), c.gelWaist(), row / (WAIST - 1.0F))
                    : EffectCurves.blend(c.gelLow(), c.gelFoot(), (row - WAIST) / (h - 1.0F - WAIST)));
            for (int band = gone - row - BAND; band < to; band += BAND) {
                final int from = Math.max(0, band);
                final int until = Math.min(to, band + BAND / 2);
                if (until > from) {
                    g.fill(x + from, y + row, x + until, y + row + 1, c.band());
                }
            }
        }
    }

    /** Pulp's colours, as the palette above names them. */
    private record Colours(int grey, int edge, int troughLight, int trough, int gelTop, int gelWaist, int gelLow,
                           int gelFoot, int band, int words, int overBlue, int blue) {
    }
}
