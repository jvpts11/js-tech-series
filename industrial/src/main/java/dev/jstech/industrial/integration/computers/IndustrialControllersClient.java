/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Industrial.
 */
package dev.jstech.industrial.integration.computers;

import dev.jstech.computers.api.client.DesktopApps;

/**
 * The Industrial Controller Computers on a player's game: their program's window. The computers themselves J's
 * Computers draws, as every computer a mod brings, from this mod's models.
 */
final class IndustrialControllersClient {

    private IndustrialControllersClient() {
    }

    /** Gives the Machine Monitor its window; through the guard, from the mod's client entry point. */
    static void listen() {
        DesktopApps.register(MachineMonitor.ID, false,
                (host, monitor, desktop) -> new MachineMonitorProgram(host, desktop));
    }
}
