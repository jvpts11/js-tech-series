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
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The DOS family's prompt reading a line the way that family always has ({@link DosLine}): several commands on one
 * line with {@code &}, {@code &&} and {@code ||}, pipes and files, carets, and a command's text handed on as typed.
 *
 * <p>A command with none of those marks is the shell's to run as it runs any line; only what the marks do is done
 * here. Whether a command worked, which {@code &&} and {@code ||} ask, is whether it had anything to complain of.
 */
@TextHolder
final class DosPrompt {

    private final CliShell shell;
    private final ICliComputer computer;

    /* The file nothing is kept in: what is sent there is thrown away. */
    private static final String NOWHERE = "nul";
    /* The verb whose text may be written against it, with a mark between them: echo. writes an empty line. */
    private static final String ECHO = "echo";
    private static final String ECHO_AGAINST = ".:(,;=/[+\\";
    /* How many lines one command of a pipe may hand to the next, so a pipe cannot be made to fill a machine. */
    private static final int MOST_PIPED_LINES = 4096;

    private static final TextKey BAD_COMMAND = TextKey.of("jsc.cli.dos.prompt.bad_command",
            "Bad command or file name");
    private static final TextKey NOT_RECOGNIZED = TextKey.of("jsc.cli.dos.prompt.not_recognized",
            "'%s' is not recognized as an internal or external command,");
    private static final TextKey OPERABLE = TextKey.of("jsc.cli.dos.prompt.operable",
            "operable program or batch file.");
    /* What a drive the machine does not have is answered with, wherever a path is read. */
    private static final String DRIVE_MISSING = "jsc.service.drive.missing";
    private static final TextKey INVALID_DRIVE = TextKey.of("jsc.cli.dos.prompt.invalid_drive",
            "Invalid drive specification");
    private static final TextKey NO_DRIVE = TextKey.of("jsc.cli.dos.prompt.no_drive",
            "The system cannot find the drive specified.");
    private static final TextKey UNEXPECTED = TextKey.of("jsc.cli.dos.prompt.unexpected",
            "%s was unexpected at this time.");
    private static final TextKey WHOLE_TERMINAL = TextKey.of("jsc.cli.dos.prompt.whole_terminal",
            "takes the whole terminal, so it cannot be piped or redirected");

    private DosPrompt(final CliShell shell, final ICliComputer computer) {
        this.shell = shell;
        this.computer = computer;
    }

    /**
     * Runs a line that has any of this interpreter's marks on it.
     *
     * @return what came of it, or null for a line with none of them, for one of another family's prompt, and for one
     *         that begins with a statement in a language of its own, all of which the shell runs as it is
     */
    @Nullable
    static CliShell.Response run(final CliShell shell, final String line, final ICliComputer computer) {
        if (computer.shellFamily() != ShellFamily.DOS || computer.liveInstall() != null) {
            return null;
        }
        final DosLine read = DosLine.of(line, word -> takesTheRest(shell, word, computer));
        if (read.simple() && !writtenAgainst(line.strip())) {
            return null;
        }
        if (!read.wrong().isEmpty()) {
            final CliOutput out = new CliOutput(shell.width());
            // A line that stops short is wrong in itself; a mark where a command belongs is named.
            if (read.wrong().length() > 2) {
                out.error(CliTexts.BAD_SYNTAX);
            } else {
                out.error(UNEXPECTED.with(read.wrong()));
            }
            return new CliShell.Response(out.lines(), false);
        }
        final DosPrompt prompt = new DosPrompt(shell, computer);
        final List<CommandChain.IChained> commands = new ArrayList<>(read.steps().size());
        for (final DosLine.Step step : read.steps()) {
            commands.add(worked -> step.join() == DosLine.Join.IF_WORKED && !worked
                    || step.join() == DosLine.Join.IF_FAILED && worked ? null : prompt.ran(step));
        }
        return CommandChain.run(computer, commands);
    }

    /** Says that nothing here answers to {@code word}, in the words of the system's own interpreter. */
    static void notRecognized(final CliOutput out, final String word, final ICliComputer computer) {
        // COMMAND.COM, which Frames 95 still had, never named what it did not find.
        if (computer.platform() != Platform.FRAMES || computer.osEdition() <= 1) {
            out.error(BAD_COMMAND);
            return;
        }
        out.error(NOT_RECOGNIZED.with(word));
        out.error(OPERABLE);
    }

    /**
     * Why the prompt cannot go to a drive typed at it, in the words of the system's own interpreter: a letter with no
     * drive behind it is said by COMMAND.COM and by cmd each its own way, and neither names the drive.
     */
    static Text noDrive(final Text refusal, final ICliComputer computer) {
        if (!(refusal instanceof Text.Translated said) || !said.key().key().equals(DRIVE_MISSING)) {
            return refusal;
        }
        return (computer.platform() == Platform.FRAMES && computer.osEdition() > 1 ? NO_DRIVE : INVALID_DRIVE).text();
    }

    /** Writes what a command printed to the file its line named, or throws it away for the file that keeps nothing. */
    static void write(final ICliComputer computer, final String into, final String content, final boolean append,
                      final CliOutput out) {
        if (into.toLowerCase(Locale.ROOT).equals(NOWHERE)) {
            return;
        }
        // The drives make the folders on the way to a file, for the programs' sake; the prompt never has.
        final String leaf = FileSwap.leaf(into);
        final String folder = into.substring(0, into.length() - leaf.length());
        if (!folder.isEmpty() && !DosCarrying.isFolder(computer, folder)) {
            out.error(CliTexts.PATH_NOT_FOUND);
            return;
        }
        final ICliComputer.FsResult wrote;
        if (append) {
            final ICliComputer.FsResult had = computer.readFile(into);
            final String before = had.ok() ? had.message().english() : "";
            // What is added begins a line of its own, never at the end of the file's last one.
            wrote = computer.appendFile(into, before.isEmpty() || before.endsWith("\n") ? content : "\n" + content);
        } else {
            wrote = computer.writeFile(into, content);
        }
        if (!wrote.ok()) {
            out.error(wrote.message());
        }
    }

