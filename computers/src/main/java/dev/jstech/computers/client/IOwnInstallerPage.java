/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.os.install.InstallerFlow;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * An installer that draws its whole page and takes its own keys, rather than being a frame with pages in it: OpenBSD's
 * questions at the terminal and Linux Mint's window on its live desktop. The installer screen hands it everything.
 */
public interface IOwnInstallerPage {

    /**
     * Takes the installer as the machine now has it.
     *
     * @param samePage whether it is still on the page it was, which keeps what was typed and chosen on it
     */
    void accept(InstallerFlow flow, boolean samePage);

    /** Draws the page over the glass, its top left corner at {@code (x, y)}. */
    void paint(GuiGraphics g, Font font, int x, int y, int ticksDone, int blink, int mouseX, int mouseY);

    /** A key pressed with {@code modifiers} held, other than Escape; answers whether it was taken. */
    boolean key(int key, int modifiers);

    /** A character typed; answers whether it was taken. */
    boolean typed(char letter);

    /** A click at that point of the screen; answers whether it landed on something. */
    boolean click(double mouseX, double mouseY);

    /**
     * Declares what is typed and chosen on the page it is on, which everybody at the machine sees alike, each thing's
     * name after {@code page}.
     */
    default void shares(final String page, final SharedFields fields) {
    }

    /** Escape pressed: closes what is open over the page, or answers false, and the player leaves the monitor. */
    default boolean escape() {
        return false;
    }

    /** The wheel turned, up above zero; answers whether something on the page moved with it. */
    default boolean scrolled(final double delta) {
        return false;
    }

    /** The middle of the thing that goes by that name as the page was last drawn, or null when none does. */
    @Nullable
    default int[] point(final String named) {
        return null;
    }
}
