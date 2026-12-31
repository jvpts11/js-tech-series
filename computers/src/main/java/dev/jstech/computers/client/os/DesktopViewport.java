/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.glasses.GlassesWindow;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.CdeFrontPanelLayout;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.program.ComputerSettings;

/**
 * Where a desktop sits on the game's screen and how big it draws: the monitor's glass, centred in the game's window,
 * the scale the desktop is drawn at inside it, the arithmetic that turns a point on the screen into a point on the
 * desktop and back, and the work area its panel leaves to the windows.
 *
 * <p>Everything on a desktop is laid out in desktop pixels, over a desktop that is wider than the glass when it is
 * drawn smaller than its designed size; this is the one place that knows how the two relate.
 */
final class DesktopViewport {

    private final DesktopState desktop;
    /** How big the desktop draws everything, as a percentage of its designed size; 0 stands for the default. */
    private int scalePercent;

    /* How tall a recipe viewer's buttons stand in the window's bottom corners, with the gap under them. */
    private static final int CORNER_BUTTONS = 24;
    /* What is kept above the frame however high the glass rises. */
    private static final int TOP_EDGE = 2;
    private static final double ROUNDING = 0.01;

    DesktopViewport(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** Draws the desktop at that percentage of its designed size from now on; 0 stands for the default. */
    void setScalePercent(final int percent) {
        this.scalePercent = percent;
    }

    /** The scale as a factor: the system's own default unless the setting says otherwise. */
    double scale() {
        return (scalePercent <= 0 ? defaultScale() : scalePercent) / 100.0;
    }

    /**
     * The percentage the desktop is drawn at when the machine has not been told another: three quarters, the size that
     * reads best, and Quince's at the size its systems were designed at.
     */
    int defaultScale() {
        return desktop.quince() ? ComputerSettings.QUINCE_SCALE : ComputerSettings.DEFAULT_SCALE;
    }

    /**
     * The glass's width on the screen, in screen pixels: what the frame wraps and the scissor clips. The glass is a
     * centred window rather than the whole game's, which leaves room for the monitor's frame around it and its chin.
     */
    int glassWidth() {
        final DesktopSurface surface = desktop.surface();
        final int glass = surface.bareGlass() ? surface.surfaceWidth()
                : MonitorGlass.width(surface.surfaceWidth(), surface.glassAsks());
        return surface.inTheAir() ? GlassesWindow.smaller(glass) : glass;
    }

    int glassHeight() {
        final DesktopSurface surface = desktop.surface();
        final int glass = surface.bareGlass() ? surface.surfaceHeight()
                : MonitorGlass.height(surface.surfaceHeight());
        return surface.inTheAir() ? GlassesWindow.smaller(glass) : glass;
    }

    /**
     * The desktop's width as the desktop sees it: the glass's, and more of it when the desktop is drawn smaller.
     * Everything laid out on the desktop uses this pair and is drawn under the scale. A part of a pixel counts whole,
     * its rest cut off with the glass: a desktop that ended short of it left a line at the glass's foot which no bar
     * covered.
     */
    int width() {
        return whole(glassWidth());
    }

    int height() {
        return whole(glassHeight());
    }

    /** The screen x of the glass's left edge, where the desktop's own x begins. */
    int left() {
        return (desktop.surface().surfaceWidth() - glassWidth()) / 2;
    }

    /*
     * The glass is centred, unless its frame would reach down into the window's bottom corners: a recipe viewer keeps
     * a button in each of them whatever room it has, and there they covered the name and the light on the frame's
     * chin. The glass then rises into what the frame leaves above it, as far as that goes, and stays its size. Off
     * the game's window there are no such corners: a monitor in the world shows the area's middle as its glass, and a
     * desktop risen there lost its top row to the bezel and showed the frame's chin along the bottom of the glass.
     */
    int top() {
        final int height = desktop.surface().surfaceHeight();
        final int centred = (height - glassHeight()) / 2;
        if (!desktop.surface().fillsGameWindow()) {
            return centred;
        }
        final MonitorFrameStyle.Geometry frame = desktop.frameAt(centred);
        final int over = frame.bottom() - (height - CORNER_BUTTONS);
        return centred - Math.max(0, Math.min(over, frame.y() - TOP_EDGE));
    }

    /** The screen x of a desktop-local x, for a hook that hands a test a point to click. */
    int screenX(final int local) {
        return left() + (int) Math.round(local * scale());
    }

    int screenY(final int local) {
        return top() + (int) Math.round(local * scale());
    }

    /**
     * Whether an absolute screen point is on the glass. The game hands the screen clicks from anywhere in its window,
     * the monitor's frame and chin included, and a point there is not on the desktop even when its local coordinates
     * fall where the taskbar is.
     */
    boolean onGlass(final double absX, final double absY) {
        return absX >= left() && absX < left() + glassWidth() && absY >= top() && absY < top() + glassHeight();
    }

    /** The desktop-local x of an absolute screen x, allowing for where the glass is and how it is scaled. */
    double localX(final double absX) {
        return (absX - left()) / scale();
    }

    double localY(final double absY) {
        return (absY - top()) / scale();
    }

    /**
     * An absolute screen x moved so the container's own slot test, which adds {@code leftPos} to a slot's
     * desktop-local x, lands on the right slot under a scaled desktop.
     */
    double slotX(final double absX) {
        return left() + localX(absX);
    }

    double slotY(final double absY) {
        return top() + localY(absY);
    }

    /**
     * Whether the panel sits at the top. Of the mod's desktops only the modern GNOME shell does that: the GNOME of the
     * Legacy era put its panel at the bottom, GNOME 2 lists its windows on the lower one of its two, and the lone top
     * bar did not exist before the Standard.
     */
    boolean panelOnTop() {
        // A player's desktop puts its one panel where it said, along the top or the foot.
        final PlayerDesktop player = desktop.player();
        if (player != null) {
            return "top".equals(player.facts().panelAt());
        }
        return desktop.panelStyle() == PanelStyle.GNOME && !desktop.periodPanel() && !desktop.clearlooks();
    }

    /**
     * How tall the band a panel stands in is. A taskbar is a taskbar's height on every desktop that has one; CDE's
     * Front Panel is a slab of pictures and stands taller, and windows keep out of its band the whole width of the
     * desktop although the slab itself is only as wide as what it holds.
     */
    int panelBand() {
        // A system without its shell has no panel, and windows have the whole of the glass.
        if (desktop.lacks(SystemTree.Role.SHELL)) {
            return 0;
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().band();
        }
        return switch (desktop.panelStyle()) {
            case CDE -> CdeFrontPanelLayout.BAND_H;
            // Quince's classic systems keep nothing along the foot; the later ones keep the Dock there, while it is.
            case QUINCE_CLASSIC -> 0;
            case QUINCE_X -> desktop.lacks(SystemTree.Role.DOCK) ? 0 : QuinceBars.DOCK_H;
            // Droidix's bar of tasks is a pane over the desk; one that hides leaves the windows the whole of it.
            case DROIDIX -> desktop.prefs().droidixStyle().barHides() ? 0 : DroidixShell.BAND;
            default -> DesktopScreen.TASKBAR_H;
        };
    }

    /**
     * Whether a bar runs along the top: the modern GNOME's only panel, or GNOME 2's upper one, which carries its menus
     * and its notification area while its windows are listed along the foot.
     */
    boolean barOnTop() {
        return panelOnTop() || desktop.gnome2() || desktop.quince() || droidix();
    }

    /** The first desktop-local row of the work area: under Quince's menu bar, or under a top panel. */
    int workAreaTop() {
        // Without its shell there is no bar along the top either.
        if (desktop.lacks(SystemTree.Role.SHELL)) {
            return 0;
        }
        if (desktop.quince()) {
            return QuinceBars.BAR_H;
        }
        if (droidix()) {
            return DroidixShell.BAR;
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().top();
        }
        return barOnTop() ? DesktopScreen.TASKBAR_H : 0;
    }

    /** The first desktop-local column of the work area: past Ubuntu's dock, and the edge everywhere else. */
    int workAreaLeft() {
        return desktop.unixShell().active() && !desktop.lacks(SystemTree.Role.SHELL) ? desktop.unixShell().left() : 0;
    }

    /** One past the last desktop-local row of the work area: the bottom panel's top, or the screen's bottom. */
    int workAreaBottom() {
        return height() - panelReserve();
    }

    /** The pixels a bottom panel reserves; none under a top one, but for the dash GNOME keeps at the foot. */
    int panelReserve() {
        return panelOnTop() && !desktop.unixShell().active() ? 0 : panelBand();
    }

    /* Droidix has its status along the top and its bar of tasks at the foot. */
    private boolean droidix() {
        return desktop.panelStyle() == PanelStyle.DROIDIX;
    }

    /* How many desktop pixels cover {@code glass}, but for one only a rounding of the division would add. */
    private int whole(final int glass) {
        return (int) Math.ceil(glass / scale() - ROUNDING);
    }
}
