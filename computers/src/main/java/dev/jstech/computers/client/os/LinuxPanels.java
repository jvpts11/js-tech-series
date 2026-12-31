/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The panel KDE and GNOME had on Legacy hardware: raised studs and sunken wells along the foot of the screen, drawn
 * from the skin's own relief rather than from flat colours, the way panels looked before anybody flattened them. The
 * faces those desktops have worn since are {@link TransitionPanels}' and {@link UnixShell}'s.
 *
 * <p>The buttons are laid out by the same measurement the click handling tests against, so the button a player sees and
 * the button they hit are the same rectangle.
 */
final class LinuxPanels {

    private final DesktopState desktop;

    LinuxPanels(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /**
     * The panel, at the bottom for both KDE and GNOME. It is drawn entirely out of the skin's own primitives (a raised
     * launcher stud, raised task buttons, a sunken clock well) so the panel is made of the same relief the windows are,
     * instead of the flat band of later ones.
     */
    void renderPeriod(final GuiGraphics g, final int tbY, final int sw, final int sh,
                      final int lmx, final int lmy) {
        final OsSkin skin = desktop.prefs().skin();
        final boolean kde = skin.form() == OsSkin.Form.KDE2;
        skin.statusBar(g, 0, tbY, sw, DesktopScreen.TASKBAR_H);

        // Launcher: KDE's K, GNOME's footprint. Both are a raised square stud, not a wide Start slab.
        final boolean startHot = desktop.start().isOpen() || (lmx >= 4 && lmx <= 58 && lmy >= tbY);
        skin.button(g, desktop.textFont(), 4, tbY + 3, 54, DesktopScreen.TASKBAR_H - 6,
                kde ? "K  " + GameText.resolve(PanelTexts.APPS) : "▲  " + GameText.resolve(PanelTexts.MENU),
                startHot, desktop.start().isOpen(), false);

        drawPeriodTasks(g, tbY, sw, lmx, lmy, skin);

        /*
         * A sunken well on the right: the period panels all recessed their status area rather than floating
         * the text on the band.
         */
        final int trayX = desktop.tray().left(sw);
        skin.field(g, trayX, tbY + 4, sw - trayX - 3, DesktopScreen.TASKBAR_H - 8, false);
        desktop.tray().draw(g, tbY, sw, skin.text());
    }

    /**
     * Task buttons on a period panel: pressed when that window is the one in front, exactly as such a panel
     * showed it, and drawn out of the skin's own button rather than a filled rectangle.
     */
    private void drawPeriodTasks(final GuiGraphics g, final int tbY, final int sw, final int lmx,
                                 final int lmy, final OsSkin skin) {
        final TaskStrip strip = desktop.taskbar().strip(sw);
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int bx = strip.x()[i];
            final int btnW = strip.w()[i];
            if (btnW == 0) {
                continue;
            }
            if (bx + btnW > strip.right()) {
                break;
            }
            final boolean active = entry.state() == TaskbarGroups.State.ACTIVE;
            final boolean minimized = entry.state() == TaskbarGroups.State.MINIMIZED;
            final boolean several = entry.windows() > 1;
            final boolean hot = lmx >= bx && lmx <= bx + btnW && lmy >= tbY;
            skin.button(g, desktop.textFont(), bx, tbY + 3, btnW, DesktopScreen.TASKBAR_H - 6, "",
                    hot, active, false);
            ProgramIcons.draw(g, bx + 3, tbY + 5, 12, 12, desktop.programIdFor(entry.key()), desktop.icons());
            final int textColor = minimized ? skin.dim() : skin.text();
            Draw.text(g, desktop.textFont(),
                    desktop.shorten(desktop.taskbar().label(entry), TaskbarModel.titleRoom(btnW - (several ? 8 : 0))),
                    bx + 19, tbY + 8 + (active ? 1 : 0), textColor);
            if (several) {
                TaskbarModel.drawCaret(g, bx + btnW - 8, tbY + 10 + (active ? 1 : 0), textColor);
            }
        }
    }
}
