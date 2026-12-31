/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's desktop drawn with no screen open: the same desktop its monitor's screen shows, sized to whatever it is
 * drawn into. It has no container, so a window with an inventory zone shows the zone empty, and it asks the machine
 * nothing itself: what the desktop holds (its files and folders, what is pinned to its panel, how it is set to look)
 * is handed to it, as the monitor showing it in the world fetches it. A monitor showing its desktop in the world
 * draws it this way.
 */
public final class OffscreenDesktop implements DesktopSurface {

    private final DesktopState state;
    /** The size of the area the desktop was last drawn into, which it is laid out for. */
    private int width;
    private int height;

    /** Set while any desktop is drawn, or its windows made, for a monitor's face: on the render thread alone. */
    private static boolean drawingFace;

    public OffscreenDesktop(final IHostAddress host, final IHostAddress monitorPos, final ResourceLocation osId,
                            final ResourceLocation desktopId, final int ramTotalMb, final int ramReservedMb) {
        this(host, monitorPos, osId, desktopId, ramTotalMb, ramReservedMb, eraOf(host));
    }

    /**
     * A desktop of a machine of {@code era}, which it is drawn in when the world has no machine at {@code host} to
     * ask, as for a manual's picture; null for the machine's own.
     */
    public OffscreenDesktop(final IHostAddress host, final IHostAddress monitorPos, final ResourceLocation osId,
                            final ResourceLocation desktopId, final int ramTotalMb, final int ramReservedMb,
                            @Nullable final Era era) {
        this.state = new DesktopState(this, host, monitorPos, osId, desktopId, ramTotalMb, ramReservedMb, era);
        state.prepare();
    }

    /** Whether it is the desktop of the system {@code systemId}. */
    public boolean runs(final String systemId) {
        return state.osId().toString().equals(systemId);
    }

    /**
     * Says how large the area it will be drawn into is, before it is drawn the first time, so windows shown until then
     * are laid out for it.
     */
    public void sizeFor(final int areaWidth, final int areaHeight) {
        this.width = areaWidth;
        this.height = areaHeight;
    }

    /**
     * Draws the desktop into an area of that size at the pose's origin, with the pointer at a point of it, the way the
     * monitor's screen draws it on a game window of that size: the monitor's frame, and the desktop inside its glass.
     */
    public void paint(final GuiGraphics g, final int areaWidth, final int areaHeight, final int mouseX,
                      final int mouseY, final float partialTick) {
        this.width = areaWidth;
        this.height = areaHeight;
        final DesktopViewport view = state.view();
        /*
         * The grounds this desktop declares are in the units of the picture it is drawn into, not the screen's: they
         * start from none and are forgotten once it is drawn, so neither another monitor's nor the screen's text reads
         * them as its own.
         */
        Grounds.clear();
        drawingFace = true;
        try {
            // Its programs ask things of "the desktop", which is this one and not the one of a screen that is open.
            DesktopScreen.withActive(state, () -> state.paint(g, (int) Math.floor(view.localX(mouseX)),
                    (int) Math.floor(view.localY(mouseY)), partialTick));
        } finally {
            drawingFace = false;
            Grounds.clear();
        }
    }

    /**
     * Whether a desktop is being drawn on a monitor's face in the world right now, or a window of it made, which a
     * window showing what only its opener may see asks so it shows its placeholder there. A window that asks its
     * machine for more than the glass shows, a file or something of the player's own, asks it too and asks nothing
     * then, since the server refuses that from anybody but the player at the machine's screen; what the glass shows is
     * asked as {@link FaceReach} lets it be.
     */
    public static boolean drawingFace() {
        return drawingFace;
    }

    /**
     * Shows the windows the machine has open, front-most last, on the workspace it has up: the layout the server
     * describes, mirrored as it changes. Nothing goes back to the machine.
     */
    public void showWindows(final List<OpenWindow> windows, final int workspace) {
        showWindows(windows, workspace, List.of());
    }

    /** The same, with the windows {@code programs} the players' own programs have open on the machine over them. */
    public void showWindows(final List<OpenWindow> windows, final int workspace,
                            final List<UiWindowPayload> programs) {
        // A window made for a face asks for its first look of the machine as it is made, and is told where it is.
        final boolean before = drawingFace;
        drawingFace = true;
        try {
            /*
             * Not as "the desktop that is up", as it is painted: the windows are made by whether one is open on the
             * player's screen, and this one is not.
             */
            state.mirrorWindows(windows, workspace, programs);
        } finally {
            drawingFace = before;
        }
    }

