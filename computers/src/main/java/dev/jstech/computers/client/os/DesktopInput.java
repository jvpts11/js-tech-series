/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.CdeFrontPanelLayout;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.NiDepositPayload;
import dev.jstech.computers.operation.payload.NiShiftInsertPayload;
import dev.jstech.computers.operation.payload.workshop.WorkshopActionPayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.core.client.gui.component.ContextMenu;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Where the pointer and the keyboard go on the desktop. A click travels down one layer at a time: whatever is modal
 * takes it first, then the panel, then the windows, then the wallpaper and its icons, and only what nothing claimed
 * reaches the container underneath. Each layer says whether it took the click, so the order they are tried in is the
 * whole of the routing and reads in one place. The keys go the same way: a dialog, the desktop's own menus and boxes,
 * an open launcher, and then the window in front.
 *
 * <p>What the screen itself should do with an event nothing here took (the container's own click, drag or key) is
 * answered with {@link Click#CONTAINER}, and the screen passes it on.
 */
final class DesktopInput {

    /** The screen the events arrive at, which a key nothing on the desktop took goes back to. */
    /* The screen the desktop fills, null for a remote session's desktop drawn in a window. */
    @Nullable
    private final DesktopScreen screen;
    private final DesktopState desktop;
    /** The window being moved by its title bar, and where on it the pointer took hold; or null. */
    @Nullable
    private DesktopWindow dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    /** The window being resized by an edge; or null. */
    @Nullable
    private DesktopWindow resizing;
    /** The window whose title-bar button is held down, drawn pushed in until the button is let go; or null. */
    @Nullable
    private DesktopWindow pressedButton;
    /** When the icon that is picked was clicked, which tells a double click. */
    private long pickedAt;
    /** Whether the button went down on the touch keyboard, whose drag and release are its own. */
    private boolean onKeyboard;
    /** The window whose title was pressed last, and when, for the press that follows it. */
    @Nullable
    private DesktopWindow titlePressed;
    private long titlePressedAt;
    /** The keys that work the windows, before any program's own. */
    private final DesktopKeys keys;

    /** How close two clicks on one icon must come to open it, in milliseconds. */
    private static final long DOUBLE_CLICK_MS = 300L;
    /* The desktops whose windows fill the screen on a double click of the title, and have a menu under it. */
    private static final Set<PanelStyle> TITLE_FILLS = EnumSet.of(PanelStyle.FRAMES_95, PanelStyle.FRAMES_XP,
            PanelStyle.FRAMES_7, PanelStyle.FRAMES_10, PanelStyle.FRAMES_11, PanelStyle.KDE, PanelStyle.GNOME,
            PanelStyle.CINNAMON, PanelStyle.DROIDIX);
    /* The Frames whose Ctrl+Shift+Esc opens the Task Manager: every one since the first with a Task Manager. */
    private static final Set<PanelStyle> TASK_MANAGER_KEYS = EnumSet.of(PanelStyle.FRAMES_XP, PanelStyle.FRAMES_7,
            PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);

    DesktopInput(@Nullable final DesktopScreen screen, final DesktopState desktop) {
        this.screen = screen;
        this.desktop = desktop;
        this.keys = new DesktopKeys(desktop);
    }

    /**
     * A button pressed at a point on the game's screen. Whatever menu was down and the press did not land on goes with
     * it, whoever's it is: the desktop's own, one of a program in another window, one of the panel's.
     */
    Click click(final double absX, final double absY, final int button) {
        final List<ContextMenu.Down> down = ContextMenu.down();
        final Click out = clicked(absX, absY, button);
        final double x = desktop.view().localX(absX);
        final double y = desktop.view().localY(absY);
        down.forEach(menu -> menu.closeUnlessAt(x, y));
        desktop.taskPopup().pressed();
        return out;
    }

    private Click clicked(final double absX, final double absY, final int button) {
        // The monitor's frame is not the desktop: nothing on the desktop, nor a slot under it, takes a click there.
        if (!desktop.view().onGlass(absX, absY)) {
            return Click.TAKEN;
        }
        // On a touch monitor the system's touch keyboard takes the touches that land on it, ahead of everything.
        final TouchKeyboard keyboard = desktop.touchKeyboard();
        final double atX = desktop.view().localX(absX);
        final double atY = desktop.view().localY(absY);
        onKeyboard = keyboard.shown() && keyboard.box().contains(atX, atY);
        if (onKeyboard) {
            keyboard.touch(atX, atY).ifPresent(this::typeTouched);
            return Click.TAKEN;
        }
        keyboard.reveal();
        // A greeter over the desktop takes every click until it is logged in through.
        if (desktop.greeter().click(atX, atY)) {
            return Click.TAKEN;
        }
        // So does the lock screen of an RDP session holding the computer, but for its Sign in.
        if (RemoteLockFace.on(desktop.host()) != null) {
            final DesktopViewport lockView = desktop.view();
            RemoteLockFace.click(desktop.host(), lockView.width(), lockView.height(), atX, atY);
            return Click.TAKEN;
        }
        if (clickedOverlay(absX, absY, button)) {
            return Click.TAKEN;
        }
        final DesktopViewport view = desktop.view();
        final double mouseX = view.localX(absX);
        final double mouseY = view.localY(absY);
        final int tbY = view.height() - view.panelBand();
        // A system without its shell has no panel to click, and no icons on its background.
        final boolean shell = !desktop.lacks(SystemTree.Role.SHELL);
        final DesktopWindow front = desktop.wm().front();
        final long raised = desktop.wm().raised();
        final boolean started = desktop.start().isOpen();
        if (shell && clickedPanel(mouseX, mouseY, button, tbY)) {
            // The bar has the focus after a click on it, unless the click was about a window or the launcher.
            if (button == 0 && barAt(mouseY, tbY) && !started && !desktop.start().isOpen()
                    && desktop.wm().front() == front && desktop.wm().raised() == raised) {
                desktop.wm().focusDesktop();
            }
            return Click.TAKEN;
        }
        // The desktop's own menu lies over the windows, so a click on it is not the window's under it.
        if (desktop.deskMenu().holds(mouseX, mouseY)) {
            desktop.deskMenu().mouseClicked(mouseX, mouseY, button);
            return Click.TAKEN;
        }
        final Click inWindow = clickedWindow(absX, absY, mouseX, mouseY, button);
        if (inWindow == Click.TAKEN) {
            return Click.TAKEN;
        }
        if (inWindow == Click.CONTAINER || shell && clickedDesktop(mouseX, mouseY, button) == Click.CONTAINER) {
            return Click.CONTAINER;
        }
        return Click.TAKEN;
    }

    /** The pointer moved to a point on the game's screen with a button held. */
    Click drag(final double absX, final double absY, final int button) {
        if (onKeyboard || boxed() || covered()) {
            return Click.TAKEN;
        }
        final DesktopViewport view = desktop.view();
        final double x = view.localX(absX);
        final double y = view.localY(absY);
        if (desktop.volume().mouseDragged(x, y)) {
            return Click.TAKEN;
        }
        if (desktop.start().dragged(x, y) || desktop.chromoShell().dragged(x) || desktop.unixShell().dragged(x)
                || desktop.droidixShell().dragged(x, y)) {
            return Click.TAKEN;
        }
        if (dragging != null) {
            dragging.moveTo((int) x - dragOffsetX, (int) y - dragOffsetY, view.workAreaTop(), view.width(),
                    view.workAreaBottom());
            return Click.TAKEN;
        }
        if (resizing != null) {
            resizing.applyResize(x, y, view.workAreaTop(), view.width(), view.workAreaBottom());
            return Click.TAKEN;
        }
        // An icon dragged across the desktop, or the rubber band swept over it.
        if (desktop.drags().drag(x, y)) {
            return Click.TAKEN;
        }
        /*
         * While the window in front that carries the inventory holds a stack on the cursor, a drag is the
         * container's own spreading across slots, so it goes to the container, not the program.
         */
        final DesktopWindow w = desktop.wm().front();
        if (w != null && w.app() instanceof IInventoryBandApp && !desktop.carried().isEmpty()) {
            return Click.CONTAINER;
        }
        if (w != null) {
            w.app().mouseDragged(w, x, y, button);
            return Click.TAKEN;
        }
        return Click.CONTAINER;
    }

    /** A button let go at a point on the game's screen. */
    Click release(final double absX, final double absY, final int button) {
        final DesktopViewport view = desktop.view();
        final double x = view.localX(absX);
        final double y = view.localY(absY);
        if (onKeyboard) {
            onKeyboard = false;
            return Click.TAKEN;
        }
        desktop.volume().mouseReleased();
        desktop.chromoShell().released();
        desktop.droidixShell().released();
        desktop.unixShell().released();
        if (desktop.notices().releasePopup(x, y, button)) {
            return Click.TAKEN;
        }
        if (desktop.start().released(x, y)) {
            return Click.TAKEN;
        }
        // Letting go ends the sweep; whatever it covered stays selected.
        if (desktop.drags().endBand()) {
            return Click.TAKEN;
        }
        /*
         * A title-bar button pressed on the way down fires only when let go over that same button; dragging off it
         * takes it back. Either way it comes back out.
         */
        if (pressedButton != null) {
            releaseTitleButton(x, y);
            return Click.TAKEN;
        }
        final boolean iconDropped = desktop.drags().dropIcon(x, y);
        final boolean movingWindow = dragging != null || resizing != null;
        /*
         * A file dragged out of a file manager and let go outside it is the desktop's to place, before the file
         * manager sees the release, so its own drop inside its window does not also run.
         */
        if (!iconDropped && !movingWindow && desktop.drags().dropFromFileManager(x, y)) {
            return Click.CONTAINER;
        }
        // Otherwise the release goes to the program in front, for a drag and drop inside its window.
        if (!iconDropped && !movingWindow) {
            final DesktopWindow w = desktop.wm().front();
            if (w != null) {
                w.app().mouseReleased(w, x, y, button);
            }
        }
        /*
         * Edge snapping on the modern desktops: a window let go against an edge of the screen tiles to it, the top
         * edge filling the work area and a side edge filling that half.
         */
        if (dragging != null && (desktop.panelStyle() == PanelStyle.FRAMES_11 || desktop.linuxDesktop())) {
            snap(dragging, (int) x, (int) y);
        }
        dragging = null;
        if (resizing != null) {
            resizing.endResize();
            resizing = null;
        }
        return Click.CONTAINER;
    }

    /** A character typed; returns whether the desktop took it. */
    boolean typed(final char c) {
        if (desktop.notices().popupUp() || covered()) {
            return true;
        }
        // The Wi-Fi picker takes the typing while it asks a password, or while Plasma's search has it.
        if (desktop.wifi().isOpen() && desktop.wifi().typed(c)) {
            return true;
        }
        // Droidix's and ChromoOS's searches take the typing while they are up.
        if (desktop.droidixShell().typed(c) || desktop.chromoShell().typed(c)
                || desktop.quinceShell().search().typed(c)) {
            return true;
        }
        final DeskFiles files = desktop.fileActions();
        // A desktop-icon rename captures typing before any window, until the name is as long as it may be.
        if (files.isRenaming() && c >= 32 && c != 127 && c != '/' && c != '\\' && files.type(c)) {
            return true;
        }
        // An open launcher's search box takes the typing; it is always focused while it is shown.
        if (desktop.start().type(c)) {
            return true;
        }
        // Frames 12's Autopilot box takes what is typed while its pane is open, under whatever menu is over it.
        if (FramesAutopilot.typed(desktop, c)) {
            return true;
        }
        final DesktopWindow w = desktop.wm().focused();
        return w != null && w.app().charTyped(c);
    }

    /**
     * A key, asked before the rest of the game. The desktop takes it ahead of everything only when something on it
     * is being typed at: one of its own menus or boxes, or the program in the window in front. Over everything else
     * a key stays whoever's it was, which is what keeps a recipe viewer's keys working on the items a window shows.
     */
    boolean keyFirst(final int key, final int scanCode, final int modifiers) {
        // A greeter or a lock over the desktop keeps every key from the windows behind it.
        if (covered()) {
            return screen != null && screen.keyPressed(key, scanCode, modifiers);
        }
        // The screen is printed whatever is in front of it: a program with the whole terminal would keep the key.
        if (key == GLFW.GLFW_KEY_PRINT_SCREEN) {
            CopiedThings.shoot(desktop, (modifiers & GLFW.GLFW_MOD_ALT) != 0);
            return true;
        }
        final DesktopNotices notices = desktop.notices();
        final PowerDialog power = desktop.power();
        // The keys that work the windows come before any program's, unless a question of the desktop's own is up.
        if (!notices.popupUp() && !power.isOpen() && keys.pressed(key, modifiers)) {
            return true;
        }
        // Motif's keys for a window's menu come before the window's own program, as a window manager's do.
        if (desktop.panelStyle() == PanelStyle.CDE && !notices.popupUp() && !power.isOpen()
                && desktop.cdeWindowMenu().keyPressed(key, modifiers, desktop.wm().front())) {
            return true;
        }
        if (notices.popupUp() || power.isOpen() || desktop.deskMenu().isOpen() || desktop.taskbar().menu().isOpen()
                || desktop.fileActions().isRenaming() || desktop.start().isOpen() || desktop.wifi().isOpen()
                || FramesAutopilot.open(desktop) || desktop.droidixShell().open()
                || desktop.chromoShell().open() || desktop.unixShell().pane() != UnixShell.Pane.NOTHING
                || desktop.quinceShell().search().isOpen()) {
            return screen != null && screen.keyPressed(key, scanCode, modifiers);
        }
        final DesktopWindow w = desktop.wm().focused();
        return w != null && (key != GLFW.GLFW_KEY_ESCAPE || takesEscape(w))
                && w.app().keyPressed(key, scanCode, modifiers);
    }

    /** A key pressed. */
    Click key(final int key, final int scanCode, final int modifiers) {
        // A greeter keeps the keyboard, Escape aside, until it is logged in through.
        if (desktop.greeter().key(key)) {
            return Click.TAKEN;
        }
        // A locked monitor takes no keys but Escape, which leaves it.
        if (RemoteLockFace.on(desktop.host()) != null && key != GLFW.GLFW_KEY_ESCAPE) {
            return Click.TAKEN;
        }
        // Escape leaves the monitor from a greeter or a lock; no window behind either gets to take it.
        if (covered()) {
            return Click.CONTAINER;
        }
        // The screen is printed with whatever is on it, a dialog too; with Alt, the window in front alone.
        if (key == GLFW.GLFW_KEY_PRINT_SCREEN) {
            CopiedThings.shoot(desktop, (modifiers & GLFW.GLFW_MOD_ALT) != 0);
            return Click.TAKEN;
        }
        // A modal dialog swallows every key; Enter or Escape dismisses it, and nothing leaks behind it.
        if (desktop.notices().keyPopup(key, scanCode, modifiers)) {
            return Click.TAKEN;
        }
        if (desktop.droidixShell().key(key, modifiers) || desktop.chromoShell().key(key, modifiers)
                || desktop.unixShell().key(key)) {
            return Click.TAKEN;
        }
        if (desktop.wifi().isOpen() && desktop.wifi().keyPressed(key, modifiers)) {
            return Click.TAKEN;
        }
        final VolumePopup volume = desktop.volume();
        if (key == 256 && volume.isOpen()) {
            volume.close();
            return Click.TAKEN;
        }
        if (key == 256 && desktop.battery().isOpen()) {
            desktop.battery().close();
            return Click.TAKEN;
        }
        if (key == 256 && desktop.playerShell().menuOpen()) {
            desktop.playerShell().close();
            return Click.TAKEN;
        }
        if (key == 256 && desktop.openLookShell().menuOpen()) {
            desktop.openLookShell().close();
            return Click.TAKEN;
        }
        if (key == 256 && desktop.ctwmShell().menuOpen()) {
            desktop.ctwmShell().close();
            return Click.TAKEN;
        }
        if (key == 256 && desktop.winX().isOpen()) {
            desktop.winX().close();
            return Click.TAKEN;
        }
        // The power dialog decides the fate of the whole machine, so it keeps the keyboard as it keeps the mouse.
        if (desktop.power().keyPressed(key)) {
            return Click.TAKEN;
        }
        // The keys that work the windows, where the key was not offered to the desktop ahead of the game.
        if (keys.pressed(key, modifiers)) {
            return Click.TAKEN;
        }
        // The desktop's menu and a program's are walked with the arrows and left with Escape, like any menu.
        final DeskMenu deskMenu = desktop.deskMenu();
        if (deskMenu.isOpen() && deskMenu.keyPressed(key, scanCode, modifiers)) {
            return Click.TAKEN;
        }
        if (desktop.taskbar().menu().isOpen() && desktop.taskbar().menu().keyPressed(key, scanCode, modifiers)) {
            return Click.TAKEN;
        }
        if (desktop.taskPopup().key() != null && key == 256) {
            desktop.taskPopup().dismiss();
            return Click.TAKEN;
        }
        // An icon's name being typed takes the keys first: Enter keeps it, Escape takes it back.
        final DeskFiles files = desktop.fileActions();
        if (files.isRenaming()) {
            switch (key) {
                case 257, 335 -> files.commitRename();
                case 256 -> files.cancelRename();
                case 259 -> files.backspace();
                default -> {
                    return Click.PASSED;
                }
            }
            return Click.TAKEN;
        }
        // An open launcher owns the keyboard ahead of the desktop, so Escape closes it rather than the desktop.
        if (desktop.quinceShell().search().key(key, modifiers) || desktop.start().keyPressed(key, modifiers)) {
            return Click.TAKEN;
        }
        // Ctrl+Shift+Esc opens the Task Manager on the Frames that have one, whatever has the focus, as theirs does.
        if (key == GLFW.GLFW_KEY_ESCAPE && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0
                && (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 && TASK_MANAGER_KEYS.contains(desktop.panelStyle())) {
            desktop.opener().openTaskManager();
            return Click.TAKEN;
        }
        // Quince's search comes up over whatever has the focus, as its Command and Space bring it.
        if (key == GLFW.GLFW_KEY_SPACE && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && desktop.quince()
                && desktop.quinceShell().look().lights()) {
            desktop.quinceShell().search().toggle();
            return Click.TAKEN;
        }
        // Autopilot's pane is docked under every menu and box above, each of which Escape puts away before it.
        if (FramesAutopilot.key(desktop, key, modifiers)) {
            return Click.TAKEN;
        }
        // The program with the focus has first refusal, of Escape too while it has something for it to put away.
        final DesktopWindow w = desktop.wm().focused();
        if (w != null && (key != GLFW.GLFW_KEY_ESCAPE || takesEscape(w))
                && w.app().keyPressed(key, scanCode, modifiers)) {
            return Click.TAKEN;
        }
        // A menu still down goes before the desktop does, whoever's it is.
        final List<ContextMenu.Down> down = ContextMenu.down();
        if (key == GLFW.GLFW_KEY_ESCAPE && !down.isEmpty()) {
            down.getLast().menu().close();
            return Click.TAKEN;
        }
        // A container screen closes on the inventory key; the desktop must not, or 'E' would put the shell away.
        if (key == Minecraft.getInstance().options.keyInventory.getKey().getValue()) {
            return Click.TAKEN;
        }
        return Click.CONTAINER;
    }

    /** Files of the player's real machine were let go over the game: the window with the focus may take them. */
    void filesDropped(final List<Path> files) {
        final DesktopWindow w = desktop.wm().focused();
        if (!desktop.notices().popupUp() && !covered() && w != null) {
            w.app().filesDropped(files);
        }
    }

    /** A key let go goes to the window with the focus, for a program that tells a press from a release. */
    boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        keys.released(key);
        final DesktopWindow w = desktop.wm().focused();
        return !desktop.notices().popupUp() && !covered() && w != null
                && w.app().keyReleased(key, scanCode, modifiers);
    }

    /** The wheel turned at a point on the game's screen; returns whether the desktop took it. */
    boolean scrolled(final double absX, final double absY, final double dy) {
        if (boxed() || covered()) {
            return true;
        }
        // The wheel over the speaker, or over its open control, turns the volume a step a notch.
        final DesktopViewport view = desktop.view();
        final double x = view.localX(absX);
        final double y = view.localY(absY);
        final VolumePopup volume = desktop.volume();
        final int panelY = view.panelOnTop() ? 0 : view.height() - view.panelBand();
        if (desktop.chromoShell().scrolled(dy) || desktop.droidixShell().scrolled(dy)) {
            return true;
        }
        if (dy != 0 && desktop.panelStyle() != PanelStyle.CDE && desktop.panelStyle() != PanelStyle.PLAYER
                && desktop.panelStyle() != PanelStyle.CHROMO && desktop.panelStyle() != PanelStyle.DROIDIX
                && (volume.over(x, y) || !desktop.gnome2()
                && desktop.tray().onSpeaker(x, y, view.width(), panelY, view.panelOnTop()))) {
            volume.nudge(dy > 0 ? 1 : -1);
            return true;
        }
        if (dy != 0 && (desktop.start().scrolled(x, y, dy) || FramesAutopilot.scrolled(desktop, x, y, view.width(),
                view.height() - DesktopScreen.TASKBAR_H, dy))) {
            return true;
        }
        final DesktopWindow w = desktop.wm().front();
        return w != null && w.app().mouseScrolled(dy);
    }

    /* Whether Escape is the window's: it says so, or a dialog of its own is up, which goes before the desktop does. */
    private static boolean takesEscape(final DesktopWindow window) {
        return window.app().wantsEscape() || window.app().modalActive();
    }

    /* Whether a dialog with no window of its own holds the whole desktop, so nothing under it is dragged or turned. */
    private boolean boxed() {
        return desktop.notices().popupUp() && !desktop.notices().inWindow();
    }

    /* Whether a greeter, or the lock screen of an RDP session holding the computer, stands over the whole desktop. */
    private boolean covered() {
        return desktop.greeter().active() || RemoteLockFace.on(desktop.host()) != null;
    }

    /**
     * Whatever is over everything else: the power dialog, an open program menu, the panel's popup, a modal dialog,
     * and a window holding a dialog of its own. Each of these is modal in its own way, so a click reaching one goes
     * no further down.
     */
    private boolean clickedOverlay(final double absX, final double absY, final int button) {
        final DesktopViewport view = desktop.view();
        final double x = view.localX(absX);
        final double y = view.localY(absY);
        // The power dialog decides the fate of the whole machine, so nothing behind it takes the click.
        if (desktop.power().click(x, y)) {
            return true;
        }
        // Frames 12's Autopilot pane takes a click on it while it is open.
        if (FramesAutopilot.click(desktop, x, y, view.width(), view.height() - DesktopScreen.TASKBAR_H)) {
            return true;
        }
        // A menu down from Quince's bar takes the next click wherever it lands.
        if (desktop.quince() && desktop.quinceShell().menuOpen()) {
            return desktop.quinceShell().click(x, y, button, view.width(), view.height());
        }
        // So does the menu of a player's desktop.
        if (desktop.player() != null && desktop.playerShell().menuOpen()) {
            return desktop.playerShell().click(x, y, view.height());
        }
        // And whatever Droidix has over its desk, which goes when a press lands off it, and OpenWindows' own menu.
        if (desktop.droidixShell().open()) {
            return desktop.droidixShell().click(x, y);
        }
        // ChromoOS's launcher and quick settings do the same.
        if (desktop.chromoShell().open()) {
            return desktop.chromoShell().click(x, y, view.height());
        }
        if (desktop.openLookShell().menuOpen()) {
            return desktop.openLookShell().click(x, y);
        }
        if (desktop.ctwmShell().menuOpen()) {
            return desktop.ctwmShell().click(x, y);
        }
        // The Wi-Fi picker takes the next click like a menu; a dialog of it asking a password keeps every click.
        if (desktop.wifi().isOpen()) {
            desktop.wifi().mouseClicked(x, y, button);
            return true;
        }
        // The volume control takes the next click like a menu: on it, it turns what it lands on; anywhere else it goes.
        final VolumePopup volume = desktop.volume();
        if (volume.isOpen()) {
            volume.mouseClicked(x, y, button);
            return true;
        }
        if (desktop.battery().isOpen()) {
            desktop.battery().click(x, y);
            return true;
        }
        if (desktop.taskbar().menu().isOpen()) {
            desktop.taskbar().menu().mouseClicked(x, y, button);
            return true;
        }
        // Frames 10's Task View takes the click it is over; its Action Center the clicks on it, and goes on others.
        final int tbY = view.height() - view.panelBand();
        if (desktop.taskView().isOpen() && desktop.taskView().click(x, y, view.width(), tbY)) {
            return true;
        }
        if (desktop.actionCenter().isOpen() && desktop.actionCenter().click(x, y, tbY, view.width())) {
            return true;
        }
        // A window's own menu on CDE takes the click too, unless it is on the very button the menu hangs from.
        final CdeWindowMenu windowMenu = desktop.cdeWindowMenu();
        if (windowMenu.isOpen() && windowMenu.clicked(x, y)) {
            return true;
        }
        final TaskPopup popup = desktop.taskPopup();
        if (popup.key() != null && popup.click(x, y, button)) {
            return true;
        }
        // A modal dialog swallows every click; only its OK button dismisses it, and a click beside it rings the bell.
        if (desktop.notices().clickPopup(x, y, button)) {
            return true;
        }
        // A program's own modal dialog isolates its window: the click goes to it and to nothing behind it.
        if (desktop.wm().focusModal()) {
            final DesktopWindow f = desktop.wm().front();
            if (f != null) {
                f.app().mouseClicked(f, x, y, button);
            }
            return true;
        }
        return false;
    }

    /*
     * Whether that height is on a bar the desktop's programs stand on, along the top or the foot; the Quince's, the
     * players' and the ones with no bar at all have none, their menus being the front window's own.
     */
    private boolean barAt(final double mouseY, final int tbY) {
        if (desktop.quince() || desktop.player() != null || desktop.panelStyle() == PanelStyle.DROIDIX
                || desktop.panelStyle() == PanelStyle.OPEN_LOOK || desktop.panelStyle() == PanelStyle.CTWM) {
            return false;
        }
        return mouseY >= tbY || desktop.view().panelOnTop() && mouseY < desktop.view().panelBand();
    }

    /**
     * The panel and everything that belongs to it: a balloon over it, its own menu, the speaker, the Start button and
     * an open launcher, and the row of program entries. The bar swallows any click that lands on it and misses all of
     * those, so nothing underneath ever reacts to a click on the panel.
     */
    private boolean clickedPanel(final double mouseX, final double mouseY, final int button, final int tbY) {
        final DesktopViewport view = desktop.view();
        // A balloon is dismissed by clicking it, and it swallows that click so nothing under it reacts.
        if (clickedBalloon(mouseX, mouseY)) {
            return true;
        }
        // Plasma's copy notification over the panel: its pause button and its cross, and nothing under it.
        if (desktop.copies().click(mouseX, mouseY)) {
            return true;
        }
        // Quince's bar and Dock are its whole panel: a click anywhere else goes on to the windows and the desktop.
        if (desktop.quince()) {
            return desktop.quinceShell().click(mouseX, mouseY, button, view.width(), view.height());
        }
        // A player's desktop has its name and its clock on its one panel, and nothing else to click.
        if (desktop.player() != null) {
            return desktop.playerShell().click(mouseX, mouseY, view.height());
        }
        // Droidix's status along the top and its bar at the foot are its whole panel; past them is the desk.
        if (desktop.panelStyle() == PanelStyle.DROIDIX) {
            return desktop.droidixShell().click(mouseX, mouseY);
        }
        // So is ChromoOS's.
        if (desktop.panelStyle() == PanelStyle.CHROMO) {
            return desktop.chromoShell().click(mouseX, mouseY, view.height());
        }
        // OpenWindows has no panel; its windows put away lie as icons along the foot.
        if (desktop.panelStyle() == PanelStyle.OPEN_LOOK && desktop.openLookShell().click(mouseX, mouseY)) {
            return true;
        }
        // CTWM's two small panels at the top, its workspaces and its Icon Manager, where no window covers them.
        if (desktop.panelStyle() == PanelStyle.CTWM
                && !DesktopPainter.windowOver(desktop.wm(), (int) mouseX, (int) mouseY)
                && desktop.ctwmShell().click(mouseX, mouseY)) {
            return true;
        }
        // The panel's menu takes the next click wherever it lands: on an entry it runs it, anywhere else it closes.
        final PanelMenu panelMenu = desktop.panelMenu();
        if (panelMenu.click(mouseX, mouseY) || desktop.winX().click(mouseX, mouseY)) {
            return true;
        }
        // GNOME's, Plasma's and Cinnamon's panels answer for all that is on them, and for the menu they open.
        if (desktop.unixShell().active()) {
            return desktop.unixShell().click(mouseX, mouseY, button);
        }
        final boolean cde = desktop.panelStyle() == PanelStyle.CDE;
        /*
         * KDE 4's pager and GNOME 2's two panels answer for their own parts; the task buttons and KDE 4's notification
         * area are the common ones below.
         */
        if (desktop.transitionPanel() && !desktop.transitionPanels().onCashew(mouseX, mouseY)
                && desktop.transitionPanels().click(mouseX, mouseY, button, tbY)) {
            return true;
        }
        // Linux Mint's Update Manager shield on the panel opens the Update Manager.
        if (button == 0 && !view.panelOnTop() && !desktop.gnome2()
                && desktop.tray().onUpdateShield(mouseX, mouseY, view.width(), tbY)) {
            desktop.opener().openOrFocus(WindowKeys.of(UpdateShieldTray.UPDATE_MANAGER));
            return true;
        }
        // A program's picture another mod keeps in the tray opens its program; GNOME 2's tray is on its top panel.
        if (!cde && !desktop.gnome2() && button == 0 && desktop.tray().clickedProgram(mouseX, mouseY, view.width(),
                view.panelOnTop() ? 0 : tbY, view.panelOnTop())) {
            return true;
        }
        // A notebook's battery on the panel tells how long it lasts and how it is spent.
        if (!cde && !desktop.gnome2() && button == 0 && desktop.notebook() != null && desktop.tray().onBattery(mouseX,
                mouseY, view.width(), view.panelOnTop() ? 0 : tbY, view.panelOnTop())) {
            desktop.wifi().close();
            desktop.battery().toggle();
            return true;
        }
        // The network icon on the panel opens the Wi-Fi picker, on a machine with a card and a system that had one.
        if (!cde && !desktop.gnome2() && button == 0 && desktop.wifi().offered() && desktop.tray().onNetwork(mouseX,
                mouseY, view.width(), view.panelOnTop() ? 0 : tbY, view.panelOnTop())) {
            desktop.wifi().toggle(desktop.tray().networkX(view.width(), view.panelOnTop()));
            return true;
        }
        // The speaker on the panel: the left button opens the volume control, the right one its menu.
        if (!cde && !desktop.gnome2() && desktop.tray().onSpeaker(mouseX, mouseY, view.width(),
                view.panelOnTop() ? 0 : tbY, view.panelOnTop())) {
            desktop.wifi().close();
            if (button == 1) {
                desktop.volume().openMenu((int) mouseX, tbY, view.panelOnTop());
            } else if (button == 0) {
                desktop.volume().toggle();
            }
            return true;
        }
        /*
         * CDE: the Front Panel answers for itself, and so does the subpanel standing on it. There is no Start button
         * and no row of open programs, and the band either side of the slab is plain desktop.
         */
        if (cde) {
            // A click beside a subpanel leaves it up: only its own arrow puts it away again.
            if (button == 0 && desktop.cdeLaunchers().click(mouseX, mouseY, view.width(), view.height())) {
                return true;
            }
            // The right button on the slab opens the panel's own menu, where the Task Manager has always been.
            if (button == 1 && CdeFrontPanelLayout.panel(view.width(), view.height()).holds(mouseX, mouseY)) {
                panelMenu.open((int) mouseX, tbY);
                return true;
            }
            return desktop.cdePanels().click(mouseX, mouseY, view.width(), view.height());
        }
        // Frames 7's corner shows the desktop; Frames 10's end opens the Action Center, and its search and Task View.
        if (desktop.tray().onShowDesktop(mouseX, mouseY, view.width(), tbY)) {
            desktop.wm().showDesktop();
            return true;
        }
        if (desktop.tray().onActionCenter(mouseX, mouseY, view.width(), tbY)) {
            desktop.start().close();
            desktop.actionCenter().toggle();
            return true;
        }
        if (desktop.panelStyle() == PanelStyle.FRAMES_10) {
            if (desktop.metroTaskbar().searchHit(mouseX, mouseY, tbY)) {
                if (!desktop.start().isOpen()) {
                    desktop.start().toggle();
                }
                return true;
            }
            if (desktop.metroTaskbar().viewHit(mouseX, mouseY, tbY)) {
                desktop.start().close();
                desktop.taskView().toggle();
                return true;
            }
        }
        // Frames 11 keeps Start with the centred group, so it has a hit test of its own.
        if (desktop.panelStyle() == PanelStyle.FRAMES_11 && mouseY >= tbY) {
            final int startX = desktop.taskbar().modernStartLeft(view.width());
            if (mouseX >= startX && mouseX < startX + DesktopScreen.WIN11_SLOT) {
                // The right button on Start opens the quick-link menu above it rather than Start.
                if (button == 1) {
                    desktop.winX().open(startX, tbY);
                } else {
                    desktop.start().toggle();
                }
                return true;
            }
            if (FramesAutopilot.clickBox(desktop, mouseX, mouseY, startX + DesktopScreen.WIN11_SLOT, tbY)) {
                desktop.start().close();
                return true;
            }
        } else if (desktop.startButtonHit(mouseX, mouseY, tbY)) {
            // Frames 10's Start takes the right button the same way, the menu on the taskbar's left end.
            if (button == 1 && desktop.panelStyle() == PanelStyle.FRAMES_10) {
                desktop.winX().open(0, tbY);
            } else {
                desktop.start().toggle();
            }
            return true;
        }
        // An open launcher takes a click on it; one anywhere else closes it and goes on below.
        if (desktop.start().click(mouseX, mouseY, button, tbY)) {
            return true;
        }
        /*
         * The panel's entries, one per program. A right click on the panel itself, clear of Start and of the entries,
         * opens the panel's own menu, the way every one of these desktops offers it. The rest of the bar is the bar
         * and swallows the click.
         */
        if (!view.panelOnTop() && mouseY >= tbY) {
            final TaskStrip strip = desktop.taskbar().strip(view.width());
            int idx = strip.indexAt(mouseX);
            int atX = idx >= 0 ? strip.x()[idx] : 0;
            if (idx < 0 && strip.quickCount() > 0) {
                idx = strip.quickEntryAt(mouseX);
                atX = idx >= 0 ? strip.quickX() + strip.quickIndexOf(idx) * TaskStrip.QL_W : 0;
            }
            if (idx >= 0) {
                desktop.taskbar().click(strip.entries().get(idx), atX, button, tbY);
                return true;
            }
            if (button == 1) {
                panelMenu.open((int) mouseX, tbY);
            }
            return true;
        }
        return false;
    }

    /** A click on a live balloon: it takes the click, and opens the program it offers when it offers one. */
    private boolean clickedBalloon(final double mx, final double my) {
        final String opens = desktop.notices().clickBalloon(mx, my);
        if (opens == null) {
            return false;
        }
        if (DesktopBalloonPayload.RENAME_COMPUTER.equals(opens)) {
            desktop.opener().renameComputer();
        } else if (!opens.isEmpty()) {
            desktop.opener().openFromNotice(opens);
        }
        return true;
    }

    /**
     * The open windows, front to back: a title-bar button, a resize edge, the bar itself, or the body. A window with
     * a dialog up takes nothing itself: a click on it brings the dialog forward, the way every desktop answers a
     * click on a program that is waiting for its own question.
     */
    private Click clickedWindow(final double absX, final double absY, final double mouseX, final double mouseY,
                                final int button) {
        final DesktopWindows wm = desktop.wm();
        for (int i = wm.all().size() - 1; i >= 0; i--) {
            final DesktopWindow w = wm.all().get(i);
            if (wm.away(w)) {
                continue;
            }
            final DesktopWindow held = wm.dialogOf(w);
            if (held != null && mouseX >= w.x() && mouseX <= w.x() + w.width()
                    && mouseY >= w.y() && mouseY <= w.y() + w.height()) {
                wm.focus(held);
                return Click.TAKEN;
            }
            final int titleButton = w.buttonAt(mouseX, mouseY);
            if (titleButton != 0) {
                // Pushed in now; it fires when let go over the same button, as a real button does.
                wm.bringToFront(i);
                w.setPressedButton(titleButton);
                pressedButton = w;
                return Click.TAKEN;
            }
            final int edge = w.resizeHitTest(mouseX, mouseY);
            if (edge != DesktopWindow.RESIZE_NONE) {
                wm.bringToFront(i);
                resizing = w;
                w.beginResize(edge, mouseX, mouseY);
                return Click.TAKEN;
            }
            // On Droidix a window's icon and name open the menu of what may be done with it.
            if (button == 0 && w.menuHit(mouseX, mouseY)) {
                wm.bringToFront(i);
                desktop.droidixShell().openMenu(w);
                return Click.TAKEN;
            }
            // What the program has of its own on the bar is pressed as anything else of it is.
            if (button == 0 && w.titleBarHit(mouseX, mouseY) && w.app().onTitleBar(mouseX, mouseY)) {
                wm.bringToFront(i);
                w.app().mouseClicked(w, mouseX, mouseY, button);
                return Click.TAKEN;
            }
            if (w.titleBarHit(mouseX, mouseY)) {
                wm.bringToFront(i);
                if (onTitle(w, (int) mouseX, (int) mouseY, button)) {
                    return Click.TAKEN;
                }
                dragging = w;
                dragOffsetX = (int) mouseX - w.x();
                dragOffsetY = (int) mouseY - w.y();
                return Click.TAKEN;
            }
            if (w.bodyHit(mouseX, mouseY)) {
                wm.bringToFront(i);
                return clickedWindowBody(w, absX, absY, mouseX, mouseY, button);
            }
        }
        return Click.PASSED;
    }

    /*
     * What a press on a window's title does where it does more than take the window by it: twice in a moment fills the
     * desktop or gives the window its size back, and the right button opens the window's menu.
     */
    private boolean onTitle(final DesktopWindow w, final int x, final int y, final int button) {
        final PanelStyle style = desktop.panelStyle();
        if (!TITLE_FILLS.contains(style)) {
            return false;
        }
        if (button == 1) {
            if (style == PanelStyle.DROIDIX) {
                desktop.droidixShell().openMenu(w);
            } else {
                desktop.taskbar().openWindowMenu(w, x, y);
            }
            return true;
        }
        final long now = Util.getMillis();
        final boolean twice = w == titlePressed && now - titlePressedAt < DOUBLE_CLICK_MS;
        titlePressed = twice ? null : w;
        titlePressedAt = now;
        if (twice && !w.dialog()) {
            w.toggleMaximize();
        }
        return twice;
    }

    /**
     * A click inside a window's body. Most of the time the program itself answers it, but a window carrying the
     * player's inventory lets the container drive instead, and the Network Interactor takes the clicks the container
     * would otherwise turn into a quick-move between slots.
     */
    private Click clickedWindowBody(final DesktopWindow w, final double absX, final double absY, final double mouseX,
                                    final double mouseY, final int button) {
        final InventoryBand band = desktop.band();
        // A shift-click on the inventory in the Workshop sends that whole stack to the station of the tab that is up.
        if (w.app() instanceof WorkshopApp workshop && Screen.hasShiftDown()) {
            final Slot slot = band.slotAt(absX, absY);
            if (slot != null && slot.hasItem()) {
                PacketDistributor.sendToServer(new WorkshopActionPayload(desktop.hostPos(), desktop.monitorPos(),
                        WorkshopActionPayload.SHIFT_INSERT, slot.getContainerSlot(), workshop.shiftInsertTab(), ""));
                return Click.TAKEN;
            }
        }
        // A click on a live inventory slot is a real container click: the container drives the cursor and the drag.
        if (w.app() instanceof IInventoryBandApp && !(w.app() instanceof NetworkInteractorApp)
                && !w.app().modalActive() && band.slotAt(absX, absY) != null) {
            return Click.CONTAINER;
        }
        if (w.app() instanceof NetworkInteractorApp ni) {
            final Click routed = clickedInteractor(ni, w, absX, absY, mouseX, mouseY, button);
            if (routed != Click.PASSED) {
                return routed;
            }
        }
        w.app().mouseClicked(w, mouseX, mouseY, button);
        // A program with a Close button of its own closes its window the way the title bar's does.
        if (w.app().wantsToClose()) {
            desktop.wm().askClose(w);
        }
        return Click.TAKEN;
    }

    /**
     * The Network Interactor's own handling of a click on its window, which is where the desktop hands items between
     * the player and the network. It is here rather than in the program because the desktop, not the container, owns
     * the cursor while a window is open.
     */
    private Click clickedInteractor(final NetworkInteractorApp ni, final DesktopWindow w, final double absX,
                                    final double absY, final double mouseX, final double mouseY, final int button) {
        final InventoryBand band = desktop.band();
        /*
         * A shift-click on an inventory slot puts that whole stack into the network or the local storage, whichever
         * tab is up, instead of the container's quick-move between slots.
         */
        if (!ni.hasPopup() && Screen.hasShiftDown()) {
            final Slot slot = band.slotAt(absX, absY);
            final int target = ni.shiftInsertTarget();
            if (slot != null && slot.hasItem() && target >= 0) {
                PacketDistributor.sendToServer(new NiShiftInsertPayload(desktop.hostPos(), desktop.monitorPos(),
                        slot.getContainerSlot(), target));
                return Click.TAKEN;
            }
        }
        // While its request or storage dialog is open it is modal over the window, the inventory band included.
        if (!ni.hasPopup() && band.slotAt(absX, absY) != null) {
            return Click.CONTAINER;
        }
        /*
         * A held stack dropped on the item grid goes to the network or the local storage: the left button the whole
         * stack, the right one a single item or what a held container holds, and a held empty container right-clicked
         * on a fluid or chemical entry fills from it, so the entry under the cursor travels with a right click.
         */
        if (!ni.hasPopup() && !desktop.carried().isEmpty() && (button == 0 || button == 1)) {
            final double lx = mouseX - (w.x() + 4);
            final double ly = mouseY - (w.y() + 18);
            // On the Federated tab the whole stack crosses to the network shown, when it lets this one send.
            if (button == 0 && ni.sendsAcross(lx, ly)) {
                ni.sendAcross();
                return Click.TAKEN;
            }
            final int target = ni.cursorDepositTarget(lx, ly);
            if (target >= 0) {
                PacketDistributor.sendToServer(new NiDepositPayload(desktop.hostPos(), desktop.monitorPos(), target,
                        button == 0, button == 1 ? ni.cursorDepositEntry(lx, ly) : Optional.empty()));
                return Click.TAKEN;
            }
        }
        return Click.PASSED;
    }

    /**
     * The wallpaper and its icons, which is where a click lands when nothing above wanted it: the desktop's own menu,
     * an icon picked or opened, a drag armed, or a rubber band begun on bare wallpaper.
     */
    private Click clickedDesktop(final double mouseX, final double mouseY, final int button) {
        final DesktopViewport view = desktop.view();
        final DeskMenu deskMenu = desktop.deskMenu();
        // An open desktop menu takes the click first, and closes on it whatever it landed on.
        if (deskMenu.isOpen()) {
            deskMenu.mouseClicked(mouseX, mouseY, button);
            return Click.TAKEN;
        }
        // The desktop itself takes the focus: the window that had it keeps its place but no longer has the keyboard.
        desktop.wm().focusDesktop();
        // A click on the desktop keeps the name an icon was being given.
        if (desktop.fileActions().isRenaming()) {
            desktop.fileActions().commitRename();
        }
        // A widget of Droidix's desk is taken to be moved, or asked what to do with it.
        if (desktop.panelStyle() == PanelStyle.DROIDIX
                && desktop.iconGrid().slotAt(mouseX, mouseY, desktop.iconGrid().perColumn()) < 0
                && desktop.droidixShell().desk().pressed(mouseX, mouseY, button)) {
            return Click.TAKEN;
        }
        // KDE 4's cashew, in the desktop's top corner, offers the desktop's settings and the way out.
        if (desktop.transitionPanels().onCashew(mouseX, mouseY)) {
            desktop.transitionPanels().click(mouseX, mouseY, button, view.height() - view.panelBand());
            return Click.TAKEN;
        }
        if (desktop.panelStyle() == PanelStyle.CDE) {
            final CdeWindowIcons putAwayIcons = desktop.cdeWindowIcons();
            // A double click on the icon of a window that was put away brings that window back.
            if (button == 0 && putAwayIcons.clicked(mouseX, mouseY, desktop.wm().putAwayHere(), view.width(),
                    view.workAreaTop())) {
                return Click.TAKEN;
            }
            // The right button on such an icon raises the window's own menu, which is how it is closed from there.
            if (button == 1) {
                final DesktopWindow putAway = putAwayIcons.at(mouseX, mouseY, desktop.wm().putAwayHere(),
                        view.width(), view.workAreaTop());
                if (putAway != null) {
                    desktop.cdeWindowMenu().openFor(putAway, (int) mouseX, (int) mouseY);
                    return Click.TAKEN;
                }
            }
        }
        if (button == 0 && desktop.player() != null && desktop.playerShell().clickIcon(mouseX, mouseY,
                view.height())) {
            return Click.TAKEN;
        }
        final DesktopIcons grid = desktop.iconGrid();
        final int slot = grid.slotAt(mouseX, mouseY, grid.perColumn());
        // OpenWindows' right button on the backdrop brings up its Workspace menu, as OPEN LOOK's did.
        if (button == 1 && slot < 0 && desktop.panelStyle() == PanelStyle.OPEN_LOOK) {
            desktop.openLookShell().openWorkspace((int) mouseX, (int) mouseY);
            return Click.TAKEN;
        }
        // CTWM's menu comes up on the root under the right button.
        if (button == 1 && slot < 0 && desktop.panelStyle() == PanelStyle.CTWM) {
            desktop.ctwmShell().openMenu((int) mouseX, (int) mouseY);
            return Click.TAKEN;
        }
        if (button == 1) {
            // The right button: the menu of whatever is under the cursor, or the wallpaper's own.
            grid.pick(slot);
            deskMenu.openFor(slot, (int) mouseX, (int) mouseY);
            return Click.TAKEN;
        }
        if (slot >= 0) {
            // One click picks an icon and a second one soon after opens it; either can start a drag.
            final long now = System.currentTimeMillis();
            final boolean twice = grid.picked() == slot && now - pickedAt < DOUBLE_CLICK_MS;
            grid.pick(slot);
            pickedAt = now;
            desktop.drags().armIcon(slot, mouseX, mouseY);
            if (twice) {
                desktop.openSlot(slot);
                grid.pick(-1);
            }
            return Click.TAKEN;
        }
        grid.pick(-1);
        grid.selection().clear();
        // A click on bare wallpaper with a stack held would have the container throw it into the world.
        if (!desktop.carried().isEmpty()) {
            return Click.TAKEN;
        }
        // Pressing on bare wallpaper starts a rubber band; a drag grows it from here.
        if (button == 0) {
            desktop.drags().startBand(mouseX, mouseY);
        }
        return Click.CONTAINER;
    }

    /** Lets go of a pressed title-bar button: over the same button it does what the button does. */
    private void releaseTitleButton(final double x, final double y) {
        final DesktopWindow pb = pressedButton;
        final int pressed = pb.pressedButton();
        pb.setPressedButton(0);
        pressedButton = null;
        if (pressed == DesktopWindow.BUTTON_NONE || pb.buttonAt(x, y) != pressed) {
            return;
        }
        if (pressed == DesktopWindow.BUTTON_CLOSE && desktop.panelStyle() == PanelStyle.CDE) {
            // Motif's button opens the window's menu, and closes the window on a double click.
            desktop.cdeWindowMenu().pressed(pb);
        } else if (pressed == DesktopWindow.BUTTON_CLOSE) {
            desktop.wm().askClose(pb);
        } else if (pressed == DesktopWindow.BUTTON_MINIMIZE) {
            pb.setMinimized(true);
        } else if (pressed == DesktopWindow.BUTTON_MAXIMIZE) {
            pb.toggleMaximize();
        }
    }

    /** Tiles a window let go against an edge of the screen: the top fills the work area, a side fills that half. */
    private void snap(final DesktopWindow w, final int x, final int y) {
        final DesktopViewport view = desktop.view();
        if (y <= view.workAreaTop() + 4) {
            w.setMaximized(true);
        } else if (x <= view.workAreaLeft() + 4) {
            desktop.wm().half(w, true);
        } else if (x >= view.width() - 4) {
            desktop.wm().half(w, false);
        }
    }

    /* What a key of the touch keyboard types, typed as the keyboard's own key would be. */
    private void typeTouched(final TouchKeyboard.Typed typed) {
        if (!typed.text().isEmpty()) {
            for (int i = 0; i < typed.text().length(); i++) {
                typed(typed.text().charAt(i));
            }
            return;
        }
        if (!keyFirst(typed.key(), 0, typed.modifiers())) {
            key(typed.key(), 0, typed.modifiers());
        }
    }

    /**
     * What a layer did with an event: took it, left it for the next one (or, at the top, for nobody), or left it for
     * the container underneath.
     */
    enum Click {
        TAKEN,
        PASSED,
        CONTAINER
    }
}
