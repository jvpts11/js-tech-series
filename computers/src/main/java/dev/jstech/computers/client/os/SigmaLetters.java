/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TermText;
import dev.jstech.computers.client.term.TextScreenPainter;
import dev.jstech.computers.gui.layout.UiLayout;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.gui.TextScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The letters of a program's widgets: the desktop's own, or a terminal's for a widget that asks for letters all as
 * wide as each other, and the sheets of letters a program draws on.
 */
final class SigmaLetters {

    /** Each sheet of letters laid out on a text screen, kept until what it says changes. */
    private final Map<Long, Sheet> sheets = new HashMap<>();

    SigmaLetters() {
    }

    /** How wide a text comes out. */
    static int width(final Font font, final boolean monospaced, final String text) {
        return monospaced ? TermText.width(TermFace.SMALL, text) : font.width(text);
    }

    /** Writes a line of a widget. */
    static void draw(final GuiGraphics g, final Font font, final boolean monospaced, final String text, final int x,
                     final int y, final int colour) {
        if (monospaced) {
            TermText.draw(TermFace.SMALL, g, font, text, x, y, colour, 0);
        } else {
            Draw.text(g, font, text, x, y, colour);
        }
    }

    /** As much of a line as fits in that room. */
    static String fitting(final Font font, final boolean monospaced, final String text, final int room) {
        return monospaced ? TermText.first(TermFace.SMALL, text, Math.max(0, room))
                : font.plainSubstrByWidth(text, Math.max(0, room));
    }

    /**
     * A text laid out in lines of letters as wide as each other, cut where the room ends: a drawing made of letters
     * keeps each of them in its column, which breaking at the spaces between words would not.
     */
    static List<String> lines(final String text, final int room) {
        final int most = Math.max(1, room / TermFace.SMALL.width());
        final List<String> lines = new ArrayList<>();
        for (final String line : text.split("\n", -1)) {
            int from = 0;
            do {
                final int to = Math.min(line.length(), from + most);
                lines.add(line.substring(from, to));
                from = to;
            } while (from < line.length());
        }
        return lines;
    }

    /** Draws a sheet of letters at the top left of its place, one cell to each letter. */
    void sheet(final GuiGraphics g, final Font font, final OsSkin skin, final UiWindowPayload.Widget widget,
               final UiLayout.Rect rect) {
        skin.panel(g, rect.x(), rect.y(), rect.w(), rect.h());
        final Sheet had = this.sheets.get(widget.id());
        final Sheet sheet = had != null && had.of() == widget ? had : new Sheet(widget, screenOf(widget));
        this.sheets.put(widget.id(), sheet);
        TextScreenPainter.paint(g, font, TermFace.SMALL, sheet.screen(), rect.x() + 1, rect.y() + 1,
                TermFace.SMALL.height());
    }

    /* The sheet as a text screen of its own size. */
    private static TextScreen screenOf(final UiWindowPayload.Widget widget) {
        final int rows = Math.max(1, Math.min(widget.rows().size(), widget.details().size()));
        final int columns = Math.max(1, widget.row(0).length());
        final TextScreen screen = new TextScreen(columns, rows, TextScreen.WHITE, TextScreen.BLACK);
        onto(screen, widget, 0, 0, columns, rows);
        return screen;
    }

    /**
     * Puts a sheet of letters on a text screen from the cell at ({@code left}, {@code top}), as much of it as those
     * columns and rows hold, each run of letters of one colour on another put at once.
     */
    static void onto(final TextScreen screen, final UiWindowPayload.Widget widget, final int left, final int top,
                     final int columns, final int rows) {
        for (int row = 0; row < Math.min(rows, Math.min(widget.rows().size(), widget.details().size())); row++) {
            final String letters = widget.rows().get(row);
            final String colours = widget.details().get(row);
            final int end = Math.min(columns, Math.min(letters.length(), colours.length()));
            int start = 0;
            while (start < end) {
                final char colour = colours.charAt(start);
                int next = start + 1;
                while (next < end && colours.charAt(next) == colour) {
                    next++;
                }
                screen.put(left + start, top + row, letters.substring(start, next),
                        SigmaCanvas.paint(UiWidgets.inkOf(colour, false)),
                        SigmaCanvas.paint(UiWidgets.inkOf(colour, true)));
                start = next;
            }
        }
    }

    /** A sheet as it came, and the screen it was laid out on. */
    private record Sheet(UiWindowPayload.Widget of, TextScreen screen) {
    }
}
