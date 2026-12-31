/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import java.util.Set;

/**
 * How one program was set up on a machine: the parts it went without, the folder it is in, and what it takes on the
 * disk. A program installed before setups asked anything has nothing written down: it is whole, where the system puts
 * it, and weighs nothing it did not weigh then.
 *
 * @param leftOut the parts it went without, by {@link ProgramPart#id()}
 * @param folder  the folder it is in, from the volume's root with forward slashes, or empty for the usual one
 * @param sizeMb  what it takes on the disk
 * @param loose   whether a Preinstaller wrote it onto a disk by itself, when no computer was there to say whether it
 *                could run it, so the one it is in says so as it is opened
 */
public record InstalledCopy(Set<String> leftOut, String folder, int sizeMb, boolean loose) {

    /** A program with every part it has, where the system puts it. */
    public static final InstalledCopy WHOLE = new InstalledCopy(Set.of(), "", 0);

    public InstalledCopy {
        leftOut = Set.copyOf(leftOut);
        folder = folder == null ? "" : folder;
        sizeMb = Math.max(0, sizeMb);
    }

    /** One a computer's own setup put in, which asked the computer first. */
    public InstalledCopy(final Set<String> leftOut, final String folder, final int sizeMb) {
        this(leftOut, folder, sizeMb, false);
    }

    /** Whether that part is there. */
    public boolean has(final String part) {
        return !this.leftOut.contains(part);
    }
}
