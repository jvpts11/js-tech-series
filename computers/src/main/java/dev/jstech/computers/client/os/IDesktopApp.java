/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiComponent;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A program that runs inside a {@link DesktopWindow} on the {@link DesktopScreen}. The window manager
 * owns the chrome (title bar, close box, drag); the app only fills its inner content rectangle.
 */
public interface IDesktopApp {

    /** The room every desktop has for a window, whatever its panels. */
    int ROOM_W = 480;
    int ROOM_H = 230;
    /** What a program that is one text or one picture makes do with, at the least. */
    int SMALL_W = 120;
    int SMALL_H = 70;

    /** The window title. */
    String title();

    /**
     * What the window is about besides its name, a folder's path or what is being copied, for a desktop that writes it
     * under the name (Frames 12); empty for one with nothing to add.
     */
    default String titleAbout() {
        return "";
    }

    /**
     * The window's default width in pixels, its frame included: a program that knows how much room it needs inside
     * asks for {@link DesktopWindow#windowWidthFor} of it, or its content is cut by the frame's sides.
     */
    int defaultWidth();

    /** The window's default height in pixels, title bar and frame included ({@link DesktopWindow#windowHeightFor}). */
    int defaultHeight();

    /**
     * The smallest width a resize may shrink this window to, so its content never collapses: the one it opens at, for
     * a program that does not say it makes do with less, as far as every desktop has room for it.
     */
    default int minWidth() {
        return Math.min(defaultWidth(), ROOM_W);
    }

    /** The smallest height a resize may shrink this window to, as {@link #minWidth()} says of its width. */
    default int minHeight() {
        return Math.min(defaultHeight(), ROOM_H);
    }

    /**
     * Whether the program's area goes up to the window's frame ({@link OsSkin#leastInset}) rather than standing
     * {@link DesktopWindow#CONTENT_INSET} in from it, for one that paints a ground of its own.
     */
    default boolean fillsWindow() {
        return false;
    }

    /**
     * Whether what the program draws is laid on its window's own plate, glass and all, on a desktop whose windows are
     * of it; elsewhere, and for most programs, the page under the bar is solid.
     */
    default boolean onGlass() {
        return false;
    }

    /**
     * Draws what the program has of its own on its window's bar, which is {@code width} wide from ({@code x}, {@code
     * y}) with the window's own buttons starting at {@code end}: GNOME's programs keep their buttons there. Answers
     * whether it wrote the window's name itself.
     */
    default boolean renderTitleBar(final GuiGraphics graphics, final Font font, final int x, final int y,
                                   final int width, final int end, final int mouseX, final int mouseY) {
        return false;
    }

    /**
     * How tall the program needs its window's title bar for the tabs or the toolbar it keeps there, as the browsers
     * of the later desktops do; 0 for a bar as tall as the desktop's, with the window's name on it. The bar, its
     * frame and its buttons are the desktop's all the same: the program draws only {@link #drawTitle its own} on it.
     */
    default int titleRoom() {
        return 0;
    }

    /** Draws what a program that asked for {@link #titleRoom room} on its title bar keeps there. */
    default void drawTitle(final GuiGraphics graphics, final Font font, final TitleBand band, final int mouseX,
                           final int mouseY) {
    }

    /**
     * The menus the program has at the top of the screen while its window is in front, on the systems that keep them
     * there; none for a program that is content with the system's own.
     */
    default List<MenuStrip.Menu> barMenus() {
        return List.of();
    }

    /** Whether a press at that point of the window's bar is the program's, rather than one that takes hold of it. */
    default boolean onTitleBar(final double mouseX, final double mouseY) {
        return false;
    }

    /**
     * Whether the program draws its whole window itself, frame and title bar included, in a skin of its own that looks
     * the same on every desktop, the way the music players of the time did.
     *
     * <p>Its window is then exactly {@link #defaultWidth()} by {@link #defaultHeight()} at every moment, which it may
     * change as it folds parts of itself away; it is never maximized, snapped to an edge or resized by a drag, and the
     * desktop draws nothing of it: {@link #renderContent} is handed the whole window, and the window asks
     * {@link #frameControlAt} and {@link #frameDragAt} where its buttons are and where it is dragged by.
     */
    default boolean drawsOwnFrame() {
        return false;
    }

    /**
     * For a program that draws its own frame: whether its window can also fill the desktop's work area, which its
     * own maximize button asks for, and shrinks to a work area smaller than the size it asks for. A program that says
     * so draws itself at whatever size its window is handed, the way the streaming players of the later desktops did.
     */
    default boolean ownFrameFills() {
        return false;
    }

    /**
     * For a program that draws its own frame: which of the window's buttons is at that point, measured from the
     * window's top-left corner, as {@link DesktopWindow#BUTTON_MINIMIZE} or {@link DesktopWindow#BUTTON_CLOSE}. A
     * button of the program's own, which the window has no part in, is not one of these: its click reaches the
     * program like any other.
     */
    default int frameControlAt(final int x, final int y) {
        return DesktopWindow.BUTTON_NONE;
    }

