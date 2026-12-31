/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * The DOS family's {@code echo}: the rest of the line exactly as it was typed, quotes and spacing kept, with only a
 * name between per cent signs taken out for what it stands for.
 *
 * <p>That is what lets a file be written a line at a time from the prompt, a program's text among them. The Unix
 * shells take the quotes off before their echo ever sees them, so theirs is another command.
 */
@TextHolder
final class DosEchoCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.echo.summary", "print the rest of the line");
    private static final TextKey USAGE = TextKey.of("jsc.cli.dos.echo.usage", "<text>");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.echo.about",
            "Prints the line as it was typed, quotes included, with %%NAME%% taken for what the name stands for."
                    + " Follow it with > and a file to write the line there, or >> to add it to the file's end."
                    + " A ^ before a mark such as > or & prints the mark. echo. prints an empty line.");
    private static final TextKey WRITE_EXAMPLE = TextKey.of("jsc.cli.dos.echo.example.write",
            "write a line of a program to a file");
    private static final TextKey MARK_EXAMPLE = TextKey.of("jsc.cli.dos.echo.example.mark", "print a mark as it is");
    /* What a line saying only on or off sets in a batch file, which prints nothing at a prompt. */
    private static final List<String> SWITCHES = List.of("on", "off");
    private static final TextKey IS_ON = TextKey.of("jsc.cli.dos.echo.is_on", "ECHO is on.");

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.DOS_SYSTEMS);
    }

    @Override
    public String name() {
        return "echo";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.TEXT;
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
    public List<Example> examples() {
        return List.of(new Example("echo printf(\"hi\"); > hi.sg", WRITE_EXAMPLE),
                new Example("echo 2 ^> 1", MARK_EXAMPLE));
    }

    /*
     * The text is handed over as typed, marks and all: read by the shell first, its quotes would be gone and an
     * apostrophe in it would swallow the arrow after it.
     */
    @Override
    public boolean takesLineAsStatement() {
        return true;
    }

    @Override
    public void run(final CliContext ctx) {
        final CliShell.Response marked = DosPrompt.run(ctx.shell(), name() + " " + ctx.typed(), ctx.computer());
        if (marked == null) {
            say(ctx.out(), DosNames.expand(ctx.typed(), ctx.computer()));
            return;
        }
        marked.lines().forEach(ctx.out()::line);
        if (marked.handOver() != null) {
            ctx.shell().giveTerminal(marked.handOver());
        }
        if (marked.started() != null) {
            ctx.out().start(marked.started());
        }
    }

    /** Prints {@code text}, its names already put in; with none it says whether echoing is on, as echo alone does. */
    static void say(final CliOutput out, final String text) {
        final String said = text.strip();
        if (said.isEmpty()) {
            out.line(IS_ON);
        } else if (SWITCHES.stream().noneMatch(said::equalsIgnoreCase)) {
            out.line(text);
        }
    }
}
