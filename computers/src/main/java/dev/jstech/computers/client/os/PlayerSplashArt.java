/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.client.splash.SplashFrame;
import dev.jstech.computers.client.splash.SplashKit;
import dev.jstech.computers.client.splash.SplashTexts;
import dev.jstech.computers.gui.layout.StartScreenLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.sigma.DesktopFacts;
import dev.jstech.core.effect.EffectCurves;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * How a desktop a player wrote comes up (computers/docs/design/player-systems.md), from what its package already
 * declares: over its own wallpaper, a card in its panel's colour with the picture its menu wears, its name, its version
 * and who wrote it, and a bar in its accent that tells how far along it is.
 */
public final class PlayerSplashArt {

    /* How far the card's small line and its empty bar lean from the text to the panel. */
    private static final double SMALL_LEAN = 0.35;
    private static final double TRACK_LEAN = 0.80;
    private static final float NAME_SCALE = 2.0F;

    private PlayerSplashArt() {
    }

    /**
     * Draws it.
     *
     * @param host the machine it comes up on, whose disk its pictures are read from; null where nothing may be asked
     *             of the machine, and then only what was read before is shown
     */
    public static void draw(final SplashFrame f, final PlayerDesktop desktop, @Nullable final IHostAddress host) {
        final DesktopFacts facts = desktop.facts();
        final PlayerLooks.Colours c = PlayerLooks.colours(facts);
        final GuiGraphics g = f.g();
        final Font font = f.font();
        final String wall = PixWallpaper.choiceFor(desktop.wallpaperPath());
        PixWallpaper.want(host, wall);
        g.pose().pushPose();
        g.pose().translate(f.x(), f.y(), 0);
        if (!PixWallpaper.paint(g, host, wall, f.w(), f.h())) {
            g.fill(0, 0, f.w(), f.h(), c.desktop());
        }
        g.pose().popPose();
        final int x = f.x() + StartScreenLayout.CARD_X;
        final int y = f.y() + StartScreenLayout.CARD_Y;
        final int w = StartScreenLayout.CARD_W;
        g.fill(x, y, x + w, y + StartScreenLayout.CARD_H, c.panel());
        g.fill(x, y, x + w, y + 2, c.accent());
        if (host != null) {
            final int side = StartScreenLayout.CARD_PICTURE;
            SigmaImages.get(host, desktop.menuIconPath()).ifPresent(image -> SigmaImages.paint(g, image,
                    x + (w - side) / 2, y + StartScreenLayout.CARD_PICTURE_Y, side, side));
        }
        final String name = facts.menu().isEmpty() ? facts.name() : facts.menu();
        // A long name is written smaller rather than cut: it is the desktop's own.
        final float scale = Math.min(NAME_SCALE, (w - 10) / (float) Math.max(1, font.width(name)));
        SplashKit.words(g, font, name, x + w / 2, y + StartScreenLayout.CARD_NAME_Y, scale, c.text());
        final int small = EffectCurves.blend(c.text(), c.panel(), SMALL_LEAN);
        TextWall.centered(g, font, TextWall.clip(font, GameText.resolve(SplashTexts.VERSION_BY.with(facts.version(),
                facts.author())), w - 10), x + w / 2, y + StartScreenLayout.CARD_LINE_Y, small);
        final int bx = x + StartScreenLayout.CARD_BAR_X;
        final int by = y + StartScreenLayout.CARD_BAR_Y;
        final int barW = w - 2 * StartScreenLayout.CARD_BAR_X;
        g.fill(bx, by, bx + barW, by + StartScreenLayout.CARD_BAR_H,
                EffectCurves.blend(c.text(), c.panel(), TRACK_LEAN));
        g.fill(bx, by, bx + Math.round(barW * f.at()), by + StartScreenLayout.CARD_BAR_H, c.accent());
    }

    /** The colour its wall is until its picture is read, for what melts out of it. */
    public static int ground(final PlayerDesktop desktop) {
        return PlayerLooks.colours(desktop.facts()).desktop();
    }
}
