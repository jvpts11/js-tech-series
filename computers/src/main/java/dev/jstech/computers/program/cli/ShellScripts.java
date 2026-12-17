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
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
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
        final List<CliLine> lines = new ArrayList<>(out.lines());
        if (depth >= MOST_DEPTH) {
            return new CliShell.Response(lines, false);
        }
        if (depth == 0) {
            linesLeft = MOST_LINES;
        }
        depth++;
        try {
            boolean echo = true;
            boolean clear = false;
            for (final String raw : computer.readFile(path).message().english().split("\n")) {
                String line = raw.strip();
                final boolean quiet = line.startsWith("@");
                line = quiet ? line.substring(1).strip() : line;
                final String lower = line.toLowerCase(Locale.ROOT);
                if (line.isEmpty() || line.startsWith("::") || lower.equals("rem") || lower.startsWith("rem ")) {
                    continue;
                }
                if (lower.equals("echo off") || lower.equals("echo on")) {
                    echo = lower.equals("echo on");
                    continue;
                }
                if (--linesLeft < 0) {
                    break;
                }
                if (echo && !quiet) {
                    lines.add(new CliLine(computer.prompt() + line, CliStyle.PROMPT));
                }
                final CliShell.Response said = shell.prompt(line, computer);
                if (said.clearScreen()) {
                    lines.clear();
                    clear = true;
                }
                lines.addAll(said.lines());
            }
            return new CliShell.Response(lines, clear);
        } finally {
            depth--;
        }
    }
}
