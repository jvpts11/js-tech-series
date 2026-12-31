/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class LiveArchTest {

    @Test
    void in_theX86KeepsItsOwnWords() {
        final LiveTurn turn = LiveTurn.said("Installing for x86_64-efi platform.");
        assertSame(turn, LiveArch.in(turn, "x86_64"));
    }

    @Test
    void in_anotherProcessorNamesItself() {
        assertEquals("Installing for arm64-efi platform.",
                LiveArch.in(LiveTurn.said("Installing for x86_64-efi platform."), "aarch64").text());
        assertEquals("checking host system type... sparc64-unknown-linux-gnu",
                LiveArch.said("checking host system type... x86_64-pc-linux-gnu", "sparc64"));
        assertEquals("  BUILD   arch/ia64/boot/vmlinux.gz", LiveArch.said("  BUILD   arch/x86/boot/bzImage", "ia64"));
    }

    @Test
    void typed_aKernelNamedAfterTheProcessorIsReadAsTheStepsKnowIt() {
        assertEquals("ls /boot/vmlinuz-6.6.21-gentoo-x86_64",
                LiveArch.typed("ls /boot/vmlinuz-6.6.21-gentoo-aarch64", "aarch64"));
        assertEquals("cat aarch64.txt", LiveArch.typed("cat aarch64.txt", "aarch64"));
    }
}
