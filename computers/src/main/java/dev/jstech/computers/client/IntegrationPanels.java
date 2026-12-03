/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The strokes the screens of J's Computers' blocks for Create are drawn with, as their approved design draws them:
 * a gauge's needle and hub and the light on its glass, a cogwheel and Create's shaft turning, a knurled knob, cream
 * thumbwheels, a scope's sweep and the blocks on it, an edgewise meter across, a steel button; and for the station, the
 * departure board's flaps, the train at the platform, the schedule's cards and the brass levers. What never moves on
 * each screen is a picture of its own, drawn by the same design; these draw over it.
 */
@PaletteHolder
final class IntegrationPanels {

    /** The colours of the instruments on the steel. */
    static final Palette<Instruments> INSTRUMENTS = Palettes.declare(JsComputers.MODID, "screen/create_instruments",
            new Instruments(0xFFE8E4D8, 0xFF2E2E32, 0xFFC41E18, 0x28000000, 0xFF28282C, 0xFF969CA4, 0x2EFFFFFF,
                    0xFF8C887A, 0xFF46423C, 0xFF8F9691, 0xFF797E7B, 0xFF707570, 0xFF626662, 0xFF282A28, 0xFFD6A848,
                    0xFFB4BAC2, 0xFF343438, 0xFFECECEC, 0xFF282A2E, 0xFFB0B6BE, 0x3C000000, 0xFFC83C32));
    /** The colours of the scope. */
    static final Palette<Scope> SCOPE = Palettes.declare(JsComputers.MODID, "screen/create_scope",
            new Scope(0xFF6EFF96, 0xFF287846, 0xFF0A1A10));
    /** The colours of the station's board, its train, its cards and its levers. */
    static final Palette<Station> STATION = Palettes.declare(JsComputers.MODID, "screen/create_station",
            new Station(0xFF28282C, 0xFF161618, 0xFFF2C848, 0xFFFAFAFA, 0xFF845C36, 0xFF604024, 0xFFD6A848,
                    0xFFF6D680, 0xFF886022, 0xFFD6D6D2, 0xFFB0B0AC, 0xFF787876, 0xFF5A5A60, 0xFF5A5A5A,
                    0xFFDCDCDC, 0xFFDC4036, 0xFFE6CE78, 0xFF967846, 0xFF3C7896, 0xFF78603A, 0xFF966E5A,
                    0xFF60646C, 0xFF969CA4, 0xFFD2601E, 0xFF242428, 0xFF8C9298, 0xFF3C3C40, 0xFF6E6E74,
                    0xFFC83228, 0xFFFAF0D6, 0xFFB0B6BE));

    /* The face of each screen, every part of it that never moves. */
    static final ResourceLocation RI_FACE = faceOf("rotational_interface");
    static final ResourceLocation SCANNER_FACE = faceOf("rotational_scanner");
    static final ResourceLocation STATION_FACE = faceOf("station_monitor");

    /* A flap of the departure board, how wide and how tall; a thumbwheel's drum, how wide and how tall. */
    static final int FLAP = 7;
    private static final int FLAP_H = 11;
    static final int WHEEL = 9;
    static final int WHEEL_H = 12;

    private IntegrationPanels() {
    }

    /** A screen's still face, its top left at ({@code x}, {@code y}). */
    static void face(final GuiGraphics g, final ResourceLocation face, final int x, final int y, final int w,
                     final int h) {
        g.blit(face, x, y, 0, 0, w, h, w, h);
    }

    /** A gauge's needle from ({@code cx}, {@code cy}) at {@code angle}, counterclockwise from the right. */
    static void needle(final GuiGraphics g, final int cx, final int cy, final double angle, final int length) {
        final Instruments c = INSTRUMENTS.get();
        for (int s = 0; s < length; s++) {
            final int x = (int) Math.round(cx + s * Math.cos(angle));
            final int y = (int) Math.round(cy - s * Math.sin(angle));
            MachineArt.dot(g, x, y, c.needle());
            MachineArt.dot(g, x + 1, y + 1, c.needleShadow());
        }
    }

    /** The needle's hub, over its foot. */
    static void hub(final GuiGraphics g, final int cx, final int cy) {
        final Instruments c = INSTRUMENTS.get();
        disc(g, cx, cy, 3, (x, y, d) -> d > 1.5 ? c.hubDark() : c.hubLight());
    }

