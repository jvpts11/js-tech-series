/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.core.gui.TextScreen;
import java.nio.file.Path;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * A program that takes a computer's whole terminal and draws it in characters, as an editor, a file manager or a game
 * of the text mode does.
 *
 * <p>A command of the mod's hands it the terminal ({@code IShellCall.openTerminal}), so it runs wherever there is a
 * prompt: on a machine with no desktop at all, in a terminal window on one that has, in a studio's terminal panel. It
 * runs on the client of the player who opened it, drawn every frame, and reaches its computer through messages
 * registered with {@code ComputerMessages}.
 */
@ApiStatus.Experimental
public abstract class TerminalProgram {

    /** The terminal is the program's now, and this is where it starts. */
    public void opened(final ITerminal terminal) {
    }

    /**
     * What the terminal shows now, as wide and as tall as it is: asked every frame, with the size the terminal has at
     * that moment, so the program lays itself out to it.
     */
    public abstract TextScreen draw(ITerminal terminal, int columns, int rows);

    /**
     * A key was pressed, by its GLFW number. The keys that write a character come as {@link #charTyped} too.
     *
     * @return whether it meant something to the program; Escape, when it means nothing, closes the screen the
     *         terminal is on
     */
    public boolean keyPressed(final ITerminal terminal, final int key, final int modifiers) {
        return false;
    }

    /** A character was typed; whether it meant something to the program. */
    public boolean charTyped(final ITerminal terminal, final char typed) {
        return false;
    }

    /** A cell of the terminal was clicked, counted from its top left. */
    public boolean clicked(final ITerminal terminal, final int column, final int row) {
        return false;
    }

    /** The wheel turned over the terminal; above zero is up. */
    public boolean scrolled(final ITerminal terminal, final double delta) {
        return false;
    }

    /**
     * The player let files of their real machine go over the game while the terminal has the keyboard. They are the
     * ones the player chose by their own hand: a program reads those, and no others.
     */
    public void filesDropped(final ITerminal terminal, final List<Path> files) {
    }

    /** The program is over: it gave the terminal back, or the terminal was closed on it. */
    public void closed() {
    }
}
