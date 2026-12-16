/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.assembly;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.NotebookColours;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Chip;
import dev.jstech.computers.gui.layout.AssemblyGeometry.ChipKind;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.NotebookSeats;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A notebook's underside with its bottom cover off, as its assembly screen draws it
 * (computers/docs/design/computers.md): its shell with its four screws, the board where the cover came off with the
 * traces from the processor out to its parts, the fan at the back with its fins and the copper heat pipe to the
 * processor, what is soldered lying on the board, the battery's bay along the front, and the caddy round each 2.5-inch
 * drive's seat.
 */
@PaletteHolder
public final class NotebookUnderside {

    /* The board's green, the copper of the heat pipe, a chip's body, edge and die, the metal, and the shades' ends. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "notebook/underside",
            new Colours(0xFF266E3E, 0xFFBE703C, 0xFF18181A, 0xFF38383C, 0xFF8C8F98, 0xFF7A7F87, 0xFF000000,
                    0xFFFFFFFF));
    /* The shell's inset in the case, the board's in the shell, the battery's bay and its gap above. */
    private static final int SHELL_INSET = 4;
    private static final int BOARD_INSET = 4;
    private static final int BAY = 26;
    private static final int BAY_GAP = 2;
    /* The fan: its middle, its radius, its fins' count, their pitch and half-height. */
    private static final int FAN_X = 32;
    private static final int FAN_Y = 52;
    private static final int FAN_R = 9;
    private static final int FINS = 5;
    private static final int FIN_PITCH = 2;
    private static final int FIN_HALF = 7;
    /* Where the traces gather, at the processor's foot, and where they meet a seat: its middle. */
    private static final int TRACE_X = 66;
    private static final int TRACE_Y = 62;
    private static final int SEAT_HALF = 8;
    /* Where the heat pipe comes down onto the processor, and the processor's top. */
    private static final int PIPE_X = 56;
    private static final int PROCESSOR_TOP = 44;
    /* A caddy's frame round its drive's seat, and its rail along the top. */
    private static final int CADDY_LEFT = 4;
    private static final int CADDY_TOP = 6;
    private static final int CADDY_RIGHT = 20;
    private static final int CADDY_BOTTOM = 26;
    /* How much of the board's own green the traces and its frame lighten by, and the shell's shades. */
    private static final double TRACE_LIGHT = 0.18;
    private static final double FRAME_LIGHT = 0.12;
    private static final double SHELL_EDGE = 0.4;
    private static final double BAY_SHADE = 0.35;
    private static final double CASE_TINT = 0.35;

    private NotebookUnderside() {
    }

    /** Draws {@code geometry}'s notebook underside, its window's top left at ({@code left}, {@code top}). */
    public static void draw(final GuiGraphics g, final int left, final int top, final AssemblyGeometry geometry) {
        final NotebookSeats seats = Objects.requireNonNull(geometry.notebook(), "a notebook's underside");
        final Box box = geometry.caseBox();
        final int x0 = left + box.x();
        final int y0 = top + box.y();
        final int x1 = x0 + box.w();
        final int y1 = y0 + box.h();
        final int caseColour = MachineArt.mix(JsTechTheme.screen(), colours().metal(), CASE_TINT);
        g.fill(x0, y0, x1, y1, caseColour);
        AssemblyPainter.frame(g, x0, y0, x1, y1, MachineArt.mix(JsTechTheme.line(), colours().metal(), 0.5));
        // The shell, its four screws at its corners.
        final int shell = NotebookColours.of(seats.notebook()).lid();
        final int bx0 = x0 + SHELL_INSET;
        final int by0 = y0 + SHELL_INSET;
        final int bx1 = x1 - SHELL_INSET;
        final int by1 = y1 - SHELL_INSET;
        g.fill(bx0, by0, bx1, by1, shell);
        AssemblyPainter.frame(g, bx0, by0, bx1, by1, MachineArt.mix(shell, colours().black(), SHELL_EDGE));
        for (final int[] screw : new int[][] {{bx0, by0}, {bx1 - 1, by0}, {bx0, by1 - 1}, {bx1 - 1, by1 - 1}}) {
            g.fill(screw[0], screw[1], screw[0] + 1, screw[1] + 1, caseColour);
        }
        // The board where the cover came off, and the battery's bay along the front edge.
        final int bayTop = by1 - BAY;
        g.fill(bx0 + BOARD_INSET, by0 + BOARD_INSET, bx1 - BOARD_INSET, bayTop - BAY_GAP, colours().board());
        AssemblyPainter.frame(g, bx0 + BOARD_INSET, by0 + BOARD_INSET, bx1 - BOARD_INSET, bayTop - BAY_GAP,
                MachineArt.mix(colours().board(), colours().white(), FRAME_LIGHT));
        g.fill(bx0 + BOARD_INSET, bayTop, bx1 - BOARD_INSET, by1 - BOARD_INSET, MachineArt.mix(shell, colours().black(),
                BAY_SHADE));
        // The traces from the processor's foot out to each seat on the board.
        final int trace = MachineArt.mix(colours().board(), colours().white(), TRACE_LIGHT);
        for (final Seat seat : geometry.seats()) {
            if (seat.kind() == SeatKind.BATTERY) {
                continue;
            }
            final int sx = left + seat.x() + SEAT_HALF;
            final int sy = top + seat.y() + SEAT_HALF;
            final int tx = left + TRACE_X;
            final int ty = top + TRACE_Y;
            g.fill(Math.min(sx, tx), ty, Math.max(sx, tx) + 1, ty + 1, trace);
            g.fill(sx, Math.min(sy, ty), sx + 1, Math.max(sy, ty) + 1, trace);
        }
        drawCooling(g, left, top, bx0);
        for (final Chip chip : geometry.notebookChips()) {
            drawChip(g, left, top, chip);
        }
        // The caddy round each 2.5-inch drive's seat.
        final int caddy = MachineArt.mix(colours().metal(), JsTechTheme.text(), 0.2);
        for (int i = 0; i < seats.drives().size(); i++) {
            if (seats.drives().get(i) != NotebookSeats.Drive.CADDY) {
                continue;
            }
            for (final Seat seat : geometry.seats(SeatKind.DISK)) {
                if (seat.index() == i) {
                    final int dx = left + seat.x();
                    final int dy = top + seat.y();
                    AssemblyPainter.frame(g, dx - CADDY_LEFT, dy - CADDY_TOP, dx + CADDY_RIGHT, dy + CADDY_BOTTOM,
                            caddy);
                    g.fill(dx - CADDY_LEFT + 1, dy - CADDY_TOP + 1, dx + CADDY_RIGHT - 1, dy - CADDY_TOP + 3,
                            MachineArt.mix(colours().metal(), JsTechTheme.text(), 0.1));
                }
            }
        }
    }

