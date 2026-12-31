/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Map;

/**
 * Which release of itself a Linux distribution is, by its id: the one the Mirror's repositories are of, so what a
 * machine says it runs and what its package manager reads packages for are the same thing. The distributions that have
 * no releases, and only ever go on, say that instead of a number.
 *
 * <p>Pure: no part of the game.
 */
public final class SystemReleases {

    private static final Map<String, String> BY_ID = Map.of("debian", "12", "ubuntu", "24.04", "linux_mint", "22",
            "fedora", "40", "nixos", "24.05");

    private SystemReleases() {
    }

    /** The release of the system with that id, or empty for one that has none. */
    public static String of(final String systemId) {
        return BY_ID.getOrDefault(systemId, "");
    }

    /** What /etc/os-release holds of a system: its name, its id and its release, or that it only ever rolls on. */
    public static String file(final String systemId, final String name) {
        final String release = of(systemId);
        return "NAME=\"" + name + "\"\nID=" + systemId + "\n" + (release.isEmpty()
                ? "PRETTY_NAME=\"" + name + "\"\nBUILD_ID=rolling\n"
                : "VERSION=\"" + release + "\"\nVERSION_ID=\"" + release + "\"\nPRETTY_NAME=\"" + name + " " + release
                        + "\"\n");
    }
}
