/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.PointerShape;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.gui.layout.WindowGeometry;
import dev.jstech.core.motion.Motion;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * One open program window on the {@link DesktopScreen}: a draggable, resizable frame hosting a
 * {@link IDesktopApp}. The title bar carries minimize, maximize/restore, and close boxes; the bottom-right
 * corner is a resize grip. A maximized window fills the desktop above the taskbar; a minimized window is
 * hidden and reachable from its taskbar button.
 */
@PaletteHolder
public final class DesktopWindow {

    /** An unfocused window's title ink, {@code jsc:desktop/window}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/window",
            new Colours(0xFF5B6674));

    public static final int TITLE_H = 14;
    /** How far the frame keeps a program's area in from the window's edges, on every side. */
    public static final int CONTENT_INSET = 4;
    private static final int BTN = 11;
    /** The program icon in the title bar, sized to sit inside the bar with a pixel of air above and below. */
    static final int ICON = 10;
    /* The arrow after a name that opens a menu: how wide it is, and how far it stands from the name. */
    private static final int ARROW_W = 5;
    private static final int ARROW_GAP = 6;
    private static final int GRIP = 6;
    /** How far from an edge the cursor still grabs that edge for a resize. */
    private static final int BORDER_MARGIN = 4;

    // Resize-direction bitmask: a corner combines a horizontal and a vertical bit.
    public static final int RESIZE_NONE = 0;
    public static final int RESIZE_LEFT = 1;
    public static final int RESIZE_RIGHT = 2;
    public static final int RESIZE_TOP = 4;
    public static final int RESIZE_BOTTOM = 8;

    /**
     * The title-bar buttons, by the numbers {@link #buttonAt} answers with. The way out is the button a Motif
     * bar keeps at its left end, where it opens the window's menu before it closes anything.
     */
    public static final int BUTTON_NONE = 0;
    public static final int BUTTON_MINIMIZE = 1;
    public static final int BUTTON_MAXIMIZE = 2;
    public static final int BUTTON_CLOSE = 3;

    /** Hands each window the order it was opened in, which is the order the panel lists programs in. */
    private static int nextSerial;

    private IDesktopApp app;
    private final String appKey;
    private final int serial = nextSerial++;
    /* The number it is known by on every desktop showing its machine, its own from the moment it is opened. */
    private int id = OpenWindow.freshId();
    /** Where it stands in the opening order: its serial, unless it was brought back to the place it had. */
    private int openedOrder = serial;
    /**
     * The window this one is a dialog of, or null for a program's own window. A dialog is listed with
     * its owner on the panel, always sits in front of it, and keeps the owner from taking input while
     * it is up, the way an Open or Save window holds the program that opened it.
     */
    @Nullable
    private DesktopWindow owner;
    private int x;
    private int y;
    private int w;
    private int h;

    private boolean minimized;
    private boolean maximized;
    // Which title-bar button is currently held down: 0 none, 1 minimize, 2 maximize, 3 close.
    private int pressedBtn;
    // Where the skin last drawn with stands the window's buttons, which the hit tests have to agree with.
    private OsSkin.Controls controls = OsSkin.Controls.RIGHT;
    // Which workspaces the window is on, as a WorkspaceSet: one of them, several, or all.
    private int workspaces = WorkspaceSet.only(0);
    // Geometry saved before maximizing, to restore on un-maximize.
    private int restoreX;
    private int restoreY;
    private int restoreW;
    private int restoreH;

    /*
     * Whether the window has been drawn yet. Its program learns where it stands by drawing in it, so until then the
     * places the program reports for its controls are not yet where they will be drawn.
     */
    private boolean drawn;

    // The rectangle actually drawn this frame (differs from x/y/w/h when maximized); hit tests use it.
    private int curX;
    private int curY;
    private int curW;
    private int curH;
    // Where the work area starts, past a dock down the left side of the desktop.
    private int workLeft;
    /*
     * How tall the bar is on the desktop it is drawn on, and where the name on it, with the arrow of its menu, ends. A
     * window is as tall as its program asked at a bar's usual height, and stands taller by what a taller one has more.
     */
    private int titleH = TITLE_H;
    /* Whether the bar is taller than the desktop's own, for a program that keeps its tabs or its toolbar there. */
    private boolean raised;
    private int menuEnd;
    /** Whether it stays over every window that is not kept so. */
    private boolean onTop;
    /** How far the program's area stood in from the edges when last drawn, and under the title bar. */
    private int inset = CONTENT_INSET;
    private int topInset = CONTENT_INSET;

    // In-progress edge/corner resize: the armed direction plus the geometry and cursor at grab time.
    private int resizeDir;
    private int resizeStartX;
    private int resizeStartY;
    private int resizeStartW;
    private int resizeStartH;
    private int resizeStartMx;
    private int resizeStartMy;

    /** The motion the window is drawn in: coming up, going down to its button, coming back, or going away. */
    private Motion motion = Motion.FINISHED;
    /*
     * Whether the window was put away when it was last looked at, so a change, whoever made it, starts the motion of
     * going down or coming back; nothing before the first look, so a window restored as it was left does not move.
     */
    private boolean looked;
    private boolean lookedMinimized;
    private boolean dialog;

