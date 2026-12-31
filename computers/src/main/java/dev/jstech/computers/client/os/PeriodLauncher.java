/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The launcher of a Legacy-era Unix desktop: a raised panel with a coloured side band carrying the desktop's name and
 * one vertical list of programs. It is drawn from the skin's own primitives, so it carries the same relief as that
 * skin's windows and panel, and hit-tested here beside its drawing, for a menu drawn in one file and clicked in another
 * drifts, and what drifts is where the click lands.
 *
 * <p>The one colour it adds to its theme's is the palette {@code jsc:launcher/period}.
 */
@PaletteHolder
final class PeriodLauncher {

    private final DesktopState desktop;

    static final int MENU_W = 130;
    static final int BAND_W = 22;
    static final int ROW_H = 18;
    private static final Palette<Period> PERIOD = Palettes.declare(JsComputers.MODID, "launcher/period",
            new Period(0xFFFFFFFF));

    PeriodLauncher(final DesktopState desktop) {
        this.desktop = desktop;
    }

    void render(final GuiGraphics g, final int tbY) {
        final int x = desktop.start().left();
        final int h = desktop.start().height();
        final int w = desktop.start().width();
        final int y = tbY - h;
        final OsSkin skin = desktop.prefs().skin();
        skin.panel(g, x, y, w, h);

        // Side band with the desktop's name, rotated, the way the launchers of that period carried it.
        g.fill(x + 2, y + 2, x + 2 + BAND_W, y + h - 2, skin.accent());
        final PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x + BAND_W - 3, y + h - 8, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(-90));
        Draw.text(g, desktop.textFont(), desktop.deskName(), 0, 0, PERIOD.get().bandInk());
        pose.popPose();

        // As many programs as the launcher has room for, from where the wheel turned its list.
        final int itemX = x + BAND_W + 6;
        final List<Launcher> all = desktop.launcherList();
        final int shown = desktop.start().periodRows();
        final int first = desktop.start().firstRow(all.size(), shown);
        int my = y + 4;
        for (int i = first; i < first + shown; i++) {
            final Launcher l = all.get(i);
            final boolean hov = desktop.hoverIn(itemX, my, x + w - itemX, ROW_H);
            skin.listRow(g, itemX, my, x + w - 4 - itemX, ROW_H, hov, false);
            ProgramIcons.draw(g, itemX + 2, my + 1, 14, 14, desktop.programIdFor(l.key()), desktop.icons());
            Draw.text(g, desktop.textFont(), l.label(), itemX + 20, my + 4,
                    hov ? skin.listRowText(true) : skin.text());
            my += ROW_H;
        }
        desktop.start().drawThumb(g, x + w - 4, y + 4, shown * ROW_H, all.size(), shown, skin.accent());
    }

    boolean click(final int mx, final int my, final int tbY) {
        final int x = desktop.start().left();
        final int w = desktop.start().width();
        final int h = desktop.start().height();
        final int y = tbY - h;
        if (mx < x || mx > x + w || my < y || my > y + h) {
            return false;
        }
        final int shown = desktop.start().periodRows();
        final int idx = (int) Math.floor((my - (y + 4)) / (double) ROW_H);
        if (idx >= 0 && idx < shown) {
            desktop.start().choose(desktop.start().firstRow(desktop.launcherList().size(), shown) + idx);
        }
        desktop.start().close();
        return true;
    }

    /** The one colour of its own: the desktop's name on its side band. */
    private record Period(int bandInk) {
    }
}