    /* The fan at the back, its fins at the vent beside it, and the copper heat pipe from it to the processor. */
    private static void drawCooling(final GuiGraphics g, final int left, final int top, final int shellLeft) {
        final int cx = left + FAN_X;
        final int cy = top + FAN_Y;
        final int housing = MachineArt.mix(colours().metal(), colours().black(), 0.45);
        for (int dy = -FAN_R; dy <= FAN_R; dy++) {
            final int w = (int) Math.round(Math.sqrt(FAN_R * FAN_R - dy * dy));
            g.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, housing);
        }
        final int blade = MachineArt.mix(colours().metal(), colours().black(), 0.2);
        for (int k = -FAN_R + 2; k <= FAN_R - 2; k++) {
            g.fill(cx + k, cy + k / 2, cx + k + 1, cy + k / 2 + 1, blade);
            g.fill(cx - k / 2, cy + k, cx - k / 2 + 1, cy + k + 1, blade);
        }
        g.fill(cx - 2, cy - 2, cx + 3, cy + 3, MachineArt.mix(colours().metal(), colours().white(), 0.15));
        final int fin = MachineArt.mix(colours().metal(), JsTechTheme.text(), 0.15);
        for (int k = 0; k < FINS; k++) {
            final int fx = shellLeft + 5 + k * FIN_PITCH;
            g.fill(fx, cy - FIN_HALF, fx + 1, cy + FIN_HALF + 1, fin);
        }
        final int cpuX = left + PIPE_X;
        final int cpuY = top + PROCESSOR_TOP;
        g.fill(cx + 8, cy - 1, cpuX + 2, cy + 2, colours().copper());
        g.fill(cpuX, cy - 1, cpuX + 3, cpuY + 2, colours().copper());
    }

    /*
     * A chip soldered to the board: its body and edge, and the processor's and the graphics' bare die in the middle;
     * the memory's and the storage's chips side by side along their row.
     */
    private static void drawChip(final GuiGraphics g, final int left, final int top, final Chip chip) {
        final Box b = chip.box();
        final boolean die = chip.kind() == ChipKind.PROCESSOR || chip.kind() == ChipKind.GRAPHICS;
        if (die) {
            body(g, left + b.x(), top + b.y(), b.w(), b.h());
            g.fill(left + b.x() + 3, top + b.y() + 3, left + b.x() + b.w() - 3, top + b.y() + b.h() - 3,
                    colours().die());
            return;
        }
        // Each chip of a row a little apart: the memory's four, eight wide; the storage's two, ten wide.
        final int width = chip.kind() == ChipKind.MEMORY ? 8 : 10;
        for (int x = b.x(); x + width <= b.x() + b.w(); x += width + 2) {
            body(g, left + x, top + b.y(), width, b.h());
        }
    }

    private static void body(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.fill(x, y, x + w, y + h, colours().chip());
        AssemblyPainter.frame(g, x, y, x + w, y + h, colours().chipEdge());
    }

    private static Colours colours() {
        return COLOURS.get();
    }

    /**
     * The underside's colours: the shell's is each notebook's own.
     *
     * @param board    the board's green, which its traces and frame lighten
     * @param copper   the heat pipe
     * @param chip     a soldered chip's body
     * @param chipEdge its edge
     * @param die      the processor's and the graphics' bare die
     * @param metal    the case, the fan, its fins and the caddies, shaded from it
     * @param black    what the shades darken toward
     * @param white    what the lights lighten toward
     */
    private record Colours(int board, int copper, int chip, int chipEdge, int die, int metal, int black, int white) {
    }
}
