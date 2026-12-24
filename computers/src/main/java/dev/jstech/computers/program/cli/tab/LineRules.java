/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * How the shell of one system writes a line, as far as finishing a word of it goes.
 *
 * @param separator   what stands between the folders of a path, and after a folder that is finished
 * @param ignoresCase whether a name is the same one in capitals or in small letters
 * @param listed      whether the names that fit are shown under the line while Tab goes round them
 */
public record LineRules(char separator, boolean ignoresCase, boolean listed) {

    /* The systems whose disks tell no capital from a small letter. Every other one is a Unix, which does. */
    private static final Set<Platform> CASELESS =
            EnumSet.of(Platform.MC_DOS, Platform.FRAMES, Platform.MC_NET, Platform.QUINCE);
    /* The systems whose own prompt went round the names one at a time and never showed them. */
    private static final Set<Platform> UNLISTED = EnumSet.of(Platform.MC_DOS, Platform.FRAMES);

    /** The rules of the shell a line typed at {@code computer} goes to. */
    public static LineRules of(final ICliComputer computer) {
        final Platform platform = computer.platform();
        // A live medium's shell is a Unix's, whatever system the disk under it still holds.
        final boolean unix = computer.liveInstall() != null || computer.shellFamily() == ShellFamily.POSIX;
        return new LineRules(unix ? '/' : '\\', CASELESS.contains(platform), !UNLISTED.contains(platform));
    }

    /** Whether {@code word} begins with what is typed. */
    public boolean begins(final String word, final String typed) {
        return word.regionMatches(this.ignoresCase, 0, typed, 0, typed.length());
    }

    /** The longest beginning all of {@code words} share, as the first of them writes it; empty for no words. */
    public String shared(final List<String> words) {
        if (words.isEmpty()) {
            return "";
        }
        final String first = words.getFirst();
        int same = first.length();
        for (final String word : words) {
            same = Math.min(same, word.length());
            int at = 0;
            while (at < same && this.same(first.charAt(at), word.charAt(at))) {
                at++;
            }
            same = at;
        }
        // Never half of a character written in two halves.
        if (same > 0 && Character.isHighSurrogate(first.charAt(same - 1))) {
            same--;
        }
        return first.substring(0, same);
    }

    /** Whether what divides a path into folders here is that character: a DOS path takes either stroke. */
    public boolean divides(final char c) {
        return c == '/' || c == this.separator;
    }

    /** Whether the shell is of the family whose paths start at a drive's letter. */
    public boolean lettered() {
        return this.separator != '/';
    }

    private boolean same(final char one, final char other) {
        return one == other || this.ignoresCase && Character.toLowerCase(one) == Character.toLowerCase(other);
    }
}
