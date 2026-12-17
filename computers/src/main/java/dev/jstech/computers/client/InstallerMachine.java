/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.text.GameText;

/**
 * What an installer that draws its own pages knows of the machine it runs on, as the firmware last described it.
 *
 * @param isaName  the processor's instruction set by name, "x86-64"
 * @param bits     how wide it is; a machine not described yet is taken for a 64-bit one until it is
 * @param level    the level of the x86-64 line it runs, "x86-64-v4", or empty off that line
 * @param name     the machine's own name
 * @param cpu      the processor by model
 * @param memoryMb the memory counted over its modules
 */
record InstallerMachine(String isaName, int bits, String level, String name, String cpu, int memoryMb) {

    /** The machine as that firmware description gives it; nothing described yet reads as an unknown 64-bit one. */
    static InstallerMachine of(final FirmwareStatePayload.Machine m) {
        return new InstallerMachine(m.cpuArch(), m.cpuBits() == 0 ? 64 : m.cpuBits(), m.cpuLevel(),
                GameText.resolve(m.name()), GameText.resolve(m.cpuName()), m.ramMb());
    }
}
