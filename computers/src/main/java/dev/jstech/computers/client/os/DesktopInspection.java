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
import dev.jstech.computers.gui.layout.CdeExitLayout;
import dev.jstech.computers.gui.layout.CdeFrontPanelLayout;
import dev.jstech.computers.gui.layout.CdeWindowIconLayout;
import dev.jstech.computers.gui.layout.ChromoShellLayout;
import dev.jstech.computers.gui.layout.TransitionPanelLayout;
import dev.jstech.computers.gui.layout.VolumePopupLayout;
import dev.jstech.computers.gui.layout.WifiPopupLayout;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.os.OsMotions;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.motion.MotionStyles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What the client tests read of a desktop and where they click on it: the same hit areas the player clicks, found
 * by what they read as, in screen coordinates. The desktop screen answers these as its own public methods; they live
 * here, apart from how the desktop works, so reading the screen is not wading through them.
 */
interface DesktopInspection {

    /** Whether the launcher the panel opens is open. */
    default boolean isStartOpen() {
        return desktop().start().isOpen();
    }

    /** Whether the folders of a Frames' programs stand open beside its Start: XP's All Programs, or 95's Programs. */
    default boolean isAllProgramsOpen() {
        return desktop().start().programsOpen();
    }

    /** The names Frames XP's All Programs holds, folder by folder: every program, the system's places aside. */
    default List<String> allProgramsLabels() {
        final List<String> out = new ArrayList<>();
        for (final Launcher l : desktop().start().luna().listed()) {
            out.add(l.label());
        }
        return out;
    }

    /** Screen position of Frames XP's All Programs row. */
    default int[] allProgramsPoint() {
        return screen(desktop().start().luna().allPoint());
    }

    /** Asks how to log off, as Frames XP's Log Off does. */
    default void openLogOffDialog() {
        desktop().power().openLogOff();
    }

    /** Screen position of the button for that power action on Frames XP's window that is up. */
    default int[] powerButtonPoint(final int action) {
        return screen(desktop().power().pointOf(action));
    }

    /** The programs the open launcher lists for what is typed in its search, or every one with nothing typed. */
    default List<String> startFound() {
        return desktop().start().filtered().stream().map(Launcher::label).toList();
    }

    /** Screen y of the top of the launcher, which a test holds against the top of the desktop. */
    default int startMenuTop() {
        final DesktopViewport view = desktop().view();
        return view.screenY(desktop().start().top(view.height() - DesktopScreen.TASKBAR_H));
    }

    /** Screen position of the desktop's top-left corner: window and app geometry is relative to it. */
    default int desktopX() {
        return desktop().view().left();
    }

    default int desktopY() {
        return desktop().view().top();
    }

    /** The scale the desktop is drawn at, as a factor, which a test needs to land a click on a scaled desktop. */
    default double desktopScale() {
        return desktop().view().scale();
    }

    /** Whether the panel's own menu is open. */
    default boolean isPanelMenuOpen() {
        return desktop().panelMenu().isOpen();
    }

    /** Whether a program's menu, the one its panel entry opens, is open. */
    default boolean isTaskMenuOpen() {
        return desktop().taskbar().menu().isOpen();
    }

    /**
     * Screen position of the centre of the {@code index}-th panel entry, wherever this panel keeps its entries:
     * centred on Frames 11, from the left on every other panel.
     */
    @Nullable
    default int[] taskButtonPoint(final int index) {
        final TaskStrip strip = desktop().taskbar().strip(desktop().view().width());
        return index >= 0 && index < strip.entries().size() ? taskEntryPoint(strip.entries().get(index).key()) : null;
    }

    /**
     * Screen position of the centre of the panel entry of the program {@code key}, or null when the panel has none
     * for it. On Frames XP a pinned program with no window is its quick launch icon.
     */
    @Nullable
    default int[] taskEntryPoint(final String key) {
        final DesktopState desktop = desktop();
        final DesktopViewport view = desktop.view();
        final TaskStrip strip = desktop.taskbar().strip(view.width());
        final int index = TaskbarGroups.indexOf(strip.entries(), desktop.keyFor(key));
        if (index < 0) {
            return null;
        }
        if (desktop.unixShell().active()) {
            final int[] at = desktop.unixShell().point("task." + strip.entries().get(index).key());
            final int[] kept = at != null ? at
                    : desktop.unixShell().point("launch." + strip.entries().get(index).key());
            return kept == null ? null : screen(kept);
        }
        final int half = DesktopScreen.TASKBAR_H / 2;
        final int y = view.screenY(view.panelOnTop() ? half : view.height() - half);
        if (strip.w()[index] > 0) {
            return new int[] {view.screenX(strip.x()[index] + strip.w()[index] / 2), y};
        }
        final int quick = strip.quickIndexOf(index);
        return quick < 0 ? null
                : new int[] {view.screenX(strip.quickX() + quick * TaskStrip.QL_W + TaskStrip.QL_W / 2), y};
    }

