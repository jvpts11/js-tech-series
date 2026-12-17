/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.framer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The Frames programs Framer runs on a Linux machine (computers/docs/design/operating-systems.md), and the Frames each
 * pretends to be: a program not set sees the default one. A program is told by its id, the default by
 * {@link #DEFAULT}.
 *
 * <p>Pure: a settings line holds each program.
 */
public final class FramerPrograms {

    /** The settings name the programs are kept under. */
    public static final String KEY = "framer.programs";
    /** The line of the default every program not set sees. */
    public static final String DEFAULT = "default";

    private static final char FIELD = '\u001F';

    private FramerPrograms() {
    }

    /** The Frames a program can be told it runs on, each the desktop it is drawn as and the name it shows. */
    public enum Version {
        FRAMES_95("frames_95", "Frames 95"), FRAMES_XP("frames_xp", "Frames XP"), FRAMES_7("frames_7", "Frames 7"),
        FRAMES_10("frames_10", "Frames 10");

        private final String desktop;
        private final String shown;

        Version(final String desktop, final String shown) {
            this.desktop = desktop;
            this.shown = shown;
        }

        /** The desktop the program is drawn as, by its id path. */
        public String desktop() {
            return desktop;
        }

        /** The name it shows. */
        public String shown() {
            return shown;
        }

        /** The next in turn, as the version box turns through them. */
        public Version next() {
            final List<Version> order = List.of(values());
            return order.get((order.indexOf(this) + 1) % order.size());
        }

        /** The version a desktop id names, if any. */
        public static Optional<Version> of(final String desktop) {
            for (final Version version : values()) {
                if (version.desktop.equals(desktop)) {
                    return Optional.of(version);
                }
            }
            return Optional.empty();
        }
    }

    /** The programs set and the Frames each sees, the default first, from settings lines. */
    public static Map<String, Version> read(final List<String> lines) {
        final Map<String, Version> out = new LinkedHashMap<>();
        out.put(DEFAULT, Version.FRAMES_XP);
        for (final String line : lines) {
            final String[] parts = line.split(String.valueOf(FIELD), -1);
            if (parts.length == 2) {
                Version.of(parts[1]).ifPresent(version -> out.put(parts[0], version));
            }
        }
        return out;
    }

    /** The settings lines of {@code programs}. */
    public static List<String> write(final Map<String, Version> programs) {
        final List<String> lines = new ArrayList<>();
        programs.forEach((program, version) -> lines.add(program + FIELD + version.desktop()));
        return lines;
    }

    /** The Frames {@code program} sees: its own setting, or the default's. */
    public static Version versionOf(final Map<String, Version> programs, final String program) {
        return programs.getOrDefault(program, programs.getOrDefault(DEFAULT, Version.FRAMES_XP));
    }
}
