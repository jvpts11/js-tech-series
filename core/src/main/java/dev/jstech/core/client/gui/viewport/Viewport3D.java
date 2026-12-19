/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.core.api.client.GpuSurface;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.model.kit.SceneRenderer;
import dev.jstech.core.gui.viewport.CellHit;
import dev.jstech.core.gui.viewport.CellPicker;
import dev.jstech.core.gui.viewport.LayerView;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.gui.viewport.ViewState;
import dev.jstech.core.text.GameText;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3f;

/**
 * A 3D view any program puts in its window: the {@link ViewportScene} it fills, seen through an {@link Orbit3D} camera
 * in a {@link ViewportLook}, the layers shown as a {@link LayerView} says. Dragging turns it, the second or middle
 * button pans it, the wheel brings it closer and a double click puts it back; a tool the program gives takes the
 * presses it wants instead, told the cell under the pointer and the face it was met on.
 *
 * <p>It draws into a surface of its own on the graphics card, again only when something it shows has changed, and
 * lays the picture in its place; so it draws the same in a window on the screen and on a monitor in the world, and a
 * still view costs nothing frame to frame. Its camera and layers are kept as a {@link ViewState}, a line of text a
 * window's state or a program's file holds.
 */
@ApiStatus.Experimental
public final class Viewport3D extends UiComponent {

    private final ViewportScene scene;
    private final Orbit3D camera;
    private final ViewportPainter painter = new ViewportPainter();
    private ViewportLook look = ViewportLook.standard();
    private LayerView layers = LayerView.ALL;
    private @Nullable IViewportTool tool;
    private IntSupplier floorLevel = () -> 0;
    private boolean showsHover = true;
    private @Nullable GpuSurface surface;
    private @Nullable Object drawnFor;
    private @Nullable CellHit hover;
    private boolean turning;
    private boolean panning;
    private boolean toolHolds;
    private int heldButton;
    private double lastX;
    private double lastY;
    private double pressX;
    private double pressY;
    private long lastClick;

    /**
     * The camera a drafting program starts from: in front of its point and to the east, so the front and the east
     * side show, a third of the way up, through a 50 degree lens.
     */
    public static final Orbit3D.State DRAFTING = new Orbit3D.State(0.0, 0.0, 0.0, 35.0, 30.0, 21.0, 50.0);
    /* How quickly two clicks make a double click, in milliseconds. */
    private static final long DOUBLE_CLICK_MS = 300L;
    /* How far a press may wander, in pixels, and still be a click rather than a drag. */
    private static final double STILL_CLICK = 3.0;
    /* The helpers' sizes, in the window's pixels. */
    private static final int CUBE_W = 44;
    private static final int CUBE_H = 18;
    private static final int AXIS_LONG = 16;
    private static final int TICK = 10;
    private static final int INSET = 6;

    /** A view of {@code scene} from {@code start}, which a double click goes back to. */
    public Viewport3D(final ViewportScene scene, final Orbit3D.State start) {
        this.scene = Objects.requireNonNull(scene, "scene");
        this.camera = Orbit3D.of(start);
    }

    /** What it shows. */
    public ViewportScene scene() {
        return this.scene;
    }

    /** Its camera, for a program's own buttons (a named view, fit, a lens). */
    public Orbit3D camera() {
        return this.camera;
    }

    /** Draws in another look. */
    public Viewport3D look(final ViewportLook other) {
        this.look = Objects.requireNonNull(other, "look");
        return this;
    }

    public ViewportLook look() {
        return this.look;
    }

    /** Shows the layers as {@code other} says. */
    public Viewport3D layers(final LayerView other) {
        this.layers = Objects.requireNonNull(other, "layers");
        return this;
    }

    public LayerView layers() {
        return this.layers;
    }

    /** Gives presses to {@code taker} first, or to nobody; a press it leaves turns the view. */
    public Viewport3D tool(@Nullable final IViewportTool taker) {
        this.tool = taker;
        return this;
    }

    /** The height of the floor a click on empty space lands on: where a block drawn there stands. */
    public Viewport3D floorLevel(final IntSupplier level) {
        this.floorLevel = Objects.requireNonNull(level, "level");
        return this;
    }