    /** The programs the panel lists, in order, by what they read as: the pinned ones first, then every open one. */
    default List<String> taskEntryLabels() {
        final List<String> out = new ArrayList<>();
        for (final TaskbarGroups.Entry entry : desktop().taskbar().entries()) {
            out.add(desktop().nameOf(entry.key()));
        }
        return out;
    }

    /** The programs pinned to the panel, by the label the panel shows them under. */
    default List<String> pinnedLabels() {
        final List<String> out = new ArrayList<>();
        for (final String key : desktop().taskbar().pinnedKeys()) {
            out.add(desktop().nameOf(key));
        }
        return out;
    }

    /** Whether the panel's popup (the windows of one program) is up. */
    default boolean isTaskPopupOpen() {
        return desktop().taskPopup().isOpen();
    }

    /** The titles the panel's popup lists, in order, empty when it is not up. */
    default List<String> taskPopupTitles() {
        return desktop().taskPopup().titles();
    }

    /** The desktop-local centre of the popup's {@code index}-th card or row, where a test clicks it. */
    default int[] taskPopupItemPoint(final int index) {
        return desktop().taskPopup().itemPoint(index);
    }

    /** The desktop-local centre of the popup's close box for its {@code index}-th window. */
    default int[] taskPopupClosePoint(final int index) {
        return desktop().taskPopup().closePoint(index);
    }

    /** The labels of the open program menu, in order, empty when none is up. */
    default List<String> taskMenuLabels() {
        final List<String> out = new ArrayList<>();
        final ContextMenu menu = desktop().taskbar().menu();
        if (menu.isOpen()) {
            for (final ContextMenu.Item item : menu.items()) {
                out.add(item.label());
            }
        }
        return out;
    }

    /** The desktop-local centre of the program menu's entry {@code label}, or null when it is not there. */
    @Nullable
    default int[] taskMenuPoint(final String label) {
        final int index = taskMenuLabels().indexOf(label);
        return index < 0 ? null : desktop().taskbar().menu().itemCenter(index);
    }

