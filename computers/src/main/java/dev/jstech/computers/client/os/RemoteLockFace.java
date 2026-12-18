/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RemoteLockLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Frames' lock screen on the far computer's own monitor while an RDP session holds it
 * (computers/docs/design/programs.md): the desktop dimmed behind the clock, and a box saying the computer is in use
 * remotely, by whom, from which computer and since when. Sign in ends the session, as signing in at a real one does;
 * nothing else on the desktop answers while it is up.
 */
@TextHolder
@PaletteHolder
public final class RemoteLockFace {

    static final TextKey HEADLINE = TextKey.of("jsc.remote.lock.headline", "This computer is in use remotely");
    static final TextKey WHO = TextKey.of("jsc.remote.lock.who", "%s is connected from %s");
    static final TextKey WHERE = TextKey.of("jsc.remote.lock.where", "(%s) since %s.");
    static final TextKey NOTE = TextKey.of("jsc.remote.lock.note", "Signing in here ends that session.");
    static final TextKey SIGN_IN = TextKey.of("jsc.remote.lock.sign_in", "Sign in");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "remote/lock",
            new Colours(0xB4000000, 0x78000000, 0xFFFFFFFF, 0xFFE0E0E0, 0xFF3A3A3A, 0xFF7A7A7A));

    private RemoteLockFace() {
    }

    /** The lock on the monitor of the computer at {@code host}, or null when it is free. */
    @Nullable
    static RemotePayload.Lock on(final IHostAddress host) {
        return RemoteBar.lockOn(host);
    }

    /** Draws the lock over a desktop of that size, in its own pixels, with the day its panel shows. */
    static void paint(final GuiGraphics g, final Font font, final RemotePayload.Lock lock, final int width,
                      final int height, final int dayOfWorld, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        g.fill(0, 0, width, height, c.veil());
        final long now = Minecraft.getInstance().level == null ? lock.since()
                : Minecraft.getInstance().level.getDayTime();
        g.pose().pushPose();
        g.pose().translate(RemoteLockLayout.CLOCK_X, height - RemoteLockLayout.CLOCK_FROM_BOTTOM, 0);
        g.pose().scale(RemoteLockLayout.CLOCK_SCALE, RemoteLockLayout.CLOCK_SCALE, 1);
        Draw.text(g, font, clockOf(now), 0, 0, c.ink());
        g.pose().popPose();
        Draw.text(g, font, GameText.resolve(PanelTexts.DAY.with(dayOfWorld)), RemoteLockLayout.CLOCK_X,
                height - RemoteLockLayout.DAY_FROM_BOTTOM, c.ink());
        final int bx = RemoteLockLayout.boxX(width);
        final int by = RemoteLockLayout.boxY(height);
        g.fill(bx, by, bx + RemoteLockLayout.BOX_W, by + RemoteLockLayout.BOX_H, c.box());
        final int room = RemoteLockLayout.BOX_W - 2 * RemoteLockLayout.PAD;
        final int tx = bx + RemoteLockLayout.PAD;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(HEADLINE), room), tx, by + RemoteLockLayout.PAD, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(WHO.with(lock.who(), lock.from())), room), tx,
                by + RemoteLockLayout.WHO_Y, c.soft());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(WHERE.with(lock.fromFull(), clockOf(lock.since()))),
                room), tx, by + RemoteLockLayout.WHERE_Y, c.soft());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NOTE), room), tx, by + RemoteLockLayout.NOTE_Y, c.soft());
        final int sy = by + RemoteLockLayout.BUTTON_Y;
        final boolean over = mouseX >= tx && mouseX < tx + RemoteLockLayout.BUTTON_W && mouseY >= sy
                && mouseY < sy + RemoteLockLayout.BUTTON_H;
        g.fill(tx, sy, tx + RemoteLockLayout.BUTTON_W, sy + RemoteLockLayout.BUTTON_H, over ? c.edge() : c.button());
        Draw.outline(g, tx, sy, RemoteLockLayout.BUTTON_W, RemoteLockLayout.BUTTON_H, c.edge());
        final String signIn = GameText.resolve(SIGN_IN);
        Draw.text(g, font, signIn, tx + (RemoteLockLayout.BUTTON_W - font.width(signIn)) / 2, sy + 2, c.ink());
    }

    /**
     * A click on a desktop of that size the lock covers: Sign in ends the session; every click is the lock's while it
     * is up.
     */
    static void click(final IHostAddress host, final int width, final int height, final double x, final double y) {
        final int tx = RemoteLockLayout.boxX(width) + RemoteLockLayout.PAD;
        final int sy = RemoteLockLayout.boxY(height) + RemoteLockLayout.BUTTON_Y;
        if (x >= tx && x < tx + RemoteLockLayout.BUTTON_W && y >= sy && y < sy + RemoteLockLayout.BUTTON_H) {
            PacketDistributor.sendToServer(new RemotePayload.SignIn(host));
        }
    }

    /* The world's time of day on a clock, as Frames' lock screen shows it. */
    private static String clockOf(final long dayTime) {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(dayTime), GameCalendar.minuteOf(dayTime));
    }

    /**
     * The lock's colours: the veil over the desktop, the box behind the words, the headline's ink, the other lines',
     * and Sign in's face and edge.
     */
    private record Colours(int veil, int box, int ink, int soft, int button, int edge) {
    }
}
