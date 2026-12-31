/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.FirmwareLayout;
import dev.jstech.core.client.gui.component.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The glass a firmware setup is painted on, in its own coordinates from its top left corner, and the places on it that
 * answer a click: a face draws a button and says there what pressing it does, so what is seen and what is pressed are
 * never two lists to keep alike. The places are the last frame's.
 */
public final class SetupCanvas {

    private final List<Spot> spots = new ArrayList<>();
    private GuiGraphics g;
    private Font font;
    private double mouseX;
    private double mouseY;
    /* How large a point of the face's own is on the glass. */
    private float scale = 1.0f;
    /* Where installing a system is on the glass, which whoever drives the screen from outside presses. */
    private int @Nullable [] install;

    /** The size a line under another is written at, against the font's own. */
    static final float SMALL = 0.75f;
    /** How tall a line of the font is. */
    static final int LINE = 8;
    private static final String CUT = "..";
    /* A footer's line when it takes two. */
    private static final int FOOTER_LINE = 9;
    /* How many pieces an arc is made of. */
    private static final int ARC_PIECES = 40;
    /* How much of a turn a gauge leaves open at its foot, on each side of straight down, in radians. */
    private static final double OPEN = 0.22 * Math.PI;

    /**
     * Paints a frame on the glass whose top left corner is at ({@code left}, {@code top}), cutting there whatever runs
     * past its edges: a firmware that draws on the slant would be on the bezel otherwise.
     *
     * @param pointerX where the pointer is on the screen, across and down
     * @param size     how large a point of the face's own is on the glass ({@link ISetupFace#scale})
     * @param painted  draws the face on this canvas
     */
    public void frame(final GuiGraphics graphics, final Font with, final int left, final int top,
                      final double pointerX, final double pointerY, final float size, final Runnable painted) {
        this.g = graphics;
        this.font = with;
        this.scale = size;
        this.mouseX = (pointerX - left) / size;
        this.mouseY = (pointerY - top) / size;
        this.spots.clear();
        this.install = null;
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        Draw.pushScissor(graphics, 0, 0, MonitorGlass.WIDTH, MonitorGlass.HEIGHT);
        graphics.pose().scale(size, size, 1.0f);
        try {
            painted.run();
        } finally {
            Draw.popScissor(graphics);
            graphics.pose().popPose();
        }
    }

    /** Where to press on the glass to install a system; null when the page offers no such place. */
    public int @Nullable [] installSpot() {
        return this.install == null ? null
                : new int[] {Math.round(this.install[0] * this.scale), Math.round(this.install[1] * this.scale)};
    }

    /** Presses whatever was drawn last at that point of the glass; whether anything there answers. */
    public boolean press(final double onGlassX, final double onGlassY) {
        final double x = onGlassX / this.scale;
        final double y = onGlassY / this.scale;
        for (int i = this.spots.size() - 1; i >= 0; i--) {
            final Spot spot = this.spots.get(i);
            if (spot.holds(x, y)) {
                spot.pressed().run();
                return true;
            }
        }
        return false;
    }

    /** What is drawn at that point of the glass that stands for a boot device, by its row; -1 for none. */
    public int deviceAt(final double onGlassX, final double onGlassY) {
        final double x = onGlassX / this.scale;
        final double y = onGlassY / this.scale;
        for (int i = this.spots.size() - 1; i >= 0; i--) {
            if (this.spots.get(i).device() >= 0 && this.spots.get(i).holds(x, y)) {
                return this.spots.get(i).device();
            }
        }
        return -1;
    }

    /** Says that pressing the middle of the rectangle installs a system. */
    void installs(final int x, final int y, final int w, final int h) {
        this.install = new int[] {x + w / 2, y + h / 2};
    }

    /** Makes the rectangle answer a click. */
    void answers(final int x, final int y, final int w, final int h, final Runnable pressed) {
        this.spots.add(new Spot(x, y, w, h, -1, pressed));
    }

    /** Makes the rectangle answer a click as boot device {@code row}, which can also be dragged. */
    void device(final int x, final int y, final int w, final int h, final int row, final Runnable pressed) {
        this.spots.add(new Spot(x, y, w, h, row, pressed));
    }

