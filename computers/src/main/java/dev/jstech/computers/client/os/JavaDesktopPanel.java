/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.gui.layout.JavaDesktopLayout;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The one panel of Sun's Java Desktop, the GNOME 2 Solarix 10 shipped (computers/docs/design/operating-systems.md):
 * along the foot, Launch under Sun's mark, which holds in one menu what GNOME keeps in three, the programs beside it,
 * the open windows, the workspaces in a row, and the notification area with the clock.
 *
 * <p>Everything here is placed by {@link JavaDesktopLayout}, which the clicks read too. The windows' buttons and the
 * notification area are the common panel's to answer, as they are on KDE 4's.
 */
@PaletteHolder
final class JavaDesktopPanel {

    private final DesktopState desktop;
    private final TransitionPanels menus;

    /** The programs kept beside Launch: the browser, the mail, the terminal and the editor, those the machine has. */
    private static final List<String> KEPT = List.of("fireferret", "postie", "command_prompt", "editor");
    private static final ResourceLocation SUN =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/house/sun_symbol.png");
    /** Its colours, {@code jsc:panel/java_desktop}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "panel/java_desktop",
            new Colours(0xFFD6DBE4, 0xFFFFFFFF, 0xFFBCC6D8, 0xFFA3B1CB, 0xFF8A96AA, 0xFF1A2A48, 0xFF66738C,
                    0xFFFFFFFF, 0xFFE4E8EF, 0xFFEEF1F6, 0xFFEEF1F6, 0xFF5B6FB5));

    JavaDesktopPanel(final DesktopState desktop, final TransitionPanels menus) {
        this.desktop = desktop;
        this.menus = menus;
    }

    void render(final GuiGraphics g, final int tbY, final int sw, final int sh, final int lmx, final int lmy) {
        final Colours c = PALETTE.get();
        g.fill(0, tbY, sw, sh, c.bar());
        g.fill(0, tbY, sw, tbY + 1, c.lightLine());
        final int word = wordW();
        final int launchX = JavaDesktopLayout.LAUNCH_X;
        final int launchW = JavaDesktopLayout.launchW(word);
        final boolean lit = desktop.taskbar().menu().isOpen() || onLaunch(lmx, lmy, tbY);
        g.fill(launchX, tbY + 2, launchX + launchW, tbY + JavaDesktopLayout.BAR_H - 2, lit ? c.launchLit()
                : c.launch());
        final int markX = launchX + JavaDesktopLayout.PAD;
        Draw.blended(() -> g.blit(SUN, markX, tbY + 4, 0, 0, JavaDesktopLayout.MARK, JavaDesktopLayout.MARK,
                JavaDesktopLayout.MARK, JavaDesktopLayout.MARK));
        Draw.text(g, desktop.textFont(), GameText.resolve(TransitionTexts.LAUNCH),
                markX + JavaDesktopLayout.MARK + JavaDesktopLayout.PAD, tbY + 8, c.ink());
        final List<Launcher> kept = kept();
        for (int i = 0; i < kept.size(); i++) {
            final int kx = JavaDesktopLayout.keptX(word, i);
            if (lmy >= tbY && lmx >= kx && lmx < kx + JavaDesktopLayout.KEPT_W) {
                g.fill(kx, tbY + 2, kx + JavaDesktopLayout.KEPT_W, tbY + JavaDesktopLayout.BAR_H - 2, c.hover());
            }
            ProgramIcons.draw(g, kx + 2, tbY + 4, JavaDesktopLayout.KEPT_ICON, JavaDesktopLayout.KEPT_ICON,
                    kept.get(i).programId(), desktop.icons());
        }
        final int rule = JavaDesktopLayout.ruleX(word, kept.size());
        g.fill(rule, tbY + 3, rule + 1, tbY + JavaDesktopLayout.BAR_H - 3, c.rim());
        renderTasks(g, tbY, sw, lmx, lmy, c);
        final int trayX = desktop.tray().left(sw);
        for (int i = 0; i < WorkspaceSet.COUNT; i++) {
            final int cx = JavaDesktopLayout.cellX(trayX, i);
            final int ch = JavaDesktopLayout.BAR_H - 8;
            g.fill(cx, tbY + 4, cx + JavaDesktopLayout.CELL_W, tbY + 4 + ch,
                    i == desktop.workspace() ? c.cellOn() : c.cell());
            menus.drawWindowsIn(g, i, cx, tbY + 4, JavaDesktopLayout.CELL_W, ch, c.rim());
            ChromeShapes.outline(g, cx, tbY + 4, JavaDesktopLayout.CELL_W, ch, c.rim());
        }
        desktop.tray().draw(g, tbY, sw, c.ink());
    }

    /** A click on the panel's own parts: Launch, a kept program or a workspace; false for the common panel's. */
    boolean click(final double mx, final double my, final int button, final int tbY) {
        if (my < tbY) {
            return false;
        }
        if (onLaunch(mx, my, tbY)) {
            if (button == 0) {
                openLaunch();
            }
            return true;
        }
        final int word = wordW();
        final List<Launcher> kept = kept();
        for (int i = 0; i < kept.size(); i++) {
            final int kx = JavaDesktopLayout.keptX(word, i);
            if (mx >= kx && mx < kx + JavaDesktopLayout.KEPT_W) {
                if (button == 0) {
                    desktop.opener().run(kept.get(i));
                }
                return true;
            }
        }
        final int trayX = desktop.tray().left(desktop.view().width());
        for (int i = 0; i < WorkspaceSet.COUNT; i++) {
            final int cx = JavaDesktopLayout.cellX(trayX, i);
            if (mx >= cx && mx < cx + JavaDesktopLayout.CELL_W) {
                if (button == 0) {
                    desktop.switchWorkspace(i);
                }
                return true;
            }
        }
        return false;
    }