    public DesktopWindow(final IDesktopApp app, final String appKey, final int x, final int y,
                         final int w, final int h) {
        this.app = app;
        this.appKey = appKey;
        this.x = x;
        this.y = y;
        /*
         * Never open below the app's own minimum, even if a stale saved geometry asks for less, because otherwise
         * content like the Network Interactor's details panel overflows the window and gets clipped.
         */
        this.w = Math.max(w, app.minWidth());
        this.h = Math.max(h, app.minHeight());
        this.curX = x;
        this.curY = y;
        this.curW = w;
        this.curH = h;
    }

    /** Gives the window the size {@code toW} by {@code toH}, or the least its program does with. */
    void sizeTo(final int toW, final int toH) {
        w = Math.max(toW, app.minWidth());
        h = Math.max(toH, app.minHeight());
    }

    /** Makes the window no bigger than a work area {@code mostW} by {@code mostH}. */
    void shrinkTo(final int mostW, final int mostH) {
        w = Math.min(w, mostW);
        h = Math.min(h, mostH - taller());
    }

    /** Puts it on a desktop whose windows look so: its bar is as tall as theirs. */
    void titled(final OsSkin skin) {
        final int usual = skin.titleHeight(!app.titleAbout().isEmpty());
        this.titleH = Math.max(usual, app.titleRoom());
        this.raised = this.titleH > usual;
    }

    /** How tall its title bar is. */
    int titleHeight() {
        return titleH;
    }

    /** Whether it stays over every window that is not kept so. */
    boolean onTop() {
        return onTop;
    }

    void keepOnTop(final boolean kept) {
        this.onTop = kept;
    }

    /** Whether the point is on the icon and name that open the window's menu, on a desktop whose windows have one. */
    boolean menuHit(final double mx, final double my) {
        return menuEnd > 0 && !ownFrame() && mx >= curX && mx < curX + menuEnd && my >= curY && my < curY + titleH;
    }

    /** How wide a window must be to give its program exactly that much room inside the frame. */
    public static int windowWidthFor(final int contentW) {
        return contentW + 2 * CONTENT_INSET;
    }

    /** How tall a window must be to give its program exactly that much room under the title bar. */
    public static int windowHeightFor(final int contentH) {
        return contentH + TITLE_H + 2 * CONTENT_INSET;
    }

    public IDesktopApp app() {
        return app;
    }

    /** Puts {@code program} in the window in place of the one it had, one that shows what the machine says now. */
    void takeOver(final IDesktopApp program) {
        this.app = program;
    }

    /** The number the window is known by on every desktop showing its machine. */
    public int id() {
        return id;
    }

    /** Says the window is the one the machine knows by {@code number}. */
    void known(final int number) {
        this.id = number;
    }

    /** A stable key (the launcher label) identifying which program this window hosts, for persistence. */
    public String appKey() {
        return appKey;
    }

    /** The order this window was opened in among every window of the session, lowest first. */
    public int serial() {
        return serial;
    }

    /**
     * Where the window stands in the order its programs were opened in, which the panel lists them by: its serial,
     * or, for a window brought back when the monitor was opened again, the place it had when it was left.
     */
    public int openedOrder() {
        return openedOrder;
    }

    /** Puts the window back at the place in the opening order it had when the machine's desktop was left. */
    void restoreOpenedOrder(final int order) {
        this.openedOrder = order;
    }

    /** The window this is a dialog of, or null. */
    @Nullable
    public DesktopWindow owner() {
        return owner;
    }

    /** Makes it a dialog: of that window, or, with none, of the desktop's own. */
    void asDialog(@Nullable final DesktopWindow of) {
        this.owner = of;
        this.dialog = true;
    }

    /** Whether this is a dialog, another window's or the desktop's, rather than a program's own window. */
    public boolean dialog() {
        return dialog;
    }

    /** The program this window is listed under on the panel: its own, or its owner's for a dialog. */
    public String groupKey() {
        return owner != null ? owner.groupKey() : appKey;
    }

    public void setMaximized(final boolean value) {
        if (value != maximized) {
            toggleMaximize();
        }
    }

    /** Whether the program draws this whole window itself; see {@link IDesktopApp#drawsOwnFrame()}. */
    public boolean ownFrame() {
        return app.drawsOwnFrame();
    }

    public int x() {
        return curX;
    }

    public int y() {
        return curY;
    }

    /** The width actually drawn this frame (the maximized or floating width). */
    public int width() {
        return curW;
    }

    /** The height actually drawn this frame (the maximized or floating height). */
    public int height() {
        return curH;
    }

    /** The floating bounds (where the window sits when it is not maximized) for persisting it. */
    public int floatX() {
        return x;
    }

    public int floatY() {
        return y;
    }

    public int floatW() {
        return w;
    }

    public int floatH() {
        return h;
    }

    public boolean minimized() {
        return minimized;
    }

    public void setMinimized(final boolean value) {
        this.minimized = value;
    }

    /** The motion the window is drawn in this frame, over once it has arrived. */
    Motion motion() {
        return motion;
    }

    /** Draws the window in that motion from now on. */
    void move(final Motion next) {
        this.motion = next;
    }

    /**
     * Looks at whether the window was put away or brought back since it was last looked at, and if so starts the
     * motion of going down to its button or coming back from it, as this desktop moves.
     */
    void follow(final DesktopMotion motions) {
        if (!looked) {
            looked = true;
            lookedMinimized = minimized;
            return;
        }
        if (minimized != lookedMinimized) {
            lookedMinimized = minimized;
            motion = motions.start(minimized ? MotionKinds.WINDOW_MINIMIZE : MotionKinds.WINDOW_RESTORE);
        }
    }

    public boolean maximized() {
        return maximized;
    }