    /** The light on a round glass: a soft arc across its upper left, inside the glass only. */
    static void roundShine(final GuiGraphics g, final int cx, final int cy, final int r) {
        final int shine = INSTRUMENTS.get().shine();
        for (int k = 0; k < 30; k++) {
            final double a = Math.toRadians(110 + k * 2);
            for (final int s : new int[] {r - 3, r - 4}) {
                MachineArt.dot(g, (int) Math.round(cx + s * Math.cos(a)), (int) Math.round(cy - s * Math.sin(a)),
                        shine);
            }
        }
    }

    /** A gauge's numbers round its scale, {@code lo} to {@code hi} over three quarters of a turn. */
    static void dialNumbers(final GuiGraphics g, final Font font, final int cx, final int cy, final int r,
                            final double lo, final double hi, final List<Mark> marks) {
        final int ink = INSTRUMENTS.get().ink();
        for (final Mark mark : marks) {
            final double a = dialAngle(mark.at(), lo, hi);
            MachineArt.textCentred(g, font, mark.text(), (int) (cx + (r - 15) * Math.cos(a)),
                    (int) (cy - (r - 15) * Math.sin(a)) - 3, ink);
        }
    }

    /** Where {@code value} points on a dial from {@code lo} to {@code hi}, counterclockwise from the right. */
    static double dialAngle(final double value, final double lo, final double hi) {
        final double share = Math.max(0.0, Math.min(1.0, (value - lo) / (hi - lo)));
        return Math.toRadians(225 - 270 * share);
    }

    /** An andesite-grey cogwheel seen face on, its teeth round it, turned by {@code angle}. */
    static void cog(final GuiGraphics g, final int cx, final int cy, final int r, final double angle,
                    final int teeth) {
        final Instruments c = INSTRUMENTS.get();
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        for (int y = -r - 1; y < r + 2; y++) {
            for (int x = -r - 1; x < r + 2; x++) {
                final double d = Math.hypot(x, y);
                if (d > r + 0.4) {
                    continue;
                }
                final double a = Math.atan2(y, x) - angle;
                final boolean tooth = ((a * teeth / (2 * Math.PI)) % 1 + 1) % 1 < 0.5;
                if (d > r - 2 && !tooth) {
                    continue;
                }
                final double light = -(x + y) / (2.0 * r);
                final int base = d > 3 ? c.cogBody() : c.cogHub();
                MachineArt.dot(g, cx + x, cy + y, MachineArt.mix(base, light > 0 ? art.white() : art.black(),
                        Math.abs(light) * 0.4));
            }
        }
    }

    /** Create's shaft along, six pixels thick, lit on top, its grooves moving as it turns by {@code phase}. */
    static void shaft(final GuiGraphics g, final int x0, final int x1, final int y, final int phase) {
        final Instruments c = INSTRUMENTS.get();
        final int[] rows = {c.shaftLit(), c.shaftBody(), c.shaftBody(), c.shaftShade(), c.shaftGroove(),
                c.shaftEdge()};
        for (int i = 0; i < rows.length; i++) {
            MachineArt.hline(g, x0, x1, y + i, rows[i]);
        }
        for (int x = x0; x < x1; x++) {
            if (Math.floorMod(x + phase, 5) == 0) {
                MachineArt.vline(g, x, y + 1, y + 5, c.shaftGroove());
            }
        }
    }

    /** The brass collar where the shaft leaves the gearbox. */
    static void collar(final GuiGraphics g, final int x, final int y0, final int y1) {
        MachineArt.shade(g, x, y0, x + 4, y1, INSTRUMENTS.get().brass(), 0.4, 0.4);
    }

    /** A black knurled knob on a chrome skirt, its white line pointing at {@code angle}, counterclockwise. */
    static void knob(final GuiGraphics g, final int cx, final int cy, final int r, final double angle) {
        final Instruments c = INSTRUMENTS.get();
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        disc(g, cx + 1, cy + 1, r + 2, (x, y, d) -> c.softShadow());
        disc(g, cx, cy, r + 2, (x, y, d) -> MachineArt.mix(c.knobSkirt(), art.black(), 0.3 * (y + r) / (2.0 * r)));
        disc(g, cx, cy, r, (x, y, d) -> {
            final int base = MachineArt.mix(c.knobBody(), art.white(), Math.max(0, -(x + y) / (2.0 * r)) * 0.35);
            return d > r - 1.5 && Math.floorMod((int) (Math.atan2(y, x) * 6), 2) == 0
                    ? MachineArt.mix(base, art.black(), 0.25) : base;
        });
        for (int s = 2; s < r - 1; s++) {
            MachineArt.dot(g, (int) Math.round(cx + s * Math.cos(angle)), (int) Math.round(cy - s * Math.sin(angle)),
                    c.knobLine());
        }
    }

