/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.menu.DesktopMenu;
import org.jetbrains.annotations.Nullable;

/**
 * What a desktop is drawn on: the screen a player opens at a monitor, or anything else that shows one, such as a
 * monitor's face drawn in the world. The desktop asks it only the few things that differ between the two, so all the
 * rest of a desktop works the same whether anyone has its screen open or not.
 */
interface DesktopSurface {

    /** How wide the surface is, in the game's screen pixels; the monitor's glass is centred in it. */
    int surfaceWidth();

    int surfaceHeight();

    /**
     * How wide the glass of the screen it is shown on asks the desktop to be: the usual width on a monitor alone, more
     * on monitors joined into a wide one (computers/docs/design/peripherals.md).
     */
    default int glassAsks() {
        return MonitorGlass.WIDTH;
    }

    /**
     * The container that carries the player's inventory into a window that has an inventory zone, or null for a
     * surface that has none, where such a window shows its zone empty.
     */
    @Nullable
    DesktopMenu container();

    /** Leaves the desktop without touching the machine, which is what logging off is. */
    void leave();

    /**
     * Whether the desktop fills the whole surface with no monitor round it: a remote session's desktop drawn in a
     * window of another's (computers/docs/design/programs.md) is the far screen itself, framed by the window.
     */
    default boolean bareGlass() {
        return false;
    }

    /**
     * Whether the desktop hangs in the air with no monitor round it, held there by the player's augmented reality
     * glasses (computers/docs/design/peripherals.md): smaller than a monitor's glass, in the glasses' own frame.
     */
    default boolean inTheAir() {
        return false;
    }

    /**
     * Whether what happens on this desktop moves on the way: on the player's screen it does; a monitor's face in the
     * world shows each thing where it ends, since nobody is there to watch it go.
     */
    default boolean moves() {
        return true;
    }

    /**
     * Whether the desktop draws the player's pointer over the glass in its own system's cursors: on the player's
     * screen when the player has not switched that off; never on a monitor's face, where nobody is pointing.
     */
    default boolean ownPointer() {
        return false;
    }

    /**
     * Whether the desktop is used by touching it on a touch monitor's glass, where a system with a touch keyboard puts
     * it up for typing: only the screen a player's game holds on such a glass is.
     */
    default boolean touched() {
        return false;
    }

    /**
     * Whether the desktop fills the game's window, where a recipe viewer keeps a button in each bottom corner: only the
     * screen a player opens at a monitor does. A monitor's face in the world, and a screen held on a touch monitor's
     * glass, are drawn on an area just bigger than the glass, and the picture shown on the monitor is the glass
     * centred on that area.
     */
    default boolean fillsGameWindow() {
        return false;
    }
}
