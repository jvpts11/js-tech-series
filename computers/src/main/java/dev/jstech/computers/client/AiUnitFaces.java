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
import dev.jstech.computers.gui.layout.ServerRackLayout;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The faceplates of an AI Rack's units on the rack's screen (computers/docs/design/ai.md), drawn as the screen draws
 * every unit and wearing the marks of each unit's face in the world at the screen's scale: the AI Server's metal foam
 * over the sleds of its eight cards, each lit while a card is seated, its tray handles and its cold and warm
 * couplings; the switches' rows of ports, lit green on the GPU Interconnect Switch and blue on the High Compute
 * Switch; the Power Shelf's supplies and its busbar; the rack CDU's reservoir, its readout and its couplings; the
 * Cerebrum CS-3's coolant pipes, name strip and the window over its wafer.
 *
 * <p>Positions are the screen's own, from its left edge {@code x} and the unit's top {@code y}.
 */
@PaletteHolder
final class AiUnitFaces {

    /** The AI Server's card sleds: how many, their pitch and their width; then where its couplings stand. */
    private static final int SLEDS = 8;
    private static final int SLED_PITCH = 4;
    private static final int SLED_W = 3;
    private static final int COLD_X = 136;
    private static final int WARM_X = 148;
    private static final int PORTS = 12;
    private static final int PORT_PITCH = 11;
    private static final int SUPPLIES = 4;
    private static final int SUPPLY_PITCH = 21;
    private static final int BUSBAR_X = 132;
    /**
     * The faces' colours: the Standard's and Advanced's gold foam and the Exa's silver, the handles, the cold and warm
     * couplings, a supply's body and edge, the busbar, the two switches' lamps, a port's mouth and rim, an unlit lamp,
     * and the CDU's water.
     */
    private static final Palette<Face> FACE = Palettes.declare(JsComputers.MODID, "screen/rack_ai_units",
            new Face(0xFFD8B04A, 0xFFA8842C, 0xFFB9BDC4, 0xFF7D828A, 0xFF5D6269, 0xFF4A8CE8, 0xFFE07A3A, 0xFFA7ABB2,
                    0xFF6D7178, 0xFFC87A3A, 0xFF8CD03A, 0xFF3A8EEA, 0xFF0C0E12, 0xFF393B41, 0xFF26303C, 0xFF4A8CE8));
    /**
     * The CS-3's face, as its face in the world: the black of its strip and window, the wafer between its dies, the
     * dies at the wafer's edge and at its middle, the coolant's return and supply, their couplings' metal, and the
     * strip's amber and green lamps.
     */
    private static final Palette<Wafer> WAFER = Palettes.declare(JsComputers.MODID, "screen/rack_cs3",
            new Wafer(0xFF101216, 0xFF2C3440, 0xFF4678C8, 0xFFBED6F2, 0xFFD03A2A, 0xFF2A62D0, 0xFF9AA0A8, 0xFFE8A33A,
                    0xFF4AD06A));
    /* The CS-3's three bays: where its window and strip begin after its two pipes, and its dies' pitch. */
    private static final int CS3_GLASS_DX = 14;
    private static final int CS3_DIE = 4;

    private AiUnitFaces() {
    }

