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
import java.util.Objects;

/**
 * What a line typed at a computer's prompt printed.
 *
 * @param lines  the lines, in the colours a terminal shows them in; {@link CliLine#text()} is one in plain English
 * @param failed whether the computer answered with an error
 * @param busy   whether something still stands in front of the prompt (an installer, a copy, a program that reads the
 *               keyboard), which goes on after this answer
 */
public record CommandAnswer(List<CliLine> lines, boolean failed, boolean busy) {

    public CommandAnswer {
        lines = List.copyOf(Objects.requireNonNull(lines, "lines"));
    }
}
