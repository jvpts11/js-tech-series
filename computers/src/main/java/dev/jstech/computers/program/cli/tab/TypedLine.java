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
import java.util.Locale;
import java.util.Set;

/**
 * A line being typed.
 *
 * @param text  what is on it
 * @param caret how many of its characters are before the caret
 */
public record TypedLine(String text, int caret) {

    /**
     * Whether the caret is past the line's first word and that word is one of {@code verbs}, which are in small
     * letters: what a terminal asks of a line it would not send to the machine at all.
     */
    public boolean follows(final Set<String> verbs) {
        final List<CliTokenizer.Placed> words = CliTokenizer.placed(this.text);
        return !words.isEmpty() && words.getFirst().end() < this.caret
                && verbs.contains(words.getFirst().token().text().toLowerCase(Locale.ROOT));
    }
}
