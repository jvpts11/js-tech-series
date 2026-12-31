/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

/**
 * One end of an scp line: {@code [user@]host:path} for another computer's file, or a path of this one. A drive's letter
 * before a colon is a drive and no host, as Frames' own scp reads it; an IPv6 address is written in square brackets.
 *
 * @param host the computer the file is on, empty for this one
 * @param path the file's path there, empty for the home folder of the account
 */
public record ScpPath(String host, String path) {

    /** What {@code typed} names. */
    public static ScpPath parse(final String typed) {
        final int account = typed.indexOf('@');
        final int bracket = typed.indexOf('[');
        if (bracket >= 0 && bracket == account + 1) {
            final int close = typed.indexOf("]:", bracket);
            if (close > 0) {
                return new ScpPath(typed.substring(bracket + 1, close), typed.substring(close + 2));
            }
        }
        final int colon = typed.indexOf(':');
        final int slash = firstSlash(typed);
        // A colon after a slash is part of a name; one after a single letter is a drive.
        if (colon <= 0 || slash >= 0 && slash < colon || colon == 1 && Character.isLetter(typed.charAt(0))) {
            return new ScpPath("", typed);
        }
        return new ScpPath(typed.substring(account >= 0 && account < colon ? account + 1 : 0, colon),
                typed.substring(colon + 1));
    }

    private static int firstSlash(final String typed) {
        final int slash = typed.indexOf('/');
        final int back = typed.indexOf('\\');
        return slash < 0 ? back : back < 0 ? slash : Math.min(slash, back);
    }
}
