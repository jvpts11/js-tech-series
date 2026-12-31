/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.api.machine.ITypedLine.End;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.tty.ITtySink;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What one typed line printed and how it ended, written down by whatever it left in front of the prompt (a tool, a
 * program, a setup) as it goes, for whoever typed it. The glass keeps a few lines of everybody's; this keeps all of
 * one line's own.
 */
public final class LineRun {

    private final List<CliLine> lines = new ArrayList<>();
    private End end = End.GOING;
    private boolean wrong;
    /* Whether a line drawn over the last one has a line of this run's to be drawn over. */
    private boolean drawn;

    /** The most lines it keeps, the oldest going first: more than anybody reads, and an end to a program's loop. */
    private static final int MOST = 2_000;

    /** That it printed {@code line}, over the last one it printed when {@code over} says so. */
    public void line(final CliLine line, final boolean over) {
        if (end != End.GOING) {
            return;
        }
        wrong |= line.style() == CliStyle.ERROR;
        if (over && drawn) {
            lines.set(lines.size() - 1, line);
            return;
        }
        drawn = true;
        if (lines.size() == MOST) {
            lines.removeFirst();
        }
        lines.add(line);
    }

    /** That it printed {@code line} over the one that many from the last, 1 being the last itself. */
    public void redrawn(final CliLine line, final int fromLast) {
        if (end == End.GOING && fromLast > 1 && fromLast <= lines.size()) {
            wrong |= line.style() == CliStyle.ERROR;
            lines.set(lines.size() - fromLast, line);
        } else {
            line(line, true);
        }
    }

    /** The same, for lines on their way to the terminals. */
    public void lines(final List<WireLine> printed) {
        for (final WireLine each : printed) {
            if (each.over()) {
                redrawn(each.toLine(), each.fromLast());
            } else {
                line(each.toLine(), false);
            }
        }
    }

    /** That it is over; how it ended is said once. */
    public void ended(final End how) {
        if (end == End.GOING) {
            end = how == End.DONE && wrong ? End.FAILED : how;
        }
    }

    public End end() {
        return end;
    }

    /** What it printed so far, the oldest first. */
    public List<CliLine> printed() {
        return List.copyOf(lines);
    }

    /** What a tool prints to, so that this hears it as well as {@code out}, which may be nobody. */
    public ITtySink hearing(@Nullable final ITtySink out) {
        return new ITtySink() {
            @Override
            public void line(final CliLine line) {
                LineRun.this.line(line, false);
                if (out != null) {
                    out.line(line);
                }
            }

            @Override
            public void redraw(final CliLine line) {
                LineRun.this.line(line, true);
                if (out != null) {
                    out.redraw(line);
                }
            }

            @Override
            public void redraw(final CliLine line, final int fromLast) {
                LineRun.this.redrawn(line, fromLast);
                if (out != null) {
                    out.redraw(line, fromLast);
                }
            }
        };
    }
}
