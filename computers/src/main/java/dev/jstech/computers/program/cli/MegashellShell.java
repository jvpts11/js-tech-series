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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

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
    private static final TextKey SCRIPTS_END_IN = TextKey.of("jsc.cli.megashell.scripts_end_in",
            "Megashell's scripts end in %1$s: call it %2$s and run .\\%2$s");
    private static final TextKey TOO_MANY_ROUNDS = TextKey.of("jsc.cli.megashell.too_many_rounds",
            "foreach : a loop goes round %s times at most.");
    private static final String FOREIGN_SCRIPT = ".ps1";
    /* The words that go somewhere, which with nowhere named go to the person's own folder. */
    private static final Set<String> GOING = Set.of("cd", "chdir", "sl", "set-location");
    private static final Pattern FOREACH = Pattern.compile(
            "foreach\\s*\\(\\s*\\$(\\w+)\\s+in\\s+(.+?)\\)\\s*\\{(.*)}", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern GIVEN = Pattern.compile("\\$(\\w+)\\s*=(?!=)(.+)", Pattern.DOTALL);
    private static final Pattern RANGE = Pattern.compile("(\\d{1,6})\\.\\.(\\d{1,6})");
    /* Words or figures with commas between them, those with spaces in them in quotes. */
    private static final Pattern LIST = Pattern.compile("(\"[^\"]*\"|'[^']*'|[^\\s,()\"']+)"
            + "(\\s*,\\s*(\"[^\"]*\"|'[^']*'|[^\\s,()\"']+))*");
    /* How many times the loops of a line go round in all, those inside others counted with them. */
    private static final int MOST_ROUNDS = 512;
    /*
     * How many lines a run of scripts takes in all, the scripts it calls with it, and how deep they may call each
     * other: a script that runs itself stops, at any depth, instead of running for ever.
     */
    private static final int MOST_SCRIPT_LINES = 512;
    private static final int MOST_DEPTH = 8;
    /* The run under way on this thread: how deep it is, and the lines it has left. */
    private static final ThreadLocal<int[]> RUN = ThreadLocal.withInitial(() -> new int[2]);
    /* The loops under way on this thread: how many are inside one another, and the rounds they have left. */
    private static final ThreadLocal<int[]> ROUNDS = ThreadLocal.withInitial(() -> new int[2]);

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

    /** Runs a line typed at Megashell, each of its statements after the one before. */
    static CliShell.Response run(final CliShell shell, final String line, final ICliComputer computer) {
        final List<String> statements = MegashellLine.statements(line);
        if (statements.size() < 2) {
            return statement(shell, line, computer);
        }
        final List<CommandChain.IChained> commands = new ArrayList<>(statements.size());
        for (final String one : statements) {
            commands.add(worked -> statement(shell, one, computer));
        }
        return CommandChain.run(computer, commands);
    }

    /** Runs one statement: a name given a value, a foreach, a line whose commands hand things on, or a command. */
    static CliShell.Response statement(final CliShell shell, final String typed, final ICliComputer computer) {
        final Matcher loop = FOREACH.matcher(typed.strip());
        if (loop.matches()) {
            return forEach(shell, loop.group(1), loop.group(2), loop.group(3), computer);
        }
        final Matcher given = GIVEN.matcher(typed.strip());
        if (given.matches()) {
            return give(shell, given.group(1), given.group(2), computer);
        }
        final MegashellLine.Sent sent = MegashellLine.sent(MegashellNames.expand(typed, computer));
        final List<String> stages = MegashellLine.stages(sent.command());
        if (!stages.isEmpty() && typed.strip().startsWith("$")) {
            // What a name stands for is a value, never the name of a command: in quotes it is read as one.
            stages.set(0, "\"" + MegashellPipe.bare(stages.getFirst()) + "\"");
        }
        if (sent.file() != null || MegashellPipe.takes(stages)) {
            return stages.isEmpty() ? new CliShell.Response(List.of(), false)
                    : MegashellPipe.run(shell, computer, stages, sent);
        }
        return command(shell, sent.command(), computer);
    }

    /** Runs one command, a cmdlet or a word of the prompt's, with every name in it put in already. */
    static CliShell.Response command(final CliShell shell, final String line, final ICliComputer computer) {
        // & in front of a name only says that what follows is to be run.
        final String asked = line.startsWith("&") ? line.substring(1) : line;
        // Going nowhere in particular is going home; the words that only say where one is are other words.
        final MegashellLine.Turn turn = MegashellLine.of(GOING.contains(asked.strip().toLowerCase(Locale.ROOT))
                ? "cd " + DosNames.home(computer) : asked);
        return STEPS.get(turn.kind()).run(shell, turn, computer, new CliOutput(shell.width()));
    }

    /** Megashell's two lines for a name nothing answers to. */
    static void notRecognized(final CliOutput out, final String word) {
        out.error(NOT_RECOGNIZED.with(word));
        out.error(CHECK_SPELLING);
        // Another shell's scripts go by another ending, and a file of that ending is no script of this one's.
        if (word.toLowerCase(Locale.ROOT).endsWith(FOREIGN_SCRIPT)) {
            final String own = word.substring(0, word.length() - FOREIGN_SCRIPT.length())
                    + MegashellLine.SCRIPT_EXTENSION;
            out.dim(SCRIPTS_END_IN.with(MegashellLine.SCRIPT_EXTENSION, own));
        }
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
            for (final String line : scriptLines(read.message().english())) {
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

    /*
     * A script's lines, its comments and empty ones left out, and a block written over several lines joined into the
     * one statement it is.
     */
    static List<String> scriptLines(final String text) {
        final List<String> out = new ArrayList<>();
        final StringBuilder block = new StringBuilder();
        int open = 0;
        for (final String raw : text.split("\r?\n")) {
            final String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            final boolean joins = block.isEmpty() || line.startsWith("}") || block.charAt(block.length() - 1) == '{';
            block.append(joins ? "" : "; ").append(line);
            open += MegashellLine.bracesLeftOpen(line);
            if (open <= 0) {
                out.add(block.toString());
                block.setLength(0);
                open = 0;
            }
        }
        if (!block.isEmpty()) {
            out.add(block.toString());
        }
        return out;
    }

    /* foreach ($name in values) { statements }: the statements once for each value, the name standing for it. */
    private static CliShell.Response forEach(final CliShell shell, final String name, final String values,
                                             final String block, final ICliComputer computer) {
        final CliOutput out = new CliOutput(shell.width());
        final List<String> each = values(shell, values.strip(), computer, out);
        final int[] rounds = ROUNDS.get();
        if (rounds[0] == 0) {
            rounds[1] = MOST_ROUNDS;
        }
        if (each.size() > rounds[1]) {
            out.error(TOO_MANY_ROUNDS.with(MOST_ROUNDS));
            return respond(out);
        }
        rounds[1] -= each.size();
        final List<String> statements = MegashellLine.statements(block);
        final List<CommandChain.IChained> commands = new ArrayList<>(each.size() * statements.size());
        for (final String value : each) {
            commands.add(worked -> {
                computer.setShellVariable(name, value);
                return new CliShell.Response(List.of(), false);
            });
            statements.forEach(one -> commands.add(worked -> statement(shell, one, computer)));
        }
        rounds[0]++;
        try {
            final CliShell.Response ran = CommandChain.run(computer, commands);
            final List<CliLine> lines = new ArrayList<>(out.lines());
            lines.addAll(ran.lines());
            return new CliShell.Response(lines, ran.clearScreen(), ran.handOver(), ran.started());
        } finally {
            rounds[0]--;
        }
    }

    /* The values a foreach goes through: a range, a list, or what a command makes. */
    private static List<String> values(final CliShell shell, final String typed, final ICliComputer computer,
                                       final CliOutput out) {
        final Matcher range = RANGE.matcher(typed);
        if (range.matches()) {
            final int from = MachineFacts.whole(range.group(1));
            final int to = MachineFacts.whole(range.group(2));
            return IntStream.rangeClosed(Math.min(from, to), Math.max(from, to)).limit(MOST_ROUNDS + 1L)
                    .map(i -> from <= to ? i : from + to - i).mapToObj(String::valueOf).toList();
        }
        final String line = MegashellNames.expand(typed, computer);
        if (typed.startsWith("$")) {
            return List.of(MegashellPipe.bare(line).split("\n"));
        }
        // A word alone is a command that makes the values; a list has commas in it, or is one thing in quotes.
        final boolean list = line.indexOf(',') >= 0 || line.startsWith("\"") || line.startsWith("'")
                || MegashellItem.figure(line) != null;
        if (list && LIST.matcher(line).matches()) {
            return Stream.of(line.split(",")).map(String::strip).map(MegashellPipe::bare).toList();
        }
        final String inside = line.startsWith("(") && line.endsWith(")") ? line.substring(1, line.length() - 1) : line;
        final List<String> made = new ArrayList<>();
        MegashellPipe.itemsOf(shell, computer, out, MegashellLine.stages(inside))
                .forEach(item -> made.add(item.text()));
        return made;
    }

    /* $name = value: words or a figure as they are written, or what a command makes, a line for each thing. */
    private static CliShell.Response give(final CliShell shell, final String name, final String typed,
                                          final ICliComputer computer) {
        final CliOutput out = new CliOutput(shell.width());
        final String line = MegashellNames.expand(typed.strip(), computer);
        final boolean plain = line.startsWith("\"") || line.startsWith("'") || MegashellItem.figure(line) != null
                || typed.strip().startsWith("$");
        final String value;
        if (plain) {
            value = MegashellPipe.bare(line);
        } else {
            final List<String> made = new ArrayList<>();
            MegashellPipe.itemsOf(shell, computer, out, MegashellLine.stages(line))
                    .forEach(one -> made.add(one.text()));
            value = String.join("\n", made);
        }
        final ICliComputer.OpResult set = computer.setShellVariable(name, value);
        if (!set.ok()) {
            out.error(set.message());
        }
        return respond(out);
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
