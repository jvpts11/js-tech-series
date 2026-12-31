/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.MonitorFrame;
import dev.jstech.computers.client.glasses.GlassesWindow;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.core.client.gui.component.PointerShape;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.motion.FadeLayer;
import dev.jstech.core.client.motion.GenieLayer;
import dev.jstech.core.gui.layout.DesktopZ;
import dev.jstech.core.gui.layout.WindowGeometry;
import dev.jstech.core.motion.Motion;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.motion.MotionStyles;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Paints the desktop, back to front: the monitor's frame around the glass, the wallpaper, the icons, the windows and
 * the inventory laid over the one in front, the panel and what sits on it, the menus, whatever is being dragged, and
 * over the finished desktop the tooltips, the carried stack, the brightness dim and the dialogs.
 *
 * <p>Each layer draws at a depth of its own ({@link DesktopZ}), strictly increasing, so the depth buffer keeps a back
 * layer behind a front one: the batched text of a back layer (an icon's name) can never paint over a front one (an
 * open window). Flushing the text batch between layers does not do it, since a flush outside a managed draw does
 * nothing on this version of the game, which is why the icon-name-over-window fault kept coming back.
 */
@PaletteHolder
final class DesktopPainter {

    private final DesktopState desktop;
    /** The inventory slot under the pointer this frame, or null. */
    @Nullable
    private Slot hovered;
    /* What the hover hints last came up over (the thing under the pointer, or the window), and their coming up. */
    @Nullable
    private Object tipOver;
    private Motion tipIn = Motion.FINISHED;

    /** A pointer far off the glass, for a window drawn going away, which nothing in it should light up for. */
    private static final int FAR = -10000;
    /** The background of a system whose wallpapers were deleted: desktop/bare. */
    private static final Palette<Bare> BARE = Palettes.declare(JsComputers.MODID, "desktop/bare",
            new Bare(0xFF000000));
    /*
     * Where the pointer is drawn: over the veil, which already covers every dialog and the items a dialog lifts.
     * Drawn just over the carried stack instead, a program's dialog (the request dialog of the Network Interactor,
     * the power dialog) hid the pointer the moment it opened.
     */
    private static final int POINTER_Z = DesktopZ.POPUP + DesktopZ.DECORATION_LIFT + DesktopZ.ITEM_DEPTH + 50;
    /** No place at all, for a motion that goes nowhere but grows or shrinks where it is. */
    private static final int[] NOWHERE = {0, 0, 0, 0};

