/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A picture in a panel's tray (computers/docs/design/operating-systems.md): the system's own, the network, the speaker
 * and the memory, and those programs put there while they have something to show, the Furnace Card at work, Mint's
 * update shield, the modem's lights while a call is up. The tray lays them out in its order and draws each.
 */
interface ITrayIcon {

    /** Whether it stands in the tray of {@code desktop} now. */
    boolean shown(DesktopState desktop);

    /** How wide it runs in the tray of {@code desktop}. */
    int width(DesktopState desktop);

    /**
     * Draws it with its left at {@code x} on the panel band that starts at {@code panelY}, in the panel's
     * {@code textColor} where it takes the panel's tone.
     */
    void draw(GuiGraphics g, DesktopState desktop, int x, int panelY, int textColor);

    /** The lines its tip shows while the pointer rests on it; none leaves the tray's own tip. */
    default List<String> tip(final DesktopState desktop) {
        return List.of();
    }

    /** It was clicked with the left button: whether it did something, as a picture another mod brought does. */
    default boolean clicked(final DesktopState desktop) {
        return false;
    }
}
