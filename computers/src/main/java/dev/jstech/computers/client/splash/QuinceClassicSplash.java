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
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * How Quince's classic systems come up (computers/docs/design/quince.md): on from the Happy Quince of the firmware,
 * the Quince System with its welcome box over the checked grey, Quince OS 9 with its Platinum window, the bar, and the
 * extensions coming in one by one along the foot of the screen. Closed, the Quince System says the machine may be
 * switched off, and Quince OS 9 clears its desktop.
 */
@PaletteHolder
public final class QuinceClassicSplash {

    /** The Quince System's black and white, {@code jsc:boot/quince_system}, and its grey as one colour. */
    private static final Palette<OneBit> ONE_BIT = Palettes.declare(JsComputers.MODID, "boot/quince_system",
            new OneBit(0xFF000000, 0xFFECEEF0, 0xFF808080));

    /**
     * Quince OS 9's Platinum, {@code jsc:boot/quince_os_9}: the window's shadow, line, light, shade and face; the
     * well and the faces' shadow in it; the name, the version and the words; the bar's trough, its shade and the seven
     * rows of its gel from the top; and the desktop as one colour.
     */
    private static final Palette<Platinum> PLATINUM = Palettes.declare(JsComputers.MODID, "boot/quince_os_9",
            new Platinum(0x50000000, 0xFF000000, 0xFFFFFFFF, 0xFF9A9A9A, 0xFFDDDDDD, 0xFFF6F6FA, 0xFFC8C8D8,
                    0xFF20202C, 0xFF6A6A78, 0xFF000000, 0xFFE0E0E0, 0xFFA8A8A8, 0xFF9C9CE8, 0xFFCCCCFF, 0xFFCECEFF,
                    0xFF9C9CE8, 0xFF7C7CD0, 0xFF5C5CB0, 0xFF44449A, 0xFF4B5C9E));

    private static final ResourceLocation CHECKER = SplashKit.wallpaper("quince_system");
    private static final ResourceLocation BLUE = SplashKit.wallpaper("quince_os_9");
    private static final ResourceLocation RUSSET = SplashKit.splash("quince_russet");
    private static final ResourceLocation FACES = SplashKit.splash("quince_faces");
    private static final ResourceLocation WATCH =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/cursor/quince_watch.png");
    /** What comes in along the foot, by the program whose icon it wears. */
    private static final List<String> EXTENSIONS = List.of("quince_disc", "network", "media_player", "settings",
            "qtunes", "help_viewer", "system_profiler", "quartzpress", "hyperdeck", "quince_disk", "editor", "netscope",
            "defrag", "calculator");
    /* The name's two lines and the version, as the system is branded: data, not player text. */
    private static final String HOUSE = "Quince";
    private static final String EDITION = "OS 9";
    private static final String VERSION = "9.2.2";

    /* How much of the wait the Happy Quince keeps, and when the desktop's bar and ground are all there is. */
    private static final float HAPPY = 0.30F;
    private static final float BARE_FROM = 0.92F;
    private static final float NINE_HAPPY = 0.17F;
    private static final float NINE_READY = 0.91F;
    /* How much of a closing the Quince System's last box takes. */
    private static final float SAFE_FROM = 0.55F;
    private static final int LINE = 9;
    private static final int WATCH_W = 9;
    private static final int WATCH_H = 10;
    private static final int RUSSET_TEX_W = 90;
    private static final int RUSSET_TEX_H = 130;
    private static final int FACES_TEX = 120;

    private QuinceClassicSplash() {
    }

    /** The Quince System's start, or its close. */
    public static void system(final SplashFrame f) {
        if (f.going()) {
            SplashKit.ground(f, CHECKER);
            if (f.endsDark() && f.at() >= SAFE_FROM) {
                box(f, GameText.resolve(SplashTexts.SWITCH_OFF.text()));
            }
            return;
        }
        if (f.at() < HAPPY) {
            QuinceFirmwarePages.start(f.g(), f.x(), f.y(), QuinceStart.ROM, HardwareEra.VINTAGE, f.ticks(), 1);
            return;
        }
        SplashKit.ground(f, CHECKER);
        if (f.at() < BARE_FROM) {
            box(f, GameText.resolve(SplashTexts.WELCOME_TO_RUSSET.text()));
        }
    }