    /** A thumbwheel counter: a cream drum behind each window, the digit on it, shaded round. */
    static void thumbwheels(final GuiGraphics g, final Font font, final int x, final int y, final String digits) {
        final Instruments c = INSTRUMENTS.get();
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        final int w = digits.length() * WHEEL + 3;
        MachineArt.bezel(g, x - 3, y - 3, x + w + 1, y + 15, false);
        for (int i = 0; i < digits.length(); i++) {
            final int dx = x + i * WHEEL;
            for (int yy = 0; yy < WHEEL_H; yy++) {
                final double t = Math.abs(yy - 5.5) / 6;
                MachineArt.hline(g, dx, dx + WHEEL - 1, y + yy, MachineArt.mix(c.cream(), art.black(), t * 0.45));
            }
            Draw.text(g, font, String.valueOf(digits.charAt(i)), dx + 2, y + 2, c.ink());
            MachineArt.vline(g, dx + WHEEL - 1, y, y + WHEEL_H, c.wheelEdge());
        }
    }

    /** A pilot lamp with its word engraved under it. */
    static void lampLabel(final GuiGraphics g, final Font font, final int x, final int y, final int colour,
                          final boolean lit, final String text) {
        MachineArt.lamp(g, x, y, colour, lit);
        MachineArt.engrave(g, font, text, x + 3, y + 10, true);
    }

    /** A raised steel button with its word, lit when {@code hover}. */
    static void steelButton(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                            final int h, final String text, final boolean hover) {
        final Instruments c = INSTRUMENTS.get();
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        MachineArt.drop(g, x, y, x + w, y + h);
        MachineArt.shade(g, x, y, x + w, y + h, hover ? MachineArt.mix(c.button(), art.white(), 0.2) : c.button(),
                0.45, 0.45);
        Draw.textCentered(g, font, text, x + w / 2, y + (h - 8) / 2 + 1, c.ink());
    }

    /** A horizontal edgewise meter: cream scale, its marks, a red needle standing across it at {@code share}. */
    static void barMeter(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                         final double share, final List<String> marks) {
        final Instruments c = INSTRUMENTS.get();
        MachineArt.bezel(g, x - 4, y - 4, x + w + 4, y + 18, false);
        MachineArt.fill(g, x, y, x + w, y + 14, c.cream());
        MachineArt.fill(g, x + (int) (w * 0.85), y, x + w, y + 2, c.redBand());
        for (int i = 0; i < marks.size(); i++) {
            final int tx = x + 2 + i * (w - 4) / Math.max(1, marks.size() - 1);
            MachineArt.vline(g, tx, y + 8, y + 14, c.ink());
            final String mark = marks.get(i);
            if (i == 0) {
                MachineArt.text(g, font, mark, tx + 2, y + 2, c.ink());
            } else if (i == marks.size() - 1) {
                MachineArt.text(g, font, mark, tx - 1 - MachineArt.width(font, mark), y + 2, c.ink());
            } else {
                MachineArt.textCentred(g, font, mark, tx, y + 2, c.ink());
            }
        }
        final int nx = x + 2 + (int) (Math.max(0.0, Math.min(1.0, share)) * (w - 4));
        MachineArt.vline(g, nx, y + 1, y + 14, c.needle());
        MachineArt.vline(g, nx + 1, y + 1, y + 14, c.needleShadow());
        MachineArt.glassShine(g, x, y, x + w, y + 14);
    }

    /** The scope's sweep at {@code angle}, counterclockwise, and its fading trail. */
    static void sweep(final GuiGraphics g, final int cx, final int cy, final int r, final double angle) {
        final Scope c = SCOPE.get();
        for (int k = 0; k < 18; k++) {
            final double a = angle - k * 0.05;
            final int colour = MachineArt.mix(c.ground(), c.phosphor(), 0.6 * (1 - k / 18.0));
            for (int s = 2; s < r - 4; s++) {
                MachineArt.dot(g, (int) Math.round(cx + s * Math.cos(a)), (int) Math.round(cy - s * Math.sin(a)),
                        colour);
            }
        }
    }