    /**
     * Shows the Wi-Fi picker open on {@code networks}, as a manual pictures it: the machine has a card and is on the
     * network among them marked connected. {@code stage} is {@code menu} (GNOME 3's system menu), {@code list} or
     * {@code key} (the password of {@code picked} being asked, {@code typed} in it); {@code picked} is opened in the
     * list. Nothing goes to the machine.
     */
    public void showWifi(final List<WifiInReach> networks, final String picked, final String stage,
                         final String typed) {
        final WifiPopup.Stage at = switch (stage) {
            case "menu" -> WifiPopup.Stage.MENU;
            case "key" -> WifiPopup.Stage.KEY;
            default -> WifiPopup.Stage.LIST;
        };
        state.showWifiExample(networks, picked, at, typed);
    }

    /**
     * Shows a part of GNOME's, Plasma's or Cinnamon's panel out, as a manual pictures it: {@code menu}, {@code
     * everything} for every program of GNOME's, {@code calendar}, {@code quick}, {@code notices} or {@code status};
     * {@code typed} is in the menu's search. On any other desktop the menu alone opens.
     */
    public void showShell(final String part, final String typed) {
        state.showShellExample(part, typed);
    }

    /**
     * Shows a notice that has come, in the list of them, and up on the glass when {@code up}: from whom, what it says,
     * the program it opens and what its button is called, each empty when it has none.
     */
    public void showNotice(final String from, final String title, final String body, final String opens,
                           final String action, final boolean up) {
        state.notices().showBalloon(new DesktopNotices.Said(from, title, body, opens, action), null);
        if (!up) {
            state.notices().dismissBalloon();
        }
    }

    /**
     * Takes what the machine's desktop holds, as the desktop opened at the machine takes it: the files and folders on
     * it, what is pinned to its panel and how it is set to look.
     */
    public void takeListing(final DesktopFilesPayload listing) {
        state.takeDesktop(listing);
    }

    /**
     * How many times the programs this client has for any machine have changed hands; a face drawn with them shows its
     * windows again when this moves on, so a program opened or left at the machine reaches its face.
     */
    public static int programsGeneration() {
        return WindowLayouts.generation();
    }

    /** The programs its windows are drawn by, back-most first. */
    public List<IDesktopApp> windowPrograms() {
        final List<IDesktopApp> programs = new ArrayList<>();
        for (final DesktopWindow window : state.wm().all()) {
            programs.add(window.app());
        }
        return programs;
    }

    /** The windows drawn with no program in them, by the key each is known by: their insides are bare. */
    public List<String> emptyWindows() {
        final List<String> bare = new ArrayList<>();
        for (final DesktopWindow window : state.wm().all()) {
            if (window.app() instanceof MirroredWindowApp) {
                bare.add(window.appKey());
            }
        }
        return bare;
    }

    /** What the desktop lists as things it can start, in the order its launcher shows them. */
    public List<String> launcherLabels() {
        return state.launcherLabels();
    }

    /** The names of the files and folders on the desktop, in the order their icons stand. */
    public List<String> desktopItemNames() {
        final List<String> names = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : state.deskFiles()) {
            names.add(FsPaths.fileName(file.path()));
        }
        return names;
    }

    /** The programs pinned to the desktop's panel, by the label the panel shows them under. */
    public List<String> pinnedLabels() {
        final List<String> labels = new ArrayList<>();
        for (final String key : state.taskbar().pinnedKeys()) {
            labels.add(state.nameOf(key));
        }
        return labels;
    }

    /**
     * Where the glass's top edge fell on the area the desktop was last drawn into: the middle of it, since the picture
     * a monitor shows in the world is the area's middle.
     */
    public int glassTop() {
        return state.view().top();
    }

    @Override
    public int surfaceWidth() {
        return width;
    }

    @Override
    public int surfaceHeight() {
        return height;
    }

    /** The area is made for the glass, so the glass is as wide as the area leaves it. */
    @Override
    public int glassAsks() {
        return Math.max(MonitorGlass.WIDTH, width - MonitorGlass.BESIDE);
    }

    @Override
    @Nullable
    public DesktopMenu container() {
        return null;
    }

    /** There is no screen to leave: a desktop drawn this way just stops being drawn. */
    @Override
    public void leave() {
    }

    /** A monitor's face in the world shows every window and menu where it ends. */
    @Override
    public boolean moves() {
        return false;
    }

    /* The era of the machine at {@code host}, as this game has it, which says what each window it shows holds. */
    @Nullable
    private static Era eraOf(final IHostAddress host) {
        return ClientHosts.at(host) instanceof IOsHost machine ? machine.displayEra() : null;
    }
}
