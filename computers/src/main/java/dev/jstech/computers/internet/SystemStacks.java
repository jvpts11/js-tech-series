/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Set;

/**
 * What each system's network stack has, as its original's had: the old systems knew no IPv6 and kept no firewall.
 * Systems are named by their id's path; a system not named here has both.
 */
public final class SystemStacks {

    /* Their originals had no IPv6 stack: MS-DOS and its network client, Windows 95, System 7, Mac OS 9, System V. */
    private static final Set<String> IPV4_ONLY = Set.of("mc_dos", "mc_net", "frames_95", "quince_system",
            "quince_os_9", "unix", "solarix_2");
    /* Their originals kept no firewall of their own (Solaris before 10 had none built in). */
    private static final Set<String> NO_FIREWALL = Set.of("mc_dos", "mc_net", "frames_95", "quince_system",
            "quince_os_9", "unix", "solarix_2", "solarix_8", "solarix_9");

    private SystemStacks() {
    }

    /** Whether the system {@code osPath} has an IPv6 stack. */
    public static boolean ipv6(final String osPath) {
        return !IPV4_ONLY.contains(osPath);
    }

    /** Whether the system {@code osPath} has a firewall of its own. */
    public static boolean firewall(final String osPath) {
        return !NO_FIREWALL.contains(osPath);
    }
}
