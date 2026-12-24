/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The scripts the DOS family's prompt runs by name: a batch file, {@code .bat} or {@code .cmd}, runs its lines one
 * after the other as if typed, each shown after the prompt until {@code echo off}, with {@code rem} and {@code ::}
 * lines left out and an {@code @} keeping one line quiet. A Megashell script ({@code .ms1}) is Megashell's, and the
 * prompt says so rather than running it; Megashell hands a batch file back to the prompt, which is how the two shells
 * work together.
 */
@TextHolder
final class ShellScripts {

    private static final TextKey MEGASHELL_SCRIPT = TextKey.of("jsc.cli.scripts.megashell_script",
            "%1$s is a Megashell script: run it with megashell -File %1$s");
    private static final List<String> BATCH = List.of(".bat", ".cmd");
    /* The families whose prompt runs batch files: MC-DOS's COMMAND.COM and the Frames' prompt after it. */
    private static final Set<Platform> RUNS_BATCH = Set.of(Platform.MC_DOS, Platform.FRAMES);
    /* How many lines a batch file runs, its calls included, before it is stopped. */
    private static final int MOST_LINES = 512;
    /* How deep batch files may call one another, so one that calls itself ends. */
    private static final int MOST_DEPTH = 8;

    private static int depth;
    /* The lines the whole run has left, its calls included, set as the outermost batch file starts. */
    private static int linesLeft;

    private ShellScripts() {
    }

    /** Runs {@code word} as a script found by name here, or null when it names none. */
    @Nullable
    static CliShell.Response tryRun(final CliShell shell, final String word, final ICliComputer computer,
                                    final CliOutput out) {
        if (computer.shellFamily() != ShellFamily.DOS || !RUNS_BATCH.contains(computer.platform())) {
            return null;
        }
        final String lower = word.toLowerCase(Locale.ROOT);
        if (lower.endsWith(MegashellLine.SCRIPT_EXTENSION) && computer.readFile(word).ok()) {
            out.line(MEGASHELL_SCRIPT.with(word));
            return new CliShell.Response(out.lines(), false);
        }
        final String batch = batchFile(word, lower, computer);
        return batch == null ? null : runBatch(shell, batch, computer, out);
    }

    /** The batch file a word names: itself when it says .bat or .cmd, else the first of those beside it. */
    @Nullable
    private static String batchFile(final String word, final String lower, final ICliComputer computer) {
        for (final String extension : BATCH) {
            if (lower.endsWith(extension)) {
                return computer.readFile(word).ok() ? word : null;
            }
        }
        for (final String extension : BATCH) {
            if (computer.readFile(word + extension).ok()) {
                return word + extension;
            }
        }
        return null;
    }

    private static CliShell.Response runBatch(final CliShell shell, final String path, final ICliComputer computer,
                                              final CliOutput out) {
        if (depth >= MOST_DEPTH) {
            return new CliShell.Response(new ArrayList<>(out.lines()), false);
        }
        final BatchFile batch = new BatchFile(shell, computer,
                List.of(computer.readFile(path).message().english().split("\n")));
        final CliShell.Response said = batch.go();
        final List<CliLine> lines = said.clearScreen() ? new ArrayList<>() : new ArrayList<>(out.lines());
        lines.addAll(said.lines());
        return new CliShell.Response(lines, said.clearScreen(), null, batch.over() ? null : batch);
    }

    /**
     * A batch file being run: its lines one after the other, until one leaves a tool in front of the terminal. The
     * lines after that one wait for the tool as they wait for any program a batch file starts, so the terminal is
     * given the batch file itself: what is typed goes through it to the tool, and Ctrl+C stops both.
     */
    private static final class BatchFile implements ITtyProcess, IPlayedOnce {

        private final CliShell shell;
        private final ICliComputer computer;
        private final Deque<String> left;
        /* How deep in the run it was called, and how many lines the run had left when it last stopped for a tool. */
        private final int calledAt;
        private int budget;
        private boolean echo = true;
        /* What the line it stands at left running, or null once every line has run. */
        @Nullable
        private ITtyProcess tool;

        BatchFile(final CliShell shell, final ICliComputer computer, final List<String> lines) {
            this.shell = shell;
            this.computer = computer;
            this.left = new ArrayDeque<>(lines);
            this.calledAt = depth;
            this.budget = depth == 0 ? MOST_LINES : linesLeft;
        }

        /* Runs its lines up to one that leaves a tool running, or to its end, and gives what they printed. */
        CliShell.Response go() {
            final int around = depth;
            if (around == 0) {
                linesLeft = budget;
            }
            // Carried on after a tool, it is as deep in the run as it was called, so one that calls itself still ends.
            depth = Math.max(around, calledAt) + 1;
            try {
                final List<CliLine> lines = new ArrayList<>();
                boolean clear = false;
                while (tool == null && !left.isEmpty()) {
                    final CliShell.Response said = next(lines);
                    if (said == null) {
                        continue;
                    }
                    if (said.clearScreen()) {
                        lines.clear();
                        clear = true;
                    }
                    lines.addAll(said.lines());
                    tool = said.started();
                }
                return new CliShell.Response(lines, clear);
            } finally {
                budget = linesLeft;
                depth = around;
            }
        }

        @Override
        public void begin(final long now) {
            if (tool != null) {
                tool.begin(now);
            }
        }

        @Override
        public void advance(final long now, @Nullable final ITtySink out) {
            if (tool != null) {
                tool.advance(now, out);
                carryOn(now, out);
            }
        }

        @Nullable
        @Override
        public TtyQuestion asking() {
            return tool == null ? null : tool.asking();
        }

        @Override
        public void answer(final String line, final long now, @Nullable final ITtySink out) {
            if (tool != null) {
                tool.answer(line, now, out);
                carryOn(now, out);
            }
        }

        @Override
        public void interrupt(final long now, @Nullable final ITtySink out) {
            left.clear();
            if (tool != null) {
                tool.interrupt(now, out);
                tool = null;
            }
        }

        @Override
        public boolean over() {
            return tool == null;
        }

        /* Runs its next line and gives what it answered, or null for one that runs nothing; shows it when it echoes. */
        @Nullable
        private CliShell.Response next(final List<CliLine> lines) {
            final String raw = left.removeFirst().strip();
            final boolean quiet = raw.startsWith("@");
            final String line = quiet ? raw.substring(1).strip() : raw;
            final String lower = line.toLowerCase(Locale.ROOT);
            if (line.isEmpty() || line.startsWith("::") || lower.equals("rem") || lower.startsWith("rem ")) {
                return null;
            }
            if (lower.equals("echo off") || lower.equals("echo on")) {
                echo = lower.equals("echo on");
                return null;
            }
            if (--linesLeft < 0) {
                left.clear();
                return null;
            }
            if (echo && !quiet) {
                lines.add(new CliLine(computer.prompt() + line, CliStyle.PROMPT));
            }
            return shell.prompt(line, computer);
        }

        /* A tool that is over lets the next lines run, up to the next one that leaves a tool running. */
        private void carryOn(final long now, @Nullable final ITtySink out) {
            while (tool != null && tool.over()) {
                tool = null;
                final CliShell.Response said = go();
                if (out != null) {
                    said.lines().forEach(out::line);
                }
                if (tool != null) {
                    tool.begin(now);
                    tool.advance(now, out);
                }
            }
        }
    }
}
