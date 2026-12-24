/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ChromoMark;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * How ChromoOS comes up (computers/docs/design/operating-systems.md): a plain glass, Doodle's round mark growing into
 * its place in the middle of it with the system's name under it, as a Chromobook's has always been, and then the
 * sign-in card over the wallpaper of the machine's age, which lets the player in by itself. On the Exa the glass and
 * the card are dark.
 */
@PaletteHolder
public final class ChromoSplash {

    /**
     * ChromoOS's, {@code jsc:boot/chromo}: the ground, the word and the small word under it; the haze over the
     * wallpaper, the card with its edge, the pale ground of the face, the name, the machine's name, the bar's track
     * and its fill.
     */
    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "boot/chromo",
            new Colours(0xFFFFFFFF, 0xFF5F6368, 0xFF9AA0A6, 0x30FFFFFF, 0xFFFFFFFF, 0xFFDADCE0, 0xFFD2E3FC,
                    0xFF202124, 0xFF5F6368, 0xFFE8EAED, 0xFF1A73E8));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "boot/chromo_exa",
            new Colours(0xFF0D1626, 0xFFE8EAED, 0xFF9AA7B8, 0x40000000, 0xFF111C30, 0xFF2B3B58, 0xFF1F3A5F,
                    0xFFE8EAED, 0xFF9AA7B8, 0xFF1C2A44, 0xFF8AB4F8));

    private static final String NAME = "chromo";
    private static final String SMALL = "OS";
    /* When in the wait the mark has grown whole, when the name comes, and when the sign-in does and is done. */
    private static final float WHOLE = 0.18F;
    private static final float NAMED = 0.3F;
    private static final float SIGN_IN_FROM = 0.6F;
    private static final float SIGN_IN_UP = 0.66F;
    private static final float SIGNED_IN = 0.96F;

    private ChromoSplash() {
    }

    /** Its start, or its close: the mark, and what it is doing. */
    public static void draw(final SplashFrame f) {
        final Colours c = colours(f.era());
        if (!f.going() && f.at() >= SIGN_IN_FROM) {
            signIn(f, c);
            SplashKit.giveWay(f, c.ground(), f.between(SIGN_IN_FROM, SIGN_IN_UP));
            return;
        }
        f.fill(c.ground());
        final float grown = f.going() ? 1.0F : f.between(0.0F, WHOLE);
        mark(f, StartScreenLayout.CHROMO_MARK * (0.6F + 0.4F * grown));
        if (f.going()) {
            Draw.textCentered(f.g(), f.font(), GameText.resolve(SplashTexts.SHUTTING_DOWN.text()), f.centre(),
                    f.y() + StartScreenLayout.CHROMO_NAME_Y, c.small());
            return;
        }
        final float come = f.between(WHOLE, NAMED);
        if (come > 0) {
            SplashKit.words(f.g(), f.font(), NAME, f.centre(), f.y() + StartScreenLayout.CHROMO_NAME_Y,
                    StartScreenLayout.CHROMO_NAME_SCALE, SplashKit.faded(c.name(), come));
            Draw.textCentered(f.g(), f.font(), SMALL, f.centre(), f.y() + StartScreenLayout.CHROMO_SMALL_Y,
                    SplashKit.faded(c.small(), come));
        }
    }

    /**
     * Its disk looked at before the start goes on: the mark alone while the journal is replayed, and the frame's
     * second line under it while Verified Boot puts the system's own files back.
     */
    public static void checking(final SplashFrame f) {
        final Colours c = colours(f.era());
        f.fill(c.ground());
        mark(f, StartScreenLayout.CHROMO_MARK);
        if (!f.subtitle().isEmpty()) {
            Draw.textCentered(f.g(), f.font(), f.subtitle(), f.centre(), f.y() + StartScreenLayout.CHROMO_LINE_Y,
                    c.name());
        }
    }

    /** Its ground, for what melts out of it. */
    public static int ground(final Era era) {
        return colours(era).ground();
    }

    private static Colours colours(final Era era) {
        return ChromoAge.of(era).dark() ? DARK.get() : LIGHT.get();
    }

    /* The mark about its place, {@code size} across. */
    private static void mark(final SplashFrame f, final float size) {
        ChromoMark.draw(f.g(), f.centre() - size / 2, f.y() + StartScreenLayout.CHROMO_MARK_Y
                + StartScreenLayout.CHROMO_MARK / 2.0F - size / 2, size);
    }

    /*
     * The sign-in: the player's own face and name on a card over the wallpaper, the machine's name under them, and the
     * bar that fills while the desktop is made ready. Nobody has a password here, so nothing on it is pressed.
     */
    private static void signIn(final SplashFrame f, final Colours c) {
        final GuiGraphics g = f.g();
        final Font font = f.font();
        SplashKit.ground(f, SplashKit.wallpaper(ChromoAge.of(f.era()).wallpaper()));
        f.fill(c.haze());
        final int x = f.x() + StartScreenLayout.CHROMO_CARD_X;
        final int y = f.y() + StartScreenLayout.CHROMO_CARD_Y;
        g.fill(x, y, x + StartScreenLayout.CHROMO_CARD_W, y + StartScreenLayout.CHROMO_CARD_H, c.card());
        Draw.outline(g, x, y, StartScreenLayout.CHROMO_CARD_W, StartScreenLayout.CHROMO_CARD_H, c.cardEdge());
        final int side = StartScreenLayout.CHROMO_FACE;
        final int edge = StartScreenLayout.CHROMO_FACE_EDGE;
        final int fx = f.centre() - side / 2;
        final int fy = y + StartScreenLayout.CHROMO_FACE_Y;
        g.fill(fx - edge, fy - edge, fx + side + edge, fy + side + edge, c.faceGround());
        final AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            PlayerFaceRenderer.draw(g, player.getSkin(), fx, fy, side);
        }
        Draw.textCentered(g, font, Minecraft.getInstance().getUser().getName(), f.centre(),
                y + StartScreenLayout.CHROMO_WHO_Y, c.who());
        final int room = StartScreenLayout.CHROMO_CARD_W - 12;
        TextWall.centered(g, font, TextWall.clip(font, f.who().hostName(), room), f.centre(),
                y + StartScreenLayout.CHROMO_MACHINE_Y, c.machine());
        TextWall.centered(g, font, GameText.resolve(SplashTexts.SIGNING_IN), f.centre(),
                y + StartScreenLayout.CHROMO_SIGNING_Y, c.fill());
        final int bx = f.centre() - StartScreenLayout.CHROMO_BAR_W / 2;
        final int by = y + StartScreenLayout.CHROMO_BAR_Y;
        g.fill(bx, by, bx + StartScreenLayout.CHROMO_BAR_W, by + StartScreenLayout.CHROMO_BAR_H, c.track());
        g.fill(bx, by, bx + Math.round(StartScreenLayout.CHROMO_BAR_W * f.between(SIGN_IN_UP, SIGNED_IN)),
                by + StartScreenLayout.CHROMO_BAR_H, c.fill());
    }

    /** The glass's colours and the sign-in's, as the palettes above name them. */
    private record Colours(int ground, int name, int small, int haze, int card, int cardEdge, int faceGround, int who,
                           int machine, int track, int fill) {
    }
}
