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
import org.jetbrains.annotations.ApiStatus;

/**
 * A terminal of a computer that belongs to a mod's program, standing in a folder of its own, as each terminal window on
 * a desktop does. What runs in it takes nobody else's prompt, and nothing anybody else runs takes this one.
 *
 * <p>While something stands in front of this prompt, an installer or a program that reads what is typed, no line
 * typed here reaches the shell: {@link #type} hands the line to whatever stands there, as at a real terminal, and
 * {@link #busy} says so beforehand.
 *
 * <p>A line does what it would do typed by hand, so whatever writes lines by itself on a player's computer asks the
 * player first.
 */
public interface IPrompt {

    /** The prompt as the computer writes it now, with the folder this window stands in: {@code C:\NOTES>}. */
    CliLine prompt();

    /**
     * Types a line and answers with what it printed at once. What a tool the line left running prints afterwards goes
     * on this terminal, where {@link #terminal} reads it.
     */
    CommandAnswer type(String line);

    /**
     * Types a line and follows it to its end, for a program that needs all that came of it: what it printed and
     * nothing of anybody else's, and whether it finished. Nothing is typed while {@link #busy}, and the line then ends
     * at once as one that failed.
     */
    @ApiStatus.Experimental
    ITypedLine run(String line);

    /**
     * Gives this window up: a transaction left open on the network's databases by what was typed in it is undone, and
     * the database it was using is let go. The next line typed at it begins afresh.
     */
    @ApiStatus.Experimental
    void leave();

    /**
     * Has this window stand in {@code folder}, as {@code cd} would, but with nothing typed: a folder's name is only a
     * name here, whatever marks of the shell's it holds. Whether there is such a folder to stand in.
     */
    @ApiStatus.Experimental
    boolean standIn(String folder);

    /**
     * Whether {@code word} is a command of this computer's own, which a line that begins with it always runs. Any
     * other word may run a file of that name, a script say, from the folder this window stands in.
     */
    @ApiStatus.Experimental
    boolean knows(String word);

    /** Every word this computer knows as a command of its own, in lower case and in order, each once. */
    @ApiStatus.Experimental
    List<String> commands();

    /** Whether something stands in front of the prompt, so a line typed now would not reach the shell. */
    boolean busy();

    /** Whether what stands there has asked something and waits for the answer. */
    boolean asking();

    /** Ctrl+C: stops what stands in front of the prompt, with whatever it had not finished left undone. */
    void interrupt();

    /** The last lines this terminal printed since the computer started, the oldest first. */
    List<CliLine> terminal();
}
