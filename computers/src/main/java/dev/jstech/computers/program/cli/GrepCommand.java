/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.cli.sh.LinePattern;
import dev.jstech.computers.program.cli.sh.TextFilters;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The Unix {@code grep}: the lines of files, or of what a pipe hands it, that hold a pattern. */
@TextHolder
final class GrepCommand implements ICliCommand {

    private static final TextKey SUMMARY =
            TextKey.of("jsc.cli.pipe.grep.summary", "print the lines that hold some text");
    private static final TextKey USAGE =
            TextKey.of("jsc.cli.pipe.grep.usage", "[-i] [-v] [-n] [-c] [-l] [-q] [-r] [-E] [-F] <pattern> [file...]");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.pipe.grep.about", "Prints the lines that hold some"
            + " text: the lines of the files it is given, or the lines a pipe hands it. It is what makes a listing"
            + " worth asking for, since the answer can then be narrowed to the one line that matters. The text is a"
            + " pattern: ^ is where a line begins and $ where it ends, . is any letter, [abc] one of those, and * as"
            + " many of the one before it as there are. It works when it finds a line and fails when it finds none,"
            + " which && and || go by.");
    private static final TextKey IGNORE_CASE =
            TextKey.of("jsc.cli.pipe.grep.option.ignore_case", "without regard to case");
    private static final TextKey INVERT =
            TextKey.of("jsc.cli.pipe.grep.option.invert", "the lines that do NOT hold it");
    private static final TextKey NUMBERS =
            TextKey.of("jsc.cli.pipe.grep.option.numbers", "each line's number before it");
    private static final TextKey COUNT = TextKey.of("jsc.cli.pipe.grep.option.count", "only how many there are");
    private static final TextKey FILES =
            TextKey.of("jsc.cli.pipe.grep.option.files", "only the names of the files that hold it");
    private static final TextKey QUIET =
            TextKey.of("jsc.cli.pipe.grep.option.quiet", "print nothing, only say whether there is one");
    private static final TextKey TREE =
            TextKey.of("jsc.cli.pipe.grep.option.tree", "every file of the folders named, and of those inside them");
    private static final TextKey EXTENDED = TextKey.of("jsc.cli.pipe.grep.option.extended",
            "read ( ) { } + ? and | as marks without a backslash");
    private static final TextKey FIXED =
            TextKey.of("jsc.cli.pipe.grep.option.fixed", "the very letters, with no marks among them");
    private static final TextKey BAD_PATTERN =
            TextKey.of("jsc.cli.pipe.grep.bad_pattern", "grep: Invalid regular expression: %s");
    /* What a pipe handed it goes by, where a file's name would stand. */
    private static final TextKey STANDARD_INPUT =
            TextKey.of("jsc.cli.pipe.grep.standard_input", "(standard input)");
    private static final TextKey ONLY_OAK =
            TextKey.of("jsc.cli.pipe.grep.example.only_oak", "only the rows about oak");
    private static final TextKey IN_A_FILE = TextKey.of("jsc.cli.pipe.grep.example.in_a_file",
            "and in a file, whatever case it was written in");
    private static final String NAME = "grep";
    private static final Map<String, Character> WORDS = Map.of("ignore-case", 'i', "invert-match", 'v',
            "line-number", 'n', "count", 'c', "files-with-matches", 'l', "quiet", 'q', "recursive", 'r',
            "extended-regexp", 'E', "fixed-strings", 'F');
    /* How many files a whole folder is searched for, and how deep it is followed. */
    private static final int MOST_FILES = 512;
    private static final int DEEPEST = 24;
    /* What it ends with for a pattern it cannot read or a file it cannot open. */
    private static final int FAULT = 2;

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);
    }

    @Override
    public String name() {
        return NAME;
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
        return List.of(new Option("-i", IGNORE_CASE), new Option("-v", INVERT), new Option("-n", NUMBERS),
                new Option("-c", COUNT), new Option("-l", FILES), new Option("-q", QUIET), new Option("-r", TREE),
                new Option("-E", EXTENDED), new Option("-F", FIXED));
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("interac list | grep oak", ONLY_OAK),
                new Example("grep -i error /var/log/cron", IN_A_FILE));
    }

    @Override
    public List<String> seeAlso() {
        return List.of("sed", "sort", "wc", "head", "tail");
    }

    @Override
    public void run(final CliContext ctx) {
        final PosixOptions asked = PosixOptions.of(ctx.args(), "ivnclqrRHhsEF", WORDS);
        if (asked.names().isEmpty() || !asked.unknown().isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(NAME, usage()));
            ctx.out().fail(FAULT);
            return;
        }
        final String written = asked.names().getFirst();
        final LinePattern pattern = asked.has('F') ? LinePattern.plain(written, asked.has('i'))
                : LinePattern.of(written, asked.has('E'), asked.has('i'));
        if (pattern == null) {
            ctx.out().error(BAD_PATTERN.with(written));
            ctx.out().fail(FAULT);
            return;
        }
        final List<String> named = asked.names().subList(1, asked.names().size());
        boolean found = false;
        boolean faulty = false;
        if (named.isEmpty() && !asked.has('r', 'R')) {
            found = search(ctx, asked, pattern, "", ctx.input());
        } else {
            final Map<String, String> files = new LinkedHashMap<>();
            for (final String name : named.isEmpty() ? List.of(".") : named) {
                gather(ctx, name, PosixPath.typed(ctx.computer(), name), asked.has('r', 'R'), files, 0);
            }
            for (final Map.Entry<String, String> file : files.entrySet()) {
                final ICliComputer.FsResult read = ctx.computer().readFile(file.getValue());
                if (read.ok()) {
                    found |= search(ctx, asked, pattern, files.size() > 1 || asked.has('r', 'R') ? file.getKey() : "",
                            TextFilters.linesOf(read.message().english()));
                } else if (!asked.has('s', 'r')) {
                    faulty = true;
                    ctx.out().error(PosixWords.complaint(ctx.computer(), NAME, PosixWords.Doing.ANYTHING,
                            file.getKey(), read.message()));
                }
            }
        }
        ctx.out().fail(faulty ? FAULT : found ? 0 : 1);
    }

    /* The files a name stands for: itself, or all there is in the folder it is when whole folders are searched. */
    private static void gather(final CliContext ctx, final String name, final String path, final boolean tree,
                               final Map<String, String> files, final int depth) {
        if (!tree || files.size() >= MOST_FILES || depth > DEEPEST || !DosCarrying.isFolder(ctx.computer(), path)) {
            files.put(name, path);
            return;
        }
        for (final ICliComputer.FsEntry entry : ctx.computer().listDisk(path).entries()) {
            if (files.size() < MOST_FILES) {
                gather(ctx, name.endsWith("/") ? name + entry.name() : name + "/" + entry.name(),
                        DosCarrying.inside(path, entry.name()), entry.isDir(), files, depth + 1);
            }
        }
    }

    /* Prints what one text has of it, as it was asked for; whether there was any. */
    private static boolean search(final CliContext ctx, final PosixOptions asked, final LinePattern pattern,
                                  final String file, final List<String> lines) {
        final List<String> out = new ArrayList<>();
        final String before = file.isEmpty() ? "" : file + ":";
        for (int i = 0; i < lines.size(); i++) {
            if (pattern.in(lines.get(i)) != asked.has('v')) {
                out.add(before + (asked.has('n') ? i + 1 + ":" : "") + lines.get(i));
            }
        }
        if (asked.has('q')) {
            return !out.isEmpty();
        }
        if (asked.has('l')) {
            if (!out.isEmpty()) {
                ctx.out().line(file.isEmpty() ? STANDARD_INPUT.text() : Text.literal(file));
            }
        } else if (asked.has('c')) {
            ctx.out().line(before + out.size());
        } else {
            PipeCommands.print(ctx, out);
        }
        return !out.isEmpty();
    }
}
