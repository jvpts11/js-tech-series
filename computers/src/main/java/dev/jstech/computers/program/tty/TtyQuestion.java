/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.tty;

import dev.jstech.computers.program.cli.CliLine;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a tool has stopped to ask: the words it asks in, whether the answer is to be kept off the glass, and whether
 * it is answered by a key alone.
 *
 * <p>The words stand where the prompt would, since that is where a real tool puts them. An answer kept off
 * the glass is a password: typed, taken, and never shown, not even as dots. A question answered by a key is one
 * like "Press Q to stop": each key goes to the tool the moment it is pressed, no line is typed and nothing is shown,
 * as a program that reads the raw keyboard has it.
 */
@ApiStatus.Experimental
public record TtyQuestion(CliLine text, boolean masked, boolean key) {

    /** A question answered with a line, shown as it is typed or, when {@code masked}, kept off the glass. */
    public TtyQuestion(final CliLine text, final boolean masked) {
        this(text, masked, false);
    }
}