    /** Whether the pointer is over the rectangle. */
    boolean over(final int x, final int y, final int w, final int h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    double pointerX() {
        return this.mouseX;
    }

    double pointerY() {
        return this.mouseY;
    }

    GuiGraphics graphics() {
        return this.g;
    }

    Font font() {
        return this.font;
    }

    void fill(final int x, final int y, final int w, final int h, final int color) {
        this.g.fill(x, y, x + w, y + h, color);
    }

    /** A filled box with a line round it. */
    void box(final int x, final int y, final int w, final int h, final int ground, final int edge) {
        fill(x, y, w, h, edge);
        fill(x + 1, y + 1, w - 2, h - 2, ground);
    }

    /** A box over a panel's whole place. */
    void box(final FirmwareLayout.Area at, final int ground, final int edge) {
        box(at.x(), at.y(), at.w(), at.h(), ground, edge);
    }

    /** Makes a panel's whole place answer a click. */
    void answers(final FirmwareLayout.Area at, final Runnable pressed) {
        answers(at.x(), at.y(), at.w(), at.h(), pressed);
    }

    /** A line round a box. */
    void line(final int x, final int y, final int w, final int h, final int edge) {
        Draw.outline(this.g, x, y, w, h, edge);
    }

    /** A box whose colour runs from its top to its foot. */
    void down(final int x, final int y, final int w, final int h, final int top, final int foot) {
        this.g.fillGradient(x, y, x + w, y + h, top, foot);
    }

    /** A box whose colour runs from its left to its right. */
    void across(final int x, final int y, final int w, final int h, final int left, final int right) {
        if (w <= 0) {
            return;
        }
        quad(x, y, left, x, y + h, left, x + w, y + h, right, x + w, y, right);
        this.g.flush();
    }

    /** A bar cut on the slant, its top further right than its foot, as the gamers' boards draw everything. */
    void slant(final int x, final int y, final int w, final int h, final int color) {
        final float lean = h * 0.5f;
        quad(x + lean, y, color, x, y + h, color, x + w, y + h, color, x + w + lean, y, color);
        this.g.flush();
    }

    /** Text, and how wide it came out. */
    int text(final String text, final int x, final int y, final int color) {
        Draw.text(this.g, this.font, text, x, y, color);
        return this.font.width(text);
    }

    /** Text cut to {@code room}. */
    int text(final String text, final int x, final int y, final int room, final int color) {
        return text(cut(text, room), x, y, color);
    }

    /** Text that ends at {@code right}, cut to {@code room}. */
    void textRight(final String text, final int right, final int y, final int room, final int color) {
        final String shown = cut(text, room);
        text(shown, right - this.font.width(shown), y, color);
    }

    /** Text about {@code middle}, cut to {@code room}. */
    void textMid(final String text, final int middle, final int y, final int room, final int color) {
        final String shown = cut(text, room);
        text(shown, middle - this.font.width(shown) / 2, y, color);
    }

    /** Text at another size. */
    void sized(final String text, final int x, final int y, final int color, final float size) {
        Draw.textScaled(this.g, this.font, text, x, y, color, size);
    }

    /** A small line, cut to {@code room}. */
    void small(final String text, final int x, final int y, final int room, final int color) {
        sized(cut(text, (int) (room / SMALL)), x, y, color, SMALL);
    }

    void smallRight(final String text, final int right, final int y, final int room, final int color) {
        final String shown = cut(text, (int) (room / SMALL));
        sized(shown, right - smallWidth(shown), y, color, SMALL);
    }

    void smallMid(final String text, final int middle, final int y, final int room, final int color) {
        final String shown = cut(text, (int) (room / SMALL));
        sized(shown, middle - smallWidth(shown) / 2, y, color, SMALL);
    }

    int width(final String text) {
        return this.font.width(text);
    }

    int smallWidth(final String text) {
        return Math.round(this.font.width(text) * SMALL);
    }

    /** {@code text}, or as much of its start as {@code room} takes with two dots after it. */
    String cut(final String text, final int room) {
        if (this.font.width(text) <= room) {
            return text;
        }
        return this.font.plainSubstrByWidth(text, Math.max(0, room - this.font.width(CUT))).stripTrailing() + CUT;
    }

    /**
     * What a footer has to say, on its one line at {@code y} or, when that is too short for it, on two about it: a
     * refusal is read whole.
     */
    void footer(final String text, final int x, final int y, final int room, final int color) {
        if (this.font.width(text) <= room) {
            text(text, x, y, color);
        } else {
            wrapped(text, x, y - FOOTER_LINE / 2, room, 2, FOOTER_LINE, color, 1);
        }
    }

    /** A text laid over as many lines as it takes, at most {@code most}; where the line after it goes. */
    int wrapped(final String text, final int x, final int y, final int room, final int most, final int step,
                final int color, final float size) {
        final int fits = (int) (room / size);
        final StringBuilder line = new StringBuilder();
        int at = y;
        int lines = 0;
        for (final String word : text.split(" ")) {
            final String tried = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(tried) > fits && !line.isEmpty()) {
                if (++lines == most) {
                    sized(cut(line + CUT, fits), x, at, color, size);
                    return at + step;
                }
                sized(line.toString(), x, at, color, size);
                at += step;
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(tried);
            }
        }
        if (!line.isEmpty()) {
            sized(cut(line.toString(), fits), x, at, color, size);
            at += step;
        }
        return at;
    }

