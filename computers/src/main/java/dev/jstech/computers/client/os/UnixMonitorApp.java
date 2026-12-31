/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The system monitor of a Unix desktop and of Quince OS X, each its own (computers/docs/design/operating-systems.md):
 * GNOME's, which Cinnamon ships too, KDE Plasma's, CDE's Process Manager and Quince's Activity Monitor. The right button
 * on a process offers to end it, alone or with what it started, and its place in the scheduler's order.
 */
public final class UnixMonitorApp extends AbstractTaskWindow {

    private final TaskFace face;
    private final Platform platform;

    private static final Map<ProcessFigures.Priority, TextKey> PRIORITIES = Map.of(
            ProcessFigures.Priority.HIGH, ProcessTableView.PRIORITY_HIGH,
            ProcessFigures.Priority.NORMAL, ProcessTableView.PRIORITY_NORMAL,
            ProcessFigures.Priority.LOW, ProcessTableView.PRIORITY_LOW);
    private static final List<ProcessFigures.Priority> OFFERED = List.of(ProcessFigures.Priority.HIGH,
            ProcessFigures.Priority.NORMAL, ProcessFigures.Priority.LOW);

    private UnixMonitorApp(final IHostAddress host, final ResourceLocation desktopId, final Kind kind,
                           final boolean processes) {
        super(host);
        final TaskFace.IWindow window = new Own();
        this.platform = kind == Kind.ACTIVITY ? Platform.QUINCE : kind == Kind.MOTIF ? Platform.SOLARIX
                : Platform.LINUX;
        this.face = switch (kind) {
            case GNOME -> new GnomeMonitorFace(this.machine(), window, processes);
            case PLASMA -> new PlasmaMonitorFace(this.machine(), window, processes);
            case MOTIF -> new MotifProcessFace(this.machine(), window);
            case ACTIVITY -> new ActivityMonitorFace(this.machine(), window,
                    QuinceLook.ofMachine(desktopId, host) == QuinceLook.PULP);
        };
    }

    /**
     * That desktop's own, or null on one that has none. CDE keeps its Performance Meter for the machine and has its
     * Process Manager for what runs on it; Quince's Force Quit is a window of its own beside the Activity Monitor.
     *
     * @param processes whether it is asked for as what lists and ends processes
     */
    @Nullable
    static IDesktopApp of(final IHostAddress host, @Nullable final ResourceLocation desktopId,
                          final boolean processes) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        final PanelStyle style = desktop == null ? null : desktop.panelStyle();
        final Kind kind = style == null ? null : switch (style) {
            case GNOME, CINNAMON -> Kind.GNOME;
            case KDE -> Kind.PLASMA;
            case CDE -> processes ? Kind.MOTIF : null;
            case QUINCE_X -> processes ? null : Kind.ACTIVITY;
            default -> null;
        };
        return kind == null ? null : new UnixMonitorApp(host, desktopId, kind, processes);
    }

    /** What a process may be put before or behind the others by, for a menu of any of them. */
    static List<ContextMenu.Item> priorities(final TaskFeed feed, final int pid, final boolean any) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final ProcessFigures.Priority each : OFFERED) {
            out.add(new ContextMenu.Item(GameText.resolve(PRIORITIES.get(each)), any,
                    () -> feed.prioritise(pid, each.name())));
        }
        return out;
    }

    @Override
    public String title() {
        return this.face instanceof PlasmaMonitorFace plasma ? GameText.resolve(plasma.named()) : super.title();
    }

    @Override
    public boolean renderTitleBar(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int end, final int mx, final int my) {
        // The names on the bar are drawn after the page, whose frame has cleared what answered before it.
        return this.face instanceof GnomeMonitorFace gnome && gnome.title(new ShellPen(g, font, null, mx, my), x, y,
                width, end);
    }

    @Override
    public boolean onTitleBar(final double mouseX, final double mouseY) {
        return this.face instanceof GnomeMonitorFace && this.face.hits().on(mouseX, mouseY);
    }

    /** A manual's example machine: a system's own processes, and a few programs open over them. */
    @Override
    public void showMachine(final SettingsSnapshotPayload snapshot) {
        this.showExample(snapshot, this.platform, 1, "");
    }

    @Override
    TaskFace face() {
        return this.face;
    }

    private void openMenu(final LiveProcess process, final int mx, final int my) {
        final TaskFeed feed = this.machine().feed();
        this.open(List.of(new ContextMenu.Item(GameText.resolve(MonitorTexts.END_PROCESS), true,
                        () -> this.end(process.pid())),
                new ContextMenu.Item(GameText.resolve(MonitorTexts.KILL_TREE), true,
                        () -> feed.endTree(process.pid())),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(GameText.resolve(MonitorTexts.CHANGE_PRIORITY),
                        priorities(feed, process.pid(), true))), mx, my);
    }

    /** Which of them it is. */
    private enum Kind {
        GNOME, PLASMA, MOTIF, ACTIVITY
    }

    /** What the window does for the face drawn in it. */
    private final class Own extends Window {

        @Override
        public TaskTable.IMenu menu() {
            return UnixMonitorApp.this::openMenu;
        }
    }
}