    /** A line on the scope between two blocks joined. */
    static void scopeLink(final GuiGraphics g, final int ax, final int ay, final int bx, final int by) {
        final int dim = SCOPE.get().dim();
        final int steps = Math.max(1, Math.max(Math.abs(bx - ax), Math.abs(by - ay)));
        for (int s = 0; s <= steps; s++) {
            MachineArt.dot(g, ax + (bx - ax) * s / steps, ay + (by - ay) * s / steps, dim);
        }
    }

    /** A block on the scope: its letter in a box, bright with brackets round it when it is the one picked. */
    static void scopeBlock(final GuiGraphics g, final Font font, final int x, final int y, final char mark,
                           final boolean picked) {
        final Scope c = SCOPE.get();
        MachineArt.fill(g, x - 5, y - 5, x + 6, y + 6, c.ground());
        MachineArt.frame(g, x - 5, y - 5, x + 6, y + 6, picked ? c.phosphor() : c.dim());
        Draw.textCentered(g, font, String.valueOf(mark), x + 1, y - 3, picked ? c.phosphor()
                : MachineArt.mix(c.dim(), c.phosphor(), 0.5));
        if (picked) {
            for (final int sx : new int[] {-1, 1}) {
                for (final int sy : new int[] {-1, 1}) {
                    final int ex = x + (sx > 0 ? 8 : -8);
                    final int ey = y + (sy > 0 ? 8 : -8);
                    MachineArt.hline(g, Math.min(ex, ex - 3 * sx), Math.max(ex, ex - 3 * sx) + 1, ey, c.phosphor());
                    MachineArt.vline(g, ex, Math.min(ey, ey - 3 * sy), Math.max(ey, ey - 3 * sy) + 1, c.phosphor());
                }
            }
        }
    }

    /** A line of split flaps from ({@code x}, {@code y}), a character on each, the split across the middle. */
    static void flaps(final GuiGraphics g, final Font font, final int x, final int y, final String text,
                      final int colour) {
        final Station c = STATION.get();
        for (int i = 0; i < text.length(); i++) {
            final int cx = x + i * FLAP;
            MachineArt.fill(g, cx, y, cx + FLAP - 1, y + FLAP_H, c.flap());
            MachineArt.hline(g, cx, cx + FLAP - 1, y + 5, c.flapSplit());
            final char ch = text.charAt(i);
            if (ch != ' ') {
                Draw.text(g, font, String.valueOf(ch), cx + 1, y + 2, colour);
            }
        }
    }

    /**
     * The train at the platform, in profile: its controls car and up to three carriages behind it on their bogeys,
     * {@code carriages} counting them all.
     */
    static void train(final GuiGraphics g, final int x, final int y, final int carriages) {
        final Station c = STATION.get();
        int cx = x;
        for (int i = 0; i < Math.min(4, Math.max(1, carriages)); i++) {
            final boolean loco = i == 0;
            final boolean tank = i == 3;
            final int w = loco ? 44 : 36;
            final int body = loco ? c.loco() : tank ? c.tank() : c.plank();
            MachineArt.shade(g, cx, y, cx + w, y + 14, body, 0.3, 0.45);
            MachineArt.hline(g, cx, cx + w, y, c.brass());
            if (loco) {
                MachineArt.fill(g, cx + 4, y + 3, cx + 14, y + 8, c.locoWindow());
                MachineArt.fill(g, cx + 30, y - 6, cx + 42, y, c.locoCab());
                MachineArt.hline(g, cx + 30, cx + 42, y - 6, c.brass());
            } else if (tank) {
                MachineArt.hline(g, cx + 2, cx + w - 2, y + 4, c.tankLine());
                MachineArt.fill(g, cx + 4, y + 7, cx + w - 4, y + 9, c.tankStripe());
            } else {
                for (int k = 0; k < 5; k++) {
                    MachineArt.fill(g, cx + 4 + k * 6, y - 3, cx + 8 + k * 6, y, c.load());
                }
            }
            for (final int wx : new int[] {cx + 6, cx + w - 10}) {
                disc(g, wx, y + 17, 3, (xx, yy, d) -> d > 1.5 ? c.wheelDark() : c.wheelLight());
            }
            if (!loco) {
                MachineArt.hline(g, cx - 4, cx, y + 10, c.coupler());
            }
            cx += w + 4;
        }
    }

