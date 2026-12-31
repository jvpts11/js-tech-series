/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.api.client.ISkin;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.motion.Motion;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.text.GameText;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The desktop's window manager: the windows, back to front, and the workspace that is up. A window belongs to the
 * program whose key it goes by, and a dialog to the window that asked it, so the two come forward, go away and close
 * together. Only the windows on the workspace that is up are drawn and answer the pointer; the rest stay exactly as
 * they were left.
 */
final class DesktopWindows {

    private final DesktopState desktop;
    /** The windows, back to front. */
    private final List<DesktopWindow> windows = new ArrayList<>();
    /** The windows closed and still being drawn going away, oldest first. */
    private final List<DesktopWindow> closing = new ArrayList<>();
    /** Which workspace is up, counted from nought; always the first on a desktop that has only one. */
    private int shown;
    /** How many windows each program has opened since the desktop came up, which is what "Most used" ranks by. */
    private final Map<String, Integer> opened = new HashMap<>();
    /**
     * Whether the player clicked the bare desktop since a window last came forward: the windows keep their order, but
     * none of them has the focus, so none takes the keyboard or wears the focused look.
     */
    private boolean onDesktop;
    private long raised;

    DesktopWindows(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The windows, back to front. */
    List<DesktopWindow> all() {
        return windows;
    }

    /** Which workspace is up, counted from nought. */
    int workspace() {
        return shown;
    }

    /** Puts another workspace up; only what belongs there is drawn and answers the pointer from then on. */
    void setWorkspace(final int workspace) {
        shown = workspace;
    }

    /** Whether a window is out of sight: put away, or on a workspace that is not up. */
    boolean away(final DesktopWindow w) {
        return w.minimized() || !w.on(shown);
    }

    /** The topmost window that is on show, which receives the keyboard and the wheel; or null. */
    @Nullable
    DesktopWindow front() {
        for (int i = windows.size() - 1; i >= 0; i--) {
            if (!away(windows.get(i))) {
                return windows.get(i);
            }
        }
        return null;
    }

    /** The window with the focus, which takes the keyboard: the one in front, or none after a click on the desktop. */
    @Nullable
    DesktopWindow focused() {
        return onDesktop ? null : front();
    }

    /** Takes the focus away from every window, as a click on the bare desktop does. */
    void focusDesktop() {
        onDesktop = true;
    }

    /** Whether the front window's program has a modal dialog open, which disables everything behind it. */
    boolean focusModal() {
        final DesktopWindow f = front();
        return f != null && f.app().modalActive();
    }

    /** The windows put away on the workspace that is up, in the order they were opened, dialogs aside. */
    List<DesktopWindow> putAwayHere() {
        final List<DesktopWindow> out = new ArrayList<>();
        for (final DesktopWindow w : windows) {
            if (w.minimized() && !w.dialog() && w.owner() == null && w.on(shown)) {
                out.add(w);
            }
        }
        /*
         * By when each was opened and not by how they are stacked, since bringing one back restacks the list and the
         * icons beside it must not jump about when that happens.
         */
        out.sort(Comparator.comparingInt(DesktopWindow::serial));
        return out;
    }

    /** Every window listed under {@code key}, back to front, a program's own and its dialogs alike. */
    List<DesktopWindow> group(final String key) {
        final List<DesktopWindow> out = new ArrayList<>();
        for (final DesktopWindow w : windows) {
            if (w.groupKey().equals(key)) {
                out.add(w);
            }
        }
        return out;
    }

    /** The same, without the dialogs up over them: a panel has a program's windows on it, and no dialog of theirs. */
    List<DesktopWindow> tasks(final String key) {
        return group(key).stream().filter(w -> !w.dialog()).toList();
    }

    /** How many times a window was brought to the front, so who asked for something knows whether one was. */
    long raised() {
        return raised;
    }

    /** The dialog up over {@code w}, or null: while there is one, {@code w} takes nothing itself. */
    @Nullable
    DesktopWindow dialogOf(final DesktopWindow w) {
        for (final DesktopWindow other : windows) {
            if (other.owner() == w) {
                return other;
            }
        }
        return null;
    }

    /** How many programs are open, on every workspace; a dialog is a question a program asks, not a program. */
    int openPrograms() {
        int open = 0;
        for (final DesktopWindow w : windows) {
            if (!w.dialog()) {
                open++;
            }
        }
        return open;
    }

    /**
     * Opens a program's window at its default size, clamped to the work area but never below the program's minimum
     * while there is room for it, so it opens laid out rather than collapsed on a small monitor. Each window opens a
     * little further down and across than the last, on the workspace that is up, which is where whoever started it
     * is looking.
     */
    void open(final String key, final IDesktopApp app) {
        final DesktopWindow opened = placed(key, app);
        opened.move(desktop.motion().start(MotionKinds.WINDOW_OPEN));
        windows.add(opened);
        keepTheirPlace(opened);
        onDesktop = false;
        raised++;
        this.opened.merge(key, 1, Integer::sum);
        // A copy's window is the system telling of a copy, not a program being loaded.
        if (!CopyWindows.KEY.equals(key)) {
            desktop.programStarting(key);
        }
    }

    /** Stands {@code app} where it would open, with nothing of a program being opened, as a monitor's face shows it. */
    void stand(final String key, final IDesktopApp app) {
        windows.add(placed(key, app));
    }

    /* A window for {@code app} where one opens. */
    private DesktopWindow placed(final String key, final IDesktopApp app) {
        final DesktopViewport view = desktop.view();
        final int top = view.workAreaTop();
        final int workH = view.workAreaBottom() - top;
        final int availW = view.width() - 16;
        final int availH = workH - 16;
        final int w = availW >= app.minWidth() ? Math.min(app.defaultWidth(), availW) : availW;
        final int h = availH >= app.minHeight() ? Math.min(app.defaultHeight(), availH) : availH;
        // A window that draws its own frame keeps its own size, which may be more than was clamped.
        final int shownW = app.drawsOwnFrame() ? app.defaultWidth() : w;
        final int shownH = app.drawsOwnFrame() ? app.defaultHeight() : h;
        // Under CTWM a window that fits beside the Icon Manager opens there, and leaves it in sight.
        final int manager = desktop.panelStyle() == PanelStyle.CTWM ? CtwmShell.MANAGER_W + 8 : 0;
        final int right = view.width() - (shownW <= view.width() - manager ? manager : 0);
        final int x = Math.max(0, Math.min(Math.max(48, (right - w) / 2 + windows.size() * 12), right - shownW));
        final int y = Math.max(top, Math.min(Math.max(top + 6, top + (workH - h) / 2 + windows.size() * 12),
                view.workAreaBottom() - shownH));
        // Told what it is drawn in first, for what it keeps on its title bar goes by that.
        app.applySkin(desktop.prefs().skin());
        final DesktopWindow opened = new DesktopWindow(app, key, x, y, w, h);
        opened.titled(desktop.prefs().skin());
        /*
         * A program whose least size is more than the work area opens maximised, filling it, rather than at its least
         * size with its buttons under the taskbar; restored, it goes back to the size it would have had.
         */
        if (availW < app.minWidth() || availH < app.minHeight()) {
            opened.toggleMaximize();
        }
        opened.setWorkspaces(WorkspaceSet.only(shown));
        return opened;
    }

    /** How many windows the program under {@code key} has opened since the desktop came up. */
    int openedCount(final String key) {
        return opened.getOrDefault(key, 0);
    }

    /**
     * Opens {@code dialog} as a window over the one running {@code ownerApp}, centred across it and hung just under
     * its title bar, so the owner's name and edges stay in view around the question it is asking. The owner comes
     * forward first, so the pair reads as one program that just asked something.
     */
    void openDialog(final IDesktopApp ownerApp, final IDesktopApp dialog) {
        DesktopWindow ownerWin = null;
        for (final DesktopWindow w : windows) {
            if (w.app() == ownerApp || w.app() instanceof FramedApp framed && framed.inner() == ownerApp) {
                ownerWin = w;
            } else if (w.app() == dialog) {
                focus(w);
                return;
            }
        }
        if (ownerWin != null) {
            openOver(ownerWin, dialog);
        }
    }

    /**
     * Gives a dialog a program drew over itself a window of its own in front of that program's; one of the desktop's
     * own, a question or an error, has no {@code asker} and stands in the middle of the work area.
     */
    void showPopup(@Nullable final DesktopWindow asker, final Popup popup, final UiContext drawn) {
        for (final DesktopWindow w : windows) {
            if (w.app() instanceof PopupWindowApp shown && shown.popup() == popup) {
                return;
            }
        }
        closing.removeIf(w -> w.app() instanceof PopupWindowApp shown && shown.popup() == popup);
        final ISkin look = drawn.skin() == desktop.prefs().skin() ? null : drawn.skin();
        openOver(asker, new PopupWindowApp(popup, asker, look));
    }

    /** Puts away the windows of the dialogs answered since, and gives the ones that came to hold more their room. */
    void settlePopups() {
        for (final DesktopWindow w : List.copyOf(windows)) {
            if (!(w.app() instanceof PopupWindowApp shown)) {
                continue;
            }
            if (!shown.popup().isOpen()) {
                close(w);
            } else if (shown.outgrown()) {
                final DesktopViewport view = desktop.view();
                w.resizeTo(shown.defaultWidth(), shown.defaultHeight(), view.width(), view.workAreaBottom());
            }
        }
    }

    /** The window a dialog drawn by its program, or by the desktop, has; null while it has none. */
    @Nullable
    DesktopWindow windowOf(final Popup popup) {
        for (final DesktopWindow w : windows) {
            if (w.app() instanceof PopupWindowApp shown && shown.popup() == popup) {
                return w;
            }
        }
        return null;
    }

    private void openOver(@Nullable final DesktopWindow ownerWin, final IDesktopApp dialog) {
        final DesktopViewport view = desktop.view();
        final int top = view.workAreaTop();
        final int w = Math.max(dialog.minWidth(), Math.min(dialog.defaultWidth(), view.width() - 8));
        final int h = Math.max(dialog.minHeight(), Math.min(dialog.defaultHeight(), view.workAreaBottom() - top - 8));
        final int middle = ownerWin == null ? view.width() / 2 : ownerWin.x() + ownerWin.width() / 2;
        final int under = ownerWin == null ? top + (view.workAreaBottom() - top - h) / 2
                : ownerWin.y() + ownerWin.titleHeight() + 6;
        final int x = Math.max(0, Math.min(middle - w / 2, view.width() - w));
        final int y = Math.max(top, Math.min(under, view.workAreaBottom() - h));
        dialog.applySkin(desktop.prefs().skin());
        final DesktopWindow made = new DesktopWindow(dialog, ownerWin == null ? "" : ownerWin.appKey(), x, y, w, h);
        made.titled(desktop.prefs().skin());
        made.asDialog(ownerWin);
        made.setWorkspaces(ownerWin == null ? WorkspaceSet.EVERY : ownerWin.workspaces());
        made.move(desktop.motion().start(MotionKinds.DIALOG_OPEN));
        if (ownerWin != null) {
            ownerWin.setMinimized(false);
            bringToFront(ownerWin);
        }
        windows.add(made);
        onDesktop = false;
    }

    /** Puts {@code w} in front, and its dialogs in front of it, in the order they were opened. */
    void bringToFront(final DesktopWindow w) {
        if (!windows.remove(w)) {
            return;
        }
        windows.add(w);
        onDesktop = false;
        raised++;
        final List<DesktopWindow> dialogs = new ArrayList<>();
        for (final DesktopWindow other : windows) {
            if (other.owner() == w) {
                dialogs.add(other);
            }
        }
        for (final DesktopWindow dialog : dialogs) {
            bringToFront(dialog);
        }
        keepTheirPlace(w);
    }

    /* The windows kept on top go back over {@code raised}, unless it is one of them or a question one asks. */
    private void keepTheirPlace(final DesktopWindow raised) {
        final DesktopWindow root = raised.owner() == null ? raised : raised.owner();
        if (root.onTop()) {
            return;
        }
        final List<DesktopWindow> kept = new ArrayList<>();
        for (final DesktopWindow other : windows) {
            if (other.onTop() || other.owner() != null && other.owner().onTop()) {
                kept.add(other);
            }
        }
        windows.removeAll(kept);
        windows.addAll(kept);
    }

    /**
     * Stands the windows of {@code order}, back to front, over one another as they are there, each with its dialogs
     * still in front of it; the others keep the places they had among them, and whoever has the focus of none keeps
     * none.
     */
    void restack(final List<DesktopWindow> order) {
        final Deque<DesktopWindow> next = new ArrayDeque<>(order);
        final List<DesktopWindow> stacked = new ArrayList<>(windows.size());
        for (final DesktopWindow w : windows) {
            if (w.owner() == null) {
                stacked.add(order.contains(w) ? next.removeFirst() : w);
            }
        }
        for (final DesktopWindow dialog : windows) {
            if (dialog.owner() != null) {
                stacked.add(stacked.indexOf(dialog.owner()) + 1, dialog);
            }
        }
        windows.clear();
        windows.addAll(stacked);
    }

    /** Brings the window seen at that point of the desktop to the front, for a press its scroll bar took. */
    void raiseAt(final double x, final double y) {
        for (int i = windows.size() - 1; i >= 0; i--) {
            final DesktopWindow w = windows.get(i);
            if (!away(w) && x >= w.x() && x < w.x() + w.width() && y >= w.y() && y < w.y() + w.height()) {
                bringToFront(w);
                return;
            }
        }
    }

    /** Puts the window at {@code index} in the stack in front, when there is one there. */
    void bringToFront(final int index) {
        if (index >= 0 && index < windows.size()) {
            bringToFront(windows.get(index));
        }
    }

    /** Brings {@code w} up and forward: a dialog comes with the window it belongs to. */
    void focus(final DesktopWindow w) {
        final DesktopWindow root = w.owner() != null ? w.owner() : w;
        // A window asked for by name from another workspace takes the desktop there, as CDE did.
        if (!root.on(shown)) {
            shown = WorkspaceSet.first(root.workspaces());
        }
        for (final DesktopWindow other : group(root.groupKey())) {
            if (other == root || other.owner() == root) {
                other.setMinimized(false);
            }
        }
        bringToFront(root);
        if (w != root) {
            bringToFront(w);
        }
    }

    /** Sends a window behind every other, its dialogs with it and still in front of it. */
    void lower(final DesktopWindow w) {
        final List<DesktopWindow> sent = new ArrayList<>();
        for (final DesktopWindow other : windows) {
            if (other == w || other.owner() == w) {
                sent.add(other);
            }
        }
        windows.removeAll(sent);
        sent.remove(w);
        windows.addAll(0, sent);
        windows.add(0, w);
    }

    /**
     * Says which workspaces a window is on, its dialogs with it. One taken off the workspace that is up simply leaves
     * it, as it did on CDE, and is found again on any workspace it is still on.
     */
    void occupy(final DesktopWindow w, final int workspaces) {
        for (final DesktopWindow other : windows) {
            if (other == w || other.owner() == w) {
                other.setWorkspaces(workspaces);
            }
        }
    }

    void bringGroupToFront(final String key) {
        for (final DesktopWindow w : group(key)) {
            if (!w.dialog()) {
                bringToFront(w);
            }
        }
    }

    void restoreGroup(final String key) {
        for (final DesktopWindow w : group(key)) {
            w.setMinimized(false);
        }
        bringGroupToFront(key);
    }

    void minimizeGroup(final String key) {
        for (final DesktopWindow w : group(key)) {
            w.setMinimized(true);
        }
    }

    void minimizeOthers(final String key) {
        for (final DesktopWindow w : windows) {
            w.setMinimized(!w.groupKey().equals(key));
        }
        bringGroupToFront(key);
    }

    /**
     * Closes every window of a program, front first. The ones holding work that closing would lose are asked about
     * one at a time, and one the player keeps leaves the rest as they are.
     */
    void closeGroup(final String key) {
        final List<DesktopWindow> mine = group(key);
        final Deque<DesktopWindow> holding = new ArrayDeque<>();
        for (int i = mine.size() - 1; i >= 0; i--) {
            final DesktopWindow w = mine.get(i);
            // A dialog goes with the window that asked it, or stays with it.
            if (w.dialog() || !windows.contains(w)) {
                continue;
            }
            if (w.app().unsavedWork()) {
                holding.add(w);
            } else {
                close(w);
            }
        }
        askCloseEach(holding);
    }

    /**
     * Ends {@code w} as the player asked, by its title bar, the panel or the program's own Exit: a program holding
     * work that closing would lose is brought forward and asked about first, and only Yes ends it.
     */
    void askClose(final DesktopWindow w) {
        if (!windows.contains(w) || !w.app().unsavedWork()) {
            close(w);
            return;
        }
        final Deque<DesktopWindow> asked = new ArrayDeque<>();
        asked.add(w);
        askCloseEach(asked);
    }

    /**
     * Ends {@code w}: its dialogs go first, since a window put away takes its questions with it. On a desktop where
     * closing moves, the window leaves the stack at once, so nothing reaches it any more, and is drawn going away
     * for as long as that takes; its program is told it closed when it is gone from the glass.
     */
    void close(final DesktopWindow w) {
        for (final DesktopWindow other : new ArrayList<>(windows)) {
            if (other.owner() == w) {
                close(other);
            }
        }
        if (!windows.remove(w)) {
            return;
        }
        if (w.app() instanceof PopupWindowApp shown) {
            shown.leave();
        }
        // A window that has not been drawn yet has nothing on the glass to watch go.
        final Motion going = w.drawn() && !away(w) ? desktop.motion().start(MotionKinds.WINDOW_CLOSE)
                : Motion.FINISHED;
        if (going.done(DesktopMotion.now())) {
            w.app().onClosed();
            return;
        }
        w.move(going);
        closing.add(w);
    }

    /** The windows still going away, oldest first: gone from the stack, still on the glass. */
    List<DesktopWindow> closing() {
        return closing;
    }

    /** Tells each window that has finished going away by {@code nowMs} that it closed, and lets it go. */
    void settleClosing(final double nowMs) {
        if (closing.isEmpty()) {
            return;
        }
        for (final DesktopWindow w : new ArrayList<>(closing)) {
            if (w.motion().done(nowMs)) {
                closing.remove(w);
                w.app().onClosed();
            }
        }
    }

    /**
     * Ends the newest window of the program {@code key}, dialogs aside, when it has one, asking first about work not
     * saved as {@link #askClose} does.
     */
    void askCloseNewest(final String key) {
        for (int i = windows.size() - 1; i >= 0; i--) {
            final DesktopWindow w = windows.get(i);
            if (!w.dialog() && w.appKey().equals(key)) {
                askClose(w);
                return;
            }
        }
    }

    /** The window running {@code app}, or null when none is. */
    @Nullable
    DesktopWindow windowOf(final IDesktopApp app) {
        for (final DesktopWindow w : windows) {
            if (w.app() == app) {
                return w;
            }
        }
        return null;
    }

    /** Ends the window running {@code app}, when there is one. */
    void closeOf(final IDesktopApp app) {
        for (final DesktopWindow w : new ArrayList<>(windows)) {
            if (w.app() == app) {
                close(w);
            }
        }
    }

    /** Has {@code w} fill the left half of the room the panels leave the windows, or the right one. */
    void half(final DesktopWindow w, final boolean atLeft) {
        final DesktopViewport view = desktop.view();
        final int top = view.workAreaTop();
        final int left = view.workAreaLeft();
        final int wide = (view.width() - left) / 2;
        w.snapTo(atLeft ? left : left + wide, top, atLeft ? wide : view.width() - left - wide,
                view.workAreaBottom() - top);
    }

    /** Puts every window away, which is what Show desktop on the panel's menu does. */
    void showDesktop() {
        for (final DesktopWindow w : windows) {
            w.setMinimized(true);
        }
    }

    /** Steps the open windows down and to the right from the work area's corner, the way a cascade does. */
    void cascade() {
        final DesktopViewport view = desktop.view();
        int step = 0;
        for (final DesktopWindow w : windows) {
            if (away(w)) {
                continue;
            }
            w.setMaximized(false);
            w.moveTo(16 + step * 12, view.workAreaTop() + 10 + step * 12, view.workAreaTop(), view.width(),
                    view.workAreaBottom());
            step++;
        }
    }

    /*
     * Asks about the first of {@code holding}, the others after it once it is closed. The question is the desktop's
     * own, over every window, so it reads the same whatever program holds the work.
     */
    private void askCloseEach(final Deque<DesktopWindow> holding) {
        final DesktopWindow w = holding.poll();
        if (w == null) {
            return;
        }
        focus(w);
        // The panel's popup of a program's windows takes clicks ahead of a question, so it goes first.
        desktop.taskPopup().dismiss();
        final String name = desktop.nameOf(w.appKey());
        desktop.notices().ask(name, GameText.resolve(DesktopTexts.UNSAVED_CLOSE.with(name)), () -> {
            close(w);
            askCloseEach(holding);
        });
    }
}
