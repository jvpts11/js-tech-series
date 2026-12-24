/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.client.ITrayProgram;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Another mod's picture in the tray (computers/docs/design/api.md), standing there as this mod's own do. */
public final class BroughtTrayIcon implements ITrayIcon {

    private final ITrayProgram program;

    /* How tall a tray's picture is, and the widest one a tray gives room to. */
    private static final int H = 11;
    private static final int MOST_W = 16;

    private BroughtTrayIcon(final ITrayProgram program) {
        this.program = program;
    }

    /** Adds it to every tray opened from now on. */
    public static void register(final ITrayProgram program) {
        TrayIcons.register(new BroughtTrayIcon(program));
    }

    @Override
    public boolean shown(final DesktopState desktop) {
        return program.shown(desktop.host());
    }

    @Override
    public int width(final DesktopState desktop) {
        return Math.max(1, Math.min(MOST_W, program.width()));
    }

    @Override
    public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                     final int textColor) {
        program.draw(g, desktop.host(), x, panelY + (DesktopScreen.TASKBAR_H - H) / 2, textColor);
    }

    @Override
    public List<String> tip(final DesktopState desktop) {
        return program.tip(desktop.host()).stream().map(Component::getString).toList();
    }

    @Override
    public boolean clicked(final DesktopState desktop) {
        ActiveDesktop.openProgramById(program.program().toString());
        return true;
    }
}
