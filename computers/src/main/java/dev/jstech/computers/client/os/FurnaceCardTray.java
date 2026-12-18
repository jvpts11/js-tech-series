/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** The Furnace Card at work, in its own colours, while it is smelting: a picture rather than a status mask. */
final class FurnaceCardTray implements ITrayIcon {

    /** The one the tray holds. */
    static final FurnaceCardTray INSTANCE = new FurnaceCardTray();

    private static final String FURNACE_CARD = "furnace_card";
    /** A program's tray picture, drawn at its own size. */
    private static final int SIZE = 16;

    private FurnaceCardTray() {
    }

    @Override
    public boolean shown(final DesktopState desktop) {
        return desktop.furnaceSmelting();
    }

    @Override
    public int width(final DesktopState desktop) {
        return SIZE;
    }

    @Override
    public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                     final int textColor) {
        final ResourceLocation furnace = SkinSprites.find("device", FURNACE_CARD, FURNACE_CARD, desktop.iconSet());
        if (SkinSprites.exists(furnace)) {
            SkinSprites.draw(g, furnace, x, panelY + (DesktopScreen.TASKBAR_H - SIZE) / 2, SIZE, SIZE, SIZE);
        }
    }
}
