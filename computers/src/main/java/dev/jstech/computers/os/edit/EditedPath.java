/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit;

import dev.jstech.computers.os.media.MediaVolume;

/**
 * The name an editor that has the terminal knows its file by: the whole path from the root of the system's disk, and
 * for a file that is not there, what says which set of files it belongs to before it. That is another drive's key
 * ({@code media:12/notes.txt}), a far machine's name ({@code ssh@server:etc/hosts}), another machine's share or a
 * by-hand install's own files. A file the editor names beside the one it has open is in the same set.
 *
 * <p>Pure, with no Minecraft types, so where a name leads is unit-tested.
 *
 * @param set  what says which set of files it is of, up to where the path in it begins; empty for the system's disk
 * @param path the path in that set, as it is written after it
 */
public record EditedPath(String set, String path) {

    /* What a share of another machine is under; its host and its own name stand before the path in it. */
    private static final String SHARE = "net:";
    private static final int SHARE_NAMES = 2;

    /** Reads a name an editor asks the machine for its file by. */
    public static EditedPath of(final String name) {
        final int colon = name.indexOf(':');
        final int slash = name.indexOf('/');
        final int scheme = colon >= 0 && (slash < 0 || colon < slash) ? colon + 1 : 0;
        // A far machine's file is named as that machine names it, so it may be on another drive of its own.
        final int volume = name.startsWith(MediaVolume.PREFIX) ? 0 : scheme;
        final int from = name.startsWith(MediaVolume.PREFIX, volume) ? pastNames(name, volume, 1)
                : name.startsWith(SHARE) ? pastNames(name, 0, SHARE_NAMES) : scheme;
        return new EditedPath(name.substring(0, from), name.substring(from));
    }

    /**
     * The name of a file typed at an editor that has {@code open} open: one from the root is at the root of the same
     * set of files, and any other is a neighbour of the open file.
     */
    public static String beside(final String open, final String typed) {
        final EditedPath here = of(open);
        if (typed.startsWith("/")) {
            // A volume's key ends in the stroke its paths begin after; every other set writes a path's own.
            return here.set.endsWith("/") ? here.set + typed.replaceFirst("^/+", "") : here.set + typed;
        }
        return here.set + here.path.substring(0, here.path.lastIndexOf('/') + 1) + typed;
    }

    /**
     * A file's path as an editor shows it: what was typed, without whatever says which set of files it belongs to,
     * which is the machine's business and not something anybody typed.
     */
    public static String shown(final String name) {
        final EditedPath read = of(name);
        return read.set.startsWith(SHARE) ? name.substring(SHARE.length()) : read.path;
    }

    /* Where the path begins past {@code names} names after the mark at {@code mark}, or the end for fewer of them. */
    private static int pastNames(final String name, final int mark, final int names) {
        int at = name.indexOf(':', mark);
        for (int i = 0; i < names; i++) {
            at = name.indexOf('/', at + 1);
            if (at < 0) {
                return name.length();
            }
        }
        return at + 1;
    }
}