    /** Whether the cell under the pointer is outlined. */
    public Viewport3D showsHover(final boolean shows) {
        this.showsHover = shows;
        return this;
    }

    /** Looks at the whole scene from as near as shows it all, keeping the turn and tilt. */
    public void fit() {
        final CellPicker.CellBox box = this.scene.bounds();
        final ViewportScene.Floor floor = this.scene.floor();
        final double minX = floor == null ? box.minX() : Math.min(box.minX(), floor.minX());
        final double minZ = floor == null ? box.minZ() : Math.min(box.minZ(), floor.minZ());
        final double maxX = floor == null ? box.maxX() + 1 : Math.max(box.maxX(), floor.maxX()) + 1;
        final double maxZ = floor == null ? box.maxZ() + 1 : Math.max(box.maxZ(), floor.maxZ()) + 1;
        this.camera.fit(minX, box.minY(), minZ, maxX, box.maxY() + 1, maxZ, Math.max(1, width())
                / (double) Math.max(1, height()));
    }

    /** How the view stands now, to keep. */
    public ViewState state() {
        return new ViewState(this.camera.state(), this.layers);
    }

    /** Stands as {@code state} says. */
    public void restore(final ViewState state) {
        this.camera.restore(state.camera());
        this.layers = state.layers();
    }

