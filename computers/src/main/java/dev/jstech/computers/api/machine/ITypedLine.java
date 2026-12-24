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
 * A line a program typed at a prompt, followed to its end: what that line printed and nothing else that came out at
 * the computer meanwhile (another program's lines, a setup somebody began), whether or not anybody is near to see it,
 * and how it ended.
 */
@ApiStatus.Experimental
public interface ITypedLine {

    /** Where a line has got to. */
    enum End {
        /** What it started is still in front of the prompt. */
        GOING,
        /** It is over, and nothing went wrong. */
        DONE,
        /** It is over, and it, or what it started, said something went wrong. */
        FAILED,
        /** It was stopped before it finished: by Ctrl+C, by the computer going off, or by {@link #stop}. */
        STOPPED
    }

    /** Where it has got to now. */
    End end();

    /** What it printed so far, the oldest first; a line drawn over another (a bar that grows) stands once. */
    List<CliLine> printed();

    /** Whether what it started waits for somebody to type an answer. */
    boolean asking();

    /** Stops what it started, and that alone; nothing when it is over. */
    void stop();
}