    /**
     * Gives the floating window another size where it stands, for a program that turns to another form of itself, moved
     * only as far as it takes to stay within {@code maxW} by {@code maxH}. Ignored while maximized.
     */
    void resizeTo(final int wide, final int tall, final int maxW, final int maxH) {
        if (maximized) {
            return;
        }
        this.w = Math.min(maxW, Math.max(wide, app.minWidth()));
        this.h = Math.min(maxH - taller(), Math.max(tall, app.minHeight()));
        this.x = Math.max(0, Math.min(x, maxW - w));
        this.y = Math.max(0, Math.min(y, maxH - h - taller()));
    }

    /** Moves the floating window, clamped so the title bar stays reachable. Ignored while maximized. */
    public void moveTo(final int nx, final int ny, final int maxW, final int maxH) {
        moveTo(nx, ny, 0, maxW, maxH);
    }

    /**
     * Moves the floating window within the work area {@code [minY, maxH)}: the title bar can never slide under
     * a top panel (GNOME) nor below the bottom edge of the work area. Ignored while maximized.
     */
    public void moveTo(final int nx, final int ny, final int minY, final int maxW, final int maxH) {
        if (maximized) {
            return;
        }
        this.x = Math.max(0, Math.min(nx, maxW - w));
        this.y = Math.max(minY, Math.min(ny, maxH - titleH));
    }

    /**
     * The resize-direction bitmask for a cursor near this window's edges/corners, or {@link #RESIZE_NONE}.
     * A maximized window cannot be resized. Edges within {@link #BORDER_MARGIN} pixels combine into corners.
     */
    public int resizeHitTest(final double mx, final double my) {
        if (maximized || ownFrame()) {
            return RESIZE_NONE;
        }
        final int left = curX;
        final int right = curX + curW;
        final int top = curY;
        final int bottom = curY + curH;
        // The grab band is the outer ring INSIDE the window, so it never steals desktop or neighbour clicks.
        if (mx < left || mx > right || my < top || my > bottom) {
            return RESIZE_NONE;
        }
        int dir = RESIZE_NONE;
        if (mx - left <= BORDER_MARGIN) {
            dir |= RESIZE_LEFT;
        }
        if (right - mx <= BORDER_MARGIN) {
            dir |= RESIZE_RIGHT;
        }
        if (my - top <= BORDER_MARGIN) {
            dir |= RESIZE_TOP;
        }
        if (bottom - my <= BORDER_MARGIN) {
            dir |= RESIZE_BOTTOM;
        }
        return dir;
    }

    /**
     * The shape the pointer takes at that point of the window: the double arrow of the edge or corner under it, or of
     * the one being dragged wherever the pointer is; null anywhere else on it.
     */
    @Nullable
    PointerShape sizeShape(final double mx, final double my) {
        final int dir = resizeDir != RESIZE_NONE ? resizeDir : buttonAt(mx, my) != BUTTON_NONE ? RESIZE_NONE
                : resizeHitTest(mx, my);
        return switch (dir) {
            case RESIZE_LEFT, RESIZE_RIGHT -> PointerShape.SIZE_ACROSS;
            case RESIZE_TOP, RESIZE_BOTTOM -> PointerShape.SIZE_UPRIGHT;
            case RESIZE_LEFT | RESIZE_TOP, RESIZE_RIGHT | RESIZE_BOTTOM -> PointerShape.SIZE_FALLING;
            case RESIZE_RIGHT | RESIZE_TOP, RESIZE_LEFT | RESIZE_BOTTOM -> PointerShape.SIZE_RISING;
            default -> null;
        };
    }

    /** Whether one of its edges is being dragged. */
    boolean resizing() {
        return resizeDir != RESIZE_NONE;
    }

    /** The edge being dragged was let go. */
    void endResize() {
        resizeDir = RESIZE_NONE;
    }

    /** Arms a resize in {@code dir}, snapshotting the current geometry and cursor for the delta math. */
    public void beginResize(final int dir, final double mx, final double my) {
        if (maximized) {
            return;
        }
        this.resizeDir = dir;
        this.resizeStartX = x;
        this.resizeStartY = y;
        this.resizeStartW = w;
        this.resizeStartH = h;
        this.resizeStartMx = (int) mx;
        this.resizeStartMy = (int) my;
    }

    /**
     * Applies a resize drag in the armed direction. Only the dragged edges move (the opposite edges stay
     * anchored); the result is clamped to the screen bounds and the minimum window size.
     */
    public void applyResize(final double mx, final double my, final int maxW, final int maxH) {
        applyResize(mx, my, 0, maxW, maxH);
    }

    /** As {@link #applyResize(double, double, int, int)}, with the work area starting at {@code minY}. */
    public void applyResize(final double mx, final double my, final int minY, final int maxW, final int maxH) {
        if (maximized || resizeDir == RESIZE_NONE) {
            return;
        }
        final int dx = (int) mx - resizeStartMx;
        final int dy = (int) my - resizeStartMy;
        int l = resizeStartX;
        int t = resizeStartY;
        int r = resizeStartX + resizeStartW;
        int b = resizeStartY + resizeStartH;
        if ((resizeDir & RESIZE_LEFT) != 0) {
            l = resizeStartX + dx;
        }
        if ((resizeDir & RESIZE_RIGHT) != 0) {
            r = resizeStartX + resizeStartW + dx;
        }
        if ((resizeDir & RESIZE_TOP) != 0) {
            t = resizeStartY + dy;
        }
        if ((resizeDir & RESIZE_BOTTOM) != 0) {
            b = resizeStartY + resizeStartH + dy;
        }
        // Keep edges inside the work area.
        l = Math.max(0, l);
        t = Math.max(minY, t);
        r = Math.min(maxW, r);
        b = Math.min(maxH - taller(), b);
        // Enforce the app's minimum size by pushing the moving edge back, so the content never collapses.
        final int minW = app.minWidth();
        final int minH = app.minHeight();
        if (r - l < minW) {
            if ((resizeDir & RESIZE_LEFT) != 0) {
                l = r - minW;
            } else {
                r = l + minW;
            }
        }
        if (b - t < minH) {
            if ((resizeDir & RESIZE_TOP) != 0) {
                t = b - minH;
            } else {
                b = t + minH;
            }
        }
        this.x = l;
        this.y = t;
        this.w = r - l;
        this.h = b - t;
    }

