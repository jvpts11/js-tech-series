/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.CdeFrontPanelLayout;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.fs.SystemTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The keys that work a desktop's windows (computers/docs/design/interface.md), the same on every system, all with
 * Control and Alt held: the player's own computer keeps Alt+Tab, Alt+F4 and the key with its maker's sign for itself,
 * so none of the keys a real system has for this ever reaches the game. Page Down and Page Up go over the windows, F4
 * closes one, the arrows fill the screen with it, a half of it, or put it away, D shows the desktop, and Space opens
 * the menu the system starts its programs from. Tab goes over the windows too, for a player whose own system lets it
 * through: Windows itself takes Tab even with both held.
 */
final class DesktopKeys {

    private final DesktopState desktop;
    /* The windows as they stood when the walk over them began, the one in front first; none while none is under way. */
    private List<DesktopWindow> walk = List.of();
    /* Those of them that were put away then, which are again once the walk goes past them. */
    private Set<DesktopWindow> wereAway = Set.of();
    private int at;
    /* What showing the desktop put away, for the same key to bring back. */
    private List<DesktopWindow> hidden = List.of();

    private static final int HELD = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT;

    DesktopKeys(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** Does what the key stands for with those held with it; whether it stands for anything. */
    boolean pressed(final int key, final int modifiers) {
        if ((modifiers & HELD) != HELD) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_PAGE_DOWN -> this.next(1);
            case GLFW.GLFW_KEY_PAGE_UP -> this.next(-1);
            case GLFW.GLFW_KEY_TAB -> this.next((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1);
            case GLFW.GLFW_KEY_F4 -> this.close();
            case GLFW.GLFW_KEY_LEFT -> this.half(true);
            case GLFW.GLFW_KEY_RIGHT -> this.half(false);
            case GLFW.GLFW_KEY_UP -> this.larger();
            case GLFW.GLFW_KEY_DOWN -> this.smaller();
            case GLFW.GLFW_KEY_D -> this.showDesktop();
            case GLFW.GLFW_KEY_SPACE -> this.menu();
            default -> {
                return false;
            }
        }
        return true;
    }

    /** A key let go: the walk over the windows ends where it is once Control or Alt is. */
    void released(final int key) {
        if (key == GLFW.GLFW_KEY_LEFT_CONTROL || key == GLFW.GLFW_KEY_RIGHT_CONTROL || key == GLFW.GLFW_KEY_LEFT_ALT
                || key == GLFW.GLFW_KEY_RIGHT_ALT) {
            this.walk = List.of();
            this.wereAway = Set.of();
        }
    }

    /*
     * Brings the next window up. The first press goes to the one used before this, as every switcher does, so the same
     * two change places on each; held on, it goes round all of them, and the ones only gone past stand as they did.
     */
    private void next(final int step) {
        final DesktopWindows wm = this.desktop.wm();
        if (this.walk.isEmpty() || !wm.all().containsAll(this.walk)) {
            final List<DesktopWindow> here = new ArrayList<>(wm.all().stream()
                    .filter(w -> w.owner() == null && !w.dialog() && w.on(wm.workspace())).toList());
            Collections.reverse(here);
            here.sort(Comparator.comparing(DesktopWindow::minimized));
            this.walk = List.copyOf(here);
            this.wereAway = here.stream().filter(DesktopWindow::minimized).collect(Collectors.toUnmodifiableSet());
            // From the bare desktop, or with every window put away, the first one is the next.
            this.at = step > 0 && (wm.focused() == null || this.wereAway.size() == here.size()) ? -1 : 0;
        }
        if (this.walk.isEmpty()) {
            return;
        }
        this.at = Math.floorMod(this.at + step, this.walk.size());
        final DesktopWindow picked = this.walk.get(this.at);
        // One brought up on the way and gone past is put away again, with whatever it had asked.
        wm.all().stream().filter(w -> this.wereAway.contains(w.owner() == null ? w : w.owner()))
                .forEach(w -> w.setMinimized(true));
        final List<DesktopWindow> order = new ArrayList<>(this.walk);
        Collections.reverse(order);
        wm.restack(order);
        wm.focus(picked);
    }

    private void close() {
        final DesktopWindow window = this.desktop.wm().focused();
        if (window != null) {
            this.desktop.wm().askClose(window);
        }
    }

    private void half(final boolean left) {
        final DesktopWindow window = this.window();
        if (window != null && window.canFill()) {
            this.desktop.wm().half(window, left);
        }
    }

    private void larger() {
        final DesktopWindow window = this.window();
        if (window != null && window.canFill() && !window.maximized()) {
            window.toggleMaximize();
        }
    }

    private void smaller() {
        final DesktopWindow window = this.window();
        if (window == null) {
            return;
        }
        if (window.maximized()) {
            window.toggleMaximize();
        } else if (window.canPutAway()) {
            window.setMinimized(true);
        }
    }

    /* The program's window with the focus, though it is one of its dialogs that has it; null when none has. */
    @Nullable
    private DesktopWindow window() {
        final DesktopWindow focused = this.desktop.wm().focused();
        return focused == null || focused.owner() == null ? focused : focused.owner();
    }

    private void showDesktop() {
        final DesktopWindows wm = this.desktop.wm();
        final List<DesktopWindow> up = wm.all().stream().filter(w -> !wm.away(w)
                && (w.owner() == null ? w : w.owner()).canPutAway()).toList();
        if (up.isEmpty()) {
            this.hidden.stream().filter(wm.all()::contains).forEach(w -> w.setMinimized(false));
            this.hidden = List.of();
        } else {
            this.hidden = up;
            up.forEach(w -> w.setMinimized(true));
        }
    }

    /* What the system starts its programs from: its Start, its launcher, its drawer, its search or its root menu. */
    private void menu() {
        if (this.desktop.lacks(SystemTree.Role.SHELL)) {
            return;
        }
        final DesktopViewport view = this.desktop.view();
        switch (this.desktop.panelStyle()) {
            case DROIDIX -> this.desktop.droidixShell().toggleDrawer();
            case CHROMO -> this.desktop.chromoShell().toggleLauncher();
            case QUINCE_CLASSIC -> this.desktop.quinceShell().toggleFruit();
            case QUINCE_X -> this.desktop.quinceShell().search().toggle();
            case CDE -> this.desktop.cdeLaunchers().toggle(CdeFrontPanelLayout.Control.APPLICATIONS);
            case OPEN_LOOK -> {
                if (this.desktop.openLookShell().menuOpen()) {
                    this.desktop.openLookShell().close();
                } else {
                    this.desktop.openLookShell().openWorkspace(view.width() / 3, view.height() / 4);
                }
            }
            case CTWM -> {
                if (this.desktop.ctwmShell().menuOpen()) {
                    this.desktop.ctwmShell().close();
                } else {
                    this.desktop.ctwmShell().openMenu(view.width() / 3, view.height() / 4);
                }
            }
            case PLAYER -> this.desktop.playerShell().toggleMenu();
            default -> this.desktop.start().toggle();
        }
    }
}
