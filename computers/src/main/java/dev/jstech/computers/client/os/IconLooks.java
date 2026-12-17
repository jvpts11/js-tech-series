/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.Platform;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The desktops that drew icons of their own over a face they share with another: Frames 12 over Frames 11's,
 * quinceOS 30 over Quince OS X's, OpenWindows and CTWM over CDE's, and GNOME on Solarix in Sun's Blueprint theme.
 * A picture a set has no file for is taken from the set it grew out of.
 */
final class IconLooks {

    /* The desktops with a set of their own wherever they run. */
    private static final Map<String, String> BY_DESKTOP = Map.of("jsc:frames_12", "frames_12",
            "jsc:quinceos_30", "quinceos_30", "jsc:openwindows", "openwindows", "jsc:ctwm", "ctwm");
    /* The sets a family dressed a desktop in: Solarix's GNOME, in Sun's Blueprint. */
    private static final Map<Platform, Map<String, String>> BY_FAMILY = new EnumMap<>(Map.of(Platform.SOLARIX,
            Map.of("jsc:gnome", "solarix_blueprint")));

    private IconLooks() {
    }

    /** The icon set {@code desktopId} draws with on {@code platform}, or null for its face's own. */
    @Nullable
    static String of(final ResourceLocation desktopId, @Nullable final Platform platform) {
        final String desktop = desktopId.toString();
        final String own = BY_DESKTOP.get(desktop);
        if (own != null || platform == null) {
            return own;
        }
        final Map<String, String> family = BY_FAMILY.get(platform);
        return family == null ? null : family.get(desktop);
    }
}
