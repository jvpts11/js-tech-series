/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The programs each desktop comes with on its panel, by the paths of their ids: what a machine shows until somebody
 * pins or unpins one there. Those it does not have are simply not shown.
 */
public final class DefaultPins {

    /** Every desktop but the three that come with a row of their own. */
    private static final List<String> FILES = List.of("files");
    private static final List<String> GNOME = List.of("fireferret", "files", "software_manager", "messenger",
            "command_prompt", "network_manager", "editor");
    private static final List<String> PLASMA = List.of("fireferret", "files", "command_prompt", "editor",
            "software_manager");
    private static final List<String> CINNAMON = List.of("files", "fireferret", "command_prompt");

    private DefaultPins() {
    }

    /** What {@code desktop} comes with. */
    public static List<String> of(@Nullable final DesktopEnvironmentDef desktop) {
        if (desktop == null) {
            return FILES;
        }
        return switch (desktop.panelStyle()) {
            case GNOME -> GNOME;
            case KDE -> PLASMA;
            case CINNAMON -> CINNAMON;
            default -> FILES;
        };
    }
}