    /**
     * A schedule card as Create's editor draws them: a light card, its icon (a flag for a journey, an hourglass for a
     * wait), the step; the current one framed in brass with a marker before it, those done greyed.
     */
    static void card(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                     final boolean travel, final String text, final boolean now, final boolean done) {
        final Station c = STATION.get();
        MachineArt.drop(g, x, y, x + w, y + 14);
        MachineArt.fill(g, x, y, x + w, y + 14, done ? c.cardDone() : c.card());
        MachineArt.frame(g, x, y, x + w, y + 14, now ? c.brass() : c.cardEdge());
        MachineArt.fill(g, x + 2, y + 2, x + 12, y + 12, c.cardIcon());
        if (travel) {
            MachineArt.vline(g, x + 5, y + 3, y + 11, c.flagPole());
            MachineArt.fill(g, x + 6, y + 3, x + 10, y + 6, c.flag());
        } else {
            MachineArt.hline(g, x + 4, x + 10, y + 3, c.brassHi());
            MachineArt.hline(g, x + 4, x + 10, y + 10, c.brassHi());
            MachineArt.fill(g, x + 6, y + 5, x + 8, y + 9, c.sand());
        }
        Draw.text(g, font, font.plainSubstrByWidth(text, w - 18), x + 16, y + 3,
                done ? c.cardInkDone() : INSTRUMENTS.get().ink());
        if (now) {
            MachineArt.fill(g, x - 5, y + 5, x - 1, y + 9, c.brass());
        }
    }

    /** A brass lever on a planked base, up or down, its word under it. */
    static void lever(final GuiGraphics g, final Font font, final int x, final int y, final boolean up,
                      final String label) {
        final Station c = STATION.get();
        MachineArt.fill(g, x, y + 16, x + 14, y + 22, c.plankDark());
        MachineArt.shade(g, x + 3, y + 14, x + 11, y + 20, c.leverPost(), 0.4, 0.4);
        final int top = up ? y : y + 24;
        MachineArt.vline(g, x + 7, Math.min(top, y + 17), Math.max(top, y + 17), c.brassLo());
        MachineArt.vline(g, x + 6, Math.min(top, y + 17), Math.max(top, y + 17), c.brass());
        MachineArt.shade(g, x + 4, top - 2, x + 10, top + 3, c.leverKnob(), 0.5, 0.4);
        MachineArt.textCentred(g, font, label, x + 7, y + 30, c.leverLabel());
    }

    /* A disc coloured, point by point, by {@code colour}. */
    private static void disc(final GuiGraphics g, final int cx, final int cy, final int r, final IDiscColour colour) {
        for (int y = -r - 1; y < r + 2; y++) {
            for (int x = -r - 1; x < r + 2; x++) {
                final double d = Math.hypot(x, y);
                if (d <= r + 0.4) {
                    MachineArt.dot(g, cx + x, cy + y, colour.at(x, y, d));
                }
            }
        }
    }

    private static ResourceLocation faceOf(final String screen) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/integration/" + screen + ".png");
    }

    /** A number on a dial, and where on its scale it stands. */
    record Mark(double at, String text) {
    }

    /* What colour a disc is at a point, from its middle, and how far from it. */
    @FunctionalInterface
    private interface IDiscColour {
        int at(int x, int y, double d);
    }

    /** The instruments' colours. */
    record Instruments(int cream, int ink, int needle, int needleShadow, int hubDark, int hubLight, int shine,
                       int cogBody, int cogHub, int shaftLit, int shaftBody, int shaftShade, int shaftGroove,
                       int shaftEdge, int brass, int knobSkirt, int knobBody, int knobLine, int wheelEdge, int button,
                       int softShadow, int redBand) {
    }

    /** The scope's colours: its phosphor, the phosphor dimmed, and the dark glass. */
    record Scope(int phosphor, int dim, int ground) {
    }

    /** The station's colours. */
    record Station(int flap, int flapSplit, int flapInk, int flapWhite, int plank, int plankDark, int brass,
                   int brassHi, int brassLo, int card, int cardDone, int cardEdge, int cardIcon, int cardInkDone,
                   int flagPole, int flag, int sand, int loco, int locoWindow, int locoCab, int load, int tank,
                   int tankLine, int tankStripe, int wheelDark, int wheelLight, int coupler, int leverPost,
                   int leverKnob, int leverLabel, int button) {
    }
}
