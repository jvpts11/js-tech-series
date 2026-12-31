/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The Frames' {@code start}: opens what it is given the way a double click would, a program in its window and a file
 * in the program that opens its kind, and leaves any other line running while the prompt comes straight back.
 *
 * <p>What it opens is opened by the desktop in front of the prompt, which alone knows which program takes a file, so
 * the terminal is handed the file's name under {@link #OPEN} or {@link #FOLDER} and passes it on.
 */
@TextHolder
public final class DosStartCommand implements ICliCommand {

    /** What a terminal is handed a file under, for its desktop to open in the program of its kind. */
    public static final String OPEN = "open";
    /** What it is handed a folder under, for the file manager. */
    public static final String FOLDER = "folder";

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.start.summary",
            "open a file or a program, or run a command without waiting for it");
    private static final TextKey USAGE = TextKey.of("jsc.cli.dos.start.usage", "[program | file | folder | command]");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.start.about",
            "Opens a program in its window, a file in the program that opens its kind and a folder in the file"
                    + " manager, as a double click does. With nothing after it, opens another Command Prompt. Any"
                    + " other line is left running by itself, and the prompt comes straight back.");
    private static final TextKey CANNOT_FIND = TextKey.of("jsc.cli.dos.start.cannot_find",
            "The system cannot find the file %s.");
    /* The switches that say how the window comes up, which a window here has one way of doing. */
    private static final Set<String> SWITCHES = Set.of("/b", "/i", "/min", "/max", "/wait", "/w", "/low", "/normal",
            "/high", "/realtime", "/abovenormal", "/belownormal");
    private static final String PROMPT = "command_prompt";
    private static final String EXECUTABLE = ".exe";
    /* The scripts and listings a line may name, which are run as a command is and not opened to be read. */
    private static final List<String> RUN = List.of(".bat", ".cmd", ".asm");

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.FRAMES);
    }

    @Override
    public String name() {
        return "start";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.MACHINE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public Text usage() {
        return USAGE.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<String> seeAlso() {
        return List.of("at");
    }

    @Override
    public Offered next(final WordAt at) {
        return Offered.lineFrom(0);
    }

    @Override
    public void run(final CliContext ctx) {
        final ICliComputer computer = ctx.computer();
        final String line = lineToStart(DosNames.expand(ctx.typed(), computer));
        // In MC-DOS mode there is no desktop to open anything on, only the machine to leave a line with.
        if (computer.dosMode()) {
            JobCommands.add(ctx, line, JobWhen.AT_ONCE, true);
            return;
        }
        if (line.isEmpty()) {
            ctx.shell().giveTerminal(new CliShell.HandOver(CliShell.HandOver.WINDOW, PROMPT));
            return;
        }
        final List<String> words = CliTokenizer.tokenize(line);
        final String word = words.getFirst();
        final ICliCommand command = ctx.shell().find(word, computer);
        if (command != null && command.available(computer)) {
            // A name that only opens a window has nothing to be left running for.
            if (command instanceof CliShell.IOpensWindow) {
                passOn(ctx, ctx.shell().prompt(line, computer));
            } else {
                JobCommands.add(ctx, line, JobWhen.AT_ONCE, true);
            }
            return;
        }
        final String window = computer.windowNamed(word);
        if (window != null) {
            ctx.shell().giveTerminal(new CliShell.HandOver(CliShell.HandOver.WINDOW, window));
            return;
        }
        final String lower = word.toLowerCase(Locale.ROOT);
        if (RUN.stream().anyMatch(lower::endsWith)) {
            JobCommands.add(ctx, line, JobWhen.AT_ONCE, true);
            return;
        }
        // The whole of what was typed may be one path with spaces, which this prompt takes unquoted too.
        final String path = computer.readFile(word).ok() ? word : String.join(" ", words);
        if (!lower.endsWith(EXECUTABLE) && computer.readFile(path).ok()) {
            open(ctx, OPEN, path);
        } else if (DosCarrying.isFolder(computer, path)) {
            open(ctx, FOLDER, path);
        } else {
            startProgram(ctx, line, word);
        }
    }

    /* A program built here opens its own window when it runs, so it is run now, not left to run as a line would. */
    private static void startProgram(final CliContext ctx, final String line, final String word) {
        final CliShell.Response ran = ByNameProgram.tryRun(word,
                CliTokenizer.tokenize(CliContext.after(line, 1)), ctx.computer(), new CliOutput(ctx.out().width()));
        if (ran == null) {
            ctx.out().error(CANNOT_FIND.with(word));
            return;
        }
        passOn(ctx, ran);
    }

    private static void open(final CliContext ctx, final String how, final String path) {
        final String named = ctx.computer().openedAs(path);
        if (named == null) {
            ctx.out().error(CANNOT_FIND.with(path));
            return;
        }
        ctx.shell().giveTerminal(new CliShell.HandOver(how, named));
    }

    /* What a line this one ran came to is what this one comes to. */
    private static void passOn(final CliContext ctx, final CliShell.Response ran) {
        ran.lines().forEach(ctx.out()::line);
        if (ran.handOver() != null) {
            ctx.shell().giveTerminal(ran.handOver());
        }
        if (ran.started() != null) {
            ctx.out().start(ran.started());
        }
    }

    /**
     * What is left to start once the title and the switches in front of it are off: the first words in quotes name
     * the window, unless they are all there is.
     */
    static String lineToStart(final String typed) {
        String line = typed.strip();
        if (line.startsWith("\"")) {
            final int close = line.indexOf('"', 1);
            final String after = close < 0 ? "" : line.substring(close + 1).strip();
            if (!after.isEmpty()) {
                line = after;
            } else if (close == 1) {
                return "";
            }
        }
        while (!line.isEmpty()) {
            final String first = CliContext.firstWord(line).toLowerCase(Locale.ROOT);
            if (first.equals("/d")) {
                // The folder a program starts in, which here is always the one the prompt stands in.
                line = CliContext.after(line, 2);
            } else if (SWITCHES.contains(first)) {
                line = CliContext.after(line, 1);
            } else {
                break;
            }
        }
        return line;
    }
}