    /** The cell under the window's point {@code (mx, my)}, or the floor there; nothing outside the view. */
    public Optional<CellHit> pickAt(final double mx, final double my) {
        if (!contains(mx, my)) {
            return Optional.empty();
        }
        final CellPicker.CellBox box = this.scene.bounds();
        final CellPicker.CellBox around = new CellPicker.CellBox(box.minX() - 1, box.minY() - 1, box.minZ() - 1,
                box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1);
        return CellPicker.pickOrFloor(this.camera.ray(mx - x(), my - y(), width(), height()), this::pickable, around,
                this.floorLevel.getAsInt());
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        final int x = x();
        final int y = y();
        final int w = width();
        final int h = height();
        if (w <= 0 || h <= 0) {
            return;
        }
        if ((this.look.groundTop() >>> 24) != 0) {
            g.fillGradient(x, y, x + w, y + h, this.look.groundTop(), this.look.groundFoot());
        }
        this.hover = this.showsHover && !this.turning && !this.panning && contains(ctx.mouseX(), ctx.mouseY())
                ? this.pickAt(ctx.mouseX(), ctx.mouseY()).orElse(null) : null;
        if (this.tool != null) {
            this.tool.hovered(Optional.ofNullable(this.hover));
        }
        this.picture(g, w, h);
        Draw.pushScissor(g, x, y, x + w, y + h);
        try {
            this.labels(g, ctx.font(), w, h);
            if (this.look.ticks()) {
                this.ticks(g, x, y, w, h);
            }
            if (this.look.axes()) {
                this.axes(g, ctx.font(), x + INSET + 4, y + h - INSET - 4);
            }
            if (this.look.viewCube()) {
                this.cube(g, ctx.font(), x + w - INSET - CUBE_W, y + INSET);
            }
        } finally {
            Draw.popScissor(g);
        }
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (!contains(mx, my)) {
            return false;
        }
        this.lastX = mx;
        this.lastY = my;
        this.pressX = mx;
        this.pressY = my;
        this.heldButton = button;
        if (this.look.viewCube() && button == 0 && this.onCube(mx, my)) {
            this.camera.preset(this.camera.nearestSide() == Orbit3D.Preset.FRONT ? Orbit3D.Preset.ISOMETRIC
                    : Orbit3D.Preset.FRONT);
            return true;
        }
        final Optional<CellHit> hit = this.pickAt(mx, my);
        if (this.tool != null && this.tool.pressed(hit, button)) {
            this.toolHolds = true;
            return true;
        }
        if (button == 0) {
            final long now = Util.getMillis();
            if (now - this.lastClick < DOUBLE_CLICK_MS) {
                this.camera.reset();
                this.lastClick = 0L;
                return true;
            }
            this.lastClick = now;
            this.turning = true;
        } else {
            this.panning = true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        if (this.toolHolds && this.tool != null) {
            this.tool.dragged(this.pickAt(mx, my), this.heldButton);
            return true;
        }
        if (!this.turning && !this.panning) {
            return false;
        }
        final double dx = mx - this.lastX;
        final double dy = my - this.lastY;
        if (this.turning) {
            this.camera.orbit(dx, dy);
        } else {
            this.camera.pan(dx, dy, height());
        }
        this.lastX = mx;
        this.lastY = my;
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        if (this.toolHolds && this.tool != null) {
            this.tool.released(this.pickAt(mx, my), this.heldButton);
        } else if ((this.turning || this.panning) && this.tool != null
                && Math.abs(mx - this.pressX) + Math.abs(my - this.pressY) < STILL_CLICK) {
            // Let go where it was pressed: a click for the tool, not a turn of the view.
            this.tool.clicked(this.pickAt(mx, my), this.heldButton);
        }
        final boolean held = this.toolHolds || this.turning || this.panning;
        this.toolHolds = false;
        this.turning = false;
        this.panning = false;
        return held;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (!contains(mx, my)) {
            return false;
        }
        this.camera.zoom(delta);
        return true;
    }

    @Override
    public void dispose() {
        this.painter.close();
        if (this.surface != null) {
            this.surface.close();
            this.surface = null;
        }
        this.drawnFor = null;
    }

    /* Draws the scene into its surface when what it shows changed, then lays the surface in place. */
    private void picture(final GuiGraphics g, final int w, final int h) {
        final double scale = Minecraft.getInstance().getWindow().getGuiScale();
        final int pixelsWide = Math.max(1, (int) Math.round(w * scale));
        final int pixelsTall = Math.max(1, (int) Math.round(h * scale));
        if (this.surface == null || this.surface.width() != pixelsWide || this.surface.height() != pixelsTall) {
            if (this.surface != null) {
                this.surface.close();
            }
            this.surface = new GpuSurface(pixelsWide, pixelsTall);
            this.drawnFor = null;
        }
        final Object now = new Drawn(this.scene.revision(), this.camera.state(), this.layers, this.look, this.hover,
                pixelsWide, pixelsTall);
        if (!now.equals(this.drawnFor) || !this.scene.pulses().isEmpty()) {
            // What the screen has drawn so far goes onto it before the view's own target is drawn into.
            g.flush();
            this.painter.set(this.scene, this.look, this.layers, this.hover, Util.getMillis() / 1000.0);
            SceneRenderer.draw(this.surface, this.camera.projection(pixelsWide / (double) pixelsTall),
                    this.camera.view(), this.camera.straightOn(), this.painter);
            this.drawnFor = now;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        this.surface.blit(g, x(), y(), w, h);
        RenderSystem.disableBlend();
    }

    /* Each label at the point the scene shows it, on a dark strip so it reads over anything. */
    private void labels(final GuiGraphics g, final Font font, final int w, final int h) {
        for (final ViewportScene.Label label : this.scene.labels()) {
            final Vector3f at = this.camera.project(label.x(), label.y(), label.z(), w, h);
            if (at.z < -1.0F || at.z > 1.0F) {
                continue;
            }
            final int tw = font.width(label.text());
            final int lx = x() + Math.round(at.x) - tw / 2;
            final int ly = y() + Math.round(at.y) - 4;
            g.fill(lx - 2, ly - 1, lx + tw + 2, ly + 9, ViewportShapes.withAlpha(this.look.groundFoot(), 0xB0));
            Draw.text(g, font, label.text(), lx, ly, label.colour(), this.look.groundFoot());
        }
    }

    /* The four corners framed by short ticks, as a volume's glass is. */
    private void ticks(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final int ink = this.look.picked();
        final int left = x + INSET;
        final int top = y + INSET;
        final int right = x + w - INSET;
        final int foot = y + h - INSET;
        g.fill(left, top, left + TICK, top + 1, ink);
        g.fill(left, top, left + 1, top + TICK, ink);
        g.fill(right - TICK, top, right, top + 1, ink);
        g.fill(right - 1, top, right, top + TICK, ink);
        g.fill(left, foot - 1, left + TICK, foot, ink);
        g.fill(left, foot - TICK, left + 1, foot, ink);
        g.fill(right - TICK, foot - 1, right, foot, ink);
        g.fill(right - 1, foot - TICK, right, foot, ink);
    }

    /* The three axes from a corner, each turned as the camera turns, named at their ends. */
    private void axes(final GuiGraphics g, final Font font, final int ox, final int oy) {
        final ViewportPalette.Colours c = ViewportPalette.get();
        this.axis(g, font, ox, oy, 1, 0, 0, c.axisX(), "X");
        this.axis(g, font, ox, oy, 0, 1, 0, c.axisY(), "Y");
        this.axis(g, font, ox, oy, 0, 0, 1, c.axisZ(), "Z");
    }

    private void axis(final GuiGraphics g, final Font font, final int ox, final int oy, final float dx, final float dy,
                      final float dz, final int ink, final String name) {
        final Vector3f way = this.camera.view().transformDirection(new Vector3f(dx, dy, dz));
        final int ex = ox + Math.round(way.x * AXIS_LONG);
        final int ey = oy - Math.round(way.y * AXIS_LONG);
        final int steps = Math.max(Math.abs(ex - ox), Math.abs(ey - oy));
        for (int i = 0; i <= steps; i++) {
            final int px = steps == 0 ? ox : ox + (ex - ox) * i / steps;
            final int py = steps == 0 ? oy : oy + (ey - oy) * i / steps;
            g.fill(px, py, px + 1, py + 1, ink);
        }
        Draw.text(g, font, name, ex + (ex >= ox ? 2 : -font.width(name) - 1), ey - 4, ink);
    }

    /* The cube of named views: the side the camera stands nearest, and under it where it stands by the compass. */
    private void cube(final GuiGraphics g, final Font font, final int cx, final int cy) {
        final ViewportPalette.Colours c = ViewportPalette.get();
        final Orbit3D.Preset side = this.camera.nearestSide();
        g.fill(cx + 3, cy - 3, cx + CUBE_W + 3, cy + CUBE_H - 3, ViewportShapes.shaded(c.cubeFace(), 0.8F));
        g.fill(cx, cy, cx + CUBE_W, cy + CUBE_H, c.cubeFace());
        Draw.outline(g, cx, cy, CUBE_W, CUBE_H, c.cubeInk());
        final String name = GameText.resolve(ViewportTexts.sideOf(side));
        Draw.text(g, font, name, cx + (CUBE_W - font.width(name)) / 2, cy + (CUBE_H - 8) / 2, c.cubeInk(),
                c.cubeFace());
        final String compass = GameText.resolve(switch (side) {
            case RIGHT -> ViewportTexts.EAST;
            case BACK -> ViewportTexts.NORTH;
            case LEFT -> ViewportTexts.WEST;
            default -> ViewportTexts.SOUTH;
        });
        g.fill(cx + 2, cy + CUBE_H + 3, cx + CUBE_W - 2, cy + CUBE_H + 4, this.look.text());
        Draw.text(g, font, compass, cx + (CUBE_W - font.width(compass)) / 2, cy + CUBE_H + 7, this.look.text());
    }

    private boolean onCube(final double mx, final double my) {
        final int cx = right() - INSET - CUBE_W;
        final int cy = y() + INSET;
        return mx >= cx && mx < cx + CUBE_W && my >= cy && my < cy + CUBE_H;
    }

    /* Whether the pointer can land on a cell: one shown that holds a block, a place to clear left out. */
    private boolean pickable(final int cx, final int cy, final int cz) {
        final ViewportScene.Cell cell = this.scene.cell(cx, cy, cz);
        return cell != null && cell.look() != CellLook.MUST_BE_EMPTY
                && this.layers.show(cy) != LayerView.Show.HIDDEN;
    }

    /* What a picture was drawn for: drawn again when any of it changes. */
    private record Drawn(int revision, Orbit3D.State camera, LayerView layers, ViewportLook look,
                         @Nullable CellHit hover, int width, int height) {
    }
}
