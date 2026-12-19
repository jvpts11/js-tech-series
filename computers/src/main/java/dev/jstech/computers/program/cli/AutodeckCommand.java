/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * {@code adk}: AutodeckCAD on a computer with no desktop, the Vintage's way. It takes the whole terminal for the
 * drawing named (a new one when it does not exist yet), drawn in wireframe with the screen menu down the right and the
 * command line along the foot.
 */
@TextHolder
public final class AutodeckCommand implements ICliCommand, CliShell.IHandOver {

    /* AutodeckCAD's id, by its text: the shell decides where the verb exists with no game loaded. */
    private static final String PACKAGE = "jsc:autodeck";
    /* The drawing opened when none is named. */
    private static final String UNNAMED = "drawing." + AdkFile.EXTENSION;
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.adk.summary",
            "draw a structure block by block in AutodeckCAD");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.adk.about", "Takes the whole terminal for the drawing"
            + " named, or drawing.adk: the drawing in wireframe, the screen menu down the right and the command line"
            + " along the foot. Type the commands there: BLOCK, FILL, WALL, ERASE, MOVE, COPY, MIRROR, ROTATE, LAYER,"
            + " USE, UNDO, BOM, REQUEST, PROJECT, SAVE and ZOOM, each with its points as x,y,z.");
    private static final TextKey ABOUT_KEYS = TextKey.of("jsc.cli.adk.about.keys", "The arrows turn the view and Page"
            + " Up and Page Down bring it closer; a click on the screen menu runs its item. Esc stops a command, and"
            + " gives the terminal back.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.adk.example", "open the drawing gatehouse.adk");

    /** On an MC-DOS computer that has AutodeckCAD: on Frames the program is a window, with no verb at the prompt. */
    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.MC_DOS).fromPackage(PACKAGE);
    }

    @Override
    public String name() {
        return "adk";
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
        return List.of(new Example("adk gatehouse.adk", EXAMPLE));
    }

    /** The drawing named, against the prompt's folder, or drawing.adk when none is. */
    @Override
    public String fileOf(final ICliComputer computer, final List<String> args) {
        return CliShell.IHandOver.super.fileOf(computer, args.isEmpty() ? List.of(UNNAMED) : args);
    }

    @Override
    public void run(final CliContext ctx) {
        // The terminal has been given away; there is nothing to print behind it.
    }
}
