/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

/** What a line of a setup's menu does. */
public enum SetupCommand {
    BOOT,
    TUNING,
    STORAGE,
    SYSTEM,
    CARDS,
    HEALTH,
    /** Puts the pages back to the board's own settings; nothing is kept until the setup is saved. */
    DEFAULTS,
    /** Installs a system from whatever installer the machine has. */
    INSTALL,
    /** Opens the boot devices, to choose the disk to format. */
    FORMAT,
    /** Asks the network's Mirror for a system. */
    NETWORK,
    /** Keeps what was changed and leaves. */
    SAVE,
    /** Leaves, changing nothing. */
    LEAVE
}