    /** The titles of the dialog windows up on the desktop, front-most last. */
    default List<String> dialogTitles() {
        final List<String> out = new ArrayList<>();
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.dialog()) {
                out.add(w.app().title());
            }
        }
        return out;
    }

    /** The dialog window up over a window of the program {@code label}, or null. */
    @Nullable
    default DesktopWindow dialogWindowFor(final String label) {
        final String key = desktop().keyFor(label);
        final List<DesktopWindow> windows = desktop().wm().all();
        for (int i = windows.size() - 1; i >= 0; i--) {
            final DesktopWindow w = windows.get(i);
            if (w.dialog() && w.groupKey().equals(key)) {
                return w;
            }
        }
        return null;
    }

    /** The question or note up over the desktop, for a test to answer; null while none is. */
    @Nullable
    default QuestionPopup question() {
        return desktop().notices().question();
    }

    /** Screen position of the centre of the panel menu's {@code label} entry, or null when it is not there. */
    @Nullable
    default int[] panelMenuPoint(final String label) {
        final int[] local = desktop().panelMenu().pointOf(label);
        return local == null ? null : screen(local);
    }

    /** Screen position of the middle of one of the Front Panel's controls, under the arrow at its head. */
    default int[] frontPanelPoint(final CdeFrontPanelLayout.Control control) {
        final DesktopViewport view = desktop().view();
        final CdeFrontPanelLayout.Rect r = CdeFrontPanelLayout.control(control, view.width(), view.height());
        return new int[] {view.screenX(r.x() + r.w() / 2),
                view.screenY(r.y() + CdeFrontPanelLayout.ARROW_H + (r.h() - CdeFrontPanelLayout.ARROW_H) / 2)};
    }

    /**
     * Screen position of the middle of the button for workspace {@code index}, from nought: the Front Panel's on CDE,
     * the pager's cell on KDE 4, the switcher's on GNOME 2.
     */
    default int[] workspacePoint(final int index) {
        final DesktopViewport view = desktop().view();
        if (desktop().transitionPanel()) {
            final int[] local = desktop().transitionPanels().workspacePoint(index);
            return new int[] {view.screenX(local[0]), view.screenY(local[1])};
        }
        final CdeFrontPanelLayout.Rect r = CdeFrontPanelLayout.workspace(index, view.width(), view.height());
        return new int[] {view.screenX(r.x() + r.w() / 2), view.screenY(r.y() + r.h() / 2)};
    }

    /** Screen position of a title-bar button (1 minimise, 2 maximise, 3 the way out) of the window so labelled. */
    default int[] windowButtonPoint(final String label, final int button) {
        final String key = desktop().keyFor(label);
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.appKey().equals(key)) {
                return screen(w.buttonCentre(button));
            }
        }
        return new int[] {0, 0};
    }

    /** Whether the window so labelled is still on its way: growing in, going down to its button or coming back. */
    default boolean windowMoving(final String label) {
        final String key = desktop().keyFor(label);
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.appKey().equals(key)) {
                return !w.motion().done(DesktopMotion.now());
            }
        }
        return false;
    }

    /** How many closed windows are still drawn going away. */
    default int windowsGoingAway() {
        return desktop().wm().closing().size();
    }

    /** Whether the colour a boot picture left still covers the desktop, giving way to it. */
    default boolean veiled() {
        return desktop().veil().alpha(DesktopMotion.now()) > 0;
    }

    /** Whether the launcher is still on its way in. */
    default boolean launcherMoving() {
        return desktop().start().moving();
    }

    /** Whether the window labelled {@code label} is fading in or out right now, drawn off the glass first. */
    default boolean windowFading(final String label) {
        final String key = desktop().keyFor(label);
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.appKey().equals(key)) {
                return w.motion().fades() && !w.motion().done(DesktopMotion.now());
            }
        }
        return false;
    }

    /** Whether only the title bar of the window labelled {@code label} is flying, to its button or back. */
    default boolean windowCaptionFlying(final String label) {
        final String key = desktop().keyFor(label);
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.appKey().equals(key)) {
                return w.motion().is(MotionStyles.CAPTION) && !w.motion().done(DesktopMotion.now());
            }
        }
        return false;
    }

    /** Where a desktop-local point is on the game's screen. */
    default int[] glassPoint(final int localX, final int localY) {
        final DesktopViewport view = desktop().view();
        return new int[] {view.screenX(localX), view.screenY(localY)};
    }

    /** Opens the dialog that asks whether to shut the machine down. */
    default void openPowerDialog() {
        desktop().power().open();
    }

    /** How grey the desktop behind the power dialog has gone, from 0 to 1. */
    default float powerGreyed() {
        return desktop().power().greyed();
    }

    /** Whether CDE's busy light is lit this frame. */
    default boolean busyLightLit() {
        return desktop().busyLit();
    }

    /** Whether a copy window is up. */
    default boolean copyWindowUp() {
        return desktop().copies().window() != null;
    }

    /** Whether a copy is under way on the desktop's machine. */
    default boolean copyUnderWay() {
        return desktop().copying();
    }

    /** Where the copy window's pause button is on the screen, or the origin when no window with one is up. */
    default int[] copyPausePoint() {
        final CopyProgressApp window = desktop().copies().window();
        return window == null || window.pausePoint() == null ? new int[] {0, 0} : screen(window.pausePoint());
    }

    /** How far through its run of copies the desktop's machine is, from 0 to 1, or 0 with none under way. */
    default double copyFraction() {
        final CopyRun run = CopyRun.of(DesktopCopies.run(desktop().hostPos()), DesktopCopies.now());
        return run == null ? 0.0 : run.fraction();
    }

    /** Whether the copies on the desktop's machine are paused, as the machine last said. */
    default boolean copyPaused() {
        final CopyRun run = CopyRun.of(DesktopCopies.run(desktop().hostPos()), DesktopCopies.now());
        return run != null && run.paused();
    }

    /** Whether that kind of thing ({@code window_open}, {@code menu_show}...) moves on this desktop as it is now. */
    default boolean kindMoves(final String kind) {
        return desktop().motion().spec(kind).moves();
    }

    /** The name of the motion profile this desktop moves by: {@code frames_xp}, {@code plasma}. */
    default String motionProfile() {
        return OsMotions.of(desktop().panelStyle(), desktop().periodPanel()).name();
    }

    /** Screen position of the arrow at the head of a Front Panel control, which raises what is behind it. */
    default int[] frontPanelArrowPoint(final CdeFrontPanelLayout.Control control) {
        final DesktopViewport view = desktop().view();
        final CdeFrontPanelLayout.Rect r = CdeFrontPanelLayout.control(control, view.width(), view.height());
        return new int[] {view.screenX(r.x() + r.w() / 2), view.screenY(r.y() + CdeFrontPanelLayout.ARROW_H / 2 + 1)};
    }

    /** The name the Front Panel is showing over the control the pointer rests on, or empty while it shows none. */
    default String frontPanelTip() {
        return desktop().cdePanels().shownTip();
    }

    /** What the subpanel standing on the Front Panel lists, top to bottom, or nothing when none is up. */
    default List<String> subpanelLabels() {
        return desktop().cdeLaunchers().labels();
    }

    /** Screen position of the line so labelled on the subpanel that is up, or null. */
    @Nullable
    default int[] subpanelPoint(final String label) {
        final DesktopViewport view = desktop().view();
        final int[] at = desktop().cdeLaunchers().rowCentre(label, view.width(), view.height());
        return at == null ? null : screen(at);
    }

    /** The names under the icons of the Application Manager window so titled, or nothing when it is not up. */
    default List<String> applicationManagerNames(final String windowTitle) {
        final DesktopWindow w = desktop().windowFor(windowTitle);
        return w != null && w.app() instanceof ApplicationManagerApp app ? app.names() : List.of();
    }

    /** Screen position of the icon so named in the Application Manager window so titled, or null. */
    @Nullable
    default int[] applicationManagerPoint(final String windowTitle, final String name) {
        final DesktopWindow w = desktop().windowFor(windowTitle);
        final int[] at = w != null && w.drawn() && w.app() instanceof ApplicationManagerApp app
                ? app.iconCentre(name) : null;
        return at == null ? null : screen(at);
    }

    /** What the Workstation Info window shows, as {@code label=value}, or nothing while it is not up. */
    default List<String> workstationInfoFacts() {
        final DesktopWindow w = desktop().windowFor(
                WindowKeys.of(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "workstation_info")));
        return w != null && w.app() instanceof WorkstationInfoApp app ? app.shownFacts() : List.of();
    }

    /** CDE's look as the desktop is wearing it, as the machine would keep it. */
    default String wornCdeStyle() {
        return desktop().prefs().cdeStyle().encoded();
    }

    /** Screen position of a page on the Style Manager's strip, or null while the Style Manager is not up. */
    @Nullable
    default int[] styleManagerPagePoint(final String page) {
        final StyleManagerApp manager = styleManager();
        final int[] at = manager == null ? null : manager.pageCentre(page);
        return at == null ? null : screen(at);
    }

    /** Screen position of a palette on the Color page, or of a pattern on the Backdrop page, whichever is up. */
    @Nullable
    default int[] stylePageRowPoint(final String name) {
        final StyleManagerApp manager = styleManager();
        if (manager == null) {
            return null;
        }
        int[] at = shown(manager.colorPage()) ? manager.colorPage().rowCentre(name) : null;
        if (at == null && shown(manager.backdropPage())) {
            at = manager.backdropPage().rowCentre(name);
        }
        return at == null ? null : screen(at);
    }

    /** Screen position of a button of a Style Manager page: OK or Cancel on Color, Apply or Close on Backdrop. */
    @Nullable
    default int[] stylePageButtonPoint(final boolean color, final int button) {
        final StyleManagerApp manager = styleManager();
        if (manager == null) {
            return null;
        }
        final int[] at = color
                ? shown(manager.colorPage()) ? manager.colorPage().buttonCentre(button) : null
                : shown(manager.backdropPage()) ? manager.backdropPage().buttonCentre(button) : null;
        return at == null ? null : screen(at);
    }

    /**
     * Screen position of a part of the Style Manager's Audio page: {@code mute}, {@code monitor}, {@code speakers},
     * {@code ok}, {@code cancel}, or {@code scale} at the volume {@code value}; null while the page is not up.
     */
    @Nullable
    default int[] styleAudioPoint(final String part, final int value) {
        final StyleManagerApp manager = styleManager();
        final CdeAudioPage page = manager == null ? null : manager.audioPage();
        final int[] at = shown(page) ? page.partCentre(part, value) : null;
        return at == null ? null : screen(at);
    }

    /** Screen position of the middle of EXIT on the Front Panel. */
    default int[] exitPoint() {
        final DesktopViewport view = desktop().view();
        final CdeFrontPanelLayout.Rect r = CdeFrontPanelLayout.exit(view.width(), view.height());
        return new int[] {view.screenX(r.x() + r.w() / 2), view.screenY(r.y() + r.h() / 2)};
    }

    /** Whether the dialog that shuts the machine down or restarts it is up. */
    default boolean powerDialogOpen() {
        return desktop().power().isOpen();
    }

    /**
     * Whether the power dialog is up and has been drawn. A loaded client can run several ticks between frames, and
     * the dialog learns where its buttons stand only when it is drawn, so a click waits for this.
     */
    default boolean powerDialogShown() {
        return desktop().power().shown();
    }

    /** Screen position of a button of CDE's Exit dialog, by the numbers {@link CdeExitLayout} gives them. */
    default int[] exitDialogPoint(final int button) {
        final DesktopViewport view = desktop().view();
        final CdeFrontPanelLayout.Rect r = CdeExitLayout.button(button, view.width(), view.height());
        return new int[] {view.screenX(r.x() + r.w() / 2), view.screenY(r.y() + r.h() / 2)};
    }

    /** What the window menu CDE has up lists, top to bottom, or nothing when none is up. */
    default List<String> windowMenuLabels() {
        return desktop().cdeWindowMenu().labels();
    }

    /** Screen position of the entry so labelled on the window menu that is up, or null. */
    @Nullable
    default int[] windowMenuPoint(final String label) {
        final int[] at = desktop().cdeWindowMenu().entryCentre(label);
        return at == null ? null : screen(at);
    }

    /** Screen position of the box of workspace {@code index} on the Occupy Workspace dialog that is up, or null. */
    @Nullable
    default int[] occupyBoxPoint(final int index) {
        final OccupyWorkspaceDialog dialog = occupyDialog();
        return dialog == null ? null : screen(dialog.boxCentre(index));
    }

    /** Screen position of OK on the Occupy Workspace dialog that is up, or null. */
    @Nullable
    default int[] occupyOkPoint() {
        final OccupyWorkspaceDialog dialog = occupyDialog();
        return dialog == null ? null : screen(dialog.okCentre());
    }

    /** The workspaces the window so labelled is on, counted from nought. */
    default List<Integer> workspacesOf(final String label) {
        final List<Integer> out = new ArrayList<>();
        final String key = desktop().keyFor(label);
        for (final DesktopWindow w : desktop().wm().all()) {
            if (!w.dialog() && w.appKey().equals(key)) {
                for (int i = 0; i < WorkspaceSet.COUNT; i++) {
                    if (w.on(i)) {
                        out.add(i);
                    }
                }
                break;
            }
        }
        return out;
    }

    /** Screen position of the icon CDE stands the {@code index}-th put-away window of this workspace as. */
    default int[] putAwayIconPoint(final int index) {
        final DesktopViewport view = desktop().view();
        final CdeFrontPanelLayout.Rect tile = CdeWindowIconLayout.tile(index, view.width(), view.workAreaTop());
        return new int[] {view.screenX(tile.x() + tile.w() / 2), view.screenY(tile.y() + tile.h() / 2)};
    }

    /** Which workspace is up, counted from nought. */
    default int shownWorkspace() {
        return desktop().wm().workspace();
    }

    /** The labels of the program windows that are on show: open, not put away, on the workspace that is up. */
    default List<String> shownWindowLabels() {
        final DesktopWindows wm = desktop().wm();
        final List<String> out = new ArrayList<>();
        for (final DesktopWindow w : wm.all()) {
            if (!w.dialog() && !wm.away(w)) {
                out.add(desktop().nameOf(w.appKey()));
            }
        }
        return out;
    }

    /** What the title bars of the windows on show say. */
    default List<String> shownWindowTitles() {
        final DesktopWindows wm = desktop().wm();
        final List<String> out = new ArrayList<>();
        for (final DesktopWindow w : wm.all()) {
            if (!wm.away(w)) {
                out.add(desktop().titleOf(w));
            }
        }
        return out;
    }

    /** The memory meter's "used/total MB": what the system and the open windows hold, of the machine's whole. */
    default String memoryMeter() {
        return desktop().memory().meterText();
    }

    /** The heading of the balloon the notification area is showing, or empty while it shows none. */
    default String balloonTitle() {
        return desktop().notices().balloonTitle();
    }

    /** The words of the balloon the notification area is showing, or empty while it shows none. */
    default String balloonBody() {
        return desktop().notices().balloonBody();
    }

    /**
     * The desktop-local centre of the balloon's button {@code index}, 0 its action and 1 what only puts it away, where
     * a test clicks it; zeros while no balloon offering an action is up.
     */
    default int[] balloonButtonCenter(final int index) {
        return desktop().notices().offerButtonCenter(index);
    }

    /** The labels of the program windows this desktop has open (dialogs aside), back to front. */
    default List<String> openWindowLabels() {
        final List<String> out = new ArrayList<>();
        for (final DesktopWindow w : desktop().wm().all()) {
            if (!w.dialog()) {
                out.add(desktop().nameOf(w.appKey()));
            }
        }
        return out;
    }

    /** The first window one of the machine's Σ# programs has open on this desktop, or null. */
    @Nullable
    default SigmaWindowApp programWindow() {
        for (final DesktopWindow open : desktop().wm().all()) {
            if (open.app() instanceof SigmaWindowApp app) {
                return app;
            }
        }
        return null;
    }

    /** Screen position of a point on the panel clear of Start and of the task buttons: its empty stretch. */
    default int[] emptyPanelPoint() {
        final DesktopViewport view = desktop().view();
        return new int[] {view.screenX(desktop().taskbar().emptyX(view.width())),
                view.screenY(view.height() - DesktopScreen.TASKBAR_H / 2)};
    }

    /** Where the speaker on the panel is, on the screen. */
    default int[] speakerPoint() {
        final DesktopViewport view = desktop().view();
        if (desktop().gnome2()) {
            return new int[] {view.screenX(desktop().transitionPanels().gnome2SpeakerX(view.width()) + 4),
                    view.screenY(DesktopScreen.TASKBAR_H / 2)};
        }
        final boolean top = view.panelOnTop();
        final int panelY = top ? 0 : view.height() - view.panelBand();
        return new int[] {view.screenX(desktop().tray().speakerX(view.width(), top) + 4),
                view.screenY(panelY + DesktopScreen.TASKBAR_H / 2)};
    }

    /** The screen point in the middle of a notebook's battery on the panel at the desktop's foot. */
    default int[] batteryPoint() {
        final DesktopViewport view = desktop().view();
        return new int[] {view.screenX(desktop().tray().batteryX(view.width())),
                view.screenY(view.height() - view.panelBand() + DesktopScreen.TASKBAR_H / 2)};
    }

    /** The desktop-local middle of what goes by {@code id} on the pane a notebook's battery opens, or null. */
    @Nullable
    default int[] batteryPanePoint(final String id) {
        return desktop().battery().point(id);
    }

    /**
     * Where a part of the open volume control is, on the screen: {@code track} at the volume {@code index},
     * {@code mute}, {@code chevron}, {@code output} number {@code index}, or {@code footer}; null when it has none.
     */
    @Nullable
    default int[] volumePoint(final String part, final int index) {
        final int[] p = desktop().volume().pointOf(part, index);
        return p == null ? null : screen(p);
    }

    default boolean volumeControlOpen() {
        return desktop().volume().controlOpen();
    }

    default boolean volumeMenuOpen() {
        return desktop().volume().menuOpen();
    }

    /** The volume the panel shows, and whether it shows it muted. */
    default int volumeShown() {
        return desktop().volume().volume();
    }

    default boolean mutedShown() {
        return desktop().volume().muted();
    }

    /** The volume control this desktop opens, by the name of its look, or empty on a desktop with none. */
    default String volumeLook() {
        final VolumePopupLayout.Look look = desktop().volume().look();
        return look == null ? "" : look.name();
    }

    /**
     * The desktop-local middle of what opens the Wi-Fi picker: the network icon on the panel or on GNOME 2's top
     * panel, or the fan in Quince's menu bar; null where none does (Quince OS 9 keeps its AirPort in the Apple menu).
     */
    @Nullable
    default int[] wifiIconPoint() {
        final DesktopState d = desktop();
        if (!d.wifi().offered()) {
            return null;
        }
        final DesktopViewport view = d.view();
        if (d.quince()) {
            return d.quinceShell().fanBars(d.quinceShell().look()) == QuinceBars.NO_FAN ? null
                    : new int[] {QuinceBars.fanX(d.textFont(), 0, view.width(), QuinceBars.clock())
                            + QuinceBars.FAN_W / 2, QuinceBars.BAR_H / 2};
        }
        if (d.gnome2()) {
            return d.transitionPanels().networkPoint();
        }
        final boolean top = view.panelOnTop();
        final int panelY = top ? 0 : view.height() - view.panelBand();
        return new int[] {d.tray().networkX(view.width(), top) + PanelTray.speakerWidth() / 2,
                panelY + DesktopScreen.TASKBAR_H / 2};
    }

    /**
     * The desktop-local middle of a part of the open Wi-Fi picker: {@code row}, {@code connect}, {@code field} or
     * {@code ok} of network {@code index}, or its {@code radio}, {@code settings} or {@code select}; null when none
     * is up.
     */
    @Nullable
    default int[] wifiPoint(final String part, final int index) {
        return desktop().wifi().pointOf(part, index);
    }

    default boolean wifiPickerOpen() {
        return desktop().wifi().isOpen();
    }

    /** Whether the machine has a Wi-Fi picker: a Wi-Fi card, on a system that had Wi-Fi of its own. */
    default boolean wifiOffered() {
        return desktop().wifi().offered();
    }

    /** Whether the open picker is asking a password again, the machine having refused the last one. */
    default boolean wifiRefused() {
        return desktop().wifi().refused();
    }

    /** The signal the network icon shows, in percent, or -1 while the machine is on no Wi-Fi. */
    default int wifiSignalShown() {
        return desktop().wifiSignal();
    }

    /** The picker this desktop opens, by the name of its form, or empty on a desktop with none. */
    default String wifiLook() {
        final WifiPopupLayout.Look look = desktop().wifi().look();
        return look == null ? "" : look.name();
    }

    /** Where the open picker stands: its list, GNOME 3's menu, or a password being asked; by name. */
    default String wifiStage() {
        return desktop().wifi().stage().name();
    }

    /** How many networks the open picker lists. */
    default int wifiNetworksShown() {
        return desktop().wifi().shown().size();
    }

    /** Screen coordinates of the Start button's centre. */
    default int startButtonX() {
        final PanelStyle style = desktop().panelStyle();
        final int[] unix = desktop().unixShell().active() ? desktop().unixShell().point("menu") : null;
        if (unix != null) {
            return desktop().view().screenX(unix[0]);
        }
        // KDE 4's orb, and GNOME 2's Applications menu along its top.
        if (desktop().kde4()) {
            return desktop().view().screenX(TransitionPanelLayout.ORB_X + TransitionPanelLayout.ORB / 2);
        }
        if (desktop().gnome2()) {
            return desktop().view().screenX(desktop().transitionPanels().menuPoint(0)[0]);
        }
        if (desktop().javaDesktop()) {
            return desktop().view().screenX(desktop().transitionPanels().launchPoint()[0]);
        }
        if (style == PanelStyle.FRAMES_7) {
            return desktop().view().screenX(AeroSuperbar.START_W / 2);
        }
        if (style == PanelStyle.FRAMES_10) {
            return desktop().view().screenX(MetroTaskbar.START_W / 2);
        }
        if (style == PanelStyle.FRAMES_11) {
            // Start moves with the centred group of the taskbar, as the taskbar itself places it.
            final DesktopViewport view = desktop().view();
            return view.screenX(desktop().taskbar().modernStartLeft(view.width()) + DesktopScreen.WIN11_SLOT / 2);
        }
        if (style == PanelStyle.CHROMO) {
            return desktop().view().screenX(ChromoShellLayout.SHELF_FIRST / 2);
        }
        return desktop().view().screenX(30);
    }

    /** Screen coordinates of the status at the right of ChromoOS's shelf, which opens its quick settings. */
    default int[] chromoStatusPoint() {
        final DesktopViewport view = desktop().view();
        return new int[] {view.screenX(view.width() - DesktopScreen.TASKBAR_H / 2),
                view.screenY(view.height() - DesktopScreen.TASKBAR_H / 2)};
    }

    /** Whether ChromoOS's launcher is up. */
    default boolean chromoLauncherOpen() {
        return desktop().chromoShell().launcherOpen();
    }

    /** Whether ChromoOS has its launcher or its quick settings up. */
    default boolean chromoOpen() {
        return desktop().chromoShell().open();
    }

    /** Screen coordinates of a part of Frames 10's taskbar: {@code search}, {@code view} or {@code action}. */
    default int[] tenBarPoint(final String part) {
        final DesktopViewport view = desktop().view();
        final int y = view.screenY(view.height() - DesktopScreen.TASKBAR_H / 2);
        final int x = switch (part) {
            case "search" -> MetroTaskbar.searchLeft() + MetroTaskbar.SEARCH_W / 2;
            case "view" -> MetroTaskbar.viewLeft() + MetroTaskbar.VIEW_W / 2;
            default -> view.width() - 6;
        };
        return new int[] {view.screenX(x), y};
    }

    /**
     * Screen coordinates of a button of Frames 12's Autopilot pane, or null while there is none of that name: see
     * {@link FramesAutopilot#button}.
     */
    @Nullable
    default int[] autopilotButton(final String name) {
        final int[] at = FramesAutopilot.button(desktop(), name);
        return at == null ? null : new int[] {desktop().view().screenX(at[0]), desktop().view().screenY(at[1])};
    }

    /** Whether Frames 10's Action Center is up. */
    default boolean actionCenterOpen() {
        return desktop().actionCenter().isOpen();
    }

    /** Whether Frames 10's Task View is up. */
    default boolean taskViewOpen() {
        return desktop().taskView().isOpen();
    }

    /** The tiles of Frames 10's Start as this desktop holds them, each {@code <program>:<size>}. */
    default List<String> startTiles() {
        return desktop().start().metro().encodedTiles();
    }

    /** Screen coordinates of the middle of the tile that starts {@code program} on Frames 10's Start, or null. */
    @Nullable
    default int[] tileCenter(final String program) {
        final int[] local = desktop().start().metro().tilePoint(program);
        return local == null ? null : new int[] {desktop().view().screenX(local[0]),
                desktop().view().screenY(local[1])};
    }

    /** The notices this desktop has raised since it came up, newest first, by their headings. */
    default List<String> noticeTitles() {
        final List<String> out = new ArrayList<>();
        for (final DesktopNotices.Notice notice : desktop().notices().history()) {
            out.add(notice.title());
        }
        return out;
    }

    default int startButtonY() {
        // GNOME's Activities corner and GNOME 2's menus live in the top bar; every other panel sits at the bottom.
        final DesktopViewport view = desktop().view();
        final int[] unix = desktop().unixShell().active() ? desktop().unixShell().point("menu") : null;
        if (unix != null) {
            return view.screenY(unix[1]);
        }
        final int half = DesktopScreen.TASKBAR_H / 2;
        return view.screenY(view.barOnTop() ? half : view.height() - half);
    }

    /** Screen coordinates of GNOME 2's menu {@code index} along the top: Applications, Places, System. */
    default int[] gnome2MenuPoint(final int index) {
        final int[] local = desktop().transitionPanels().menuPoint(index);
        return new int[] {desktop().view().screenX(local[0]), desktop().view().screenY(local[1])};
    }

    /** Screen coordinates of KDE 4's cashew. */
    default int[] cashewPoint() {
        final int[] local = desktop().transitionPanels().cashewPoint();
        return new int[] {desktop().view().screenX(local[0]), desktop().view().screenY(local[1])};
    }

    /** Which workspace is up, counted from nought. */
    default int workspaceShown() {
        return desktop().workspace();
    }

    /** The face this desktop wears by its skin's form: BEVEL, LUNA, OXYGEN, CLEARLOOKS and so on. */
    default String formShown() {
        return desktop().prefs().skin().form().name();
    }

    /** Whether the desktop runs its basic look because the machine's graphics cannot run its effects. */
    default boolean basicLook() {
        return desktop().prefs().effects().basic();
    }

    /** The labels on KDE 4's Kickoff list as it stands, and the tab that is up. */
    default List<String> kickoffRows() {
        final List<String> out = new ArrayList<>();
        for (final Kickoff4Menu.Row row : desktop().kickoff4().rows()) {
            out.add(row.name());
        }
        return out;
    }

    default String kickoffTab() {
        return desktop().kickoff4().tab().name();
    }

    /** Screen coordinates of Kickoff's tab of that name: FAVORITES, APPLICATIONS, COMPUTER, RECENTLY_USED, LEAVE. */
    default int[] kickoffTabPoint(final String tab) {
        final DesktopViewport view = desktop().view();
        Kickoff4Menu.Tab which = Kickoff4Menu.Tab.FAVORITES;
        for (final Kickoff4Menu.Tab each : Kickoff4Menu.Tab.values()) {
            if (each.name().equals(tab)) {
                which = each;
            }
        }
        final int[] local = desktop().kickoff4().tabPoint(which, view.height() - view.panelBand());
        return new int[] {view.screenX(local[0]), view.screenY(local[1])};
    }

    /** Screen x of the middle of the launcher's entries, while it is open. */
    default int startMenuItemX() {
        return desktop().view().screenX(desktop().start().itemX(-1));
    }

    /**
     * Screen x of the centre of the {@code index}-th launcher entry. Frames XP lays its entries in two columns
     * (programs left, places right), so the column depends on the entry.
     */
    default int startMenuItemX(final int index) {
        return desktop().view().screenX(desktop().start().itemX(index));
    }

    default int startMenuItemY(final int index) {
        return desktop().view().screenY(desktop().start().itemY(index));
    }

    /** Whether the desktop's right-click menu is up. */
    default boolean deskMenuOpen() {
        return desktop().deskMenu().isOpen();
    }

    /** The desktop-local centre of the desk menu's item {@code index}, where a test clicks it. */
    default int[] deskMenuItemCenter(final int index) {
        return desktop().deskMenu().itemCenter(index);
    }

    /** The labels of the desk menu's items, in order, so a test finds one by name. */
    default List<String> deskMenuLabels() {
        return desktop().deskMenu().labels();
    }

    /** The desktop-local centre of item {@code index} of the menu open beside the desk menu, or null when none is. */
    @Nullable
    default int[] deskSubmenuItemCenter(final int index) {
        return desktop().deskMenu().submenuItemCenter(index);
    }

    /** The names of the files and folders on the desktop, as their icons read. */
    default List<String> desktopItemNames() {
        final List<String> out = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : desktop().deskFiles()) {
            out.add(FsPaths.fileName(file.path()));
        }
        return out;
    }

    /** The names under the wallpaper's icons ahead of the files, in their order, the trash first where it stands. */
    default List<String> deskIconLabels() {
        final List<String> out = new ArrayList<>();
        for (final Launcher l : desktop().deskIcons()) {
            out.add(l.label());
        }
        return out;
    }

    /** The desktop-local middle of the wallpaper icon so named, a program's, the trash's or a file's; or null. */
    @Nullable
    default int[] deskIconPoint(final String name) {
        final List<Launcher> icons = desktop().deskIcons();
        final List<DiskFilesPayload.WireFile> files = desktop().deskFiles();
        for (int slot = 0; slot < icons.size() + files.size(); slot++) {
            final String label = slot < icons.size() ? icons.get(slot).label()
                    : FsPaths.fileName(files.get(slot - icons.size()).path());
            if (label.equals(name)) {
                return desktop().iconGrid().centreOf(slot);
            }
        }
        return null;
    }

    /** The trash window that is up, or null while none is. */
    @Nullable
    default TrashApp trashWindow() {
        final DesktopWindow open = desktop().windowFor(WindowKeys.TRASH);
        return open != null && open.app() instanceof TrashApp app ? app : null;
    }

    /** The desktop these questions are asked of: the one shown by the screen that answers them. */
    private DesktopState desktop() {
        return ((DesktopScreen) this).state();
    }

    /** A desktop-local point as the screen position a click is given in. */
    private int[] screen(final int[] local) {
        final DesktopViewport view = desktop().view();
        return new int[] {view.screenX(local[0]), view.screenY(local[1])};
    }

    /*
     * The Style Manager once its window has been drawn: a program learns where it stands by drawing, so before its
     * first frame the places it gives for its controls are not where they will be.
     */
    @Nullable
    private StyleManagerApp styleManager() {
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.drawn() && w.app() instanceof StyleManagerApp manager) {
                return manager;
            }
        }
        return null;
    }

    /** The Occupy Workspace dialog that is up and drawn, front-most first, or null. */
    @Nullable
    private OccupyWorkspaceDialog occupyDialog() {
        final List<DesktopWindow> windows = desktop().wm().all();
        for (int i = windows.size() - 1; i >= 0; i--) {
            if (windows.get(i).drawn() && windows.get(i).app() instanceof OccupyWorkspaceDialog dialog) {
                return dialog;
            }
        }
        return null;
    }

    /* Whether {@code app} is up in a window that has been drawn. */
    private boolean shown(@Nullable final IDesktopApp app) {
        if (app == null) {
            return false;
        }
        for (final DesktopWindow w : desktop().wm().all()) {
            if (w.app() == app) {
                return w.drawn();
            }
        }
        return false;
    }
}