    /**
     * An AI Server's face, in its second row ({@code y} its top) from {@code fromX}, after whatever drive bays the row
     * cables: the sleds of its eight cards, {@code cards} of them seated and lit while {@code on}, then its tray's
     * metal foam, silver on the Exa, whose tray also shows its cold and warm couplings.
     */
    static void server(final GuiGraphics g, final int x, final int y, final int fromX, final int cards,
                       final boolean on, final boolean exa) {
        final Face c = FACE.get();
        for (int i = 0; i < SLEDS; i++) {
            final int sx = fromX + i * SLED_PITCH;
            g.fill(sx, y + 2, sx + SLED_W, y + 14, c.port);
            final int lamp = i < cards ? (on ? JsTechTheme.accent() : AssemblyPainter.mix(JsTechTheme.accent(),
                    JsTechTheme.screen(), 0.6f)) : c.idle;
            g.fill(sx, y + 11, sx + SLED_W, y + 13, lamp);
        }
        final int foamLeft = fromX + SLEDS * SLED_PITCH + 2;
        final int foamRight = x + (exa ? COLD_X - 3 : ServerRackLayout.PWR_X - 3);
        final int light = exa ? c.exaFoamLight : c.foamLight;
        final int dark = exa ? c.exaFoamDark : c.foamDark;
        for (int fy = y + 2; fy < y + 14; fy++) {
            for (int fx = foamLeft; fx < foamRight; fx++) {
                g.fill(fx, fy, fx + 1, fy + 1, ((fx * 7 + fy * 13 + (fx / 3) * (fy / 2)) % 3 == 0) ? dark : light);
            }
        }
        if (exa) {
            coupling(g, x + COLD_X, y + 4, c.cold, c.port);
            coupling(g, x + WARM_X, y + 4, c.warm, c.port);
        }
    }

    /** A switch's 1U face: its row of ports, lit green for GPU links ({@code gpuLinks}) or blue, while {@code lit}. */
    static void ports(final GuiGraphics g, final int x, final int y, final boolean gpuLinks, final boolean lit) {
        final Face c = FACE.get();
        final int on = gpuLinks ? c.gpuLamp : c.hcLamp;
        for (int i = 0; i < PORTS; i++) {
            final int px = x + ServerRackLayout.FRONT_X + i * PORT_PITCH;
            g.fill(px, y + 7, px + 8, y + 13, c.port);
            AssemblyPainter.frame(g, px, y + 7, px + 8, y + 13, c.rim);
            g.fill(px + 3, y + 3, px + 5, y + 5, lit && i % 5 != 4 ? on : c.idle);
        }
    }

    /** The Power Shelf's 1U face: its supplies, each lamp lit while it carries the rack, and its busbar. */
    static void powerShelf(final GuiGraphics g, final int x, final int y, final boolean on) {
        final Face c = FACE.get();
        for (int i = 0; i < SUPPLIES; i++) {
            final int px = x + ServerRackLayout.FRONT_X + i * SUPPLY_PITCH;
            g.fill(px, y + 2, px + 19, y + 15, c.supply);
            AssemblyPainter.frame(g, px, y + 2, px + 19, y + 15, c.supplyEdge);
            g.fill(px + 2, y + 4, px + 4, y + 6, on ? JsTechTheme.green() : c.idle);
            g.fill(px + 3, y + 11, px + 16, y + 13, c.supplyEdge);
        }
        g.fill(x + BUSBAR_X, y + 2, x + BUSBAR_X + 3, y + 15, c.busbar);
    }

    /** The rack CDU's 2U face: its reservoir filled to {@code levelPermille}, its readout and its couplings. */
    static void rackCdu(final GuiGraphics g, final int x, final int y, final int levelPermille, final boolean on) {
        final Face c = FACE.get();
        final int rx = x + ServerRackLayout.FRONT_X;
        g.fill(rx, y + 3, rx + 10, y + 32, c.port);
        AssemblyPainter.frame(g, rx, y + 3, rx + 10, y + 32, c.rim);
        final int level = Math.max(0, Math.min(1_000, levelPermille)) * 27 / 1_000;
        g.fill(rx + 1, y + 31 - level, rx + 9, y + 31, c.water);
        g.fill(rx + 16, y + 3, rx + 44, y + 10, c.port);
        for (int i = 0; i < 3; i++) {
            g.fill(rx + 18 + i * 8, y + 5, rx + 23 + i * 8, y + 8, on ? JsTechTheme.accent() : c.idle);
        }
        coupling(g, rx + 24, y + 18, c.cold, c.port);
        coupling(g, rx + 38, y + 18, c.warm, c.port);
    }

