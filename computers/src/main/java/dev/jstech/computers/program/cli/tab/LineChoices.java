/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.program.cli.CliTokenizer;
import java.util.List;

/**
 * What a machine answers when it is asked how the word at the caret can be finished.
 *
 * @param start   where that word begins in the line, its opening quote included
 * @param end     just past where it ends, which may be past the caret
 * @param quote   the quote the word was typed in, or {@link CliTokenizer#NO_QUOTE}
 * @param shared  the beginning every way of finishing it shares, when that is more than was typed; else empty
 * @param choices the ways of finishing it, in the order Tab goes round them
 * @param total   how many there are in all, which is more than {@code choices} holds when they were too many to send
 * @param listed  whether they are shown under the line while Tab goes round them
 */
public record LineChoices(int start, int end, char quote, String shared, List<LineChoice> choices, int total,
                          boolean listed) {

    /** Nothing fits. */
    public static final LineChoices NONE =
            new LineChoices(0, 0, CliTokenizer.NO_QUOTE, "", List.of(), 0, false);

    public LineChoices {
        choices = List.copyOf(choices);
    }

    /** Whether nothing fits. */
    public boolean isEmpty() {
        return this.choices.isEmpty();
    }
}
