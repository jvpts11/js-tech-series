/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.BroughtTrayIcon;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/** The pictures programs keep in the trays of the desktops, registered from client setup. */
@ApiStatus.Experimental
public final class TrayPrograms {

    private TrayPrograms() {
    }

    /** Adds {@code program} to every tray, after the system's own and those registered before it. */
    public static void register(final ITrayProgram program) {
        BroughtTrayIcon.register(Objects.requireNonNull(program, "program"));
    }
}
