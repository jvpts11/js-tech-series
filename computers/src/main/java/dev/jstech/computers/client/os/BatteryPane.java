/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What a notebook's battery on the panel opens: how full it is and how long it lasts at what the machine draws, or that
 * it is charging, and how the system is to spend it. It wears the desktop's own window colours, dark when they are.
 */
@TextHolder
@PaletteHolder
final class BatteryPane {

    private final DesktopState desktop;
    /* What can be pressed, as it was drawn last. */
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    private boolean open;

    private static final int W = 132;
    private static final int H = 92;
    private static final int PAD = 9;
    private static final int GAP = 4;
    private static final int MODE_GAP = 2;
    private static final int GLYPH_W = 13;
    private static final int GLYPH_H = 8;
    private static final int MINUTES = 60;
    private static final float LARGE = 1.6F;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/battery_pane",
            new Colours(0x40000000, 0xFF5FC35A, 0xFFE0A030, 0xFFD04A3C, 0xFFFFFFFF));

    private static final TextKey PERCENT = TextKey.of("jsc.battery.percent", "%s%%");
    private static final TextKey LEFT = TextKey.of("jsc.battery.left", "%s h %s min left");
    private static final TextKey MINUTES_LEFT = TextKey.of("jsc.battery.minutes_left", "%s min left");
    private static final TextKey CHARGING = TextKey.of("jsc.battery.charging", "Plugged in, charging");
    private static final TextKey FULL = TextKey.of("jsc.battery.full", "Plugged in, fully charged");
    private static final TextKey MODE = TextKey.of("jsc.battery.mode", "Power mode");
    private static final TextKey SETTINGS = TextKey.of("jsc.battery.settings", "Power settings");

    BatteryPane(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** How long a battery lasts, or that its machine is on the line, as the pane and the tip of its picture say it. */
    static Text lasting(final UpsReading reading) {
        if (!reading.onBattery()) {
            return (reading.percent() >= 100 ? FULL : CHARGING).text();
        }
        final long hours = reading.minutesLeft() / MINUTES;
        return hours == 0L ? MINUTES_LEFT.with(reading.minutesLeft())
                : LEFT.with(hours, reading.minutesLeft() % MINUTES);
    }

    boolean isOpen() {
        return this.open;
    }

    /** The battery was pressed: the pane comes up, or goes if it was up. */
    void toggle() {
        this.open = !this.open;
    }

    void close() {
        this.open = false;
    }

    void render(final GuiGraphics g, final Font font, final int sw, final int panelY, final boolean topBar) {
        this.hits.clear();
        final NotebookBlockEntity notebook = this.desktop.notebook();
        if (notebook == null || !notebook.batteryReading().present()) {
            this.open = false;
            return;
        }
        final UpsReading reading = notebook.batteryReading();
        final ShellPen pen = new ShellPen(g, font, this.hits, this.desktop.hoverX(), this.desktop.hoverY());
        final OsSkin skin = this.desktop.prefs().skin();
        final Colours c = PALETTE.get();
        final int x = Math.max(GAP, sw - GAP - W);
        final int y = topBar ? DesktopScreen.TASKBAR_H + GAP : panelY - GAP - H;
        pen.rect(x + 1.33F, y + 2.67F, W, H, c.shadow());
        pen.rect(x, y, W, H, skin.windowBg());
        pen.frame(x, y, W, H, skin.edge(), ShellPen.THIN);
        pen.hit("ground", x, y, W, H, () -> { });

        final int fill = !reading.onBattery() ? c.charged() : reading.percent() > 20 ? c.charged()
                : reading.percent() > 10 ? c.low() : c.last();
        BatteryGlyph.draw(g, x + PAD, y + 12, GLYPH_W, GLYPH_H, reading.percent(), skin.text(), fill);
        pen.text(ShellPen.say(PERCENT.with(reading.percent())), x + 32, y + 9, skin.text(), LARGE);
        pen.text(pen.cut(ShellPen.say(lasting(reading)), W - 2 * PAD, ShellPen.SMALL), x + PAD, y + 27, skin.dim(),
                ShellPen.SMALL);
        pen.rect(x + PAD - 1, y + 39, W - 2 * PAD + 2, ShellPen.THIN, skin.edge());

        pen.text(ShellPen.say(MODE), x + PAD, y + 44, skin.text(), ShellPen.SMALL);
        // Each has the room its own word asks for, and what is left over is shared.
        float words = 0;
        for (final PowerMode mode : PowerMode.values()) {
            words += pen.wide(ShellPen.say(mode.label()), ShellPen.SMALL);
        }
        final int modes = PowerMode.values().length;
        final float beside = (W - 2 * PAD - (modes - 1) * MODE_GAP - words) / modes;
        float at = x + PAD;
        for (final PowerMode mode : PowerMode.values()) {
            final float wide = pen.wide(ShellPen.say(mode.label()), ShellPen.SMALL) + beside;
            this.mode(pen, skin, mode, mode == notebook.powerMode(), at, y + 55, wide);
            at += wide + MODE_GAP;
        }
        final float wide = pen.text(ShellPen.say(SETTINGS), x + PAD, y + 78, skin.accent(), ShellPen.SMALL);
        pen.hit("settings", x + PAD - 2, y + 75, wide + 4, 12, () -> {
            this.close();
            this.desktop.opener().openSettingsPage(SettingsSubject.SYSTEM);
        });
    }

    /** A press while it is up: on it, it does what it lands on; anywhere else the pane goes. */
    void click(final double mx, final double my) {
        if (!ShellPen.press(this.hits, mx, my)) {
            this.close();
        }
    }

    /** The middle of what goes by {@code id}, or null while it is not drawn. */
    int[] point(final String id) {
        return this.open ? ShellPen.point(this.hits, id) : null;
    }

    private void mode(final ShellPen pen, final OsSkin skin, final PowerMode mode, final boolean chosen, final float x,
                      final float y, final float w) {
        final boolean over = pen.over(x, y, w, 13);
        pen.rect(x, y, w, 13, chosen ? skin.accent() : over ? skin.listHover() : skin.fieldBg());
        pen.frame(x, y, w, 13, chosen ? skin.accent() : skin.edge(), ShellPen.THIN);
        pen.textMid(pen.cut(ShellPen.say(mode.label()), w - 2, ShellPen.SMALL), x + w / 2, y + 4, chosen
                ? PALETTE.get().onAccent() : skin.text(), ShellPen.SMALL);
        pen.hit(mode.id(), x, y, w, 13, () -> PacketDistributor.sendToServer(new SetSettingPayload(
                this.desktop.hostPos(), "powermode", mode.id())));
    }

    /** The shadow under it, the battery's fill with much, little and hardly any left, and the words on the accent. */
    private record Colours(int shadow, int charged, int low, int last, int onAccent) {
    }
}
