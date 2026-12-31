/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the Preinstaller's console, and the large one's, say on their screens while they work
 * (computers/docs/design/survival.md): the job, the firmware's bar, the system's and the programs', and that it is
 * done.
 */
@TextHolder
public final class PreinstallerTexts {

    public static final TextKey COMPUTER = TextKey.of("jsc.preinstaller.screen.computer", "COMPUTER");
    public static final TextKey MOTHERBOARD = TextKey.of("jsc.preinstaller.screen.motherboard", "MOTHERBOARD");
    public static final TextKey DISK = TextKey.of("jsc.preinstaller.screen.disk", "DISK");
    public static final TextKey FIRMWARE = TextKey.of("jsc.preinstaller.screen.firmware", "FIRMWARE");
    public static final TextKey SYSTEM = TextKey.of("jsc.preinstaller.screen.system", "SYSTEM");
    public static final TextKey DONE = TextKey.of("jsc.preinstaller.screen.done", "DONE");
    /* The large one's: what is docked, a third bar, and each of its disks. */
    public static final TextKey WAITING = TextKey.of("jsc.preinstaller.screen.waiting", "WAITING");
    public static final TextKey MAINFRAME = TextKey.of("jsc.preinstaller.screen.mainframe", "MAINFRAME");
    public static final TextKey SUBFRAME = TextKey.of("jsc.preinstaller.screen.subframe", "SUBFRAME");
    public static final TextKey GATEWAY = TextKey.of("jsc.preinstaller.screen.gateway", "GATEWAY");
    public static final TextKey PROGRAMS = TextKey.of("jsc.preinstaller.screen.programs", "PROGRAMS");
    public static final TextKey DRIVE = TextKey.of("jsc.preinstaller.screen.drive", "D%s");

    private PreinstallerTexts() {
    }
}
