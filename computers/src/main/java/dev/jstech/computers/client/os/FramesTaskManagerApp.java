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
import net.minecraft.resources.ResourceLocation;

/**
 * The Task Manager of a Frames, each edition its own: Close Program on 95, the tabs and green scopes of XP and of 7, the
 * tinted columns of 10 and 11 and Frames 12's Home (computers/docs/design/operating-systems.md). The right button on a
 * process offers to end it, alone or with what it started, and its place in the scheduler's order.
 */
public final class FramesTaskManagerApp extends AbstractTaskWindow {

    private final PanelStyle edition;
    private final String system;
    private final TaskFace face;
    private boolean unfolded;

    private static final Map<PanelStyle, Integer> RANKS = Map.of(PanelStyle.FRAMES_95, 1, PanelStyle.FRAMES_XP, 2,
            PanelStyle.FRAMES_7, 3, PanelStyle.FRAMES_10, 4, PanelStyle.FRAMES_11, 5);
    private static final String TWELVE = "frames_12";
    private static final int TWELVE_RANK = 6;
    private static final Map<ProcessFigures.Priority, TextKey> PRIORITIES = Map.of(
            ProcessFigures.Priority.REALTIME, ProcessTableView.PRIORITY_REALTIME, ProcessFigures.Priority.HIGH,
            ProcessTableView.PRIORITY_HIGH, ProcessFigures.Priority.ABOVE_NORMAL, ProcessTableView.PRIORITY_ABOVE,
            ProcessFigures.Priority.NORMAL, ProcessTableView.PRIORITY_NORMAL, ProcessFigures.Priority.BELOW_NORMAL,
            ProcessTableView.PRIORITY_BELOW, ProcessFigures.Priority.LOW, ProcessTableView.PRIORITY_LOW);

    private FramesTaskManagerApp(final IHostAddress host, final ResourceLocation desktopId, final PanelStyle edition) {
        super(host);
        this.edition = edition;
        this.system = desktopId.getPath();
        this.face = this.faceOf();
    }

    /** The Task Manager of that desktop: the edition's own on a Frames, and the system's on any other. */
    public static IDesktopApp of(final IHostAddress host, final ResourceLocation desktopId) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        final PanelStyle style = desktop == null ? null : desktop.panelStyle();
        if (style != null && RANKS.containsKey(style)) {
            return new FramesTaskManagerApp(host, desktopId, style);
        }
        final IDesktopApp own = UnixMonitorApp.of(host, desktopId, true);
        return own == null ? new TaskManagerApp(host, desktopId) : own;
    }

    /** A manual's example machine: the edition's own processes, and a few programs open over them. */
    @Override
    public void showMachine(final SettingsSnapshotPayload snapshot) {
        this.showExample(snapshot, Platform.FRAMES, TWELVE.equals(this.system) ? TWELVE_RANK
                : RANKS.get(this.edition), "jsc:" + this.system);
    }

    @Override
    TaskFace face() {
        return this.face;
    }

    /* Frames 10's window takes the size of the form it was turned to. */
    @Override
    void drawn() {
        if (!(this.face instanceof TenTaskFace ten) || ten.full() == this.unfolded) {
            return;
        }
        this.unfolded = ten.full();
        final DesktopState desktop = DesktopScreen.current();
        final DesktopWindow window = desktop == null ? null : desktop.wm().windowOf(this);
        if (window != null) {
            window.resizeTo(this.defaultWidth(), this.defaultHeight(), desktop.view().width(),
                    desktop.view().height() - DesktopScreen.TASKBAR_H);
        }
    }

    private TaskFace faceOf() {
        final TaskFace.IWindow window = new Own();
        return switch (this.edition) {
            case FRAMES_95 -> new CloseProgramFace(this.machine(), window);
            case FRAMES_7 -> new LunaTaskFace(this.machine(), window, true);
            case FRAMES_10 -> new TenTaskFace(this.machine(), window);
            case FRAMES_11 -> TWELVE.equals(this.system) ? new TwelveTaskFace(this.machine(), window)
                    : new ElevenTaskFace(this.machine(), window);
            default -> new LunaTaskFace(this.machine(), window, false);
        };
    }

    /* The menu of a process: what can be done to it, and its place in the scheduler's order. */
    private void openMenu(final LiveProcess process, final int mx, final int my) {
        final TaskFeed feed = this.machine().feed();
        final List<ContextMenu.Item> priorities = new ArrayList<>();
        for (final ProcessFigures.Priority each : ProcessFigures.Priority.values()) {
            priorities.add(new ContextMenu.Item(GameText.resolve(PRIORITIES.get(each)), true,
                    () -> feed.prioritise(process.pid(), each.name())));
        }
        this.open(List.of(new ContextMenu.Item(GameText.resolve(TaskManagerTexts.END_TASK_LOWER), true,
                        () -> this.end(process.pid())),
                new ContextMenu.Item(GameText.resolve(FramesTaskTexts.END_TREE), true,
                        () -> feed.endTree(process.pid())),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(GameText.resolve(FramesTaskTexts.SET_PRIORITY), priorities)), mx, my);
    }

    /** What the window does for the edition drawn in it. */
    private final class Own extends Window {

        @Override
        public TaskTable.IMenu menu() {
            return FramesTaskManagerApp.this::openMenu;
        }
    }
}
