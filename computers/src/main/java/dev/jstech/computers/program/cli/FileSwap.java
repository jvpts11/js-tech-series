/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

/**
 * One file put in the place of another of that name, as DOS's copy and move do once told Yes and a Unix's cp and mv do
 * unasked. The new file lands beside the old one first, under a name of its own, and only then takes its place: a disk
 * with no room for it leaves the old one as it was.
 */
final class FileSwap {

    private FileSwap() {
    }

    /** The last part of {@code path}, whichever way its slashes lean. */
    static String leaf(final String path) {
        return path.substring(Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/')) + 1);
    }

    /** Whether a file stands at {@code path}, asked of its folder's listing, which reads none of its bytes. */
    static boolean taken(final ICliComputer computer, final String path) {
        final String name = leaf(path);
        final String folder = path.substring(0, path.length() - name.length());
        for (final ICliComputer.FsEntry entry : computer.listDisk(folder).entries()) {
            if (!entry.isDir() && entry.name().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /** Puts the file at {@code from} in the place of the one at {@code to}, gone from where it was if {@code move}. */
    static ICliComputer.FsResult replace(final ICliComputer computer, final String from, final String to,
                                         final boolean move) {
        final String name = leaf(to);
        final String beside = to.substring(0, to.length() - name.length()) + (name.startsWith("~") ? "_" : "~")
                + name.substring(1);
        // Between two drives, or two machines, nothing is moved under another name: it is copied, and the first goes.
        final boolean moved = move && computer.moveTo(from, beside).ok();
        final ICliComputer.FsResult landed = moved ? ICliComputer.FsResult.ok("")
                : computer.copyPath(from, beside);
        if (!landed.ok()) {
            return landed;
        }
        final ICliComputer.FsResult gone = computer.deleteFile(to);
        if (!gone.ok()) {
            if (moved) {
                computer.moveTo(beside, from);
            } else {
                computer.deleteFile(beside);
            }
            return gone;
        }
        if (move && !moved) {
            computer.deleteFile(from);
        }
        return computer.renamePath(beside, name);
    }
}
