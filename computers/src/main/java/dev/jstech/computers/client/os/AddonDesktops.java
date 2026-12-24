/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.WindowKeys;
import net.minecraft.resources.ResourceLocation;

/** What other mods' programs ask of a desktop (computers/docs/design/api.md), put with the desktop's own requests. */
public final class AddonDesktops {

    private AddonDesktops() {
    }

    public static void openFile(final IHostAddress computer, final String path) {
        DesktopRequests.openOn(computer, new OpenRequest.Written(path, false));
    }

    public static void openFolder(final IHostAddress computer, final String path) {
        DesktopRequests.openOn(computer, new OpenRequest.Written(path, true));
    }

    public static void openProgram(final IHostAddress computer, final ResourceLocation program) {
        DesktopRequests.openOn(computer, new OpenRequest.Program(WindowKeys.of(program)));
    }

    public static void filesChanged() {
        FilesApps.diskChanged();
    }
}
