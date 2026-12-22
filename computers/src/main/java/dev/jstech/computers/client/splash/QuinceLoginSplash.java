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
import dev.jstech.computers.client.QuinceFirmwarePages;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How Quince's later systems come up (computers/docs/design/quince.md): the fruit's bar goes on from where the firmware
 * left it, and then the login window lets the account in: Quince OS X gone flat and quinceOS over their wallpaper
 * softened, the account's picture and the spinner in its middle; quinceOS 30 over its wallpaper as it is, the hour
 * large at its top and the account in a strip of glass near the foot.
 */
@PaletteHolder
public final class QuinceLoginSplash {

    /**
     * The login windows', {@code jsc:boot/quince_login}: the firmware's black, the ink, quinceOS 30's bar unfilled, and
     * the flat Quince OS X's, quinceOS's and quinceOS 30's wallpapers each as one colour.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/quince_login",
            new Colours(0xFF000000, 0xFFFFFFFF, 0x50FFFFFF, 0xFF3A3358, 0xFF6A4E9C, 0xFF8A4E96));

    private static final ResourceLocation FLAT = SplashKit.splash("ground/quince_flat_login");
    private static final ResourceLocation HILLS = SplashKit.splash("ground/quinceos_login");
    private static final ResourceLocation GLASS = SplashKit.splash("ground/quinceos_30_login");
    private static final ResourceLocation GLASS_WALL = SplashKit.wallpaper("quinceos_30");

    /* When the bar is full and the login window comes, on the first two and on quinceOS 30; how long it takes to. */
    private static final float LOGIN_FROM = 0.47F;
    private static final float GLASS_FROM = 0.40F;
    private static final float COMING = 0.07F;
    private static final float LET_IN = 0.92F;

    private QuinceLoginSplash() {
    }

    /** The flat Quince OS X's start, or its close. */
    public static void flat(final SplashFrame f) {
        window(f, FLAT);
    }

    /** quinceOS's start, or its close. */
    public static void quinceOs(final SplashFrame f) {
        window(f, HILLS);
    }

    /** quinceOS 30's start, or its close. */
    public static void quinceOs30(final SplashFrame f) {
        final Colours c = PALETTE.get();
        if (f.going()) {
            closing(f, c, GLASS_WALL);
            return;
        }
        if (f.at() < GLASS_FROM) {
            QuinceFirmwarePages.loading(f.g(), f.x(), f.y(), f.between(0.0F, GLASS_FROM));
            return;
        }
        final GuiGraphics g = f.g();
        SplashKit.ground(f, GLASS);
        SplashKit.words(g, f.font(), GameText.resolve(MonitorScreenTexts.DAY_OF_WORLD.with(SplashKit.day())),
                f.centre(), f.y() + StartScreenLayout.GLASS_DAY_Y, 1.0F, c.ink());
        SplashKit.words(g, f.font(), SplashKit.clock(false), f.centre(), f.y() + StartScreenLayout.GLASS_CLOCK_Y,
                StartScreenLayout.GLASS_CLOCK_SCALE, c.ink());
        final int x = f.x() + StartScreenLayout.STRIP_X;
        final int y = f.y() + StartScreenLayout.STRIP_Y;
        final int side = StartScreenLayout.STRIP_PICTURE;
        BootSplashArt.account(g, x + StartScreenLayout.STRIP_PICTURE_X, y + (StartScreenLayout.STRIP_H - side) / 2,
                side);
        final int nx = x + StartScreenLayout.STRIP_NAME_X;
        final int barW = StartScreenLayout.STRIP_BAR_W;
        Draw.text(g, f.font(), f.font().plainSubstrByWidth(f.who().hostName(), barW), nx,
                y + StartScreenLayout.STRIP_NAME_Y, c.ink());
        final int by = y + StartScreenLayout.STRIP_BAR_Y;
        g.fill(nx, by, nx + barW, by + StartScreenLayout.STRIP_BAR_H, c.track());
        g.fill(nx, by, nx + Math.round(barW * f.between(GLASS_FROM + COMING, LET_IN)),
                by + StartScreenLayout.STRIP_BAR_H, c.ink());
        SplashKit.giveWay(f, c.black(), f.between(GLASS_FROM, GLASS_FROM + COMING));
    }

    /** The flat Quince OS X's wallpaper as one colour, for what melts out of it. */
    public static int flatGround() {
        return PALETTE.get().flat();
    }

    /** quinceOS's, the same. */
    public static int quinceOsGround() {
        return PALETTE.get().hills();
    }

    /** quinceOS 30's, the same. */
    public static int quinceOs30Ground() {
        return PALETTE.get().glass();
    }

    private static void window(final SplashFrame f, final ResourceLocation wall) {
        final Colours c = PALETTE.get();
        if (f.going()) {
            closing(f, c, wall);
            return;
        }
        if (f.at() < LOGIN_FROM) {
            QuinceFirmwarePages.loading(f.g(), f.x(), f.y(), f.between(0.0F, LOGIN_FROM));
            return;
        }
        final GuiGraphics g = f.g();
        SplashKit.ground(f, wall);
        TextWall.right(g, f.font(), SplashKit.clock(true), f.x() + f.w() - StartScreenLayout.LOGIN_CLOCK_RIGHT,
                f.y() + StartScreenLayout.LOGIN_CLOCK_Y, c.ink());
        final int side = StartScreenLayout.LOGIN_PICTURE;
        BootSplashArt.account(g, f.centre() - side / 2, f.y() + StartScreenLayout.LOGIN_PICTURE_Y, side);
        Draw.textCentered(g, f.font(), f.who().hostName(), f.centre(), f.y() + StartScreenLayout.LOGIN_NAME_Y,
                c.ink());
        SplashKit.spokes(g, f.centre(), f.y() + StartScreenLayout.LOGIN_SPINNER_Y, f.loop(), c.ink());
        SplashKit.giveWay(f, c.black(), f.between(LOGIN_FROM, LOGIN_FROM + COMING));
    }

    /* The desktop gone, its wallpaper left with the spinner over it. */
    private static void closing(final SplashFrame f, final Colours c, final ResourceLocation wall) {
        SplashKit.ground(f, wall);
        SplashKit.spokes(f.g(), f.centre(), f.y() + f.h() / 2, f.loop(), c.ink());
    }

    /** The login windows' colours, as the palette above names them. */
    private record Colours(int black, int ink, int track, int flat, int hills, int glass) {
    }
}