    /** Opens Launch: the programs by what they are for, then the places, then the preferences and the way out. */
    void openLaunch() {
        final List<ContextMenu.Item> all = new ArrayList<>(menus.applicationsMenu());
        all.add(ContextMenu.Item.separator());
        all.addAll(menus.placesMenu());
        all.add(ContextMenu.Item.separator());
        all.addAll(menus.systemMenu());
        desktop.start().close();
        final DesktopViewport view = desktop.view();
        desktop.taskbar().menu().open(all, JavaDesktopLayout.LAUNCH_X, view.height() - JavaDesktopLayout.BAR_H, 0, 0,
                view.width(), view.height() - JavaDesktopLayout.BAR_H);
    }

    /** The desktop-local middle of Launch. */
    int[] launchPoint() {
        return new int[] {JavaDesktopLayout.LAUNCH_X + JavaDesktopLayout.launchW(wordW()) / 2,
                desktop.view().height() - JavaDesktopLayout.BAR_H / 2};
    }

    /** The desktop-local middle of the switcher's cell {@code index}. */
    int[] workspacePoint(final int index) {
        return new int[] {JavaDesktopLayout.cellX(desktop.tray().left(desktop.view().width()), index)
                + JavaDesktopLayout.CELL_W / 2, desktop.view().height() - JavaDesktopLayout.BAR_H / 2};
    }

    int tasksLeft() {
        return JavaDesktopLayout.tasksX(wordW(), kept().size());
    }

    int tasksRight(final int sw) {
        return JavaDesktopLayout.tasksRight(desktop.tray().left(sw));
    }

    /* The open windows: the one in front on white, the others on the panel, each in a frame. */
    private void renderTasks(final GuiGraphics g, final int tbY, final int sw, final int lmx, final int lmy,
                             final Colours c) {
        final TaskStrip strip = desktop.taskbar().strip(sw);
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int bx = strip.x()[i];
            final int bw = strip.w()[i];
            if (bw == 0 || bx + bw > strip.right()) {
                continue;
            }
            final boolean hot = lmx >= bx && lmx < bx + bw && lmy >= tbY;
            g.fill(bx, tbY + 2, bx + bw, tbY + JavaDesktopLayout.BAR_H - 2,
                    entry.state() == TaskbarGroups.State.ACTIVE ? c.taskOn() : hot ? c.hover() : c.task());
            ChromeShapes.outline(g, bx, tbY + 2, bw, JavaDesktopLayout.BAR_H - 4, c.rim());
            ProgramIcons.draw(g, bx + 3, tbY + 4, 16, 16, desktop.programIdFor(entry.key()), desktop.icons());
            Draw.text(g, desktop.textFont(), desktop.shorten(desktop.taskbar().label(entry),
                    TaskbarModel.titleRoom(bw - 4)), bx + 22, tbY + 8,
                    entry.state() == TaskbarGroups.State.MINIMIZED ? c.dim() : c.ink());
        }
    }

    private boolean onLaunch(final double mx, final double my, final int tbY) {
        return my >= tbY && mx >= JavaDesktopLayout.LAUNCH_X
                && mx < JavaDesktopLayout.LAUNCH_X + JavaDesktopLayout.launchW(wordW());
    }

    private int wordW() {
        return desktop.textFont().width(GameText.resolve(TransitionTexts.LAUNCH));
    }

    private List<Launcher> kept() {
        final List<Launcher> out = new ArrayList<>();
        for (final String program : KEPT) {
            final Launcher launcher = menus.launcher(program);
            if (launcher != null) {
                out.add(launcher);
            }
        }
        return out;
    }

    /**
     * The panel's colours: the bar and the line of light along its head, Launch and Launch lit, every rim, the ink
     * and a put-away window's, the window in front, another, one under the pointer, a workspace and the one up.
     */
    private record Colours(int bar, int lightLine, int launch, int launchLit, int rim, int ink, int dim, int taskOn,
                           int task, int hover, int cell, int cellOn) {
    }
}
