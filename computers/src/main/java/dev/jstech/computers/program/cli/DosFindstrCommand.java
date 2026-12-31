/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Glob;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Frames' {@code findstr}: the lines that hold any of several words, in one file, in several, or in what a pipe
 * hands it. {@code find} beside it looks for one text in one file, as it always has.
 */
@TextHolder
final class DosFindstrCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.findstr.summary",
            "print the lines that hold any of some words");
    private static final TextKey USAGE = TextKey.of("jsc.cli.dos.findstr.usage",
            "[/I] [/N] [/V] [/M] [/B] [/E] <words> [file...]");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.findstr.about",
            "Looks in files, or in what a pipe hands it, for lines holding any of the words given. Words in quotes are"
                    + " looked for one by one; /C: before them looks for the whole of what the quotes hold. A file"
                    + " name may have a * in it, and with more than one file each line says which it is from.");
    private static final TextKey NO_CASE = TextKey.of("jsc.cli.dos.findstr.option.no_case",
            "take capitals and small letters as the same");
    private static final TextKey NUMBERS = TextKey.of("jsc.cli.dos.findstr.option.numbers",
            "put each line's number before it");
    private static final TextKey WITHOUT = TextKey.of("jsc.cli.dos.findstr.option.without",
            "print the lines that hold none of them");
    private static final TextKey NAMES = TextKey.of("jsc.cli.dos.findstr.option.names",
            "print only the names of the files that have such a line");
    private static final TextKey BEGINS = TextKey.of("jsc.cli.dos.findstr.option.begins", "only where a line begins");
    private static final TextKey ENDS = TextKey.of("jsc.cli.dos.findstr.option.ends", "only where a line ends");
    private static final TextKey CANNOT_OPEN = TextKey.of("jsc.cli.dos.findstr.cannot_open",
            "FINDSTR: Cannot open %s");
    private static final String WHOLE = "/c:";

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.FRAMES).needing(CommandScope.Need.FILES);
    }

    @Override
    public String name() {
        return "findstr";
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
        return List.of(new Option("/I", NO_CASE), new Option("/N", NUMBERS), new Option("/V", WITHOUT),
                new Option("/M", NAMES), new Option("/B", BEGINS), new Option("/E", ENDS));
    }

    @Override
    public List<String> seeAlso() {
        return List.of("find", "sort");
    }

    @Override
    public void run(final CliContext ctx) {
        final StringBuilder flags = new StringBuilder();
        final List<String> wanted = new ArrayList<>();
        final List<String> files = new ArrayList<>();
        for (final String word : ctx.args()) {
            final String lower = word.toLowerCase(Locale.ROOT);
            if (lower.startsWith(WHOLE)) {
                wanted.add(word.substring(WHOLE.length()));
            } else if (word.startsWith("/") && word.length() > 1) {
                flags.append(lower.substring(1));
            } else if (wanted.isEmpty()) {
                wanted.addAll(List.of(word.strip().split("\\s+")));
            } else {
                files.add(word);
            }
        }
        wanted.removeIf(String::isEmpty);
        if (wanted.isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(name().toUpperCase(Locale.ROOT), usage()));
            return;
        }
        final Search search = new Search(wanted, flags.toString());
        if (files.isEmpty()) {
            search.in(ctx, "", ctx.input());
            return;
        }
        final List<String> named = named(ctx, files);
        for (final String file : named) {
            final ICliComputer.FsResult read = ctx.computer().readFile(file);
            if (read.ok()) {
                search.in(ctx, named.size() > 1 || search.names() ? file : "",
                        List.of(read.message().english().split("\r?\n")));
            } else {
                ctx.out().error(CANNOT_OPEN.with(file));
            }
        }
    }

    /* The files named, a star in a name's last part opened out into the names it matches in its folder. */
    private static List<String> named(final CliContext ctx, final List<String> typed) {
        final List<String> out = new ArrayList<>();
        for (final String file : typed) {
            final int cut = Math.max(file.lastIndexOf('\\'), file.lastIndexOf('/')) + 1;
            final String pattern = file.substring(cut);
            if (pattern.indexOf('*') < 0 && pattern.indexOf('?') < 0) {
                out.add(file);
                continue;
            }
            final ICliComputer.FsResult listed = ctx.computer().listDisk(file.substring(0, cut));
            for (final ICliComputer.FsEntry entry : listed.entries()) {
                if (!entry.isDir() && Glob.matches(pattern, entry.name(), true)) {
                    out.add(file.substring(0, cut) + entry.name());
                }
            }
        }
        return out;
    }

    /** What is looked for, and how. */
    private record Search(List<String> wanted, String flags) {

        /** Whether only the names of the files are asked for. */
        boolean names() {
            return has('m');
        }

        void in(final CliContext ctx, final String file, final List<String> lines) {
            for (int i = 0; i < lines.size(); i++) {
                if (holds(lines.get(i)) == has('v')) {
                    continue;
                }
                if (names()) {
                    ctx.out().line(file);
                    return;
                }
                ctx.out().line((file.isEmpty() ? "" : file + ":") + (has('n') ? i + 1 + ":" : "") + lines.get(i));
            }
        }

        private boolean has(final char flag) {
            return this.flags.indexOf(flag) >= 0;
        }

        private boolean holds(final String line) {
            final String text = has('i') ? line.toLowerCase(Locale.ROOT) : line;
            for (final String word : this.wanted) {
                final String sought = has('i') ? word.toLowerCase(Locale.ROOT) : word;
                final boolean placed = (!has('b') || text.startsWith(sought)) && (!has('e') || text.endsWith(sought));
                if (placed && text.contains(sought)) {
                    return true;
                }
            }
            return false;
        }
    }
}
