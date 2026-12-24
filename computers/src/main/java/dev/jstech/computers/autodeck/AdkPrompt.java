/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * A command at AutodeckCAD's command line waiting for its points, as a drafting program's does: "FILL", then "First
 * corner or [Hollow/Layer]:", then "Opposite corner:". Each point comes from a click on the drawing or a typed
 * {@code x,y,z}; Hollow is a word typed at the first point. When the last point is in, it gives the whole command.
 */
public final class AdkPrompt {

    private final List<int[]> points = new ArrayList<>();
    private String word = "";
    private int wanted;
    private boolean hollow;

    /** Whether a command is waiting for a point. */
    public boolean active() {
        return this.wanted > 0;
    }

    /** The command waiting, as its word. */
    public String word() {
        return this.word;
    }

    /** Starts waiting for {@code asks}' points; a command that wants none is not waited on. */
    public void start(final IAdkCommand.Asks asks) {
        this.points.clear();
        this.hollow = asks.word().endsWith("HOLLOW");
        this.word = this.hollow ? "FILL" : asks.word();
        this.wanted = asks.points();
    }

    /** Stops waiting. */
    public void cancel() {
        this.points.clear();
        this.wanted = 0;
        this.word = "";
    }

    /** What it asks for now. */
    public TextKey asking() {
        final boolean first = this.points.isEmpty();
        return switch (this.word) {
            case "FILL" -> first ? AdkTexts.FIRST_CORNER : AdkTexts.OPPOSITE_CORNER;
            case "WALL" -> first ? AdkTexts.WALL_START : AdkTexts.WALL_END;
            case "ERASE" -> first ? AdkTexts.ERASE_FIRST : AdkTexts.OPPOSITE_CORNER;
            case "SELECT" -> first ? AdkTexts.SELECT_FIRST : AdkTexts.OPPOSITE_CORNER;
            case "MOVE", "COPY" -> first ? AdkTexts.BASE_POINT : AdkTexts.SECOND_POINT;
            default -> AdkTexts.POINT;
        };
    }

    /** A point given; the whole command when it was the last one wanted, else null. */
    public IAdkCommand point(final int[] at) {
        if (!this.active()) {
            return null;
        }
        this.points.add(at.clone());
        if (this.points.size() < this.wanted) {
            return null;
        }
        final IAdkCommand done = this.command();
        this.cancel();
        return done;
    }

    /**
     * A line typed while it waits: a point, Hollow at a Fill's first corner, All or None at a Select's, or nothing
     * (Enter) for an Erase of the picked blocks. The whole command when that finished it, null while it still waits;
     * an Unknown command when the line is none of these, which stops the waiting.
     */
    public IAdkCommand typed(final String line, final int layer) {
        final String trimmed = line.trim();
        if ("ERASE".equals(this.word) && this.points.isEmpty() && trimmed.isEmpty()) {
            this.cancel();
            return new IAdkCommand.Erase(null, null);
        }
        if ("FILL".equals(this.word) && this.points.isEmpty() && ("HOLLOW".equalsIgnoreCase(trimmed)
                || "H".equalsIgnoreCase(trimmed))) {
            this.hollow = true;
            return null;
        }
        final IAdkCommand picks = "SELECT".equals(this.word) && this.points.isEmpty()
                ? AdkCommands.pickedBy(trimmed) : null;
        if (picks != null) {
            this.cancel();
            return picks;
        }
        final int[] at = AdkCommands.point(trimmed, layer);
        if (at == null) {
            this.cancel();
            return new IAdkCommand.Unknown(trimmed);
        }
        return this.point(at);
    }

    private IAdkCommand command() {
        final int[] a = this.points.get(0);
        final int[] b = this.points.size() > 1 ? this.points.get(1) : a;
        return switch (this.word) {
            case "FILL" -> new IAdkCommand.Fill(a, b, this.hollow);
            case "WALL" -> new IAdkCommand.Wall(a[0], a[2], b[0], b[2], 1);
            case "ERASE" -> new IAdkCommand.Erase(a, b);
            case "SELECT" -> new IAdkCommand.Pick(a, b, false);
            case "MOVE", "COPY" -> new IAdkCommand.Shift(b[0] - a[0], b[1] - a[1], b[2] - a[2],
                    "COPY".equals(this.word));
            default -> new IAdkCommand.Block(a[0], a[1], a[2]);
        };
    }
}
