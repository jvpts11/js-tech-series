/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.List;

/**
 * The pictures programs put in the tray (computers/docs/design/operating-systems.md), after the system's own: each
 * says when it stands there, so a tray lists only those with something to show. The mod's own come registered; a
 * program adds its own once, as the game starts.
 */
final class TrayIcons {

    private static final List<ITrayIcon> PROGRAMS = new ArrayList<>(List.of(FurnaceCardTray.INSTANCE,
            UpdateShieldTray.INSTANCE, ModemLights.INSTANCE));

    private TrayIcons() {
    }

    /** Adds {@code icon} to every tray, after those already there. */
    static void register(final ITrayIcon icon) {
        if (!PROGRAMS.contains(icon)) {
            PROGRAMS.add(icon);
        }
    }

    /** The programs' pictures, in the order they stand. */
    static List<ITrayIcon> programs() {
        return List.copyOf(PROGRAMS);
    }
}
