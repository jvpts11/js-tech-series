/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextHolder;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A big query's answer, held back for the time the query takes: the prompt says where it runs, a line counts the time
 * down, and the rows come once it is over. Ctrl+C gives the prompt back with no answer, as a cancelled query has none.
 */
@TextHolder
final class WaitedAnswer implements ITtyProcess {

    private final Text running;
    private final Text said;
    private final List<CliLine> rows;
    private final int ticks;
    private long startedAt;
    private boolean printed;
    private boolean over;

    private static final TextKey LEFT = TextKey.of("jsc.cli.query.left", "%s s left");
    private static final TextKey CANCELLED = TextKey.of("jsc.cli.query.cancelled", "Query cancelled.");
    private static final int TICKS_PER_SECOND = 20;

    WaitedAnswer(final Text running, final Text said, final List<CliLine> rows, final int ticks) {
        this.running = running;
        this.said = said;
        this.rows = List.copyOf(rows);
        this.ticks = Math.max(1, ticks);
    }

    @Override
    public void begin(final long now) {
        startedAt = now;
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (over) {
            return;
        }
        final long left = Math.max(0L, startedAt + ticks - now);
        if (out != null) {
            if (!printed) {
                out.line(new CliLine(running, CliStyle.INFO));
                out.line(new CliLine(LEFT.with((left + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND), CliStyle.DIM));
                printed = true;
            } else if (left > 0) {
                out.redraw(new CliLine(LEFT.with((left + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND), CliStyle.DIM));
            }
        }
        if (left > 0) {
            return;
        }
        over = true;
        if (out != null) {
            out.line(new CliLine(said, CliStyle.OK));
            for (final CliLine row : rows) {
                out.line(row);
            }
        }
    }

    @Nullable
    @Override
    public TtyQuestion asking() {
        return null;
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        over = true;
        if (out != null) {
            out.line(new CliLine(CANCELLED.text(), CliStyle.WARN));
        }
    }

    @Override
    public boolean over() {
        return over;
    }
}