    /**
     * Snaps this window to an explicit floating rectangle (used by the Frames 11 edge-snap gesture). Leaves
     * maximize, saving the pre-snap geometry as the restore rectangle so a later un-maximize returns here; the
     * size is clamped up to the app's minimum so the content never collapses.
     */
    public void snapTo(final int nx, final int ny, final int nw, final int nh) {
        // A window drawn in its program's own shape keeps that shape: it is not stretched over half the screen.
        if (ownFrame()) {
            return;
        }
        if (maximized) {
            maximized = false;
        }
        restoreX = x;
        restoreY = y;
        restoreW = w;
        restoreH = h;
        this.x = Math.max(0, nx);
        this.y = Math.max(0, ny);
        this.w = Math.max(app.minWidth(), nw);
        this.h = Math.max(app.minHeight(), nh - taller());
    }

    /** Toggles maximize, saving/restoring the floating geometry. */
    public void toggleMaximize() {
        if (ownFrame() && !app.ownFrameFills()) {
            return;
        }
        if (maximized) {
            maximized = false;
            x = restoreX;
            y = restoreY;
            w = restoreW;
            h = restoreH;
        } else {
            restoreX = x;
            restoreY = y;
            restoreW = w;
            restoreH = h;
            maximized = true;
        }
    }

    /**
     * Resolves the rectangle this window occupies this frame into {@code curX/curY/curW/curH}: the maximized
     * area (the desktop above the taskbar) or the floating geometry. Called at the top of {@link #render}, and
     * also by the desktop screen before it positions the inventory slots, so slot positions never lag a frame
     * behind a drag, resize, or maximize (otherwise {@code curX/curY} only update when the window renders).
     */
    public void resolveGeometry(final int screenW, final int screenH, final int taskbarH) {
        resolveGeometry(screenW, screenH, taskbarH, 0);
    }

    /**
     * As {@link #resolveGeometry(int, int, int)}, with {@code workTop} pixels reserved above the work area (a
     * top panel), so a maximized window starts under it.
     */
    public void resolveGeometry(final int screenW, final int screenH, final int taskbarH, final int workTop) {
        if (ownFrame()) {
            // Its size is whatever shape the program is in right now: a part folded away makes the window smaller.
            this.w = app.defaultWidth();
            this.h = app.defaultHeight();
            if (app.ownFrameFills()) {
                // One that fills the desktop when asked also keeps within a desktop smaller than the size it wants.
                this.w = Math.min(this.w, screenW);
                this.h = Math.min(this.h, Math.max(0, screenH - taskbarH - workTop));
            } else {
                this.maximized = false;
            }
        }
        /*
         * The minimum-size clamp lives in the unit-tested WindowGeometry so it can never silently go missing
         * again (the bug where a stale small geometry squashed the content and clipped the details panel).
         */
        // A window in its program's own shape keeps that shape, though it may be more than the desktop has room for.
        final WindowGeometry.Rect r = WindowGeometry.resolve(x, y, w, h + taller(), app.minWidth(),
                app.minHeight() + taller(), maximized, screenW, screenH, taskbarH, workTop, !ownFrame());
        // Past a dock at the left a maximised window starts beside it, and another moves over when there is room.
        curX = workLeft == 0 ? r.x() : maximized ? workLeft : Math.max(r.x(), Math.min(workLeft, screenW - r.w()));
        curY = r.y();
        curW = maximized ? r.w() - workLeft : r.w();
        curH = r.h();
        /*
         * Persist the floating geometry as resolved, bumped up to the minimum or brought inside the work area, so a
         * stale saved geometry is corrected once and the resize/drag math (which reads x/y/w/h) stays consistent with
         * what is rendered.
         */
        if (!maximized) {
            this.x = curX;
            this.y = curY;
            this.w = curW;
            this.h = curH - taller();
        }
    }

    /** Keeps the window past a dock {@code left} wide down the desktop's left side; nought for none. */
    void keepRightOf(final int left) {
        this.workLeft = left;
    }

    /** Whether this window is the one in front, the one keystrokes go to. */
    private boolean focused;

    public void setFocused(final boolean value) {
        this.focused = value;
    }

    /** Whether the window has been drawn at least once, so its program knows where its controls stand. */
    public boolean drawn() {
        return this.drawn;
    }

    public void render(final GuiGraphics g, final Font font, final OsSkin skin,
                       final int mouseX, final int mouseY, final float partialTick,
                       final int screenW, final int screenH, final int taskbarH) {
        render(g, font, skin, mouseX, mouseY, partialTick, screenW, screenH, taskbarH, 0);
    }