    /** What a command printed as plain lines in the machine's language, which is what the next one is handed. */
    static List<String> textOf(final List<CliLine> lines) {
        final List<String> text = new ArrayList<>();
        for (final CliLine line : lines) {
            for (final String one : line.text().split("\r?\n", -1)) {
                if (text.size() >= MOST_PIPED_LINES) {
                    return text;
                }
                text.add(one);
            }
        }
        return text;
    }

    /* A statement in another language is that command's own to read, marks and all; echo's text has them read. */
    private static boolean takesTheRest(final CliShell shell, final String word, final ICliComputer computer) {
        final ICliCommand command = shell.find(word, computer);
        return command != null && command.takesLineAsStatement() && !(command instanceof DosEchoCommand)
                && command.available(computer);
    }

    /* Whether the text begins with echo and a mark written against it, which is echo all the same. */
    private static boolean writtenAgainst(final String text) {
        return text.length() > ECHO.length() && text.regionMatches(true, 0, ECHO, 0, ECHO.length())
                && ECHO_AGAINST.indexOf(text.charAt(ECHO.length())) >= 0;
    }

    private CliShell.Response ran(final DosLine.Step step) {
        if (step.alone() && !writtenAgainst(step.stages().getFirst().text())) {
            return this.shell.prompt(step.stages().getFirst().text(), this.computer);
        }
        final CliOutput out = new CliOutput(this.shell.width());
        for (final Text notice : this.computer.drainNotices()) {
            out.ok(notice);
        }
        return piped(step, out);
    }

    /* Each command of a pipe writes on a page of its own, read by the next one or kept in the file at the end. */
    private CliShell.Response piped(final DosLine.Step step, final CliOutput out) {
        List<String> feeding = List.of();
        if (!step.from().isEmpty()) {
            final ICliComputer.FsResult read = this.computer.readFile(DosNames.expand(step.from(), this.computer));
            if (!read.ok()) {
                out.error(read.message());
                return new CliShell.Response(out.lines(), false);
            }
            feeding = linesOf(read.message().english());
        }
        List<CliLine> printed = List.of();
        ICliCommand last = null;
        for (final DosLine.Stage stage : step.stages()) {
            final CliOutput page = new CliOutput(out.width());
            last = stage(stage, feeding, page, out);
            if (last == null) {
                return new CliShell.Response(out.lines(), false);
            }
            printed = page.lines();
            feeding = textOf(printed);
        }
        if (!step.into().isEmpty()) {
            // What a command complains of is not what it printed: the file is written with the answer alone.
            final List<CliLine> answer = new ArrayList<>(printed.size());
            for (final CliLine line : printed) {
                if (line.style() == CliStyle.ERROR) {
                    out.line(line);
                } else {
                    answer.add(line);
                }
            }
            write(this.computer, DosNames.expand(step.into(), this.computer), String.join("\n", textOf(answer)),
                    step.append(), out);
            return new CliShell.Response(out.lines(), false);
        }
        printed.forEach(out::line);
        return new CliShell.Response(out.lines(), last instanceof CliShell.IClearMarker);
    }

    /* Runs one command of a pipe on {@code page}; null when it could not be, which {@code out} is told. */
    @Nullable
    private ICliCommand stage(final DosLine.Stage stage, final List<String> feeding, final CliOutput page,
                              final CliOutput out) {
        final String text = stage.text();
        if (writtenAgainst(text)) {
            page.line(DosNames.expand(text.substring(ECHO.length() + 1), this.computer));
            return this.shell.find(ECHO, this.computer);
        }
        final String word = stage.word();
        final ICliCommand command = this.shell.find(word, this.computer);
        if (command == null || !command.available(this.computer)) {
            notRecognized(out, word, this.computer);
            return null;
        }
        final String typed = DosNames.expand(CliContext.after(text, 1), this.computer);
        final List<String> args = CliTokenizer.tokenize(typed);
        if (command instanceof CliShell.IHandOver giving && giving.fileOf(this.computer, args) != null) {
            out.error(CliTexts.SAID_BY.with(word, WHOLE_TERMINAL));
            return null;
        }
        if (command instanceof DosEchoCommand) {
            DosEchoCommand.say(page, typed);
            return command;
        }
        try {
            command.run(new CliContext(args, this.computer, page, this.shell, feeding, typed));
        } catch (final RuntimeException unexpected) {
            out.error(CliTexts.FAILED.with(word, String.valueOf(unexpected.getMessage())));
            return null;
        }
        if (!page.settled()) {
            // Its work is done while it holds the terminal, which a pipe has none of.
            out.error(CliTexts.SAID_BY.with(word, WHOLE_TERMINAL));
            return null;
        }
        return command;
    }

    private static List<String> linesOf(final String content) {
        final List<String> lines = List.of(content.split("\r?\n", -1));
        final int end = !lines.isEmpty() && lines.getLast().isEmpty() ? lines.size() - 1 : lines.size();
        return lines.subList(0, Math.min(end, MOST_PIPED_LINES));
    }
}
