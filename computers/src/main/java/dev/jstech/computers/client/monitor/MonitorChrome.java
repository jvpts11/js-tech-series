/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.KvmChannelScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * What every screen opened on a monitor has round it, whichever screen it is: the power strip on the frame's left.
 * Drawn over the finished screen and asked about a click before the screen is, so no screen can draw over it or take
 * its clicks.
 */
public final class MonitorChrome {

    private MonitorChrome() {
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Post.class, MonitorChrome::onRender);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseButtonPressed.Pre.class, MonitorChrome::onClick);
    }

    public static void onRender(final ScreenEvent.Render.Post event) {
        final MonitorFrameStyle.Geometry frame = frameOf(event.getScreen());
        if (frame == null) {
            return;
        }
        final TextKey tip = PowerStrip.render(event.getGuiGraphics(), frame.x(), frame.y(), event.getMouseX(),
                event.getMouseY());
        if (tip != null) {
            final boolean turnsOn = tip == PowerStrip.POWER && event.getScreen() instanceof KvmChannelScreen channels
                    && channels.shownIsOff();
            event.getGuiGraphics().renderTooltip(event.getScreen().getMinecraft().font,
                    GameText.component(turnsOn ? PowerStrip.TURN_ON : tip), event.getMouseX(), event.getMouseY());
        }
    }

    public static void onClick(final ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || !(event.getScreen() instanceof AbstractContainerScreen<?> container)
                || !(container.getMenu() instanceof IMonitorMenu at)) {
            return;
        }
        final MonitorFrameStyle.Geometry frame = frameOf(event.getScreen());
        if (frame != null && PowerStrip.click(event.getMouseX(), event.getMouseY(), frame.x(), frame.y(),
                at.hostAddress(), at.screenAddress())) {
            event.setCanceled(true);
        }
    }

    /* The frame of a screen opened on a monitor, or null for any other screen. */
    @Nullable
    private static MonitorFrameStyle.Geometry frameOf(final Screen screen) {
        if (screen instanceof AbstractComputerScreen<?> computer && computer.getMenu() instanceof IMonitorMenu) {
            return computer.frameBounds();
        }
        if (screen instanceof DesktopScreen desktop) {
            return desktop.frameBounds();
        }
        return null;
    }
}
