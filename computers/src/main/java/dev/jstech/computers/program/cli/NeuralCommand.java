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
 * {@code neuralmgr}: the Neural Manager on a prompt (computers/docs/design/ai.md). It takes the whole terminal and
 * shows the network's models, the training, the machine and the log of the AI's Operations; on a desktop it opens a
 * window.
 */
@TextHolder
public final class NeuralCommand implements ICliCommand, CliShell.IHandOver {

    /** What the terminal is handed over as: the program's screen, which the computer is asked for as it runs. */
    public static final String SCREEN = "neuralmgr:screen";
    /* The Neural Manager's id, by its text: the shell decides where the verb exists with no game loaded. */
    private static final String PACKAGE = "jsc:neural_manager";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.neuralmgr.summary",
            "show the network's models, trainings and AI Operations");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.neuralmgr.about", "Takes the whole terminal and shows"
            + " the network's models, what each knows and where it is, the training running, the machine that does the"
            + " work and the log of the AI's Operations.");
    private static final TextKey ABOUT_KEYS = TextKey.of("jsc.cli.neuralmgr.about.keys", "The arrows pick a model."
            + " F4, F5 and F6 open a line to type a TRAIN, a SAMPLE or an INFER on, sent to the network with Enter. F10"
            + " gives the terminal back.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.neuralmgr.example",
            "the network's AI on the whole glass");

    /** On a computer that has the Neural Manager, on every system it runs on; a desktop also opens a window. */
    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage(PACKAGE);
    }

    @Override
    public String name() {
        return "neuralmgr";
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
        return List.of(new Example("neuralmgr", EXAMPLE));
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
