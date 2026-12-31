/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.module;

import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.window.ModuleReadings;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.CommonColors;

/**
 * What a module's picture is drawn with: everything is counted from the picture's top left, in the metal of the
 * module's era, so each picture says only what is where.
 *
 * @param g     what it is drawn on
 * @param font  the game's font
 * @param x     the picture's left on the screen
 * @param y     its top
 * @param menu  the module's menu
 * @param metal its era's metal
 * @param ticks the world's clock, with the part of a tick that has gone, for what moves
 */
record ModuleCanvas(GuiGraphics g, Font font, int x, int y, MainframeModuleMenu menu, ModuleInk.Metal metal,
                    double ticks) {

    private static final int PLATE_H = 8;
    private static final int LAMP = 3;
    private static final int BLADES = 5;
    private static final double TURN_TICKS = 26.0;

    static ModuleCanvas of(final GuiGraphics g, final Font font, final int x, final int y,
                           final MainframeModuleMenu menu, final double ticks) {
        return new ModuleCanvas(g, font, x, y, menu, ModuleInk.metal(menu.module().style().era()), ticks);
    }

    ModuleReadings read() {
        return this.menu.readings();
    }

    /** Whether the module is a Vintage one, whose window is a phosphor's: its parts are lit lines, not metal. */
    boolean vintage() {
        final MainframeStyle style = this.menu.module().style();
        return style.era() == HardwareEra.VINTAGE;
    }

    /** The metal, lit by {@code light} of the way to white, or shaded toward black below nothing. */
    int steel(final double light) {
        return AssemblyPainter.mix(this.metal.sheet(), light < 0 ? CommonColors.BLACK : CommonColors.WHITE,
                (float) Math.abs(light));
    }

    /** {@code colour} on a module drawn in metal, the phosphor's line on a Vintage one. */
    int or(final int colour) {
        return this.vintage() ? JsTechTheme.line() : colour;
    }

    /** The words written on the metal itself, which is dark in every era: a light skin's own ink would be lost on it. */
    int words() {
        return this.bright() ? ModuleInk.shared().plate() : JsTechTheme.text();
    }

    /** The same, for what is empty or matters less. */
    int faint() {
        return this.bright() ? AssemblyPainter.mix(ModuleInk.shared().plate(), CommonColors.BLACK, 0.3f)
                : JsTechTheme.dim();
    }

    /** A colour of the skin as a light on the metal: lightened where the skin has it dark, to be read on paper. */
    int lit(final int colour) {
        return this.bright() ? AssemblyPainter.mix(colour, CommonColors.WHITE, 0.4f) : colour;
    }

    void fill(final int x0, final int y0, final int x1, final int y1, final int colour) {
        this.g.fill(this.x + x0, this.y + y0, this.x + x1, this.y + y1, colour);
    }

    void frame(final int x0, final int y0, final int x1, final int y1, final int colour) {
        AssemblyPainter.frame(this.g, this.x + x0, this.y + y0, this.x + x1, this.y + y1, colour);
    }

    void panel(final int px, final int py, final int w, final int h) {
        JsTechTheme.panel(this.g, this.x + px, this.y + py, w, h);
    }

    void lamp(final int lx, final int ly, final int colour, final boolean lit) {
        final int light = this.lit(colour);
        if (lit) {
            AssemblyPainter.drawLamp(this.g, this.x + lx, this.y + ly, light, true);
        } else {
            this.fill(lx, ly, lx + LAMP, ly + LAMP, AssemblyPainter.mix(light, this.steel(-0.7), 0.7f));
        }
    }

    /** The place of a part, its item's corner at {@code sx}, {@code sy}, with the part's shape while it is empty. */
    void seat(final int sx, final int sy, final SeatKind kind, final boolean empty) {
        JsTechTheme.slot(this.g, this.x + sx - 1, this.y + sy - 1);
        if (empty) {
            AssemblyPainter.drawGhost(this.g, this.x + sx - 1, this.y + sy - 1, kind, JsTechTheme.dim(), 110);
        }
    }

    void small(final String words, final int tx, final int ty, final int colour) {
        JsTechTheme.textS(this.g, this.font, words, this.x + tx, this.y + ty, colour);
    }

    void smallRight(final String words, final int right, final int ty, final int colour) {
        JsTechTheme.textSRight(this.g, this.font, words, this.x + right, this.y + ty, colour);
    }

    /** The words small in the middle of {@code w}, cut short where they are wider. */
    void smallIn(final String words, final int tx, final int w, final int ty, final int colour) {
        final String cut = this.cut(words, w);
        this.small(cut, tx + (w - JsTechTheme.widthS(this.font, cut)) / 2, ty, colour);
    }

    /** The words cut to {@code w} in the small letters. */
    String cut(final String words, final int w) {
        if (JsTechTheme.widthS(this.font, words) <= w) {
            return words;
        }
        return this.font.plainSubstrByWidth(words, (int) (w / JsTechTheme.small()));
    }

    String say(final Text words) {
        return GameText.resolve(words);
    }

    String say(final TextKey words) {
        return GameText.resolve(words);
    }

    /** A small plate screwed to a part, with its name in the middle of it. */
    void plate(final int px, final int py, final int w, final String words, final int ink) {
        final int ground = AssemblyPainter.mix(this.metal.sheet(), CommonColors.BLACK, this.bright() ? 0.8f : 0.62f);
        this.fill(px, py, px + w, py + PLATE_H, ground);
        this.fill(px, py, px + w, py + 1, AssemblyPainter.mix(ground, CommonColors.WHITE, 0.18f));
        this.smallIn(words, px + 1, w - 2, py + 2, ink);
    }

    void plate(final int px, final int py, final int w, final String words) {
        this.plate(px, py, w, words, this.words());
    }

    /** A cage of pressed steel: lit above and at its left, dark below and at its right, its corners screwed. */
    void cage(final int w, final int h) {
        this.fill(0, 0, w, h, this.steel(0.05));
        this.fill(2, 2, w - 2, h - 2, this.steel(-0.45));
        this.fill(0, 0, w, 1, this.steel(0.35));
        this.fill(0, 0, 1, h, this.steel(0.22));
        this.fill(0, h - 1, w, h, this.steel(-0.55));
        this.fill(w - 1, 0, w, h, this.steel(-0.45));
        final int screw = this.steel(0.6);
        this.fill(0, 0, 1, 1, screw);
        this.fill(w - 1, 0, w, 1, screw);
        this.fill(0, h - 1, 1, h, screw);
        this.fill(w - 1, h - 1, w, h, screw);
    }

    /** A straight pipe lit along its upper side. */
    void pipe(final int x0, final int y0, final int w, final int h, final int colour) {
        this.fill(x0, y0, x0 + w, y0 + h, colour);
        this.fill(x0, y0, x0 + w, y0 + 1, AssemblyPainter.mix(colour, CommonColors.WHITE, 0.3f));
    }

    /** The blades of a pump, turning while it runs, in their square housing. */
    void fan(final int cx, final int cy, final int radius, final boolean turning) {
        this.fill(cx - radius - 1, cy - radius - 1, cx + radius + 2, cy + radius + 2, this.steel(-0.2));
        this.frame(cx - radius - 1, cy - radius - 1, cx + radius + 2, cy + radius + 2, this.steel(0.15));
        final double turn = turning ? (this.ticks % TURN_TICKS) / TURN_TICKS * Math.PI * 2 : 0.0;
        final int hub = this.steel(0.4);
        final int blade = this.steel(0.12);
        final int gap = this.steel(-0.72);
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                final double out = Math.sqrt(dx * dx + dy * dy);
                if (out <= radius + 0.3) {
                    final double at = Math.atan2(dy, dx) + out * 0.16 + turn + Math.PI * 4;
                    final int colour = out < 1.6 ? hub : at % (Math.PI * 2 / BLADES) < 0.75 ? blade : gap;
                    this.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, colour);
                }
            }
        }
    }

    /** Whether something that blinks is lit now: half a second of every one. */
    boolean blink() {
        return this.ticks % 20.0 < 10.0;
    }

    /* A metal light enough that a plate has to be darker still to be read on it. */
    private boolean bright() {
        return (this.metal.sheet() & 0xFF) > 0x80;
    }
}
