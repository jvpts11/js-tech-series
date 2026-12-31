/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What a player asked a setup for: the parts of the program and the folder to put it in.
 *
 * @param parts  the parts to put in, by {@link ProgramPart#id()}
 * @param folder the folder, from the volume's root with forward slashes, or empty for the usual one
 */
public record SetupChoice(Set<String> parts, String folder) {

    /** The longest folder a setup takes. */
    public static final int LONGEST_FOLDER = 96;
    private static final String DRIVE = "C:";

    public SetupChoice {
        parts = Set.copyOf(parts);
        folder = folder == null ? "" : folder;
    }

    /** What a setup nobody is asked about puts in: the usual parts, in the usual folder. */
    public static SetupChoice usual(final String programId) {
        return new SetupChoice(ProgramParts.usual(programId), "");
    }

    /** Every part, in the usual folder. */
    public static SetupChoice whole(final String programId) {
        return new SetupChoice(ProgramParts.whole(programId), "");
    }

    /** These parts and what they need, for a program that has parts. */
    public static SetupChoice of(final String programId, final List<String> parts, final String folder) {
        return new SetupChoice(ProgramParts.settled(programId, parts), folder);
    }

    /**
     * The folder a player wrote as Frames writes one ({@code C:\Tools\IQL}), from the volume's root with forward
     * slashes; null when it is none a program can go in: another drive, the root itself, a folder of the system's, a
     * way up, or a name Frames does not take.
     */
    @Nullable
    public static String folder(final String written, final String systemFolder) {
        String path = written.strip().replace('/', '\\');
        if (path.length() > LONGEST_FOLDER) {
            return null;
        }
        if (path.length() >= 2 && path.charAt(1) == ':') {
            if (!path.substring(0, 2).equalsIgnoreCase(DRIVE)) {
                return null;
            }
            path = path.substring(2);
        }
        while (path.startsWith("\\")) {
            path = path.substring(1);
        }
        while (path.endsWith("\\")) {
            path = path.substring(0, path.length() - 1);
        }
        if (path.isEmpty()) {
            return null;
        }
        for (final String name : path.split("\\\\", -1)) {
            if (name.isBlank() || !name.equals(name.strip()) || name.chars().allMatch(c -> c == '.')
                    || name.chars().anyMatch(c -> c < ' ' || ":*?\"<>|".indexOf(c) >= 0)) {
                return null;
            }
        }
        final String root = path.split("\\\\", 2)[0];
        return root.toLowerCase(Locale.ROOT).equals(systemFolder.toLowerCase(Locale.ROOT)) ? null
                : path.replace('\\', '/');
    }

    /** A folder from the volume's root, as Frames writes it. */
    public static String written(final String folder) {
        return DRIVE + "\\" + folder.replace('/', '\\');
    }
}
