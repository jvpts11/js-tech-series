/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.mirror.MirrorConsole;
import dev.jstech.computers.mirror.MirrorConsoleTexts;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;

/**
 * {@code mirror}: the computer's Mirror Server at the prompt (computers/docs/design/internet.md), for a server with no
 * desktop to open its window on: what it holds, what can be brought to it, and bringing it from a disc, from another
 * computer, from another mirror or from tape.
 */
public final class MirrorCommand implements ICliCommand {

    /* The Mirror Server's package, by its id as text: a command's scope is read where no game is loaded. */
    private static final String PACKAGE = "jsc:mirror_server";

    @Override
    public String name() {
        return "mirror";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.SOFTWARE;
    }

    @Override
    public Text summary() {
        return MirrorConsoleTexts.SUMMARY.text();
    }

    @Override
    public Text usage() {
        return MirrorConsoleTexts.USAGE.text();
    }

    @Override
    public List<Text> description() {
        return List.of(MirrorConsoleTexts.DESCRIPTION.text(), MirrorConsoleTexts.DESCRIPTION_NEW.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("mirror upload", MirrorConsoleTexts.EXAMPLE_OFFERS),
                new Example("mirror upload arch", MirrorConsoleTexts.EXAMPLE_UPLOAD),
                new Example("mirror sync mirror.oresnetwork.com", MirrorConsoleTexts.EXAMPLE_SYNC));
    }

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.LINUX, Platform.FRAMES, Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD,
                Platform.SOLARIX).fromPackage(PACKAGE);
    }

    @Override
    public void run(final CliContext ctx) {
        final MirrorConsole console = ctx.computer().mirrorServer();
        if (console == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name(), MirrorConsoleTexts.CANNOT.text()));
            return;
        }
        final String verb = ctx.argCount() > 0 ? ctx.arg(0).toLowerCase(Locale.ROOT) : "status";
        final String first = ctx.argCount() > 1 ? ctx.arg(1) : "";
        final String second = ctx.argCount() > 2 ? ctx.arg(2) : "";
        switch (verb) {
            case "status" -> console.status().forEach(ctx.out()::line);
            case "upload" -> {
                if (first.isEmpty()) {
                    console.offers().forEach(ctx.out()::line);
                } else {
                    said(ctx, console.upload(first, second));
                }
            }
            case "sync" -> said(ctx, console.sync(first));
            case "restore" -> said(ctx, console.restore());
            case "missing" -> {
                if (first.isEmpty()) {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                } else {
                    console.missing(first).forEach(ctx.out()::line);
                }
            }
            case "new" -> {
                if (first.isEmpty()) {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                } else {
                    said(ctx, console.create(first));
                }
            }
            default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }

    private static void said(final CliContext ctx, final ICliComputer.OpResult result) {
        if (result.ok()) {
            ctx.out().ok(result.message());
        } else {
            ctx.out().error(CliTexts.SAID_BY.with("mirror", result.message()));
        }
    }
}
