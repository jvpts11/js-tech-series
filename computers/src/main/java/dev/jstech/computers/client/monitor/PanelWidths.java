/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * How wide what a screen shows is: as wide as the glass of the monitors it stands on asks for, when they are joined
 * into one, and the usual width on anything else, a monitor alone, a notebook or a tablet.
 */
public final class PanelWidths {

    private PanelWidths() {
    }

    /** How wide the desktop of the screen at {@code screen} is, in the desktop's own pixels. */
    public static int desktopAt(@Nullable final IHostAddress screen) {
        return screen == null ? MonitorGlass.WIDTH : desktopAt(screen.blockPos());
    }

    /** The same, for the monitor at {@code pos}, whichever of a joined screen it is. */
    public static int desktopAt(@Nullable final BlockPos pos) {
        final ClientLevel level = Minecraft.getInstance().level;
        return pos != null && level != null && level.getBlockEntity(pos) instanceof MonitorBlockEntity monitor
                ? monitor.glass().desktop() : MonitorGlass.WIDTH;
    }
}
