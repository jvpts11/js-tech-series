/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.cli.CliLine;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/** The terminal a {@link TerminalProgram} has taken, on its player's game. */
@ApiStatus.Experimental
public interface ITerminal {

    /** The computer the terminal is of, which the program's messages name. */
    IHostAddress computer();

    /**
     * What the command that handed the terminal over told the program; empty for nothing. The server sends it, so a
     * program that acts for the player on what it says (spends what is theirs, writes in their name) compares it with
     * {@link #typedLine()} first, and waits for a key of theirs when the two differ.
     */
    String argument();

    /** The line its player typed in this terminal that opened the program, as they typed it on their own game. */
    String typedLine();

    /** How many columns of characters the terminal showed last. */
    int columns();

    /** How many rows of characters it showed last. */
    int rows();

    /** Gives the terminal back to the prompt, which ends the program. */
    void close();

    /**
     * Gives the terminal back with {@code leaving} printed on it over the prompt, as a program that says its piece and
     * ends leaves it, where whoever reads that terminal scrolls back to it.
     */
    void close(List<CliLine> leaving);
}
