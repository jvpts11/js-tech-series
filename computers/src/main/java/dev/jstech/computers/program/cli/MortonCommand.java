/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * {@code si}: Morton SysInfo, the benchmark of MC-DOS's day (computers/docs/design/programs.md). It takes the whole
 * terminal and shows what the machine is, its computing index beside others of its day, and that index run after run.
 */
@TextHolder
public final class MortonCommand implements ICliCommand, CliShell.IHandOver {

    /** What the terminal is handed over as: the program's screen, which the computer is asked for as it runs. */
    public static final String SCREEN = "morton:screen";
    /* The program's id, by its text: the shell decides where the verb exists with no game loaded. */
    private static final String PACKAGE = "jsc:morton_sysinfo";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.si.summary",
            "show what the machine is and how fast it is, with Morton SysInfo");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.si.about", "Takes the whole terminal and shows the"
            + " machine's parts, its computing index (how many times an IMB PC XT it is) beside other machines, and the"
            + " index of its last hundred runs.");
    private static final TextKey ABOUT_KEYS = TextKey.of("jsc.cli.si.about.keys", "F2 measures it again, F3 for an hour"
            + " of the game's clock, to see whether a clock set in the firmware holds. F5 prints it, F1 says how it is"
            + " read, and Esc gives the terminal back.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.si.example", "the machine and its index");

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.MC_DOS, Platform.FRAMES).fromPackage(PACKAGE);
    }

    @Override
    public String name() {
        return "si";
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
    public List<Text> description() {
        return List.of(ABOUT.text(), ABOUT_KEYS.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("si", EXAMPLE));
    }

    /** The terminal is always given to the screen. */
    @Override
    public String fileOf(final ICliComputer computer, final List<String> args) {
        return SCREEN;
    }

    @Override
    public void run(final CliContext ctx) {
        // The terminal has been given away; there is nothing to print behind it.
    }
}
