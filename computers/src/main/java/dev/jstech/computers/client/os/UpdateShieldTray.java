/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Linux Mint's Update Manager, only while there are updates: its shield with the orange dot, which opens it. */
final class UpdateShieldTray implements ITrayIcon {

    /** The one the tray holds. */
    static final UpdateShieldTray INSTANCE = new UpdateShieldTray();
    /** The program it opens. */
    static final ResourceLocation UPDATE_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "update_manager");

    private static final ResourceLocation SHIELD =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/tray/update_shield.png");
    private static final int W = 16;
    private static final int H = 18;

    private UpdateShieldTray() {
    }

    @Override
    public boolean shown(final DesktopState desktop) {
        return desktop.showsUpdateShield();
    }

    @Override
    public int width(final DesktopState desktop) {
        return W;
    }

    @Override
    public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                     final int textColor) {
        final int y = panelY + (DesktopScreen.TASKBAR_H - H) / 2;
        Draw.blended(() -> g.blit(SHIELD, x, y, 0.0F, 0.0F, W, H, W, H));
    }
}