    /** For a program that draws its own frame: whether its window is dragged by that point, measured the same way. */
    default boolean frameDragAt(final int x, final int y) {
        return false;
    }

    /**
     * Each frame before the program draws: whether its window is the one in front, so one shown again looks at what
     * changed while it was behind; and which of the window's buttons is held down, for a program that draws its own
     * frame to draw them pushed in.
     */
    default void frameState(final boolean focused, final int pressedControl) {
    }

    /**
     * Hands the app the skin of the OS it is running on, each frame before {@link #renderContent}, so the app
     * can draw its content (panels, buttons, fields, tabs, lists) through the same per-OS primitives the window
     * chrome uses. An app that has been migrated to the skin overrides this and keeps the reference; an app not
     * yet migrated ignores it and keeps its old look.
     */
    default void applySkin(OsSkin skin) {
    }

    /**
     * The icon the window wears when no program answers to its name: a setup, the welcome, a window a player's
     * own program opened. The panel and the title bar draw it the way they draw a program's; null, the default,
     * leaves the window to the program it belongs to.
     */
    @Nullable
    default ResourceLocation iconId() {
        return null;
    }

    /**
     * The icon the title bar wears for where the program stands now, before the program's own: an explorer showing
     * This PC wears This PC's, as File Explorer does. Null, the default, leaves the program's icon.
     */
    @Nullable
    default ResourceLocation placeIconId() {
        return null;
    }

    /**
     * Asks the app to open a file, which is what happens when one is double-clicked or picked with
     * "Open with". An app that opens no files ignores it, which is why it does nothing by default.
     *
     * <p>Called once the window exists, so an app can act on it straight away.
     */
    default void openFile(String path) {
    }

    /**
     * Called as this app's window is closed, before it leaves the desktop.
     *
     * <p>An app that told something it was waiting for an answer says here that it is not, so a reply
     * that arrives after the window is gone is not handed to a window nobody is looking at.
     */
    default void onClosed() {
    }

    /**
     * Whether the program holds work of the player's that is on no disk and would be lost with its window: the
     * desktop asks before it closes one that does.
     */
    default boolean unsavedWork() {
        return false;
    }

    /**
     * Called when this app's window comes back with the machine's layout on a desktop entered again: the
     * instance outlived the screen it was created on, so whatever it fetched from the server when it started
     * may be stale (a disc put in a drive, a recipe loaded, a job finished in the meantime). An app that shows
     * server state re-asks for it here and claims itself as the live instance its replies are routed to.
     */
    default void onRestored() {
    }

    /**
     * Declares what the window shows that a person put there ({@link SharedFields}): the page picked, the row chosen,
     * what is typed. A window is its machine's and everybody at it sees the same one, so what is declared here is told
     * to the others as it is done, and comes back with the window. A program that declares nothing says it in words of
     * its own, in the three methods below.
     */
    default void shares(SharedFields fields) {
    }

    /**
     * What this app has open, for the machine to keep with its window, show to whoever else looks at it, and hand back
     * to a fresh instance after the game itself was closed: a studio's solution and tabs, an explorer's folder.
     *
     * <p>What {@link #shares} declares, unless the app writes it in a form of its own, read back by
     * {@link #restoreState}; empty when the app has nothing worth handing back.
     */
    default String saveState() {
        final SharedFields shared = SharedFields.of(this);
        return shared.none() ? "" : shared.write();
    }

    /**
     * Takes back what {@link #saveState} wrote, on a fresh instance whose window has just been put on
     * the desktop. What it names may be gone from the disk in the meantime; an app opens what it can.
     */
    default void restoreState(String state) {
        if (KeptFields.inOwnWords(state)) {
            this.restoreWords(state);
        } else {
            SharedFields.of(this).read(state);
        }
    }

    /**
     * Takes back what this program wrote in words of its own before it declared what it shares, from a world saved by
     * then; ignored by one that never did.
     */
    default void restoreWords(String state) {
    }

    /**
     * Follows what {@link #saveState} of this very window says now, while somebody else works in it, on another
     * player's screen at the same machine: called each time they did something, on the program in this player's window
     * and on the one a monitor's face draws. Answers false when it cannot, and a fresh instance is then made and handed
     * the state, which loses what that one had asked for.
     */
    default boolean followState(String state) {
        final SharedFields shared = SharedFields.of(this);
        if (shared.none()) {
            return false;
        }
        shared.read(state);
        return true;
    }

    /**
     * Fills the program with an example of its own, named {@code example} (a tab of it, say), as a manual pictures it
     * on a desktop with no machine behind it: nothing goes to the machine. A program with no examples draws as it
     * opens, which is what one that does not answer this does.
     */
    default void showExample(String example) {
    }

    /**
     * Fills the program with what a machine says of itself, {@code snapshot}, as a manual pictures it on its example
     * machine: the program draws it as it would a machine's answer and asks nothing more. A program that reads no
     * snapshot draws as it opens.
     */
    default void showMachine(SettingsSnapshotPayload snapshot) {
    }

    /**
     * Renders the app's content within the inner rectangle (already offset past the title bar and
     * the window border).
     */
    void renderContent(GuiGraphics graphics, Font font, int x, int y, int width, int height,
                       int mouseX, int mouseY, float partialTick);