    /** Quince OS 9's start, or its close. */
    public static void nine(final SplashFrame f) {
        final Platinum c = PLATINUM.get();
        if (f.going()) {
            SplashKit.ground(f, BLUE);
            SplashKit.picture(f.g(), WATCH, f.centre() - WATCH_W / 2, f.y() + (f.h() - WATCH_H) / 2, WATCH_W, WATCH_H,
                    WATCH_W, WATCH_H);
            return;
        }
        if (f.at() < NINE_HAPPY) {
            QuinceFirmwarePages.start(f.g(), f.x(), f.y(), QuinceStart.OPEN_FIRMWARE, HardwareEra.LEGACY, f.ticks(), 1);
            return;
        }
        SplashKit.ground(f, BLUE);
        final float done = f.between(NINE_HAPPY, NINE_READY);
        window(f, c, done);
        final int in = Math.min(EXTENSIONS.size(), (int) (done * (EXTENSIONS.size() + 1)));
        for (int n = 0; n < in; n++) {
            SplashKit.picture(f.g(), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/program/"
                            + EXTENSIONS.get(n) + "/quince_os_9.png"),
                    f.x() + StartScreenLayout.EXTENSION_X + n * StartScreenLayout.EXTENSION_STEP,
                    f.y() + StartScreenLayout.EXTENSION_Y, StartScreenLayout.EXTENSION, StartScreenLayout.EXTENSION,
                    StartScreenLayout.EXTENSION, StartScreenLayout.EXTENSION);
        }
    }

    /** The Quince System's grey as one colour, for what melts out of it. */
    public static int systemGround() {
        return ONE_BIT.get().grey();
    }

    /** Quince OS 9's blue as one colour, for what melts out of it. */
    public static int nineGround() {
        return PLATINUM.get().desktop();
    }

    /* The Quince System's box: a line, a white one, a thick one, the Russet, and what is said beside it. */
    private static void box(final SplashFrame f, final String said) {
        final OneBit c = ONE_BIT.get();
        final GuiGraphics g = f.g();
        final Font font = f.font();
        final int x = f.x() + StartScreenLayout.WELCOME_X;
        final int y = f.y() + StartScreenLayout.WELCOME_Y;
        final int right = x + StartScreenLayout.WELCOME_W;
        final int foot = y + StartScreenLayout.WELCOME_H;
        g.fill(x, y, right, foot, c.ink());
        g.fill(x + 1, y + 1, right - 1, foot - 1, c.paper());
        g.fill(x + 3, y + 3, right - 3, foot - 3, c.ink());
        g.fill(x + 5, y + 5, right - 5, foot - 5, c.paper());
        SplashKit.picture(g, RUSSET, x + StartScreenLayout.RUSSET_X, y + StartScreenLayout.RUSSET_Y,
                StartScreenLayout.RUSSET_W, StartScreenLayout.RUSSET_H, RUSSET_TEX_W, RUSSET_TEX_H);
        final List<FormattedCharSequence> lines = font.split(FormattedText.of(said), StartScreenLayout.WELCOME_TEXT_W);
        int ty = y + StartScreenLayout.WELCOME_TEXT_Y - (lines.size() - 1) * LINE / 2;
        for (final FormattedCharSequence line : lines) {
            Draw.text(g, font, line, x + StartScreenLayout.WELCOME_TEXT_X, ty, c.ink());
            ty += LINE;
        }
    }

    private static void window(final SplashFrame f, final Platinum c, final float done) {
        final GuiGraphics g = f.g();
        final int x = f.x() + StartScreenLayout.PLATINUM_X;
        final int y = f.y() + StartScreenLayout.PLATINUM_Y;
        final int right = x + StartScreenLayout.PLATINUM_W;
        final int foot = y + StartScreenLayout.PLATINUM_H;
        g.fill(x + 3, y + 3, right + 3, foot + 3, c.shadow());
        g.fill(x, y, right, foot, c.line());
        g.fill(x + 1, y + 1, right - 1, foot - 1, c.light());
        g.fill(x + 2, y + 2, right - 1, foot - 1, c.shade());
        g.fill(x + 2, y + 2, right - 2, foot - 2, c.face());
        // The well the two faces stand in, sunk into the platinum.
        final int well = StartScreenLayout.WELL;
        g.fill(x + well, y + well, right - well, y + StartScreenLayout.WELL_BOTTOM, c.shade());
        g.fill(x + well + 1, y + well + 1, right - well, y + StartScreenLayout.WELL_BOTTOM, c.light());
        g.fill(x + well + 1, y + well + 1, right - well - 1, y + StartScreenLayout.WELL_BOTTOM - 1, c.well());
        final int fx = x + StartScreenLayout.FACES_X;
        final int fy = y + StartScreenLayout.FACES_Y;
        final int side = StartScreenLayout.FACES;
        g.fill(fx + 3, fy + 3, fx + side + 3, fy + side + 3, c.facesShadow());
        SplashKit.picture(g, FACES, fx, fy, side, side, FACES_TEX, FACES_TEX);
        final int nx = x + StartScreenLayout.NAME_X;
        Draw.textScaled(g, f.font(), HOUSE, nx, y + StartScreenLayout.NAME_Y, c.name(), 2.0F);
        Draw.textScaled(g, f.font(), EDITION, nx, y + StartScreenLayout.NAME_Y + StartScreenLayout.NAME_STEP, c.name(),
                2.0F);
        TextWall.draw(g, f.font(), GameText.resolve(SplashTexts.VERSION.with(VERSION)), nx + 1,
                y + StartScreenLayout.VERSION_Y, c.version());
        Draw.textCentered(g, f.font(), GameText.resolve(done < 1.0F ? SplashTexts.STARTING_UP.text()
                        : SplashTexts.WELCOME_TO.with(f.who().systemName())), x + StartScreenLayout.PLATINUM_W / 2,
                y + StartScreenLayout.STATUS_Y, c.words());
        bar(g, c, x + StartScreenLayout.BAR_X, y + StartScreenLayout.BAR_Y, done);
    }

    private static void bar(final GuiGraphics g, final Platinum c, final int x, final int y, final float done) {
        final int right = x + StartScreenLayout.BAR_W;
        final int foot = y + StartScreenLayout.BAR_H;
        g.fill(x, y, right, foot, c.line());
        g.fill(x + 1, y + 1, right - 1, foot - 1, c.trough());
        g.fill(x + 1, y + 1, right - 1, y + 2, c.troughShade());
        final int to = x + 1 + Math.round((StartScreenLayout.BAR_W - 2) * done);
        if (to <= x + 1) {
            return;
        }
        final int[] rows = {c.gel1(), c.gel2(), c.gel3(), c.gel4(), c.gel5(), c.gel6(), c.gel7()};
        for (int row = 0; row < rows.length; row++) {
            g.fill(x + 1, y + 1 + row, to, y + 2 + row, rows[row]);
        }
        if (to < right - 1) {
            g.fill(to, y + 1, to + 1, foot - 1, c.line());
        }
    }

    /** The Quince System's ink, its paper, and its checked grey as one colour. */
    private record OneBit(int ink, int paper, int grey) {
    }

    /** Quince OS 9's Platinum, as the palette above names it. */
    private record Platinum(int shadow, int line, int light, int shade, int face, int well, int facesShadow, int name,
                            int version, int words, int trough, int troughShade, int gel1, int gel2, int gel3, int gel4,
                            int gel5, int gel6, int gel7, int desktop) {
    }
}