    /**
     * The Cerebrum CS-3's 3U face ({@code y} its top): the coolant's return and supply down the left, each with a
     * coupling at its ends, the name strip with its lamps (the amber lit while {@code powered}, the greens while
     * {@code cooled}), and the window over the whole wafer, its dies lit brighter towards the middle.
     */
    static void cs3(final GuiGraphics g, final int x, final int y, final boolean powered, final boolean cooled) {
        final Wafer c = WAFER.get();
        final int rx = x + ServerRackLayout.FRONT_X;
        final int bottom = y + 3 * ServerRackLayout.ROW_PITCH - 2;
        g.fill(rx, y + 5, rx + 3, bottom - 3, c.returnPipe);
        g.fill(rx + 5, y + 5, rx + 8, bottom - 3, c.supplyPipe);
        for (final int px : new int[] {rx - 1, rx + 4}) {
            g.fill(px, y + 2, px + 5, y + 5, c.metal);
            g.fill(px, bottom - 3, px + 5, bottom, c.metal);
        }
        final int left = rx + CS3_GLASS_DX;
        final int right = x + ServerRackLayout.RAIL_R - 6;
        g.fill(left, y + 2, right, y + 9, c.black);
        final int[] lamps = {powered ? c.amber : c.wafer, cooled ? c.green : c.wafer, cooled ? c.green : c.wafer};
        for (int i = 0; i < lamps.length; i++) {
            final int lx = right - 16 + i * 5;
            g.fill(lx, y + 4, lx + 3, y + 7, lamps[i]);
        }
        final int top = y + 11;
        g.fill(left, top, right, bottom, c.black);
        // The wafer: an ellipse of dies across the window, a scribe line between each, the notch at the bottom.
        final double cx = (left + right) / 2.0;
        final double cy = (top + bottom) / 2.0;
        final double rw = (right - left) / 2.0 - 2.0;
        final double rh = (bottom - top) / 2.0 - 1.0;
        for (int py = top + 1; py < bottom - 1; py++) {
            final double dy = (py + 0.5 - cy) / rh;
            if (Math.abs(dy) < 1.0) {
                final int half = (int) Math.round(rw * Math.sqrt(1.0 - dy * dy));
                g.fill((int) cx - half, py, (int) cx + half, py + 1, c.wafer);
            }
        }
        for (int dy = top + 1; dy + CS3_DIE <= bottom; dy += CS3_DIE) {
            for (int dx = left + 1; dx + CS3_DIE <= right; dx += CS3_DIE) {
                final double t = Math.hypot((dx + CS3_DIE / 2.0 - cx) / rw, (dy + CS3_DIE / 2.0 - cy) / rh);
                if (t < 0.85) {
                    g.fill(dx, dy, dx + CS3_DIE - 1, dy + CS3_DIE - 1,
                            AssemblyPainter.mix(c.dieMiddle, c.dieEdge, (float) t));
                }
            }
        }
        g.fill((int) cx - 1, bottom - 3, (int) cx + 2, bottom - 1, c.black);
    }

    /* A quick coupling: a ring of {@code ring} round its dark mouth, its corners cut. */
    private static void coupling(final GuiGraphics g, final int x, final int y, final int ring, final int mouth) {
        g.fill(x + 1, y, x + 7, y + 8, ring);
        g.fill(x, y + 1, x + 8, y + 7, ring);
        g.fill(x + 2, y + 2, x + 6, y + 6, mouth);
    }

    /* The colours of the AI units' faces. */
    private record Face(int foamLight, int foamDark, int exaFoamLight, int exaFoamDark, int handle, int cold, int warm,
                        int supply, int supplyEdge, int busbar, int gpuLamp, int hcLamp, int port, int rim, int idle,
                        int water) {
    }

    /* The colours of the CS-3's face. */
    private record Wafer(int black, int wafer, int dieEdge, int dieMiddle, int returnPipe, int supplyPipe, int metal,
                         int amber, int green) {
    }
}