    /**
     * The title bar alone at that place and size, the way a window flying to its button or back drew it on the
     * systems of the nineties: lit, with the program's icon and as much of the title as fits, and no buttons.
     */
    public void renderCaption(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                              final int w, final int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        skin.titleBar(g, x, y, w, h, true, 0, 0);
        if (h < ICON) {
            return;
        }
        final Matrix4f mat = g.pose().last().pose();
        final WindowGeometry.Rect clip = WindowGeometry.scissor(mat.m30(), mat.m31(), mat.m00(), mat.m11(), x, y,
                x + w, y + h);
        g.enableScissor(clip.x(), clip.y(), clip.x() + clip.w(), clip.y() + clip.h());
        final ProgramSpec program = WindowKeys.program(appKey);
        final ResourceLocation icon = app.placeIconId() != null ? app.placeIconId()
                : program != null ? program.iconId() : app.iconId();
        final int textLeft;
        if (icon != null) {
            ProgramIcons.draw(g, x + 3, y + 2, ICON, ICON, icon, skin.iconSet());
            textLeft = x + 3 + ICON + 3;
        } else {
            textLeft = x + 4;
        }
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, skin.osPath()));
        Draw.text(g, font, titleOn(desktop), textLeft, y + 3, skin.titleText());
        g.disableScissor();
    }

    /** As {@link #render(GuiGraphics, Font, OsSkin, int, int, float, int, int, int)}, with a top panel reserve. */
    public void render(final GuiGraphics g, final Font font, final OsSkin skin,
                       final int mouseX, final int mouseY, final float partialTick,
                       final int screenW, final int screenH, final int taskbarH, final int workTop) {
        titled(skin);
        resolveGeometry(screenW, screenH, taskbarH, workTop);
        this.drawn = true;
        // Where the buttons stand is the skin's to say, and the hit tests below have to agree with the drawing.
        this.controls = skin.controls();
        final int wx = curX;
        final int wy = curY;
        final int ww = curW;
        final int wh = curH;
        ScrollGrips.cover(g, wx, wy, ww, wh);
        if (ownFrame()) {
            renderOwnFrame(g, font, skin, mouseX, mouseY, partialTick);
            return;
        }

        /*
         * A soft drop shadow lifts the window off the wallpaper, then the frame (border + body) and title bar,
         * both shaped and corner-rounded by the installed OS's skin. A maximized window fills the desktop, so
         * it casts no shadow.
         */
        if (!maximized) {
            skin.windowShadow(g, wx, wy, ww, wh);
        }
        // The program knows what it is drawn in before it is asked how it stands in its window.
        app.applySkin(skin);
        this.inset = app.fillsWindow() ? Math.min(CONTENT_INSET, skin.leastInset()) : CONTENT_INSET;
        // A program with a ground of its own has it from right under the title, whatever the frame keeps at the sides.
        this.topInset = app.fillsWindow() ? 0 : CONTENT_INSET;
        skin.windowFrame(g, wx, wy, ww, wh, app.onGlass() ? wh : titleH, this.inset);
        skin.titleBar(g, wx, wy, ww, titleH, focused, closeX() - wx + BTN + 2,
                dialog() ? 3 : wx + ww - minX() + 2);
        /*
         * The program's own icon at the left of the bar, the way every desktop of these generations marked
         * which program a window belongs to. A key nothing answers to simply gets no icon.
         */
        final DesktopEnvironmentDef desktop =
                OsRegistry.getDesktop(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, skin.osPath()));
        final ProgramSpec program = WindowKeys.program(appKey);
        final ResourceLocation icon = app.placeIconId() != null ? app.placeIconId()
                : program != null ? program.iconId() : app.iconId();
        // A program that keeps its tabs or its toolbar on the bar has them in place of its picture and its name.
        final boolean own = app.titleRoom() > 0;
        final boolean titleIcon = icon != null && !skin.drawsTitle() && !own;
        final int iconSide = skin.titleIcon();
        if (titleIcon) {
            // A bar whose name opens a menu is a tall one, with the picture in the middle of it.
            ProgramIcons.draw(g, wx + 3, wy + (skin.titleMenu() ? (titleH - iconSide) / 2 : 2), iconSide, iconSide,
                    icon, skin.iconSet());
        }
        /*
         * Where the title sits is part of the skin's identity, not a constant: the GNOME form centres it,
         * and the title is clamped short of the controls so a long one never runs under them.
         */
        final int textLeft = wx + (titleIcon ? 3 + iconSide + 3 : 4);
        final boolean menu = skin.titleMenu() && !dialog() && !own;
        // One wider than what the buttons leave is cut there, its end told by the dots, rather than run under them.
        final int titleRoom = titleEnd() - (skin.titleCentered() ? titleFloor() : textLeft)
                - (menu ? ARROW_GAP + ARROW_W : 0);
        final String title = Texts.clip(font, titleOn(desktop), Math.max(0, titleRoom));
        final int titleX = skin.titleCentered()
                ? Math.max(titleFloor(), Math.min(wx + (ww - font.width(title)) / 2,
                        titleCeiling() - font.width(title)))
                : textLeft;
        final int titleY = wy + 3 + (titleH - TITLE_H) / 2;
        final int titleInk = focused ? skin.titleText() : skin.titleMenu() ? skin.dim()
                : PALETTE.get().unfocusedTitle();
        // A program with something of its own on the bar may write the name there, and so may a face with its own hand.
        final int controlsX = dialog() || !controls.both() ? closeX() : minX();
        if (own) {
            Draw.pushScissor(g, wx, wy, wx + ww, wy + titleH);
            app.drawTitle(g, font, new TitleBand(wx, wy, ww, titleH, titleFloor(), titleEnd(), wx + this.inset,
                    wy + titleH + this.topInset), mouseX, mouseY);
            Draw.popScissor(g);
        } else if (!app.renderTitleBar(g, font, wx, wy, ww, controlsX, mouseX, mouseY)
                && !skin.title(g, font, wx, wy, ww, titleOn(desktop), app.titleAbout(), icon, focused)) {
            if (focused) {
                skin.titleGlow(g, titleX, wy + 3, font.width(title));
            }
            Draw.text(g, font, title, titleX, titleY, titleInk);
        }
        this.menuEnd = 0;
        if (menu) {
            final int arrowX = titleX + font.width(title) + ARROW_GAP;
            for (int i = 0; i <= ARROW_W / 2; i++) {
                g.fill(arrowX + i, titleY + 3 + i, arrowX + i + 1, titleY + 4 + i, titleInk);
                g.fill(arrowX + ARROW_W - 1 - i, titleY + 3 + i, arrowX + ARROW_W - i, titleY + 4 + i, titleInk);
            }
            this.menuEnd = arrowX + ARROW_W + 3 - wx;
        }
        /*
         * The focused window also carries an accent outline, so "which one am I typing into" reads
         * at a glance even when several windows overlap; a face that marks it by its title alone draws none.
         */
        if (focused && skin.focusOutline()) {
            final int accent = skin.accent();
            g.fill(wx, wy, wx + ww, wy + 1, accent);
            g.fill(wx, wy + wh - 1, wx + ww, wy + wh, accent);
            g.fill(wx, wy, wx + 1, wy + wh, accent);
            g.fill(wx + ww - 1, wy, wx + ww, wy + wh, accent);
        }

        /*
         * Title-bar controls: minimize, maximize/restore, close (left to right), drawn in the skin's shape.
         * A dialog has only the close box: it is put away with its owner, never on its own.
         */
        final int by = wy + buttonsY();
        final int hover = buttonAt(mouseX, mouseY);
        if (!dialog() && controls.both()) {
            skin.windowControl(g, font, minX(), by, BTN, BTN, OsSkin.Control.MINIMIZE, hover == 1, pressedBtn == 1);
            skin.windowControl(g, font, maxX(), by, BTN, BTN,
                    maximized ? OsSkin.Control.RESTORE : OsSkin.Control.MAXIMIZE, hover == 2, pressedBtn == 2);
        }
        skin.windowControl(g, font, closeX(), by, BTN, BTN, OsSkin.Control.CLOSE, hover == 3, pressedBtn == 3);

        /*
         * Body content, drawn in the OS skin (the app keeps the skin if it has been migrated to it). Clip it
         * to the inner rect so nothing an app draws leaks past the frame when the window is resized smaller.
         * enableScissor ignores the pose in 1.21.1, so compensate for the desktop's translate.
         */
        final int cx = wx + this.inset;
        final int cy = wy + titleH + this.topInset;
        final int cw = ww - 2 * this.inset;
        final int ch = wh - titleH - this.topInset - this.inset;
        final Matrix4f mat = g.pose().last().pose();
        final WindowGeometry.Rect clip =
                WindowGeometry.scissor(
                        mat.m30(), mat.m31(), mat.m00(), mat.m11(), cx, cy, cx + cw, cy + ch);
        g.enableScissor(clip.x(), clip.y(), clip.x() + clip.w(), clip.y() + clip.h());
        app.frameState(focused, pressedBtn);
        app.applySkin(skin);
        ButtonPointer.during(mouseX, mouseY,
                () -> app.renderContent(g, font, cx, cy, cw, ch, mouseX, mouseY, partialTick));
        g.disableScissor();

        skin.windowEdge(g, wx, wy, ww, wh, focused);
        // Resize grip (floating windows only).
        if (!maximized && skin.grip()) {
            final int border = skin.windowBorder();
            final int gx = wx + ww - GRIP;
            final int gy = wy + wh - GRIP;
            g.fill(gx, gy + GRIP - 2, gx + GRIP, gy + GRIP, border);
            g.fill(gx + GRIP - 2, gy, gx + GRIP, gy + GRIP, border);
        }
    }

    /**
     * Draws this window small enough to fit a box {@code bw} by {@code bh} at ({@code bx}, {@code by}),
     * centred in it and keeping its proportions: the live picture of the window a panel shows when the
     * cursor rests on the program. The window is drawn exactly as it is, by its own program, scaled down;
     * the cursor is kept far away so nothing in it lights up as hovered.
     */
    public void renderThumbnail(final GuiGraphics g, final Font font, final OsSkin skin,
                                final int bx, final int by, final int bw, final int bh,
                                final int screenW, final int screenH, final int taskbarH, final int workTop) {
        resolveGeometry(screenW, screenH, taskbarH, workTop);
        if (curW <= 0 || curH <= 0 || bw <= 0 || bh <= 0) {
            return;
        }
        final float s = Math.min(bw / (float) curW, bh / (float) curH);
        final float dx = bx + (bw - curW * s) / 2f;
        final float dy = by + (bh - curH * s) / 2f;
        Draw.pushScissor(g, bx, by, bx + bw, by + bh);
        g.pose().pushPose();
        g.pose().translate(dx - curX * s, dy - curY * s, 0);
        g.pose().scale(s, s, 1f);
        ScrollGrips.picture(() -> render(g, font, skin, -10000, -10000, 0f, screenW, screenH, taskbarH, workTop));
        g.pose().popPose();
        Draw.popScissor(g);
    }

    /**
     * Drawn in a pass after every window and the taskbar: if the cursor is over this window's content
     * rectangle, the app paints its hover tooltips on top of everything. Uses the bounds from the last
     * {@link #render}, so it must be called after it.
     */
    public void renderTooltip(final GuiGraphics g, final Font font, final int mouseX, final int mouseY) {
        final int[] content = contentUnder(mouseX, mouseY);
        if (content != null) {
            app.renderTooltip(g, font, content[0], content[1], content[2], content[3], mouseX, mouseY);
        }
    }

    /**
     * The stored thing this window's program shows under the cursor, when the cursor is over its content and it is
     * not minimised; see {@link IDesktopApp#keyAt}. Uses the bounds from the last {@link #render}.
     */
    @Nullable
    public StorageKey keyAt(final int mouseX, final int mouseY) {
        return contentUnder(mouseX, mouseY) == null ? null : app.keyAt(mouseX, mouseY);
    }

    /* The content rectangle (x, y, width, height) when the cursor is over it and the window is not minimised. */
    @Nullable
    private int[] contentUnder(final int mouseX, final int mouseY) {
        if (minimized) {
            return null;
        }
        final boolean own = ownFrame();
        final int contentX = own ? curX : curX + this.inset;
        final int contentY = own ? curY : curY + titleH + this.topInset;
        final int contentW = own ? curW : curW - 2 * this.inset;
        final int contentH = own ? curH : curH - titleH - this.topInset - this.inset;
        final boolean over = mouseX >= contentX && mouseX < contentX + contentW
                && mouseY >= contentY && mouseY < contentY + contentH;
        return over ? new int[] {contentX, contentY, contentW, contentH} : null;
    }

    /*
     * Three buttons at the right end, close outermost, on most desktops. Motif keeps its one way out, the menu
     * button, at the LEFT end with minimise and maximise alone at the right; the Quince System has only its close
     * box at the left, Quince OS 9 its close box there and the zoom and collapse boxes at the right, and Quince OS
     * X and after their three lights together at the left.
     */
    private int closeX() {
        return switch (controls) {
            case MENU_LEFT -> curX + 3;
            case CLOSE_LEFT -> curX + 7;
            case CLASSIC -> curX + 5;
            case LIGHTS -> curX + 2;
            case RIGHT, SPACED, WIDE, SNUG, CLOSE_RIGHT -> curX + curW - BTN - controls.margin();
        };
    }

    private int maxX() {
        return switch (controls) {
            case MENU_LEFT -> curX + curW - BTN - 3;
            case CLOSE_LEFT, CLASSIC -> curX + curW - 2 * BTN - 5;
            case LIGHTS -> curX + 2 + 2 * BTN;
            case RIGHT, SPACED, WIDE, SNUG, CLOSE_RIGHT -> closeX() - controls.step();
        };
    }

    private int minX() {
        return switch (controls) {
            case MENU_LEFT -> curX + curW - 2 * BTN - 5;
            case CLOSE_LEFT, CLASSIC -> curX + curW - BTN - 3;
            case LIGHTS -> curX + 2 + BTN;
            case RIGHT, SPACED, WIDE, SNUG, CLOSE_RIGHT -> closeX() - 2 * controls.step();
        };
    }

    /* Where the title may start, past the buttons at the left end, and where it must stop short of those at the right. */
    private int titleFloor() {
        return switch (controls) {
            case RIGHT, SPACED, WIDE, SNUG, CLOSE_RIGHT -> curX + 4;
            case MENU_LEFT, CLOSE_LEFT, CLASSIC -> closeX() + BTN + 5;
            case LIGHTS -> maxX() + BTN + 5;
        };
    }

    private int titleCeiling() {
        return switch (controls) {
            case RIGHT, MENU_LEFT, CLASSIC, SPACED, WIDE, SNUG, CLOSE_RIGHT -> minX() - 4;
            case CLOSE_LEFT, LIGHTS -> curX + curW - 4;
        };
    }

    /* The same for the window as it is: a dialog has its close button alone, so its title goes on up to that. */
    private int titleEnd() {
        if (!dialog()) {
            return titleCeiling();
        }
        return controls.atRight() ? closeX() - 4 : curX + curW - 4;
    }

    /* How much taller it stands than its program asked, for a bar taller than most desktops'. */
    private int taller() {
        return ownFrame() ? 0 : titleH - TITLE_H;
    }

    /* How far under the window's top its buttons are: near it, or in the middle of a taller bar. */
    private int buttonsY() {
        return controls.inTheMiddle() || raised ? (titleH - BTN) / 2 : 2;
    }

    public boolean closeBoxHit(final double mx, final double my) {
        return ownFrame() ? ownControlAt(mx, my) == BUTTON_CLOSE : inBtn(mx, my, closeX());
    }

    public boolean maximizeBoxHit(final double mx, final double my) {
        return ownFrame() ? app.ownFrameFills() && ownControlAt(mx, my) == BUTTON_MAXIMIZE
                : canFill() && inBtn(mx, my, maxX());
    }

    public boolean minimizeBoxHit(final double mx, final double my) {
        return ownFrame() ? ownControlAt(mx, my) == BUTTON_MINIMIZE : canPutAway() && inBtn(mx, my, minX());
    }

    /** Whether it may fill the screen, or half of it: a dialog never does, nor what its system gives no such button. */
    boolean canFill() {
        return !dialog() && (ownFrame() ? app.ownFrameFills() : controls.both());
    }

    /** Whether it may be put away, as {@link #canFill}. */
    boolean canPutAway() {
        return !dialog() && (ownFrame() || controls.both());
    }

    /** The middle of a title-bar button, in desktop pixels, by the numbers {@link #buttonAt} answers with. */
    public int[] buttonCentre(final int button) {
        if (ownFrame()) {
            return ownControlCentre(button);
        }
        final int bx = button == BUTTON_MINIMIZE ? minX() : button == BUTTON_MAXIMIZE ? maxX() : closeX();
        return new int[] {bx + BTN / 2, curY + buttonsY() + BTN / 2};
    }

    /** Which title-bar button is under the point, or {@link #BUTTON_NONE}. */
    public int buttonAt(final double mx, final double my) {
        if (closeBoxHit(mx, my)) {
            return BUTTON_CLOSE;
        }
        if (maximizeBoxHit(mx, my)) {
            return BUTTON_MAXIMIZE;
        }
        if (minimizeBoxHit(mx, my)) {
            return BUTTON_MINIMIZE;
        }
        return BUTTON_NONE;
    }

    /**
     * What the window is called on that desktop, on its title bar and everywhere the panel lists it. A program
     * that gives only its own generic name goes by the name this desktop gives it: Dolphin on Plasma, the File
     * Manager on CDE. A title of the program's own making, such as a dialog's or a document's, is kept as it is.
     */
    public String titleOn(@Nullable final DesktopEnvironmentDef desktop) {
        final ProgramSpec program = WindowKeys.program(appKey);
        final String own = app.title();
        /*
         * A generic title is the program's own name, in English or in the player's language, depending on whether
         * the program says it through its name or through a sentence of its own that reads the same.
         */
        final boolean generic = program != null && !dialog()
                && (own.equals(program.displayName()) || own.equals(GameText.resolve(program.name())));
        return desktop != null && generic ? GameText.resolve(desktop.launcherLabel(program)) : own;
    }

    public int workspaces() {
        return workspaces;
    }

    public void setWorkspaces(final int set) {
        this.workspaces = WorkspaceSet.normalised(set);
    }

    /** Whether the window shows while that workspace is up. */
    public boolean on(final int shown) {
        return WorkspaceSet.holds(workspaces, shown);
    }

    /** Marks which title-bar button is held down (1/2/3); it is drawn pushed-in until released (0 clears). */
    public void setPressedButton(final int b) {
        this.pressedBtn = b;
    }

    public int pressedButton() {
        return pressedBtn;
    }

    private boolean inBtn(final double mx, final double my, final int bx) {
        final int by = curY + buttonsY();
        return mx >= bx && mx <= bx + BTN && my >= by && my <= by + BTN;
    }

    public boolean titleBarHit(final double mx, final double my) {
        if (ownFrame()) {
            return inside(mx, my) && ownControlAt(mx, my) == BUTTON_NONE
                    && app.frameDragAt((int) Math.floor(mx) - curX, (int) Math.floor(my) - curY);
        }
        return mx >= curX && mx <= curX + curW && my >= curY && my <= curY + titleH
                && !closeBoxHit(mx, my) && !maximizeBoxHit(mx, my) && !minimizeBoxHit(mx, my);
    }

    public boolean bodyHit(final double mx, final double my) {
        if (ownFrame()) {
            return inside(mx, my) && !titleBarHit(mx, my) && ownControlAt(mx, my) == BUTTON_NONE;
        }
        return mx >= curX && mx <= curX + curW && my >= curY + titleH && my <= curY + curH;
    }

    /*
     * A window its program draws: the program is handed all of it, clipped to it, and is told first whether it is in
     * front and which of its buttons is held.
     */
    private void renderOwnFrame(final GuiGraphics g, final Font font, final OsSkin skin, final int mouseX,
                                final int mouseY, final float partialTick) {
        app.frameState(focused, pressedBtn);
        final Matrix4f mat = g.pose().last().pose();
        final WindowGeometry.Rect clip = WindowGeometry.scissor(mat.m30(), mat.m31(), mat.m00(), mat.m11(),
                curX, curY, curX + curW, curY + curH);
        g.enableScissor(clip.x(), clip.y(), clip.x() + clip.w(), clip.y() + clip.h());
        app.applySkin(skin);
        ButtonPointer.during(mouseX, mouseY,
                () -> app.renderContent(g, font, curX, curY, curW, curH, mouseX, mouseY, partialTick));
        g.disableScissor();
    }

    private boolean inside(final double mx, final double my) {
        return mx >= curX && mx < curX + curW && my >= curY && my < curY + curH;
    }

    private int ownControlAt(final double mx, final double my) {
        return inside(mx, my) ? app.frameControlAt((int) Math.floor(mx) - curX, (int) Math.floor(my) - curY)
                : BUTTON_NONE;
    }

    /* The middle of one of a program's own buttons, found by asking it where they are. */
    private int[] ownControlCentre(final int button) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int y = 0; y < curH; y++) {
            for (int x = 0; x < curW; x++) {
                if (app.frameControlAt(x, y) == button) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        return minX > maxX ? new int[] {curX, curY} : new int[] {curX + (minX + maxX) / 2, curY + (minY + maxY) / 2};
    }

    /** An unfocused window's title ink. */
    private record Colours(int unfocusedTitle) {
    }
}
