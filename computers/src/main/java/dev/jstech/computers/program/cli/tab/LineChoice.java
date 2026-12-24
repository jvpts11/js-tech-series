/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

/**
 * One way a half-typed word can be finished.
 *
 * @param word   the whole word, with no quotes, a folder with its separator at the end
 * @param goesOn whether more of the same word is to be typed after it, as after a folder; no space follows it then
 * @param shown  what a list of the choices calls it: the last name of a path, a process's number with its name
 */
public record LineChoice(String word, boolean goesOn, String shown) {

    /** A finished word that shows as itself. */
    public LineChoice(final String word) {
        this(word, false, word);
    }
}
