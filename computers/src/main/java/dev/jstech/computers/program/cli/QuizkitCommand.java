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
import dev.jstech.computers.quantum.QuizkitConsole;
import dev.jstech.computers.quantum.QuizkitTexts;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;

/**
 * {@code quizkit}: IMB's tool for quantum computers at the prompt (computers/docs/design/quantum.md). {@code backends}
 * lists those of the network, {@code jobs} what they are on, and {@code shor} has the key of a wallet found from its
 * public key.
 */
public final class QuizkitCommand implements ICliCommand {

    /* Its package, by its id as text: a command's scope is read where no game is loaded. */
    private static final String PACKAGE = "jsc:quizkit";

    @Override
    public String name() {
        return "quizkit";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return QuizkitTexts.SUMMARY.text();
    }

    @Override
    public Text usage() {
        return QuizkitTexts.USAGE.text();
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("backends | jobs | shor <address>");
    }

    @Override
    public List<Text> description() {
        return List.of(QuizkitTexts.DESCRIPTION.text(), QuizkitTexts.DESCRIPTION_SHOR.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("quizkit backends", QuizkitTexts.EXAMPLE_BACKENDS),
                new Example("quizkit shor trc1q...", QuizkitTexts.EXAMPLE_SHOR));
    }

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage(PACKAGE);
    }

    @Override
    public void run(final CliContext ctx) {
        final QuizkitConsole console = ctx.computer().quizkit();
        if (console == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name(), QuizkitTexts.CANNOT.text()));
            return;
        }
        final String verb = ctx.argCount() > 0 ? ctx.arg(0).toLowerCase(Locale.ROOT) : "backends";
        if (verb.equals("shor") && ctx.argCount() == 2) {
            ctx.out().line(console.shor(ctx.arg(1).toLowerCase(Locale.ROOT)));
        } else if (verb.equals("backends") && ctx.argCount() < 2) {
            console.backends().forEach(ctx.out()::line);
        } else if (verb.equals("jobs") && ctx.argCount() < 2) {
            console.jobs().forEach(ctx.out()::line);
        } else {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }
}