    DesktopPainter(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The inventory slot under the pointer as the last frame found it, or null. */
    @Nullable
    Slot hovered() {
        return hovered;
    }

    /** Paints the desktop with the pointer at a desktop-local point. */
    void paint(final GuiGraphics g, final int lmx, final int lmy, final float partialTick) {
        final DesktopViewport view = desktop.view();
        final DesktopPrefs prefs = desktop.prefs();
        final int sw = view.width();
        final int sh = view.height();
        final int ox = view.left();
        final int oy = view.top();
        final boolean droidix = desktop.panelStyle() == PanelStyle.DROIDIX;
        if (droidix) {
            desktop.droidixShell().begin();
        }
        final boolean unix = desktop.unixShell().active();
        if (unix) {
            desktop.unixShell().begin();
        }
        desktop.taskPopup().update(lmx, lmy, sw, sh - view.panelBand());
        // The monitor's frame wraps the glass, and the desktop draws inside it in its own coordinates and scale.
        if (desktop.surface().inTheAir()) {
            GlassesWindow.frame(g, desktop.textFont(), ox, oy, view.glassWidth(), view.glassHeight());
        } else if (!desktop.surface().bareGlass()) {
            MonitorFrame.renderBody(g, ox, oy, view.glassWidth(), view.glassHeight(), prefs.era(), desktop.textFont(),
                    desktop.monitorPos());
        }
        /*
         * enableScissor ignores the pose in 1.21.1, so the glass is clipped where it lands on the screen: where it is
         * drawn, for a desktop filling the screen; inside the window, for a remote session's desktop drawn in one.
         */
        final Matrix4f at = g.pose().last().pose();
        final WindowGeometry.Rect glass = WindowGeometry.scissor(at.m30(), at.m31(), at.m00(), at.m11(), ox, oy,
                ox + view.glassWidth(), oy + view.glassHeight());
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale((float) view.scale(), (float) view.scale(), 1);
        g.enableScissor(glass.x(), glass.y(), glass.x() + glass.w(), glass.y() + glass.h());
        renderWallpaper(g, sw, sh);
        /*
         * Until its greeter is logged in through, a machine has no session to show: its wallpaper alone stands behind
         * the greeter, with no icons, no panel and no window of a session that nobody has entered yet.
         */
        final boolean atGreeter = desktop.greeter().active();
        // Without its shell the system comes up to its background alone: no icons, no taskbar, no menus.
        final boolean shell = !atGreeter && !desktop.lacks(SystemTree.Role.SHELL);
        final boolean cde = desktop.panelStyle() == PanelStyle.CDE;
        final DesktopIcons grid = desktop.iconGrid();
        final int perCol = grid.perColumn();
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.ICONS);
        // The pointer over a window is not over the desktop behind it: no icon there lights under it.
        final boolean behindAWindow = windowOver(desktop.wm(), lmx, lmy);
        final int iconsX = behindAWindow ? FAR : lmx;
        final int iconsY = behindAWindow ? FAR : lmy;
        // A Frames server says what it is in the corner, on its wallpaper.
        if (shell && desktop.serverLook() != null) {
            desktop.serverLook().drawCorner(new ShellPen(g, desktop.textFont(), null, FAR, FAR), desktop.systemName(),
                    sw, sh - DesktopScreen.TASKBAR_H);
        }
        // A player's desktop shows its own programs down its left edge, each in the picture its writer drew.
        if (shell && desktop.player() != null) {
            desktop.playerShell().renderIcons(g, sh, iconsX, iconsY);
        }
        // KDE 4 stands its icons in a Folder View, with the cashew in the corner of its desktop.
        if (shell && desktop.kde4()) {
            desktop.transitionPanels().renderKde4Desktop(g, sw, iconsX, iconsY);
        }
        // Cinnamon has its clock there, in the corner.
        if (shell && unix) {
            desktop.unixShell().renderDesk(g, sw, sh, iconsX, iconsY);
        }
        // ChromoOS on the Exa has the hour large over its wallpaper.
        if (shell && desktop.panelStyle() == PanelStyle.CHROMO) {
            desktop.chromoShell().renderDesk(g, sw);
        }
        // Droidix has its widgets there; with every window spread over its desks, neither they nor the icons show.
        final boolean spread = droidix && desktop.droidixShell().spread();
        if (shell && droidix && !spread) {
            desktop.droidixShell().desk().render(g, iconsX, iconsY);
        }
        if (shell && !spread) {
            grid.render(g, iconsX, iconsY);
        }
        // CTWM's two panels are windows among the others: whatever is brought to the front stands over them.
        if (shell && desktop.panelStyle() == PanelStyle.CTWM) {
            desktop.ctwmShell().render(g, sw, sh, iconsX, iconsY);
        }
        // CDE stands a window that was put away on its workspace as an icon, having no panel to list it on.
        if (shell && cde) {
            desktop.cdeWindowIcons().render(g, desktop.wm().putAwayHere(), sw, view.workAreaTop(),
                    prefs.cdePalette());
        }
        g.pose().popPose();
        // What the windows draw under the pointer asks for its shape; the panel over them asks for none.
        PointerShape.begin();
        if (!atGreeter && !spread) {
            renderWindows(g, lmx, lmy, partialTick, sw, sh);
        }
        final int tbY = sh - view.panelBand();
        if (lmy >= tbY) {
            PointerShape.begin();
        }
        if (shell) {
            renderPanelLayer(g, tbY, sw, sh, lmx, lmy);
            renderMenus(g, tbY, lmx, lmy, partialTick);
        }
        if (!atGreeter) {
            desktop.drags().render(g, sw, tbY, perCol);
        }
        g.disableScissor();
        if (!atGreeter) {
            renderOverlays(g, sw, sh, lmx, lmy, partialTick);
        }
        if (desktop.touchKeyboard().shown()) {
            desktop.touchKeyboard().paint(g, lmx, lmy);
        }
        renderVeil(g, sw, sh);
        // A Linux greeter covers the desktop until it is logged in through.
        if (atGreeter) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP + DesktopZ.DECORATION_LIFT + DesktopZ.ITEM_DEPTH);
            desktop.greeter().render(g, sw, sh, lmx, lmy);
            g.pose().popPose();
        }
        // While an RDP session holds the computer, its own monitor shows Frames' lock screen over everything.
        final RemotePayload.Lock lock = RemoteLockFace.on(desktop.host());
        if (lock != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP + DesktopZ.DECORATION_LIFT + DesktopZ.ITEM_DEPTH);
            RemoteLockFace.paint(g, desktop.textFont(), lock, sw, sh, prefs.dayOfWorld(), lmx, lmy);
            g.pose().popPose();
        }
        // The player's pointer in the system's own cursors, over everything on the glass and kept to it.
        if (desktop.surface().ownPointer() && lmx >= 0 && lmy >= 0 && lmx < sw && lmy < sh) {
            g.enableScissor(ox, oy, ox + view.glassWidth(), oy + view.glassHeight());
            g.pose().pushPose();
            g.pose().translate(0, 0, POINTER_Z);
            desktop.pointers().draw(g, desktop.pointerX(), desktop.pointerY());
            g.pose().popPose();
            g.disableScissor();
        }
        g.pose().popPose();
    }

    /** The boot picture's colour still giving way to the desktop it came up into, over all of it. */
    private void renderVeil(final GuiGraphics g, final int sw, final int sh) {
        final SceneHandoff.Veil veil = desktop.veil();
        final int alpha = veil.alpha(DesktopMotion.now());
        if (alpha <= 0) {
            return;
        }
        g.pose().pushPose();
        // Above the dialogs and whatever they lift, since it covers the whole of the desktop.
        g.pose().translate(0, 0, DesktopZ.POPUP + DesktopZ.DECORATION_LIFT + DesktopZ.ITEM_DEPTH);
        g.fill(0, 0, sw, sh, alpha << 24 | veil.colour() & 0xFFFFFF);
        g.pose().popPose();
    }

    /**
     * The wall behind everything. CDE hangs no picture: each workspace wears a pattern of its own in the palette's
     * backdrop colours. Elsewhere a picture a player drew hangs in front of the built-in wallpapers, and falls back to
     * them the moment it cannot be found, so a deleted drawing never leaves the desktop with a blank wall.
     */
    private void renderWallpaper(final GuiGraphics g, final int sw, final int sh) {
        final DesktopPrefs prefs = desktop.prefs();
        // Without its wallpapers the system has nothing to hang: the background is black.
        if (desktop.lacks(SystemTree.Role.WALLPAPER)) {
            g.fill(0, 0, sw, sh, BARE.get().wall());
            return;
        }
        if (desktop.panelStyle() == PanelStyle.CDE) {
            MotifChrome.backdrop(g, sw, sh, prefs.cdePalette(), prefs.cdeStyle().backdrop(desktop.wm().workspace()));
            return;
        }
        // A player's desktop hangs its own picture, on its desktop colour until the picture is read.
        final PlayerDesktop player = desktop.player();
        if (player != null) {
            final String chosen = prefs.wallpaper().isEmpty()
                    ? PixWallpaper.choiceFor(player.wallpaperPath()) : prefs.wallpaper();
            PixWallpaper.want(desktop.hostPos(), chosen);
            if (!PixWallpaper.paint(g, desktop.hostPos(), chosen, sw, sh)) {
                g.fill(0, 0, sw, sh, PlayerLooks.colours(player.facts()).desktop());
            }
            return;
        }
        PixWallpaper.want(desktop.hostPos(), prefs.wallpaper());
        if (!PixWallpaper.paint(g, desktop.hostPos(), prefs.wallpaper(), sw, sh)) {
            WallpaperPainter.of(desktop, prefs.wallpaper()).paint(g, sw, sh, WallpaperPainter.hangsDark(desktop));
        }
    }

    /**
     * The open windows, back to front, and the real container items of whichever one carries the player's inventory.
     * Each window draws in a depth band of its own: an item is a model standing well in front of the pose it is drawn
     * at, so windows sharing one depth painted their items over one another.
     */
    private void renderWindows(final GuiGraphics g, final int lmx, final int lmy, final float partialTick,
                               final int sw, final int sh) {
        final DesktopWindows wm = desktop.wm();
        final DesktopViewport view = desktop.view();
        final double now = DesktopMotion.now();
        wm.settlePopups();
        wm.settleClosing(now);
        final DesktopWindow front = wm.front();
        final DesktopWindow focused = wm.focused();
        final int count = wm.all().size();
        // The depth the window before was drawn at, which the next one shares once there are more than the bands.
        int depth = -1;
        for (int i = 0; i < count; i++) {
            final DesktopWindow w = wm.all().get(i);
            w.follow(desktop.motion());
            w.keepRightOf(view.workAreaLeft());
            final boolean moving = !w.motion().done(now);
            /*
             * A window on a workspace that is not up is not drawn at all, which is what makes them cost nothing; one
             * put away a moment ago is drawn on its way down to its button until it gets there.
             */
            if (wm.away(w) && !(moving && w.minimized() && w.on(wm.workspace()))) {
                continue;
            }
            w.setFocused(w == focused);
            // The pointer over a window in front is not over this one, so nothing of this one lights under it.
            final boolean covered = coveredAt(wm, i, lmx, lmy);
            depth = depthOver(g, depth, DesktopZ.windowZ(i, count));
            drawWindow(g, w, depth, moving, now, covered ? FAR : lmx, covered ? FAR : lmy, partialTick, sw, sh);
        }
        shapeAtEdge(wm, lmx, lmy);
        // A window just closed is drawn going away over the rest, where it stood in front of them.
        for (final DesktopWindow w : wm.closing()) {
            depth = depthOver(g, depth, DesktopZ.windowZ(count, count + 1));
            drawWindow(g, w, depth, true, now, FAR, FAR, partialTick, sw, sh);
        }
        // The container's own items, over the window that already drew their slots' backgrounds, moving with it.
        final boolean frontMoving = front != null && !front.motion().done(now);
        if (frontMoving && (front.motion().is(MotionStyles.OUTLINE) || front.motion().is(MotionStyles.CAPTION)
                || front.motion().is(MotionStyles.GENIE))) {
            // Only its outline or its title bar is on the glass, or it is pouring into the Dock, so its items wait.
            hovered = null;
            return;
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.INVENTORY);
        if (frontMoving) {
            poseInMotion(g, front, now);
        }
        hovered = desktop.band().render(g, lmx, lmy);
        g.pose().popPose();
    }

    /* The pointer over an edge that would take the window to another size, or dragging one, says which way it goes. */
    private static void shapeAtEdge(final DesktopWindows wm, final int x, final int y) {
        for (int i = wm.all().size() - 1; i >= 0; i--) {
            final DesktopWindow w = wm.all().get(i);
            final boolean under = !wm.away(w) && x >= w.x() && x <= w.x() + w.width() && y >= w.y()
                    && y <= w.y() + w.height();
            if (!w.resizing() && !under) {
                continue;
            }
            final PointerShape shape = wm.dialogOf(w) != null ? null : w.sizeShape(x, y);
            if (shape != null) {
                PointerShape.ask(shape);
            }
            return;
        }
    }

    /**
     * The depth {@code next} for the window about to be drawn, made ready when the window before it was drawn at that
     * same depth, as the oldest are once more are open than have bands of their own. Everything drawn so far is behind
     * it, so its depth is forgotten: kept, the items and the text of the window behind showed through this one.
     */
    private static int depthOver(final GuiGraphics g, final int before, final int next) {
        if (next == before) {
            g.flush();
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        }
        return next;
    }

    /**
     * One window at its depth, in the motion it is in: grown, shrunk or on its way to its button, or, for a motion
     * that carries only the outline, the outline alone with the window not yet back or already gone.
     */
    private void drawWindow(final GuiGraphics g, final DesktopWindow w, final int z, final boolean moving,
                            final double now, final int lmx, final int lmy, final float partialTick, final int sw,
                            final int sh) {
        final DesktopViewport view = desktop.view();
        // Where it stands this frame, before any motion is read against it.
        w.resolveGeometry(sw, sh, view.panelReserve(), view.workAreaTop());
        g.pose().pushPose();
        g.pose().translate(0, 0, z);
        if (moving && w.motion().is(MotionStyles.OUTLINE)) {
            final int[] to = desktop.taskbar().entryRect(w.groupKey());
            DesktopMotion.outline(g, w.motion(), now, w.x(), w.y(), w.width(), w.height(), to[0], to[1], to[2],
                    to[3]);
        } else if (moving && w.motion().is(MotionStyles.GENIE)) {
            // The window pours into its place in the Dock, foot first, or back out of it.
            final int[] to = desktop.taskbar().entryRect(w.groupKey());
            GenieLayer.draw(g, w.motion().toward(now), w.x(), w.y(), w.width(), w.height(), to[0], to[1], to[2],
                    to[3], () -> w.render(g, desktop.textFont(), desktop.prefs().skin(), FAR, FAR, partialTick, sw, sh,
                            view.panelReserve(), view.workAreaTop()));
        } else if (moving && w.motion().is(MotionStyles.CAPTION)) {
            final int[] to = desktop.taskbar().entryRect(w.groupKey());
            final int[] at = DesktopMotion.between(w.motion(), now, w.x(), w.y(), w.width(), DesktopWindow.TITLE_H,
                    to[0], to[1], to[2], to[3]);
            w.renderCaption(g, desktop.textFont(), desktop.prefs().skin(), at[0], at[1], at[2], at[3]);
        } else {
            final Runnable draw = () -> {
                if (moving) {
                    poseInMotion(g, w, now);
                }
                w.render(g, desktop.textFont(), desktop.prefs().skin(), lmx, lmy, partialTick, sw, sh,
                        view.panelReserve(), view.workAreaTop());
            };
            // A window fading in or out is drawn whole off the glass first, so it fades as one picture.
            if (moving && w.motion().fades()) {
                FadeLayer.draw(g, (float) w.motion().opacity(now), draw);
            } else {
                draw.run();
            }
        }
        g.pose().popPose();
    }

    /** Moves the pose to where a window in motion is drawn this frame, its button being where it goes down to. */
    private void poseInMotion(final GuiGraphics g, final DesktopWindow w, final double now) {
        final int[] to = w.motion().is(MotionStyles.ZOOM) ? desktop.taskbar().entryRect(w.groupKey()) : NOWHERE;
        DesktopMotion.pose(g, w.motion(), now, w.x(), w.y(), w.width(), w.height(), to[0], to[1], to[2], to[3]);
    }

    /* Whether a window on show in front of the one at {@code index} stands over the point ({@code x}, {@code y}). */
    /** Whether a window shown stands over the desktop's point ({@code x}, {@code y}), hiding the icons there. */
    static boolean windowOver(final DesktopWindows wm, final int x, final int y) {
        return coveredAt(wm, -1, x, y);
    }

    private static boolean coveredAt(final DesktopWindows wm, final int index, final int x, final int y) {
        for (int j = index + 1; j < wm.all().size(); j++) {
            final DesktopWindow above = wm.all().get(j);
            if (!wm.away(above) && x >= above.x() && x < above.x() + above.width() && y >= above.y()
                    && y < above.y() + above.height()) {
                return true;
            }
        }
        return false;
    }

    /**
     * The panel this desktop wears, and the three things that sit just above it: a tray balloon, the figures behind
     * the notification area, and the popup listing one program's windows.
     */
    private void renderPanelLayer(final GuiGraphics g, final int tbY, final int sw, final int sh, final int lmx,
                                  final int lmy) {
        final PanelStyle style = desktop.panelStyle();
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.TASKBAR);
        if (style == PanelStyle.CDE) {
            // CDE has no bar at all: a slab of controls at the bottom centre, in its palette's relief.
            desktop.cdePanels().render(g, sw, sh, desktop.prefs().cdePalette());
        } else if (desktop.quince()) {
            // Quince's menu bar along the top, and from Quince OS X the Dock along the foot.
            desktop.quinceShell().render(g, sw, sh, lmx, lmy);
        } else if (style == PanelStyle.PLAYER) {
            desktop.playerShell().render(g, sw, sh, lmx, lmy);
        } else if (style == PanelStyle.DROIDIX) {
            desktop.droidixShell().render(g, sw, sh, lmx, lmy);
        } else if (style == PanelStyle.CHROMO) {
            desktop.chromoShell().render(g, sw, sh, lmx, lmy);
        } else if (style == PanelStyle.OPEN_LOOK) {
            // OpenWindows has no panel: only the icons of the windows put away, along the foot.
            desktop.openLookShell().render(g, sw, sh, lmx, lmy);
        } else if (style == PanelStyle.CTWM) {
            // Its two small panels stand on the root, drawn with the icons: nothing of it lies over the windows.
        } else if (style == PanelStyle.FRAMES_11) {
            desktop.framesPanels().renderModern(g, tbY, sw, lmx, lmy);
        } else if (style == PanelStyle.FRAMES_7) {
            desktop.aeroSuperbar().render(g, tbY, sw, lmx, lmy);
        } else if (style == PanelStyle.FRAMES_10) {
            desktop.metroTaskbar().render(g, tbY, sw, lmx, lmy);
        } else if (desktop.kde4()) {
            desktop.transitionPanels().renderKde4(g, tbY, sw, sh, lmx, lmy);
        } else if (desktop.gnome2()) {
            desktop.transitionPanels().renderGnome2(g, tbY, sw, sh, lmx, lmy);
        } else if (desktop.javaDesktop()) {
            desktop.transitionPanels().renderJava(g, tbY, sw, sh, lmx, lmy);
        } else if (desktop.periodPanel()) {
            // A Legacy-era Unix desktop's panel, drawn out of the skin's own relief.
            desktop.linuxPanels().renderPeriod(g, tbY, sw, sh, lmx, lmy);
        } else if (desktop.unixShell().active()) {
            desktop.unixShell().renderBar(g, sw, sh, lmx, lmy);
        } else {
            desktop.framesPanels().renderClassic(g, tbY, sw, sh, lmx, lmy);
        }
        g.pose().popPose();
        // Plasma's copy notification and GNOME's copy popover sit above the panel, as the balloon does.
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.TASKBAR + 9);
        desktop.copies().renderOverlay(g, tbY, sw);
        g.pose().popPose();
        // A tray balloon sits above the panel and under the menus, so opening the launcher covers it.
        final DesktopNotices notices = desktop.notices();
        if (notices.balloonDrawn()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.TASKBAR + 10);
            notices.renderBalloon(g, tbY, sw);
            g.pose().popPose();
        }
        // The figures behind the notification area, while the pointer rests on it. CDE has none, nor a player's, and
        // ChromoOS's are in the quick settings its status opens. Under a pane one of its icons opened there is no tip.
        if (!desktop.view().barOnTop() && style != PanelStyle.CDE && style != PanelStyle.PLAYER
                && style != PanelStyle.CHROMO && !desktop.menuOrDialogOpen() && !desktop.volume().isOpen()
                && !desktop.battery().isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.TASKBAR + 8);
            desktop.tray().drawTip(g, tbY, sw);
            g.pose().popPose();
        }
        // The windows of one program, over the panel and the windows themselves.
        final TaskPopup popup = desktop.taskPopup();
        if (popup.key() != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            popup.render(g, tbY, sw, sh, lmx, lmy);
            g.pose().popPose();
        }
    }

    /**
     * The menus that share a height above the panel: the launcher, the panel's own, the desktop's, and the volume
     * control with its menu.
     */
    private void renderMenus(final GuiGraphics g, final int tbY, final int lmx, final int lmy,
                             final float partialTick) {
        final DesktopViewport view = desktop.view();
        final DesktopPrefs prefs = desktop.prefs();
        final Font font = desktop.textFont();
        // With something of the desktop's open, a press anywhere outside it closes it, and reaches no window's bar.
        if (desktop.menuOrDialogOpen() && !desktop.notices().inWindow()) {
            ScrollGrips.cover(g, 0, 0, view.width(), view.height());
        }
        // The name of a Front Panel control rides at the menus' height, so no window can stand over it.
        if (desktop.panelStyle() == PanelStyle.CDE && !desktop.menuOrDialogOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.cdePanels().renderTip(g, view.width(), view.height(), prefs.cdePalette());
            g.pose().popPose();
        }
        // A menu pulled down from Quince's bar stands over every window, and so does a player's desktop's.
        if (desktop.quince() && desktop.quinceShell().menuOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.quinceShell().renderMenu(g, lmx, lmy);
            g.pose().popPose();
        }
        if (desktop.playerShell().menuOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.playerShell().renderMenu(g, view.height(), lmx, lmy);
            g.pose().popPose();
        }
        // CTWM's root menu stands over every window too.
        if (desktop.ctwmShell().menuOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.ctwmShell().renderMenu(g, view.width(), view.height(), lmx, lmy);
            g.pose().popPose();
        }
        // OpenWindows' Workspace menu stands over every window, as the right button left it.
        if (desktop.openLookShell().menuOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.openLookShell().renderMenu(g, view.width(), view.height(), lmx, lmy);
            g.pose().popPose();
        }
        // Whatever Droidix has up, its drawer, its desks or one of its panes, stands over every window.
        if (desktop.droidixShell().open()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.droidixShell().renderOpen(g, view.width(), view.height(), lmx, lmy);
            g.pose().popPose();
        }
        // So does what comes out of GNOME's, Plasma's or Cinnamon's panel.
        if (desktop.unixShell().pane() != UnixShell.Pane.NOTHING) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.unixShell().renderPane(g, view.width(), view.height(), lmx, lmy);
            g.pose().popPose();
        }
        // So do ChromoOS's launcher and its quick settings, each from its end of the shelf.
        if (desktop.chromoShell().open()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.chromoShell().renderOpen(g, view.width(), view.height(), lmx, lmy);
            g.pose().popPose();
        }
        final VolumePopup volume = desktop.volume();
        if (volume.isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            volume.render(g, new UiContext(prefs.skin(), font, lmx, lmy, partialTick), view.width(), tbY,
                    view.barOnTop());
            g.pose().popPose();
        }
        if (desktop.battery().isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.battery().render(g, font, view.width(), tbY, view.barOnTop());
            g.pose().popPose();
        }
        final WifiPopup wifi = desktop.wifi();
        if (wifi.isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            wifi.render(g, new UiContext(prefs.skin(), font, lmx, lmy, partialTick), view.width(), view.height(),
                    tbY, view.barOnTop());
            g.pose().popPose();
        }
        // Frames 10's Task View over the windows, and its Action Center down the edge.
        if (desktop.taskView().isOpen() || desktop.actionCenter().isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.MENU);
            desktop.taskView().render(g, view.width(), tbY, lmx, lmy);
            desktop.actionCenter().render(g, tbY, view.width(), lmx, lmy);
            g.pose().popPose();
        }
        final DeskMenu deskMenu = desktop.deskMenu();
        final CdeLaunchers subpanels = desktop.cdeLaunchers();
        if (!desktop.start().isOpen() && !deskMenu.isOpen() && !desktop.panelMenu().isOpen() && !subpanels.isOpen()
                && !desktop.winX().isOpen()) {
            return;
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.MENU);
        desktop.start().render(g, tbY);
        // A subpanel of CDE's Front Panel is no launcher that comes and goes: it stays up until its arrow says so.
        subpanels.render(g, view.width(), view.height(), prefs.cdePalette());
        desktop.panelMenu().render(g, lmx, lmy);
        desktop.winX().render(g, lmx, lmy);
        if (deskMenu.isOpen()) {
            deskMenu.render(g, new UiContext(prefs.skin(), font, lmx, lmy, partialTick));
        }
        g.pose().popPose();
    }

    /**
     * Everything that sits over the finished desktop, in the order it stacks: hover tooltips, the stack on the
     * cursor, the brightness dim, a program's own modal dialog, a dialog over the whole desktop, the power dialog,
     * and a program's menu from its panel entry.
     */
    private void renderOverlays(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy,
                                final float partialTick) {
        final Font font = desktop.textFont();
        final DesktopPrefs prefs = desktop.prefs();
        /*
         * Hover tooltips draw at the base pose because the game's tooltip drawing lifts itself by 400, landing them
         * above every window and the panel. The front window's program draws its own hover hints; the inventory
         * zone shows the real slot's item.
         */
        final DesktopWindow front = desktop.wm().front();
        // The menus and lists the front program has open, past its window's edge, under the hints.
        if (front != null && !front.minimized()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP - 2);
            front.app().renderPopups(g, font, lmx, lmy, partialTick);
            g.pose().popPose();
        }
        if (front != null) {
            /*
             * A hint fades in when it comes up over something new: the thing the program shows under the pointer, or
             * the window where the program names none. Moving over the same thing keeps it up; restarting the fade
             * on every move made it flicker.
             */
            final Object over = front.keyAt(lmx, lmy) != null ? front.keyAt(lmx, lmy) : front;
            if (!over.equals(tipOver)) {
                tipOver = over;
                tipIn = desktop.motion().start(MotionKinds.TOOLTIP_SHOW);
            }
            FadeLayer.draw(g, (float) tipIn.opacity(DesktopMotion.now()), () -> front.renderTooltip(g, font, lmx,
                    lmy));
        }
        if (hovered != null && desktop.carried().isEmpty() && hovered.hasItem()) {
            g.renderTooltip(font, hovered.getItem(), lmx, lmy);
        }
        // The stack on the cursor rides above the tooltip, at the pointer.
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.CURSOR);
        desktop.band().renderCarried(g, lmx, lmy);
        g.pose().popPose();
        // Droidix's Night Light and GNOME's, a warmth over the whole surface.
        if (prefs.warm()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP - 1);
            DroidixShell.renderWarmth(g, sw, sh);
            g.pose().popPose();
        }
        // Brightness: a dim over the whole surface, from none at 100 to deeply dimmed at 0.
        if (prefs.brightness() < 100) {
            final int alpha = Math.min(210, (100 - prefs.brightness()) * 21 / 10);
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP - 1);
            g.fill(0, 0, sw, sh, alpha << 24);
            g.pose().popPose();
        }
        /*
         * A program's own dialog is given a window of its own; what it draws over itself in any other way is drawn
         * above every item and window, so its dim covers them rather than them piercing through at their own depth.
         */
        if (front != null && front.app().modalActive()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP);
            Popup.hosted((popup, drawn) -> desktop.wm().showPopup(front, popup, drawn), () -> front.app().renderModal(g,
                    font, front.x() + 4, front.y() + front.titleHeight() + 4, front.width() - 8,
                    front.height() - front.titleHeight() - 8, lmx, lmy));
            g.pose().popPose();
        }
        // Frames 12's Autopilot pane, docked at the right above the taskbar, over the windows.
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.POPUP - 3);
        FramesAutopilot.render(g, font, desktop, sw, sh - DesktopScreen.TASKBAR_H,
                (int) (System.currentTimeMillis() / 50L));
        g.pose().popPose();
        desktop.notices().renderPopup(g, prefs.skin(), lmx, lmy, sw, sh);
        // The power dialog rides at the same height: it is the one choice that ends the session.
        final PowerDialog power = desktop.power();
        if (power.isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP);
            power.render(g, sw, sh, lmx, lmy);
            g.pose().popPose();
        }
        // A program's own menu, from its panel entry, sits above the windows it acts on.
        if (desktop.taskbar().menu().isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP);
            desktop.taskbar().menu().render(g, new UiContext(panelSkin(), font, lmx, lmy, partialTick));
            g.pose().popPose();
        }
        // So does a window's own menu on CDE, which hangs from the button at the left of its title bar.
        final CdeWindowMenu windowMenu = desktop.cdeWindowMenu();
        if (windowMenu.isOpen()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, DesktopZ.POPUP);
            windowMenu.render(g, lmx, lmy, prefs.cdePalette());
            g.pose().popPose();
        }
    }

    /* What the panel's own menus wear: on Frames 10 its dark, as the taskbar and Start are whatever windows wear. */
    private OsSkin panelSkin() {
        final OsSkin skin = desktop.prefs().skin();
        return desktop.panelStyle() == PanelStyle.FRAMES_10 && skin.hasDarkTheme() && !skin.isDark()
                ? skin.darkVariant().withAccent(skin.accent()) : skin;
    }

    /** What a desktop with nothing of its own to show is drawn with: the wall behind it. */
    private record Bare(int wall) {
    }
}
