/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.program.cli.CliLine;
import java.util.List;

/**
 * A window of a computer's prompt that belongs to a mod's program, standing in a folder of its own, as each terminal
 * window on a desktop does.
 *
 * <p>A computer has one keyboard. While something stands in front of its prompt, an installer or a program that
 * reads what is typed, no line reaches the shell from any window: {@link #type} hands the line to whatever stands
 * there, as at a real terminal, and {@link #busy} says so beforehand.
 *
 * <p>A line does what it would do typed by hand, so whatever writes lines by itself on a player's computer asks the
 * player first.
 */
public interface IPrompt {

    /** The prompt as the computer writes it now, with the folder this window stands in: {@code C:\NOTES>}. */
    CliLine prompt();

    /**
     * Types a line and answers with what it printed at once. What a tool the line left running prints afterwards goes
     * on the computer's terminal, where {@link #terminal} reads it.
     */
    CommandAnswer type(String line);

    /** Whether something stands in front of the prompt, so a line typed now would not reach the shell. */
    boolean busy();

    /** Whether what stands there has asked something and waits for the answer. */
    boolean asking();

    /** Ctrl+C: stops what stands in front of the prompt, with whatever it had not finished left undone. */
    void interrupt();

    /** The last lines the computer's terminal printed since it started, the oldest first. */
    List<CliLine> terminal();
}