    /** Handles a click inside the window body. Coordinates are desktop-local pixels. */
    default void mouseClicked(DesktopWindow window, double mouseX, double mouseY, int button) {
    }

    /** Handles the mouse being dragged with a button held (after a click in the body). Desktop-local. */
    default void mouseDragged(DesktopWindow window, double mouseX, double mouseY, int button) {
    }

    /** Handles the mouse button being released over this app's window. Desktop-local coordinates. */
    default void mouseReleased(DesktopWindow window, double mouseX, double mouseY, int button) {
    }

    /** Handles a typed character while this app's window is focused; returns true if consumed. */
    default boolean charTyped(char c) {
        return false;
    }

    /** Handles a key press while this app's window is focused; returns true if consumed. */
    default boolean keyPressed(int key, int scanCode, int modifiers) {
        return false;
    }

    /**
     * Whether the program takes typing now: a field with its caret, a document, a prompt. On a touch monitor a touch
     * that leaves such a program in front brings up the typing line, and the system's touch keyboard where it has one.
     */
    default boolean takesTyping() {
        return false;
    }

    /**
     * Whether something in {@code root}, at any depth, has the keyboard and takes every key as typing: what a program
     * built of components answers {@link #takesTyping()} with.
     */
    static boolean typingIn(final Panel root) {
        final UiComponent focused = root.focusedChild();
        if (focused instanceof Panel inner) {
            return typingIn(inner);
        }
        return focused != null && focused.takesTyping();
    }

    /**
     * Files of the player's real machine were let go over the game while this app's window has the focus. It is they
     * who chose them, so an app may read those and no others.
     */
    default void filesDropped(List<Path> files) {
    }

    /** Handles a key being let go while this app's window is focused; returns true if consumed. */
    default boolean keyReleased(int key, int scanCode, int modifiers) {
        return false;
    }

    /**
     * Whether this app currently has a modal dialog open. While true and the app's window is focused, the
     * desktop treats the app as modal: it dims and disables the player-inventory items, suppresses slot
     * hover, and routes all input to the app so nothing behind the dialog can be clicked. An app draws its
     * own dialog (over its dimmed content) in {@link #renderContent}.
     */
    default boolean modalActive() {
        return false;
    }

    /**
     * Whether the program is waiting on the machine and can do nothing until it answers, which the desktop's
     * pointer shows as busy over the glass while the program is in front.
     */
    default boolean waiting() {
        return false;
    }

    /**
     * Draws this app's modal dialog. The desktop calls this in a late pass, above every item icon and window,
     * only while {@link #modalActive()} and this is the focused window, so the dialog (and its own dim) sits
     * IN FRONT of the item icons instead of being pierced by their blit depth. The rectangle is the same
     * content rectangle passed to {@link #renderContent}.
     */
    default void renderModal(GuiGraphics graphics, Font font, int x, int y, int width, int height,
                             int mouseX, int mouseY) {
    }

    /**
     * Draws what the program has open over its window, a menu or a list dropped down, in a late pass with no clip:
     * a menu opened near the window's edge runs past it, as one does on a desktop, instead of being cut at the frame.
     * Called for the window in front, in the same absolute pixels {@link #renderContent} drew in.
     */
    default void renderPopups(GuiGraphics graphics, Font font, int mouseX, int mouseY, float partialTick) {
    }

    /** Handles a mouse-wheel scroll over this app's window ({@code delta} &gt; 0 is up); true if consumed. */
    default boolean mouseScrolled(double delta) {
        return false;
    }

    /**
     * A file dragged from the desktop or from a file manager was let go over the program at a desktop-local point.
     * Whether it takes it: the file stays where it is, and the program does with it what it does.
     */
    default boolean takesDropped(DiskFilesPayload.WireFile file, double mouseX, double mouseY) {
        return false;
    }

    /**
     * Whether the program asked, with a Close button of its own, for its window to close: asked after every click on
     * it, and the window then closes as the title bar's close button closes it.
     */
    default boolean wantsToClose() {
        return false;
    }

    /**
     * Whether Escape means something to the app right now: a menu to close, an editor with modes of its
     * own. The desktop closes on Escape otherwise, and never while an app says it wants the key.
     */
    default boolean wantsEscape() {
        return false;
    }

    /**
     * Draws hover tooltips, in a pass after {@link #renderContent} and the window chrome so they sit on
     * top of everything. The window manager calls this only while the cursor is over the content
     * rectangle; coordinates are the same absolute pixels passed to {@code renderContent}.
     */
    default void renderTooltip(GuiGraphics graphics, Font font, int x, int y, int width, int height,
                               int mouseX, int mouseY) {
    }

    /**
     * What the program shows a stored thing for under the cursor, at the same pixels {@link #renderTooltip} gets: what
     * a recipe viewer looks up when asked over the desktop. Null over anything else; the real inventory slots are the
     * screen's own, which the viewer reads itself.
     */
    @Nullable
    default StorageKey keyAt(int mouseX, int mouseY) {
        return null;
    }
}
