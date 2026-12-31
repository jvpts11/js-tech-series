/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The modem's lights in the tray while a telephone call is up (computers/docs/design/internet.md), as each system
 * showed them: Frames 95's two lamps in the network's place, sending and receiving; Frames XP's connection icon of two
 * screens lighting as data goes; GNOME 2's Modem Lights applet, its two lamps and the time online. The lamps flicker as
 * a modem's do with the traffic of a line kept up.
 */
@TextHolder
@PaletteHolder
final class ModemLights implements ITrayIcon {

    /** The one the tray holds. */
    static final ModemLights INSTANCE = new ModemLights();

    static final TextKey CONNECTED_AT = TextKey.of("jsc.tray.modem.connected_at", "Connected at %s bps");
    static final TextKey DURATION = TextKey.of("jsc.tray.modem.duration", "Duration: %s");
    static final TextKey SPEED = TextKey.of("jsc.tray.modem.speed", "Speed: %s Kbps  Duration: %s");
    static final TextKey APPLET_UP = TextKey.of("jsc.tray.modem.applet_up", "Modem Lights: ppp0 up");
    static final TextKey APPLET_LINE = TextKey.of("jsc.tray.modem.applet_line", "wvdial, %s bps, %s");

    /* The lamps, the two screens and the applet, as the C6 pictures drew them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "panel/modem_lights",
            new Colours(0xFF404040, 0xFF40E040, 0xFFE0E040, 0xFF2A4A2A, 0xFF0B2A6B, 0xFF7FE27F, 0xFF3B6FB7,
                    0xFFF4F3F1, 0xFFA8A59F, 0xFF40D040, 0xFF808080, 0xFF000000));
    /* One lamp of Frames 95's pair, and Frames XP's screens. */
    private static final int LAMP_W = 5;
    private static final int LAMP_H = 6;
    private static final int SCREEN_W = 7;
    private static final int SCREEN_H = 5;
    /* How long a lamp holds before it may change, and the share of the time each is lit. */
    private static final int BLINK_MS = 140;
    private static final int TICKS_A_SECOND = 20;
    private static final long MIX = 2_654_435_761L;

    private ModemLights() {
    }

    @Override
    public boolean shown(final DesktopState desktop) {
        return desktop.dialUp() != null
                && (desktop.panelStyle() == PanelStyle.FRAMES_XP || desktop.clearlooks());
    }

    @Override
    public int width(final DesktopState desktop) {
        if (desktop.clearlooks()) {
            return 6 + LAMP_W + 3 + desktop.textFont().width(online(desktop.dialUp())) + 3;
        }
        return SCREEN_W * 2 - 2;
    }

    @Override
    public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                     final int textColor) {
        final Colours c = COLOURS.get();
        if (desktop.clearlooks()) {
            // The applet: a box on the top panel, the receive lamp over the send lamp, and the time online.
            final int w = width(desktop);
            final int y = panelY + (DesktopScreen.TASKBAR_H - 12) / 2;
            g.fill(x, y, x + w, y + 12, c.appletFace());
            Draw.outline(g, x, y, w, 12, c.appletEdge());
            g.fill(x + 3, y + 2, x + 3 + LAMP_W, y + 5, lit(1) ? c.lampOn() : c.lampOff());
            g.fill(x + 3, y + 7, x + 3 + LAMP_W, y + 10, lit(2) ? c.lampOn() : c.lampOff());
            Draw.text(g, desktop.textFont(), online(desktop.dialUp()), x + 6 + LAMP_W + 1, y + 2, c.appletInk());
            return;
        }
        // Frames XP: two screens, the one behind for receiving, the one in front for sending.
        final int y = panelY + (DesktopScreen.TASKBAR_H - SCREEN_H - 3) / 2;
        screen(g, x, y, lit(2), c);
        screen(g, x + SCREEN_W - 2, y + 3, lit(1), c);
    }

    @Override
    public List<String> tip(final DesktopState desktop) {
        final AbstractComputerBlockEntity.ClientDialUp call = desktop.dialUp();
        if (call == null) {
            return List.of();
        }
        if (desktop.clearlooks()) {
            return List.of(GameText.resolve(APPLET_UP), GameText.resolve(APPLET_LINE.with(bps(call),
                    online(call))));
        }
        final String kbps = String.format(Locale.ROOT, "%.1f", call.bitsPerSecond() / 1000.0);
        return List.of(call.farEnd(), GameText.resolve(SPEED.with(kbps, online(call))));
    }

    /** Whether Frames 95 shows its lamps in the network's place: a call is up on that desktop. */
    static boolean inNetworksPlace(final DesktopState desktop) {
        return desktop.panelStyle() == PanelStyle.FRAMES_95 && desktop.dialUp() != null;
    }

    /** How wide Frames 95's pair of lamps runs. */
    static int pairWidth() {
        return LAMP_W * 2 + 1;
    }

    /** Frames 95's two lamps, sending and receiving, with their top at {@code y}. */
    static void pair(final GuiGraphics g, final int x, final int y) {
        final Colours c = COLOURS.get();
        lamp(g, x, y, lit(1) ? c.send() : c.off(), c);
        lamp(g, x + LAMP_W + 1, y, lit(2) ? c.receive() : c.off(), c);
    }

    /** What Frames 95's tip says of the call: the speed it connected at and how long it has lasted. */
    static List<String> pairTip(final DesktopState desktop) {
        final AbstractComputerBlockEntity.ClientDialUp call = desktop.dialUp();
        return call == null ? List.of() : List.of(GameText.resolve(CONNECTED_AT.with(bps(call))),
                GameText.resolve(DURATION.with(online(call))));
    }

    /* The colours above, as the palette names them. */
    private record Colours(int frame, int send, int receive, int off, int screenEdge, int screenLit, int screen,
                           int appletFace, int appletEdge, int lampOn, int lampOff, int appletInk) {
    }

    private static void lamp(final GuiGraphics g, final int x, final int y, final int fill, final Colours c) {
        Draw.outline(g, x, y, LAMP_W, LAMP_H, c.frame());
        g.fill(x + 1, y + 1, x + LAMP_W - 1, y + LAMP_H - 1, fill);
    }

    private static void screen(final GuiGraphics g, final int x, final int y, final boolean lit, final Colours c) {
        Draw.outline(g, x, y, SCREEN_W, SCREEN_H, c.screenEdge());
        g.fill(x + 1, y + 1, x + SCREEN_W - 1, y + SCREEN_H - 1, lit ? c.screenLit() : c.screen());
    }

    /*
     * Whether lamp {@code which} is lit this moment: each holds a little while, then lights or goes out as the line's
     * traffic comes, the receiving one the busier.
     */
    private static boolean lit(final int which) {
        final long slot = Util.getMillis() / BLINK_MS + which * 31L;
        final long mixed = (slot * MIX) >>> 16;
        return mixed % 5 < (which == 2 ? 3 : 2);
    }

    private static String bps(final AbstractComputerBlockEntity.ClientDialUp call) {
        return String.format(Locale.ROOT, "%,d", call.bitsPerSecond());
    }

    /* How long the call has been up, as minutes and seconds, or hours too once it has run an hour. */
    private static String online(@Nullable final AbstractComputerBlockEntity.ClientDialUp call) {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getGameTime();
        final long seconds = call == null ? 0L : Math.max(0L, now - call.upAt()) / TICKS_A_SECOND;
        final long hours = seconds / 3600;
        return hours > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, seconds / 60 % 60, seconds % 60)
                : String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }
}
