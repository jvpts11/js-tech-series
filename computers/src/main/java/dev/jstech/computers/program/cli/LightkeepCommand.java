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
import dev.jstech.computers.teracoin.LightkeepConsole;
import dev.jstech.computers.teracoin.LightkeepTexts;
import dev.jstech.computers.teracoin.ValidatorKeys;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;

/**
 * {@code lightkeep}: Ethera's validator client at the prompt (computers/docs/design/teracoin.md, "Ethera"). {@code
 * lightkeep validator start} keeps it signing in the background for every validator key file the computer holds,
 * {@code status} says how each validator stands, {@code stop} stops it.
 */
public final class LightkeepCommand implements ICliCommand {

    /* The client's package, by its id as text: a command's scope is read where no game is loaded. */
    private static final String PACKAGE = "jsc:lightkeep";

    @Override
    public String name() {
        return "lightkeep";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return LightkeepTexts.SUMMARY.text();
    }

    @Override
    public Text usage() {
        return LightkeepTexts.USAGE.text();
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("validator start|stop|status");
    }

    @Override
    public List<Text> description() {
        return List.of(LightkeepTexts.DESCRIPTION.text(), LightkeepTexts.DESCRIPTION_SLASHING.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("lightkeep validator start", LightkeepTexts.EXAMPLE_START),
                new Example("lightkeep validator status", LightkeepTexts.EXAMPLE_STATUS));
    }

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage(PACKAGE);
    }

    @Override
    public void run(final CliContext ctx) {
        final LightkeepConsole console = ctx.computer().lightkeep();
        if (console == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name(), LightkeepTexts.CANNOT.text()));
            return;
        }
        final String noun = ctx.argCount() > 0 ? ctx.arg(0).toLowerCase(Locale.ROOT) : "";
        final String verb = ctx.argCount() > 1 ? ctx.arg(1).toLowerCase(Locale.ROOT) : "status";
        if (!noun.equals("validator") || ctx.argCount() > 2) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        switch (verb) {
            case "start" -> {
                final List<ValidatorKeys.KeyFile> keys = console.keys();
                console.client().setRunning(true);
                console.changed();
                ctx.out().ok(LightkeepTexts.STARTED.with(keys.size()));
                if (keys.isEmpty()) {
                    ctx.out().line(new CliLine(LightkeepTexts.NO_KEYS.text(), CliStyle.WARN));
                }
            }
            case "stop" -> {
                console.client().setRunning(false);
                console.changed();
                ctx.out().ok(LightkeepTexts.STOPPED);
            }
            case "status" -> {
                if (!console.client().running()) {
                    ctx.out().dim(LightkeepTexts.NOT_RUNNING);
                }
                for (final CliLine line : console.status()) {
                    ctx.out().line(line);
                }
            }
            default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }
}
