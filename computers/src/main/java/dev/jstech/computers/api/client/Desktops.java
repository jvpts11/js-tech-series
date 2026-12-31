/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.AddonDesktops;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a program asks of the desktop it is open on, from the client: to open something else, as the player's own
 * double-click does. A desktop that is not the one in front of the player opens nothing.
 */
@ApiStatus.Experimental
public final class Desktops {

    private Desktops() {
    }

    /**
     * Opens the file at {@code path}, written as the computer's prompt writes it, in the program the player opens its
     * kind with; the player is asked for one when the kind has none.
     */
    public static void openFile(final IHostAddress computer, final String path) {
        AddonDesktops.openFile(computer, path);
    }

    /** Opens the file manager at the folder at {@code path}, written as the computer's prompt writes it. */
    public static void openFolder(final IHostAddress computer, final String path) {
        AddonDesktops.openFolder(computer, path);
    }

    /** Opens the window of the program of that id, when it is installed there. */
    public static void openProgram(final IHostAddress computer, final ResourceLocation program) {
        AddonDesktops.openProgram(computer, program);
    }

    /**
     * Whether what a program is asked to draw now is for a monitor's face in the world, which anybody passing by sees,
     * and not for the screen of a player at the computer. The computer answers nothing a program asks from there, so
     * one draws what it knows and asks for nothing more.
     */
    @ApiStatus.Experimental
    public static boolean seenFromAfar() {
        return OffscreenDesktop.drawingFace();
    }

    /** Tells the open windows that what is on the disk has changed, so what lists its files reads them again. */
    public static void filesChanged() {
        AddonDesktops.filesChanged();
    }
}
