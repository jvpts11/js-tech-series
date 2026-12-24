/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.tty.IRestOfALine;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What is left of a line of several commands once one of them has taken the terminal: that command's tool, and after
 * it the others, each run when the one before it is done, as a shell runs them.
 *
 * <p>Each starts on the tick the one before it ended, whether or not the machine was there to be moved along then, so
 * a line played out in one go comes to the same end as one watched all the way.
 */
final class LiveChain implements ITtyProcess, IRestOfALine {

    private final IShell shell;

    /** The commands not done yet, the first of them the one in front. */
    private List<LiveLine.Command> left;
    private ITtyProcess front;
    private long since;
    private boolean over;

    /**
     * @param front the tool the first of the commands started
     * @param left  that command and all after it
     * @param shell what runs the ones after it
     */
    LiveChain(final ITtyProcess front, final List<LiveLine.Command> left, final IShell shell) {
        this.front = front;
        this.left = List.copyOf(left);
        this.shell = shell;
    }

    /** What runs the rest of a line once the command before it is done. */
    @FunctionalInterface
    interface IShell {

        /** Runs those commands, the one before them having worked or not. */
        LiveTurn run(List<LiveLine.Command> commands, boolean worked);
    }

    @Override
    public String lineLeft() {
        return LiveLine.joined(this.left);
    }

    @Override
    public long frontSince() {
        return this.since;
    }

    @Override
    public void begin(final long now) {
        this.since = now;
        this.front.begin(now);
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (!this.over) {
            this.front.advance(now, out);
            this.goOn(now, out);
        }
    }

    @Override
    @Nullable
    public TtyQuestion asking() {
        return this.over ? null : this.front.asking();
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        if (!this.over) {
            this.front.answer(line, now, out);
            this.goOn(now, out);
        }
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        // Ctrl+C stops the whole line and not only what is in front, as it does at a shell.
        this.front.interrupt(now, out);
        this.over = true;
    }

    @Override
    public boolean over() {
        return this.over;
    }

    /** Runs what comes next for as long as what is in front is done, and prints what each has to say. */
    private void goOn(final long now, @Nullable final ITtySink out) {
        while (!this.over && this.front.over()) {
            final TtyScriptProcess played = this.front instanceof TtyScriptProcess script ? script : null;
            final long ended = played == null ? now : played.endedAt();
            final List<LiveLine.Command> rest = this.left.subList(1, this.left.size());
            final LiveTurn next = this.shell.run(rest, played == null || !played.gaveUp());
            if (out != null) {
                for (final CliLine line : next.lines()) {
                    out.line(line);
                }
            }
            if (next.tool() instanceof LiveChain chain) {
                this.front = chain.front;
                this.left = chain.left;
                this.since = ended;
                this.front.begin(ended);
                this.front.advance(now, out);
            } else {
                this.over = true;
            }
        }
    }
}
