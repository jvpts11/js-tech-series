/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RemoteBarLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The connection bar of a remote session (computers/docs/design/programs.md), over the far desktop at the top of the
 * glass: how good the picture is in four bars, the far computer's name, the line between and its ping, and the buttons
 * that fold the bar to a tab and disconnect. A session over many networks comes through grey and scarce.
 */
@TextHolder
@PaletteHolder
public final class RemoteSessionBar {

    static final TextKey LINE = TextKey.of("jsc.remote.bar.line", "%s · %s ms");
    static final TextKey FIBRE = TextKey.of("jsc.remote.bar.fibre", "fibre");
    static final TextKey ETHERNET = TextKey.of("jsc.remote.bar.ethernet", "ethernet");
    static final TextKey FEDERATION = TextKey.of("jsc.remote.bar.federation", "federation");
    static final TextKey FAR = TextKey.of("jsc.remote.bar.far", "many networks");
    static final TextKey FOLD = TextKey.of("jsc.remote.bar.fold", "_");
    static final TextKey DISCONNECT = TextKey.of("jsc.remote.bar.disconnect", "x");

    private static final TextKey[] LINES = {FIBRE, ETHERNET, FEDERATION, FAR};
    private static final int[] PINGS = {2, 12, 41, 180};
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "remote/bar",
            new Colours(0xFF2B5797, 0xFF1D3D6B, 0xFFCFE2F7, 0xFFFFFFFF, 0xFF6C87B0, 0x8C808080));
    private static boolean folded;

    private RemoteSessionBar() {
    }

    /** The kind of line a session of that quality runs over, as the bar names it. */
    static TextKey lineOf(final int quality) {
        return LINES[Math.clamp(quality, 0, LINES.length - 1)];
    }

    /** How long a message takes over a line of that quality, in milliseconds, as the bar says it. */
    static int pingOf(final int quality) {
        return PINGS[Math.clamp(quality, 0, PINGS.length - 1)];
    }

    /** Draws the bar over the glass when the screen shows a session to {@code host}. */
    public static void paint(final GuiGraphics g, final Font font, final IHostAddress host, final int glassLeft,
                             final int glassTop, final int glassWidth, final int glassHeight) {
        final RemotePayload.Started session = RemoteBar.sessionOn(host);
        if (session == null) {
            return;
        }
        final Colours c = PALETTE.get();
        // Over many networks the picture comes through grey, a few frames a second.
        if (session.quality() >= LINES.length - 1) {
            g.fill(glassLeft, glassTop, glassLeft + glassWidth, glassTop + glassHeight, c.grey());
        }
        final int x = glassLeft + RemoteBarLayout.left(glassWidth);
        final int w = RemoteBarLayout.width(glassWidth);
        if (folded) {
            g.fill(glassLeft + (glassWidth - RemoteBarLayout.TAB_W) / 2, glassTop,
                    glassLeft + (glassWidth + RemoteBarLayout.TAB_W) / 2, glassTop + RemoteBarLayout.TAB_H, c.bar());
            return;
        }
        g.fill(x, glassTop, x + w, glassTop + RemoteBarLayout.HEIGHT, c.bar());
        g.fill(x, glassTop + RemoteBarLayout.HEIGHT, x + w, glassTop + RemoteBarLayout.HEIGHT + 1, c.edge());
        final int pinY = glassTop + (RemoteBarLayout.HEIGHT - RemoteBarLayout.PIN) / 2;
        g.fill(x + RemoteBarLayout.PIN_X, pinY, x + RemoteBarLayout.PIN_X + RemoteBarLayout.PIN,
                pinY + RemoteBarLayout.PIN, c.light());
        final int lit = RemoteBarLayout.BARS - Math.clamp(session.quality(), 0, RemoteBarLayout.BARS - 1);
        for (int i = 0; i < RemoteBarLayout.BARS; i++) {
            final int bx = x + RemoteBarLayout.BARS_X + i * (RemoteBarLayout.BAR_W + RemoteBarLayout.BAR_GAP);
            final int h = 2 + i * 2;
            g.fill(bx, glassTop + RemoteBarLayout.HEIGHT - 2 - h, bx + RemoteBarLayout.BAR_W,
                    glassTop + RemoteBarLayout.HEIGHT - 2, i < lit ? c.ink() : c.dark());
        }
        final int quality = Math.clamp(session.quality(), 0, LINES.length - 1);
        final String name = session.name();
        final String line = GameText.resolve(LINE.with(GameText.resolve(LINES[quality]), PINGS[quality]));
        final int nameX = x + RemoteBarLayout.NAME_X;
        final int room = RemoteBarLayout.buttonX(glassWidth, 1) - RemoteBarLayout.NAME_X - 4;
        Draw.text(g, font, font.plainSubstrByWidth(name, room), nameX, glassTop + 2, c.ink());
        final int afterName = font.width(name) + 6;
        if (afterName < room) {
            Draw.text(g, font, font.plainSubstrByWidth(line, room - afterName), nameX + afterName, glassTop + 2,
                    c.light());
        }
        Draw.text(g, font, GameText.resolve(FOLD), x + RemoteBarLayout.buttonX(glassWidth, 1) + 2, glassTop + 1,
                c.ink());
        Draw.text(g, font, GameText.resolve(DISCONNECT), x + RemoteBarLayout.buttonX(glassWidth, 0) + 2,
                glassTop + 1, c.ink());
    }

    /**
     * A click at a point of the screen showing a session to {@code host}: on the bar's buttons it folds or
     * disconnects, on the folded tab it unfolds; whether the bar took it.
     */
    public static boolean click(final IHostAddress host, final int glassLeft, final int glassTop,
                                final int glassWidth, final double mouseX, final double mouseY) {
        @Nullable final RemotePayload.Started session = RemoteBar.sessionOn(host);
        if (session == null || mouseY < glassTop || mouseY >= glassTop + RemoteBarLayout.HEIGHT) {
            return false;
        }
        final int x = glassLeft + RemoteBarLayout.left(glassWidth);
        if (folded) {
            final int tabX = glassLeft + (glassWidth - RemoteBarLayout.TAB_W) / 2;
            if (mouseX >= tabX && mouseX < tabX + RemoteBarLayout.TAB_W && mouseY < glassTop + RemoteBarLayout.TAB_H) {
                folded = false;
                return true;
            }
            return false;
        }
        if (mouseX < x || mouseX >= x + RemoteBarLayout.width(glassWidth)) {
            return false;
        }
        final double inBar = mouseX - x;
        if (inBar >= RemoteBarLayout.buttonX(glassWidth, 0)) {
            PacketDistributor.sendToServer(new RemotePayload.Disconnect(session.far()));
            RemoteBar.ended();
        } else if (inBar >= RemoteBarLayout.buttonX(glassWidth, 1)) {
            folded = true;
        }
        return true;
    }

    /**
     * The bar's colours: its ground and its lower edge, the light text and the pin, the name's ink, the unlit bars,
     * and the grey a far session's picture comes through.
     */
    private record Colours(int bar, int edge, int light, int ink, int dark, int grey) {
    }
}
