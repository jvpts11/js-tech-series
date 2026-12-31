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
 * {@code startx}, which a player who has just installed a desktop on a terminal system types first. The desktop comes
 * up with the system and not beside it, so this says what to do instead of being a word nothing knows.
 */
@TextHolder
final class StartxCommand implements ICliCommand {

    static final TextKey WITH_THE_SYSTEM = TextKey.of("jsc.cli.startx.with_the_system",
            "The desktop starts with the system: type reboot and it comes up.");
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.startx.summary", "how to start the desktop");
    private static final TextKey NO_DESKTOP = TextKey.of("jsc.cli.startx.no_desktop",
            "startx: no desktop is installed. Install one first: gnome, kde-plasma, cinnamon or cde.");

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.UNIX_SYSTEMS);
    }

    @Override
    public String name() {
        return "startx";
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
    public List<String> seeAlso() {
        return List.of("reboot");
    }

    @Override
    public void run(final CliContext ctx) {
        if (ctx.computer().hasDesktop()) {
            ctx.out().line(WITH_THE_SYSTEM);
        } else {
            ctx.out().error(NO_DESKTOP);
        }
    }
}
