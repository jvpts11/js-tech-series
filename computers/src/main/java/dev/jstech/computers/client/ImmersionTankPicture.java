/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.ImmersionTankLayout;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The immersion tank's moving picture on its screen (computers/docs/design/servers-and-racks.md): the tub with its
 * servers standing in it edge-on, their heat sinks glowing with their load, the fluid warmer at the top than at the
 * bottom with light moving over it, the cold water coming in at the foot and the warm leaving at the top, the level in
 * its gauge; the oil rising slowly over the hot chips, or the two-phase fluid boiling off them, its vapour under the
 * coil and its drops falling back.
 */
@PaletteHolder
final class ImmersionTankPicture {

    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "screen/immersion_tank",
            new Colours(0xFF7C8590, 0xFF080C12, 0xFF468CE6, 0xFFEB7D3C, 0xFFBE703C, 0xFFE2965C, 0x6EAF8237,
                    0x96F0C46E, 0x6E4696D7, 0x9696D7F5, 0xAAFF783C, 0xFF1A2C22, 0xFF2E4638, 0xFFD6B25C, 0xFF969CA6,
                    0xFF6E747E, 0xFF783C1E, 0xFFFF963C, 0xFF34784A, 0x22FFFFFF, 0xE6EBF8FF, 0xC8BEE6FF, 0x96FFECBE,
                    0xFFFFFFFF, 0xFF000000));
    /* How opaque the fluid stands in the level's gauge, out of 255. */
    private static final int GAUGE_ALPHA = 230;
    private static final int BLADE_W = 12;
    private static final int PIPE_DASH = 8;
    private static final int STREAKS = 5;
    private static final int DRIPS = 7;

    private ImmersionTankPicture() {
    }

    /**
     * Draws the tub at its place on the screen whose top left is ({@code left}, {@code top}), as {@code scene} has it.
     */
    static void draw(final GuiGraphics g, final int left, final int top, final Scene scene) {
        final Colours c = COLOURS.get();
        final int tx0 = left + ImmersionTankLayout.TUB_X0;
        final int ty0 = top + ImmersionTankLayout.TUB_Y0;
        final int tx1 = left + ImmersionTankLayout.TUB_X1;
        final int ty1 = top + ImmersionTankLayout.TUB_Y1;
        // The tub: steel walls with their rivets, dark inside, the lid's rail the servers hang from.
        g.fill(tx0 - 2, ty0 - 2, tx1 + 2, ty1 + 2, c.steel());
        g.fill(tx0, ty0, tx1, ty1, c.inside());
        for (int rx = tx0 + 4; rx < tx1 - 2; rx += 12) {
            g.fill(rx, ty1 + 1, rx + 1, ty1 + 2, mix(c.steel(), c.highlight(), 0.3));
        }
        g.fill(tx0 - 2, ty0 - 4, tx1 + 2, ty0, mix(c.steel(), c.shadow(), 0.2));
        final int surface = ty1 - 2 - (int) ((ty1 - ty0 - 4) * scene.level());
        final List<int[]> chips = new ArrayList<>();
        for (final Blade blade : scene.blades()) {
            final int sx = left + ImmersionTankLayout.SEAT_X - 1 + blade.seat() * ImmersionTankLayout.SEAT_PITCH + 2;
            final int width = BLADE_W + (blade.seats() - 1) * ImmersionTankLayout.SEAT_PITCH;
            chips.addAll(blade(g, c, sx, width, ty0 + 1, ty1 - 3, blade, scene.phase()));
        }
        final boolean twoPhase = scene.kind() == ImmersionFluids.Kind.TWO_PHASE;
        if (scene.kind() != null) {
            fluid(g, c, tx0, tx1, ty1, surface, twoPhase, scene);
        }
        // Where the water comes in, cold, and goes out warm, moving while it flows; the level in its gauge.
        final int x0 = left + ImmersionTankLayout.PICTURE_X;
        final int x1 = x0 + ImmersionTankLayout.PICTURE_W;
        pipe(g, c, x0 + 1, tx0, ty1 - 6, c.coldPipe(), scene.flowing() ? scene.phase() : 0);
        pipe(g, c, tx1, x1 - 1, ty0 + 8, c.warmPipe(), scene.flowing() ? scene.phase() : 0);
        gauge(g, c, left + ImmersionTankLayout.GAUGE_X, ty0, ty1, scene, twoPhase);
        if (scene.kind() == null) {
            return;
        }
        if (twoPhase) {
            boiling(g, c, tx0, ty0, tx1, surface, chips, scene.phase());
        } else {
            for (int j = 0; j < chips.size(); j++) {
                final int[] chip = chips.get(j);
                for (int k = 0; k < 3; k++) {
                    final double t = (scene.phase() + k / 3.0 + j * 0.21) % 1.0;
                    final int py = chip[1] - (int) (t * (chip[1] - surface - 2));
                    dot(g, chip[0] + (k - 1) * 2, py, c.convection());
                }
            }
        }
    }

    /* A server standing in the tub edge-on, one seat or two thick: its board, its heat sinks, its memory. */
    private static List<int[]> blade(final GuiGraphics g, final Colours c, final int sx, final int width,
                                     final int top, final int bottom, final Blade blade, final double phase) {
        g.fill(sx, top, sx + width, bottom, c.board());
        frame(g, sx, top, sx + width, bottom, c.boardEdge());
        g.fill(sx + 2, top, sx + width - 2, top + 2, c.connector());
        final List<int[]> chips = new ArrayList<>();
        for (int column = 0; column < blade.seats(); column++) {
            final int cx = sx + column * ImmersionTankLayout.SEAT_PITCH;
            for (int j = 0; j < 2; j++) {
                final int cy = top + 14 + j * 20;
                final double pulse = 0.5 + 0.5 * Math.sin(2 * Math.PI * (phase + 0.17 * blade.seat() + 0.31 * j));
                final int glow = mix(c.chipCold(), c.chipHot(), Math.min(1.0, blade.load() * (0.75 + 0.25 * pulse)));
                g.fill(cx + 2, cy - 1, cx + 10, cy + 9, c.heatsink());
                for (int fy = cy; fy < cy + 8; fy += 2) {
                    g.fill(cx + 2, fy, cx + 10, fy + 1, c.fin());
                }
                g.fill(cx + 4, cy + 3, cx + 8, cy + 5, glow);
                if (blade.load() > 0) {
                    chips.add(new int[] {cx + 6, cy});
                }
            }
            for (int my = top + 50; my < bottom - 4; my += 4) {
                g.fill(cx + 2, my, cx + 10, my + 1, c.memory());
            }
        }
        return chips;
    }

    /* The fluid: warmer at the top than at the bottom, the servers seen through it; light moving on it. */
    private static void fluid(final GuiGraphics g, final Colours c, final int tx0, final int tx1, final int ty1,
                              final int surface, final boolean twoPhase, final Scene scene) {
        final int low = twoPhase ? c.twoPhaseLow() : c.oilLow();
        final int high = mix(twoPhase ? c.twoPhaseHigh() : c.oilHigh(), c.hotTint(), scene.hot());
        for (int y = surface; y < ty1; y++) {
            g.fill(tx0 + 1, y, tx1 - 1, y + 1, mix(high, low, (y - surface) / (double) Math.max(1, ty1 - surface)));
        }
        g.fill(tx0 + 1, surface, tx1 - 1, surface + 1, mix(high, c.highlight(), 0.6));
        for (int k = 0; k < STREAKS; k++) {
            final int cx = tx0 + (int) (((k / (double) STREAKS + scene.phase()) % 1.0) * (tx1 - tx0));
            for (int d = 0; d < 18; d++) {
                final int yy = surface + 3 + d * 3;
                final int xx = cx + d / 2;
                if (tx0 < xx && xx < tx1 - 1 && yy < ty1 - 1) {
                    dot(g, xx, yy, c.light());
                }
            }
        }
    }

    /* The two-phase fluid: the coil under the lid, its drops falling back, bubbles rising off the hot chips. */
    private static void boiling(final GuiGraphics g, final Colours c, final int tx0, final int ty0, final int tx1,
                                final int surface, final List<int[]> chips, final double phase) {
        for (int k = 0; k < 3; k++) {
            final int cy = ty0 + 3 + k * 3;
            g.fill(tx0 + 3, cy, tx1 - 3, cy + 1, c.copper());
            dot(g, tx0 + 3 + ((k + 1) % 2) * (tx1 - tx0 - 7), cy + 1, c.copperLight());
        }
        for (int k = 0; k < DRIPS; k++) {
            final double t = (phase + k / (double) DRIPS) % 1.0;
            final int dx = tx0 + 8 + k * (tx1 - tx0 - 16) / (DRIPS - 1);
            final int dy = ty0 + 11 + (int) (t * (surface - ty0 - 11));
            g.fill(dx, dy, dx + 1, dy + 2, c.drip());
        }
        for (int j = 0; j < chips.size(); j++) {
            final int[] chip = chips.get(j);
            for (int k = 0; k < 4; k++) {
                final double t = (phase + k / 4.0 + j * 0.13) % 1.0;
                final int by = chip[1] - (int) (t * (chip[1] - surface));
                final int bx = chip[0] + ((j + k) % 2);
                final int size = t < 0.5 ? 1 : 2;
                g.fill(bx, by, bx + size, by + size, c.bubble());
            }
        }
    }

    /* A pipe three pixels thick, the water in it shown moving by its lighter dashes. */
    private static void pipe(final GuiGraphics g, final Colours c, final int x0, final int x1, final int y,
                             final int colour, final double phase) {
        g.fill(x0, y - 1, x1, y + 2, mix(colour, c.shadow(), 0.35));
        g.fill(x0, y, x1, y + 1, colour);
        final int shift = (int) (phase * PIPE_DASH);
        for (int x = x0 - PIPE_DASH; x < x1; x += PIPE_DASH) {
            final int dx = x + shift % PIPE_DASH;
            if (x0 <= dx && dx < x1 - 2) {
                g.fill(dx, y, dx + 3, y + 1, mix(colour, c.highlight(), 0.45));
            }
        }
    }

    /* The level's gauge on the tub's side, its marks every six pixels. */
    private static void gauge(final GuiGraphics g, final Colours c, final int gx, final int ty0, final int ty1,
                              final Scene scene, final boolean twoPhase) {
        final int top = ty0 + 14;
        g.fill(gx - 1, top - 1, gx + ImmersionTankLayout.GAUGE_W + 1, ty1 + 1, c.steel());
        g.fill(gx, top, gx + ImmersionTankLayout.GAUGE_W, ty1, c.inside());
        if (scene.kind() != null) {
            final int filled = ty1 - (int) ((ty1 - top) * scene.level());
            final int high = twoPhase ? c.twoPhaseHigh() : c.oilHigh();
            g.fill(gx, filled, gx + ImmersionTankLayout.GAUGE_W, ty1, AssemblyPainter.withAlpha(high, GAUGE_ALPHA));
        }
        for (int t = top + 2; t < ty1; t += 6) {
            dot(g, gx + ImmersionTankLayout.GAUGE_W, t, c.steel());
        }
    }

    private static void dot(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x, y, x + 1, y + 1, colour);
    }

    private static void frame(final GuiGraphics g, final int x0, final int y0, final int x1, final int y1,
                              final int colour) {
        g.fill(x0, y0, x1, y0 + 1, colour);
        g.fill(x0, y1 - 1, x1, y1, colour);
        g.fill(x0, y0, x0 + 1, y1, colour);
        g.fill(x1 - 1, y0, x1, y1, colour);
    }

    /* Two colours mixed, alpha with them: {@code t} of the way from {@code a} to {@code b}. */
    private static int mix(final int a, final int b, final double t) {
        final double s = Math.clamp(t, 0.0, 1.0);
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            final int ca = (a >>> shift) & 255;
            final int cb = (b >>> shift) & 255;
            out |= ((int) Math.round(ca + (cb - ca) * s) & 255) << shift;
        }
        return out;
    }

    /**
     * What the picture shows: the fluid held (none while empty), how full, the phase of its loops from 0 to 1, how
     * hot its fluid is from 0 (cool) to 1, whether the water is moving, and the servers standing in it.
     */
    record Scene(@Nullable ImmersionFluids.Kind kind, double level, double phase, double hot, boolean flowing,
                 List<Blade> blades) {
    }

    /** A server standing in the tub: its first seat, how many seats it fills, and its load from 0 (off) to 1. */
    record Blade(int seat, int seats, double load) {
    }

    /** The picture's colours, as its palette file has them. */
    record Colours(int steel, int inside, int coldPipe, int warmPipe, int copper, int copperLight, int oilLow,
                   int oilHigh, int twoPhaseLow, int twoPhaseHigh, int hotTint, int board, int boardEdge,
                   int connector, int heatsink, int fin, int chipCold, int chipHot, int memory, int light,
                   int bubble, int drip, int convection, int highlight, int shadow) {
    }
}