    /**
     * A gauge's arc about a point, open at its foot, lit up to {@code part} of it.
     *
     * @param thick how thick the arc is
     * @param from  what it is lit in at its start, and {@code to} at its end
     * @param off   what the rest of it is drawn in
     */
    void dial(final float middleX, final float middleY, final float radius, final float thick, final double part,
              final int from, final int to, final int off) {
        for (int i = 0; i < ARC_PIECES; i++) {
            final double at = i / (double) ARC_PIECES;
            final double next = (i + 1) / (double) ARC_PIECES;
            final int ink = at < part ? FastColor.ARGB32.lerp((float) at, from, to) : off;
            piece(middleX, middleY, radius, thick, turn(at), turn(next), ink);
        }
        this.g.flush();
    }

    /** A whole ring about a point. */
    void ring(final float middleX, final float middleY, final float radius, final float thick, final int color) {
        for (int i = 0; i < ARC_PIECES; i++) {
            piece(middleX, middleY, radius, thick, Math.TAU * i / ARC_PIECES, Math.TAU * (i + 1) / ARC_PIECES, color);
        }
        this.g.flush();
    }

    /**
     * A line through {@code points}, evenly apart over the box, each from 0 at its foot to 1 at its top.
     *
     * @param under what the room under the line is washed with, or 0 for nothing
     */
    void curve(final int x, final int y, final int w, final int h, final double[] points, final int color,
               final int under) {
        final float step = w / (float) (points.length - 1);
        for (int i = 0; i + 1 < points.length; i++) {
            final float left = x + i * step;
            final float right = left + step;
            final float from = (float) (y + h - Math.clamp(points[i], 0, 1) * h);
            final float to = (float) (y + h - Math.clamp(points[i + 1], 0, 1) * h);
            if (under != 0) {
                quad(left, from, under, left, y + h, under, right, y + h, under, right, to, under);
            }
            quad(left, from, color, left, from + 1, color, right, to + 1, color, right, to, color);
        }
        this.g.flush();
    }

    /* Where along its turn a gauge's arc is, clockwise from its lower left, as an angle from the right going down. */
    private static double turn(final double part) {
        return Math.PI / 2 + OPEN + part * (Math.TAU - 2 * OPEN);
    }

    private void piece(final float middleX, final float middleY, final float radius, final float thick,
                       final double from, final double to, final int color) {
        final float inner = radius - thick;
        final float cosFrom = (float) Math.cos(from);
        final float sinFrom = (float) Math.sin(from);
        final float cosTo = (float) Math.cos(to);
        final float sinTo = (float) Math.sin(to);
        quad(middleX + cosFrom * inner, middleY + sinFrom * inner, color,
                middleX + cosTo * inner, middleY + sinTo * inner, color,
                middleX + cosTo * radius, middleY + sinTo * radius, color,
                middleX + cosFrom * radius, middleY + sinFrom * radius, color);
    }

    /* Four corners, the way round the game fills a box: top left, foot left, foot right, top right. */
    private void quad(final float ax, final float ay, final int a, final float bx, final float by, final int b,
                      final float cx, final float cy, final int c, final float dx, final float dy, final int d) {
        final Matrix4f pose = this.g.pose().last().pose();
        final VertexConsumer out = this.g.bufferSource().getBuffer(RenderType.gui());
        out.addVertex(pose, ax, ay, 0).setColor(a);
        out.addVertex(pose, bx, by, 0).setColor(b);
        out.addVertex(pose, cx, cy, 0).setColor(c);
        out.addVertex(pose, dx, dy, 0).setColor(d);
    }

    /** A place that answers a click; {@code device} is the boot row it stands for, or -1. */
    private record Spot(int x, int y, int w, int h, int device, Runnable pressed) {

        boolean holds(final double px, final double py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }
}
