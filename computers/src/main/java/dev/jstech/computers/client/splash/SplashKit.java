/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.SplashLogos;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.time.GameCalendar;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** What the systems' own start screens are drawn with: pictures, large words, spinners and one screen giving way. */
public final class SplashKit {

    /** The size the pictures that fill the glass are made at, the monitor's own. */
    private static final int GROUND_W = 384;
    private static final int GROUND_H = 256;
    /* The spinner of twelve spokes: its picture and its side, how many there are, and how long each leads for. */
    private static final ResourceLocation SPOKES_PICTURE = splash("quince_spokes");
    private static final int SPOKES_SIDE = 20;
    private static final int SPOKES = 12;
    private static final int SPOKE_TICKS = 2;
    /* The ring of eight dots: how many, how long each leads for, and how far from its middle they stand. */
    private static final int DOTS = 8;
    private static final int DOT_TICKS = 2;
    private static final int DOTS_RADIUS = 8;
    private static final int DOT_DIMMEST = 0x23;
    private static final int OPAQUE = 0xFF;
    private static final int RGB = 0xFFFFFF;

    private SplashKit() {
    }

    /** A picture of the start screens, by its name under {@code textures/gui/splash}. */
    public static ResourceLocation splash(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/splash/" + name + ".png");
    }

    /** A wallpaper, by its id. */
    public static ResourceLocation wallpaper(final String id) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/wallpaper/" + id + ".png");
    }

    /** Hangs a picture made at the glass's size over the whole of it. */
    public static void ground(final SplashFrame f, final ResourceLocation picture) {
        f.g().blit(picture, f.x(), f.y(), f.w(), f.h(), 0.0F, 0.0F, GROUND_W, GROUND_H, GROUND_W, GROUND_H);
    }

    /** A whole picture of {@code texW} by {@code texH} pixels, drawn {@code w} by {@code h} at {@code (x, y)}. */
    public static void picture(final GuiGraphics g, final ResourceLocation picture, final int x, final int y,
                               final int w, final int h, final int texW, final int texH) {
        Draw.blended(() -> g.blit(picture, x, y, w, h, 0.0F, 0.0F, texW, texH, texW, texH));
    }

    /** The frame {@code index} of pictures {@code size} on a side standing side by side, at their own size. */
    public static void frame(final GuiGraphics g, final ResourceLocation strip, final int x, final int y,
                             final int size, final int index, final int frames) {
        Draw.blended(() -> g.blit(strip, x, y, index * size, 0, size, size, size * frames, size));
    }

    /** A line at a size of its own, centred on {@code cx}. */
    public static void words(final GuiGraphics g, final Font font, final String line, final int cx, final int top,
                             final float scale, final int colour) {
        g.pose().pushPose();
        g.pose().translate(cx - Math.round(font.width(line) * scale / 2.0F), top, 0);
        g.pose().scale(scale, scale, 1.0F);
        Draw.text(g, font, line, 0, 0, colour);
        g.pose().popPose();
    }

    /** What was on the glass giving way to what is drawn now: its one colour over it, gone once {@code gone} is 1. */
    public static void giveWay(final SplashFrame f, final int colour, final float gone) {
        if (gone < 1.0F) {
            f.fill(faded(colour, 1.0F - gone));
        }
    }

    /** {@code colour} with that much of its own strength. */
    public static int faded(final int colour, final float strength) {
        return Math.round((colour >>> 24) * Math.max(0.0F, Math.min(1.0F, strength))) << 24 | colour & RGB;
    }

    /** Quince's spinner in {@code ink}: twelve spokes round {@code (cx, cy)}, the leading one going round. */
    public static void spokes(final GuiGraphics g, final int cx, final int cy, final double loop, final int ink) {
        final int lead = (int) ((long) (loop / SPOKE_TICKS) % SPOKES);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        // The picture leads with its top spoke, so turning it by whole spokes is all its going round is.
        g.pose().mulPose(Axis.ZP.rotationDegrees(lead * 360.0F / SPOKES));
        SplashLogos.part(g, SPOKES_PICTURE, -SPOKES_SIDE / 2, -SPOKES_SIDE / 2, SPOKES_SIDE, SPOKES_SIDE, 0,
                SPOKES_SIDE, ink);
        g.pose().popPose();
    }

    /** Midsoft's ring of eight dots in {@code ink} round {@code (cx, cy)}, the leading one going round. */
    public static void dots(final GuiGraphics g, final int cx, final int cy, final double loop, final int ink) {
        final int lead = (int) ((long) (loop / DOT_TICKS) % DOTS);
        for (int i = 0; i < DOTS; i++) {
            final double angle = Math.PI * 2 * i / DOTS - Math.PI / 2;
            final int behind = Math.floorMod(lead - i, DOTS);
            final int alpha = OPAQUE - (OPAQUE - DOT_DIMMEST) * behind / (DOTS - 1);
            final int px = cx + (int) Math.round(Math.cos(angle) * DOTS_RADIUS);
            final int py = cy + (int) Math.round(Math.sin(angle) * DOTS_RADIUS);
            g.fill(px - 1, py - 1, px + 1, py + 1, alpha << 24 | ink & RGB);
        }
    }

    /** The world's time of day as a login window shows it, by twelve hours or by twenty-four. */
    public static String clock(final boolean twelve) {
        final long time = dayTime();
        final int hour = GameCalendar.hourOf(time);
        final int minute = GameCalendar.minuteOf(time);
        return twelve ? String.format(Locale.ROOT, "%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minute,
                hour < 12 ? "AM" : "PM") : String.format(Locale.ROOT, "%02d:%02d", hour, minute);
    }

    /** The world's day, counted as every calendar of the mod counts it. */
    public static long day() {
        return GameCalendar.day(dayTime());
    }

    private static long dayTime() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0L : mc.level.getDayTime();
    }
}
