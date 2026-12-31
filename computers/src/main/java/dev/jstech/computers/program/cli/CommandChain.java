/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Several commands of one line, one after the other, at any of the shells that put more than one on a line: the Command
 * Prompt's {@code &} and {@code &&}, Megashell's {@code ;}, and a Unix shell's {@code ;}, {@code &&} and {@code ||}.
 *
 * <p>They run at once up to the first that leaves a tool in front of the terminal. Those after it wait for the tool,
 * so the terminal is given the chain itself: what is typed goes through to the tool, and Ctrl+C stops the tool and the
 * rest of the line with it.
 */
final class CommandChain implements ITtyProcess, IPlayedOnce {

    private final ICliComputer computer;
    private final Deque<IChained> left;
    /* Whether the last command that ran worked: it had nothing to complain of, and did not say it failed. */
    private boolean worked = true;
    /* What the command it stands at left running, or null once every one of them has run. */
    @Nullable
    private ITtyProcess tool;

    private CommandChain(final ICliComputer computer, final List<IChained> commands) {
        this.computer = computer;
        this.left = new ArrayDeque<>(commands);
    }

    /** Runs them, and gives what came of it, the chain itself standing in front when some are still to run. */
    static CliShell.Response run(final ICliComputer computer, final List<IChained> commands) {
        final CommandChain chain = new CommandChain(computer, commands);
        final CliShell.Response said = chain.go();
        return new CliShell.Response(said.lines(), said.clearScreen(), said.handOver(), chain.over() ? null : chain);
    }

    @Override
    public void begin(final long now) {
        if (this.tool != null) {
            this.tool.begin(now);
        }
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (this.tool != null) {
            this.tool.advance(now, heard(out));
            carryOn(now, out);
        }
    }

    @Nullable
    @Override
    public TtyQuestion asking() {
        return this.tool == null ? null : this.tool.asking();
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        if (this.tool != null) {
            this.tool.answer(line, now, heard(out));
            carryOn(now, out);
        }
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        this.left.clear();
        if (this.tool != null) {
            this.tool.interrupt(now, out);
            this.tool = null;
        }
    }

    @Override
    public boolean over() {
        return this.tool == null;
    }

    /* Runs the commands up to one that leaves a tool running, or to the last, and gives what they printed. */
    private CliShell.Response go() {
        final List<CliLine> lines = new ArrayList<>();
        boolean clear = false;
        CliShell.HandOver given = null;
        while (this.tool == null && !this.left.isEmpty()) {
            final CliShell.Response said = this.left.removeFirst().run(this.worked);
            if (said == null) {
                continue;
            }
            if (said.clearScreen()) {
                lines.clear();
                clear = true;
            }
            lines.addAll(said.lines());
            given = said.handOver() == null ? given : said.handOver();
            this.worked = this.computer.exitStatus() == 0
                    && said.lines().stream().noneMatch(line -> line.style() == CliStyle.ERROR);
            this.tool = said.started();
            if (this.tool == null && !this.left.isEmpty() && this.computer.settingUp()) {
                // A program being set up is the machine's work, not a tool's: what comes after it waits as well.
                this.tool = new SetupUnderWay(this.computer);
            }
        }
        return new CliShell.Response(lines, clear, given);
    }

    /* A tool that is over lets the next commands run, up to the next one that leaves a tool running. */
    private void carryOn(final long now, @Nullable final ITtySink out) {
        while (this.tool != null && this.tool.over()) {
            this.worked &= !(this.tool instanceof TtyScriptProcess script && script.gaveUp());
            this.computer.setExitStatus(this.worked ? 0 : 1);
            this.tool = null;
            final CliShell.Response said = go();
            if (out != null) {
                said.lines().forEach(out::line);
            }
            if (this.tool != null) {
                this.tool.begin(now);
                this.tool.advance(now, heard(out));
            }
        }
    }

    /* The glass a tool prints on, listened to for its complaints, which are how a tool says it did not work. */
    @Nullable
    private ITtySink heard(@Nullable final ITtySink out) {
        return out == null ? null : new ITtySink() {
            @Override
            public void line(final CliLine line) {
                CommandChain.this.worked &= line.style() != CliStyle.ERROR;
                out.line(line);
            }

            @Override
            public void redraw(final CliLine line) {
                out.redraw(line);
            }

            @Override
            public void redraw(final CliLine line, final int fromLast) {
                out.redraw(line, fromLast);
            }
        };
    }

    /** One command of the chain. */
    @FunctionalInterface
    interface IChained {

        /**
         * Runs it, told whether the last one that ran worked, or gives null when it hangs on that and does not run.
         */
        @Nullable
        CliShell.Response run(boolean lastWorked);
    }

    /** The setup a command of the line began, waited for in front of the terminal until the machine is done with it. */
    private record SetupUnderWay(ICliComputer computer) implements ITtyProcess {

        @Override
        public void begin(final long now) {
            // The setup has its own clock, and draws its own bar on every terminal of the machine.
        }

        @Override
        public void advance(final long now, @Nullable final ITtySink out) {
            // Nothing of its own to say.
        }

        @Nullable
        @Override
        public TtyQuestion asking() {
            return null;
        }

        @Override
        public void answer(final String line, final long now, @Nullable final ITtySink out) {
            // Nothing was asked.
        }

        @Override
        public void interrupt(final long now, @Nullable final ITtySink out) {
            // The rest of the line is let go of; the setup goes on, as one whose window is closed does.
        }

        @Override
        public boolean over() {
            return !this.computer.settingUp();
        }
    }
}
