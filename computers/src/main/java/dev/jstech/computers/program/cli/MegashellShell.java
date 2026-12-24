/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Megashell at work: a line read Megashell's way ({@link MegashellLine}) and what it comes to done on the machine.
 * A cmdlet runs as the prompt's command it is, {@code cmd} starts the Command Prompt inside it, {@code exit} leaves
 * it (back to the prompt it was started from, or closing a Megashell window), and a script runs line by line.
 */
@TextHolder
public final class MegashellShell {

    /** What Megashell says first when it starts: its name and its maker's. */
    public static final TextKey BANNER = TextKey.of("jsc.cli.megashell.banner", "Megashell");
    public static final TextKey COPYRIGHT = TextKey.of("jsc.cli.megashell.copyright",
            "Copyright (C) Midsoft Corporation. All rights reserved.");
    private static final TextKey NOT_RECOGNIZED = TextKey.of("jsc.cli.megashell.not_recognized",
            "%1$s : The term '%1$s' is not recognized as the name of a cmdlet, function, script file, or operable"
                    + " program.");
    private static final TextKey CHECK_SPELLING = TextKey.of("jsc.cli.megashell.check_spelling",
            "Check the spelling of the name, or if a path was included, verify that the path is correct and try"
                    + " again.");
    private static final TextKey CALL_DEPTH = TextKey.of("jsc.cli.megashell.call_depth",
            "The script failed due to call depth overflow.");
    private static final TextKey TOO_MANY_LINES = TextKey.of("jsc.cli.megashell.too_many_lines",
            "The script stopped here: a run of scripts takes %s lines at most.");
    /*
     * How many lines a run of scripts takes in all, the scripts it calls with it, and how deep they may call each
     * other: a script that runs itself stops, at any depth, instead of running for ever.
     */
    private static final int MOST_SCRIPT_LINES = 512;
    private static final int MOST_DEPTH = 8;
    /* The run under way on this thread: how deep it is, and the lines it has left. */
    private static final ThreadLocal<int[]> RUN = ThreadLocal.withInitial(() -> new int[2]);

    /* What each kind of line does on the machine. */
    private static final Map<MegashellLine.Kind, IStep> STEPS = new EnumMap<>(Map.of(
            MegashellLine.Kind.NOTHING, (shell, turn, computer, out) -> respond(out),
            MegashellLine.Kind.COMMAND, (shell, turn, computer, out) -> shell.prompt(turn.line(), computer),
            MegashellLine.Kind.UNKNOWN, (shell, turn, computer, out) -> {
                notRecognized(out, turn.line());
                return respond(out);
            },
            MegashellLine.Kind.EXIT, MegashellShell::exit,
            MegashellLine.Kind.CMD, (shell, turn, computer, out) -> {
                computer.cmdInMegashell();
                return respond(out);
            },
            MegashellLine.Kind.SCRIPT, (shell, turn, computer, out) -> runScript(shell, turn.line(), computer,
                    out)));

    private MegashellShell() {
    }

    /** Runs a line typed at Megashell. */
    static CliShell.Response run(final CliShell shell, final String line, final ICliComputer computer) {
        final MegashellLine.Turn turn = MegashellLine.of(line);
        return STEPS.get(turn.kind()).run(shell, turn, computer, new CliOutput(shell.width()));
    }

    /** Megashell's two lines for a name nothing answers to. */
    static void notRecognized(final CliOutput out, final String word) {
        out.error(NOT_RECOGNIZED.with(word));
        out.error(CHECK_SPELLING);
    }

    /** Megashell's greeting, as it starts in a window or from the prompt. */
    static void greet(final CliOutput out) {
        out.line(BANNER.text());
        out.line(COPYRIGHT.text());
        out.blank();
    }

    /**
     * Runs a Megashell script line by line, each Megashell's way, as long as the shell is in Megashell; a script
     * that is not there is not recognized, as Megashell says of any name.
     */
    static CliShell.Response runScript(final CliShell shell, final String path, final ICliComputer computer,
                                       final CliOutput out) {
        final ICliComputer.FsResult read = computer.readFile(path);
        if (!read.ok()) {
            notRecognized(out, path);
            return respond(out);
        }
        final int[] state = RUN.get();
        if (state[0] >= MOST_DEPTH) {
            out.error(CALL_DEPTH);
            return respond(out);
        }
        if (state[0] == 0) {
            state[1] = MOST_SCRIPT_LINES;
        }
        state[0]++;
        try {
            final List<CliLine> lines = new ArrayList<>(out.lines());
            boolean clear = false;
            for (final String raw : read.message().english().split("\n")) {
                final String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (!computer.megashell()) {
                    break;
                }
                if (--state[1] < 0) {
                    // Said once, by the script the lines ran out in: every one that called it stops after it.
                    if (state[1] == -1) {
                        final CliOutput stopped = new CliOutput(shell.width());
                        stopped.error(TOO_MANY_LINES.with(MOST_SCRIPT_LINES));
                        lines.addAll(stopped.lines());
                    }
                    break;
                }
                final CliShell.Response said = run(shell, line, computer);
                if (said.clearScreen()) {
                    lines.clear();
                    clear = true;
                }
                lines.addAll(said.lines());
            }
            return new CliShell.Response(lines, clear);
        } finally {
            state[0]--;
        }
    }

    /* exit: a Megashell window closes as a prompt's exit does; Megashell started from the prompt goes back to it. */
    private static CliShell.Response exit(final CliShell shell, final MegashellLine.Turn turn,
                                          final ICliComputer computer, final CliOutput out) {
        if (computer.megashellWindow()) {
            return shell.prompt("exit", computer);
        }
        computer.leaveMegashell();
        return respond(out);
    }

    private static CliShell.Response respond(final CliOutput out) {
        return new CliShell.Response(out.lines(), false);
    }

    /** What one kind of line does. */
    @FunctionalInterface
    private interface IStep {
        CliShell.Response run(CliShell shell, MegashellLine.Turn turn, ICliComputer computer, CliOutput out);
    }
}
