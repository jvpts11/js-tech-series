/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.cli.sh.SedScript;
import dev.jstech.computers.program.cli.sh.TextFilters;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/** The Unix {@code sed}: changes the lines of a file, or of what a pipe hands it, as its script says. */
@TextHolder
final class SedCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.sed.summary", "change the lines of a text by a script");
    private static final TextKey USAGE = TextKey.of("jsc.cli.sed.usage", "[-n] [-E] [-i] [-e script] [script] [file...]");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.sed.about", "Reads a text line by line, does to each what"
            + " the script says and prints it. s/old/new/ puts new in the place of the first old of a line, and of"
            + " every one with a g after it; d drops the line; p prints it; q ends there; a, i and c put a line after"
            + " it, before it or in its place. Before any of them goes the line it is for: a number, $ for the last,"
            + " /words/ for the lines that hold them, or two with a comma for all the lines between.");
    private static final TextKey QUIET = TextKey.of("jsc.cli.sed.option.quiet", "print only what a p asks for");
    private static final TextKey EXTENDED = TextKey.of("jsc.cli.sed.option.extended",
            "read ( ) { } + ? and | as marks without a backslash");
    private static final TextKey IN_PLACE = TextKey.of("jsc.cli.sed.option.in_place",
            "write the file again instead of printing it");
    private static final TextKey SCRIPT = TextKey.of("jsc.cli.sed.option.script", "a script, for more than one");
    private static final TextKey BAD_SCRIPT = TextKey.of("jsc.cli.sed.bad_script", "sed: cannot read the script: %s");
    private static final TextKey SWAP = TextKey.of("jsc.cli.sed.example.swap", "every oak of the file as spruce");
    private static final TextKey PICK = TextKey.of("jsc.cli.sed.example.pick", "only lines 2 to 4");

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);
    }

    @Override
    public String name() {
        return "sed";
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
    public List<Option> options() {
        return List.of(new Option("-n", QUIET), new Option("-E", EXTENDED), new Option("-i", IN_PLACE),
                new Option("-e", SCRIPT));
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("sed 's/oak/spruce/g' plan.txt", SWAP), new Example("sed -n 2,4p plan.txt", PICK));
    }

    @Override
    public List<String> seeAlso() {
        return List.of("grep", "head", "tail");
    }

    @Override
    public void run(final CliContext ctx) {
        final List<String> scripts = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        boolean quiet = false;
        boolean extended = false;
        boolean inPlace = false;
        for (int i = 0; i < ctx.argCount(); i++) {
            final String word = ctx.arg(i);
            switch (word) {
                case "-n", "--quiet", "--silent" -> quiet = true;
                case "-E", "-r", "--regexp-extended" -> extended = true;
                case "-i", "--in-place" -> inPlace = true;
                case "-e", "--expression" -> {
                    if (i + 1 < ctx.argCount()) {
                        scripts.add(ctx.arg(++i));
                    }
                }
                default -> names.add(word);
            }
        }
        if (scripts.isEmpty() && !names.isEmpty()) {
            scripts.add(names.removeFirst());
        }
        if (scripts.isEmpty() || names.isEmpty() && !ctx.hasInput() || inPlace && names.isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        final String written = String.join("\n", scripts);
        final SedScript script = SedScript.of(written, extended);
        if (script == null) {
            ctx.out().error(BAD_SCRIPT.with(written));
            return;
        }
        if (names.isEmpty()) {
            PipeCommands.print(ctx, script.run(ctx.input(), quiet));
            return;
        }
        final List<String> all = new ArrayList<>();
        for (final String named : names) {
            final String path = PosixPath.typed(ctx.computer(), named);
            final ICliComputer.FsResult read = ctx.computer().readFile(path);
            if (!read.ok()) {
                ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.ANYTHING, named,
                        read.message()));
            } else if (inPlace) {
                write(ctx, named, path, read.message().english(), script, quiet);
            } else {
                all.addAll(TextFilters.linesOf(read.message().english()));
            }
        }
        // Several files are one text to it, whose last line is the last file's.
        PipeCommands.print(ctx, script.run(all, quiet));
    }

    private void write(final CliContext ctx, final String named, final String path, final String held,
                       final SedScript script, final boolean quiet) {
        final String made = String.join("\n", script.run(TextFilters.linesOf(held), quiet));
        final ICliComputer.FsResult wrote = ctx.computer().writeFile(path, held.endsWith("\n") ? made + "\n" : made);
        if (!wrote.ok()) {
            ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.ANYTHING, named,
                    wrote.message()));
        }
    }
}
