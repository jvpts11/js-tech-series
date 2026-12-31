/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * scp: copies files between this computer and one ssh reaches, on its own network or on one federated with it. Each
 * file that goes is a line, its size at the end of it, as the real one draws a bar for each.
 */
@TextHolder
final class ScpCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.scp.summary",
            "copy files to and from another computer over ssh");
    private static final TextKey USAGE = TextKey.of("jsc.cli.scp.usage",
            "[-r] [[user@]host:]source ... [[user@]host:]target");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.scp.about", "Copies a file between this computer and"
            + " another one that ssh reaches: a computer of this network by its host name, or one of a federated"
            + " network by its full name, when that network lets this one call its computers. The other computer's file"
            + " is written host:path, and a path that begins nowhere is read from the home folder there. A file already"
            + " there is written over.");
    private static final TextKey FOLDERS = TextKey.of("jsc.cli.scp.option.folders",
            "copy folders, with everything in them");
    private static final TextKey TO_EXAMPLE = TextKey.of("jsc.cli.scp.example.to",
            "puts shop.asm in the home folder of srv-web");
    private static final TextKey FROM_EXAMPLE = TextKey.of("jsc.cli.scp.example.from",
            "brings a whole folder from a computer of a federated network");
    private static final String RECURSIVE = "-r";

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().needing(CommandScope.Need.NETWORK);
    }

    @Override
    public String name() {
        return "scp";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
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
        return List.of(new Option(RECURSIVE, FOLDERS));
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("scp shop.asm srv-web:", TO_EXAMPLE),
                new Example("scp -r backup.old-iron.com:notes .", FROM_EXAMPLE));
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("[-r] <file> <file>");
    }

    @Override
    public void run(final CliContext ctx) {
        final List<String> paths = new ArrayList<>();
        boolean folders = false;
        for (int i = 0; i < ctx.argCount(); i++) {
            final String word = ctx.arg(i);
            if (word.startsWith("-") && word.length() > 1) {
                folders |= word.contains("r");
            } else {
                paths.add(word);
            }
        }
        if (paths.size() < 2) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        final String target = paths.removeLast();
        for (final String source : paths) {
            final SecureCopied copied = ctx.computer().secureCopy(source, target, folders);
            for (final SecureCopied.File file : copied.files()) {
                ctx.out().row(file.name(), "100%  " + size(file.bytes()));
            }
            if (copied.refusal() != null) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), copied.refusal()));
                return;
            }
        }
    }

    /* How long a file is, as scp writes it: bytes up to a kilobyte, then in the unit that keeps it short. */
    private static String size(final int bytes) {
        if (bytes < 1_024) {
            return bytes + " B";
        }
        return bytes < 1_048_576 ? String.format(Locale.ROOT, "%.1f KB", bytes / 1_024.0)
                : String.format(Locale.ROOT, "%.1f MB", bytes / 1_048_576.0);
    }
}
