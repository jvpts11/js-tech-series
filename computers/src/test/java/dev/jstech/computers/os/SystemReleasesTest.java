/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A distribution says the release its packages are of, or that it has none and rolls on. */
class SystemReleasesTest {

    @Test
    void file_saysTheReleaseTheMirrorsPackagesAreOf() {
        assertEquals("NAME=\"Debian\"\nID=debian\nVERSION=\"12\"\nVERSION_ID=\"12\"\nPRETTY_NAME=\"Debian 12\"\n",
                SystemReleases.file("debian", "Debian"));
    }

    @Test
    void file_ofARollingDistributionHasNoRelease() {
        final String arch = SystemReleases.file("arch", "Arch Linux");

        assertTrue(arch.contains("BUILD_ID=rolling"), arch);
        assertTrue(!arch.contains("VERSION"), arch);
    }
}
