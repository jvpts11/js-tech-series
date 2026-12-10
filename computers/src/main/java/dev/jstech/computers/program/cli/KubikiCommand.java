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
 * {@code kubiki}: the falling-blocks game UNIX System V comes with, which takes the whole terminal. A Vintage machine
 * runs UNIX with no desktop at all, so this is the Kubiki it plays; a system with a desktop opens Kubiki as a window
 * instead.
 */
@TextHolder
public final class KubikiCommand implements ICliCommand, CliShell.IHandOver {

    /* What the terminal is handed over as: the game's own screen, which reads nothing from the disk. */
    private static final String SCREEN = "kubiki:game";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.kubiki.summary",
            "play Kubiki, the falling blocks, on the whole terminal");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.kubiki.about", "Takes the whole terminal for a game of"
            + " Kubiki: pieces of four squares fall into a well; slide and turn them so they fill rows, and every row"
            + " filled from wall to wall is cleared. The left and right arrows slide the piece, up turns it, down"
            + " pushes it faster and the space bar drops it; P pauses, M turns the music off and on, N starts a new"
            + " game and Q, or F3, gives the terminal back.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.kubiki.example", "a game of Kubiki on the whole glass");

    /** UNIX System V's own: it comes with the system, which installs nothing else without a medium. */
    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.UNIX);
    }

    @Override
    public String name() {
        return "kubiki";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.SOFTWARE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("kubiki", EXAMPLE));
    }

    /** The terminal is always given to the game. */
    @Override
    public String fileOf(final ICliComputer computer, final List<String> args) {
        return SCREEN;
    }

    @Override
    public void run(final CliContext ctx) {
        // The terminal has been given away; there is nothing to print behind it.
    }
}
