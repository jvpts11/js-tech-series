/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A drawing open in Visual Paradox: the canvas it is on, which slides and grows, the shape that is picked and dragged,
 * what was done to it and can be undone, and the panel beside it. Each kind of drawing has its page, which knows what
 * its shapes are and what its tools do.
 */
abstract class ParadoxPage {

    private final ParadoxApp app;
    private Drawing drawing;
    private String path;
    private boolean dirty;
    private final Deque<String> undo = new ArrayDeque<>();
    private final Deque<String> redo = new ArrayDeque<>();
    /** The shape picked, by its number, or -1. */
    private int picked = -1;
    private double zoom = 1.0;
    private double acrossX;
    private double acrossY;
    /** Where the canvas is in the window, and how large. */
    private int[] board = {0, 0, 1, 1};
    private Drag drag = Drag.NOTHING;
    private double fromX;
    private double fromY;
    private String before = "";
    /* What line is being drawn, by its kind, and the shape it begins at once that is known. */
    private String linking = "";
    private int linkFrom = -1;
    private double linkBegins;
    private double linkEnds;
    private int sideScroll;
    static final int GRID = 2;
    private static final int MOST_UNDO = 60;
    private static final double LEAST_ZOOM = 0.4;
    private static final double MOST_ZOOM = 2.5;
    /* A row of the canvas' dots, and the rows with none between two of them. */
    private static final String DOTS = ("X" + ".".repeat(14)).repeat(120);

    private enum Drag {
        NOTHING,
        SHAPE,
        BOARD
    }

    /** One of the tools over the canvas; a null sign is a line between two groups of them. */
    record Tool(String id, @Nullable String[] sign, @Nullable TextKey name, boolean touches, boolean on,
                Runnable pressed) {

        static final Tool APART = new Tool("", null, null, false, false, () -> { });
    }

    ParadoxPage(final ParadoxApp app, final Drawing drawing, final String path) {
        this.app = app;
        this.drawing = drawing;
        this.path = path;
    }

    // what each kind tells

    /** The sign on its tab. */
    abstract String[] sign();

    /** Its own tools, after New, Save and Undo. */
    abstract List<Tool> tools();

    /** Draws its shapes, on the canvas' own ground. */
    abstract void shapes(ParadoxPen pen);

    /** Draws what stands beside the canvas. */
    abstract void side(ParadoxPen pen, UiContext ctx, int x, int y, int w, int h);

    /** What the foot of the window says of it. */
    abstract String says();

    /** Whether something of it wants a look. */
    abstract boolean troubled();

    /** What stands at the right of the foot, before how large it is drawn. */
    abstract String unit();

    /** What its Plan menu holds. */
    abstract List<ContextMenu.Item> planItems();

    /** What its Server menu holds. */
    abstract List<ContextMenu.Item> serverItems();

    /** Lays it out anew. */
    abstract void arranged();

    int sideWidth() {
        return 112;
    }

    /** Asked now and then while it is in front: to look again at what it goes by. */
    void looked() {
    }

    /** The drawing was changed. */
    void changed() {
    }

    /** What the right button offers on a shape. */
    List<ContextMenu.Item> itemsOf(final Shape shape) {
        return List.of();
    }

    /** A line was drawn from one shape to another. */
    void linked(final String kind, final Shape from, final Shape to) {
    }

    /** A picked shape was pressed twice. */
    void opened(final Shape shape) {
    }

    /** What it comes to, in lines, for a printer. */
    abstract String listed();

    /** Whether it draws its page whole, with no canvas of its own, as when it compares ways. */
    boolean whole(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        return false;
    }

    /** Shows itself as {@code part} says, for a picture: tried, at work, with what the network would answer. */
    void example(final String part) {
    }

    /** Draws over the canvas what neither moves nor grows with it, as what its colours mean. */
    void over(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
    }

    // the drawing

    final ParadoxApp app() {
        return this.app;
    }

    final Drawing drawing() {
        return this.drawing;
    }

    final String path() {
        return this.path;
    }

    /** Shows the drawing as somebody else at the machine has it now; what is undone here was of another. */
    final void follow(final Drawing theirs, final String at) {
        this.drawing = theirs;
        this.path = at;
        this.undo.clear();
        this.redo.clear();
        this.changed();
    }

    final void saved(final String where) {
        this.path = where;
        this.dirty = false;
    }

    final boolean dirty() {
        return this.dirty;
    }

    final String title() {
        final String name = this.drawing.title();
        return name.isBlank() ? PagePen.say(ParadoxTexts.UNTITLED) : name;
    }

    /** Does something to the drawing, which Undo takes back. */
    final void change(final Runnable does) {
        this.keep(this.drawing.write());
        does.run();
        this.dirty = true;
        this.changed();
    }

    private void keep(final String was) {
        this.undo.push(was);
        while (this.undo.size() > MOST_UNDO) {
            this.undo.removeLast();
        }
        this.redo.clear();
    }

    final void undo() {
        this.step(this.undo, this.redo);
    }

    final void redo() {
        this.step(this.redo, this.undo);
    }

    final boolean canUndo() {
        return !this.undo.isEmpty();
    }

    final boolean canRedo() {
        return !this.redo.isEmpty();
    }

    private void step(final Deque<String> from, final Deque<String> to) {
        final Drawing was = from.isEmpty() ? null : Drawing.read(from.pop());
        if (was != null) {
            to.push(this.drawing.write());
            this.drawing = was;
            this.dirty = true;
            if (this.picked() == null) {
                this.picked = -1;
            }
            this.changed();
        }
    }

    // what is picked

    @Nullable
    final Shape picked() {
        return this.drawing.shape(this.picked);
    }

    final void pick(@Nullable final Shape shape) {
        this.picked = shape == null ? -1 : shape.id();
        this.sideScroll = 0;
        this.app.fields().leave();
    }

    final boolean isPicked(final Shape shape) {
        return shape.id() == this.picked;
    }

    final void pickNext() {
        // What has no size, as where two cables meet, is not seen, and not picked either.
        final List<Shape> all = this.drawing.shapes().stream().filter(one -> one.w() > 0).toList();
        final Shape now = this.picked();
        if (!all.isEmpty()) {
            this.pick(all.get(now == null ? 0 : (all.indexOf(now) + 1) % all.size()));
        }
    }

    /** Takes the picked shape off. */
    final void delete() {
        final Shape gone = this.picked();
        if (gone != null) {
            this.change(() -> this.drawing.remove(gone));
            this.pick(null);
        }
    }

    /** Draws another like the picked one, a little below it. */
    final void duplicate() {
        final Shape like = this.picked();
        if (like != null) {
            this.change(() -> {
                final Shape made = this.drawing.add(like.type(), like.x() + 12, like.y() + 12);
                like.said().forEach(made::say);
                made.size(like.w(), like.h());
                this.pick(made);
            });
        }
    }

    /** Begins a line of that kind: the next two shapes pressed are its ends. */
    final void link(final String kind) {
        this.linking = kind;
        this.linkFrom = this.picked;
    }

    /** Begins a line between two places of two shapes, such as a table's columns: both ends are still to be pressed. */
    final void linkPlaces(final String kind) {
        this.linking = kind;
        this.linkFrom = -1;
    }

    /** How far down its first shape the line being drawn begins, where it was pressed. */
    final double linkBegins() {
        return this.linkBegins;
    }

    /** How far down its second shape it ends. */
    final double linkEnds() {
        return this.linkEnds;
    }

    final String linking() {
        return this.linking;
    }

    final int linkFrom() {
        return this.linkFrom;
    }

    /** Draws a new shape where there is room for it in what is seen, and picks it. */
    final Shape draw(final String type, final int w, final int h) {
        final int across = (int) (this.board[2] / this.zoom);
        final int[] at = this.drawing.free(w, h, across);
        final Shape made = this.drawing.add(type, at[0], at[1]);
        made.size(w, h);
        this.pick(made);
        return made;
    }

    final void addNote() {
        this.change(() -> this.draw("note", 92, 40).say("words", PagePen.say(ParadoxTexts.NEW_NOTE)));
        this.app.fields().enter("note.words");
    }

    // the canvas

    final double zoom() {
        return this.zoom;
    }

    final void zoom(final double now) {
        this.zoom = Math.max(LEAST_ZOOM, Math.min(MOST_ZOOM, now));
        this.slide(0, 0);
    }

    /** Has all of the drawing seen at once. */
    final void fit() {
        int right = 1;
        int foot = 1;
        for (final Shape shape : this.drawing.shapes()) {
            right = Math.max(right, shape.x() + shape.w());
            foot = Math.max(foot, shape.y() + shape.h());
        }
        this.acrossX = 0;
        this.acrossY = 0;
        this.zoom(Math.min(1.0, Math.min(this.board[2] / (right + 12.0), this.board[3] / (foot + 12.0))));
    }

    private void slide(final double x, final double y) {
        this.acrossX = Math.max(0, this.acrossX + x);
        this.acrossY = Math.max(0, this.acrossY + y);
    }

    /** Draws the canvas in that box, with the drawing on it. */
    final void canvas(final PagePen page, final int x, final int y, final int w, final int h) {
        this.board = new int[] {x, y, w, h};
        final ParadoxPen under = new ParadoxPen(page);
        page.fill(x, y, w, h, under.colours().canvas());
        Draw.pushScissor(page.graphics(), x, y, x + w, y + h);
        if (!this.whole(under, x, y, w, h)) {
            final double left = x - this.acrossX * this.zoom;
            final double top = y - this.acrossY * this.zoom;
            page.graphics().pose().pushPose();
            page.graphics().pose().translate(left, top, 0);
            page.graphics().pose().scale((float) this.zoom, (float) this.zoom, 1.0F);
            final ParadoxPen pen = new ParadoxPen(page.within(left, top, this.zoom));
            this.dots(pen, (int) (w / this.zoom), (int) (h / this.zoom));
            this.shapes(pen);
            page.graphics().pose().popPose();
            this.over(under, x, y, w, h);
        }
        Draw.popScissor(page.graphics());
    }

    private void dots(final ParadoxPen pen, final int w, final int h) {
        final int fromX = (int) this.acrossX / 10;
        final int fromY = (int) this.acrossY / 10;
        final String row = DOTS.substring(0, Math.min(DOTS.length(), (w / 10 + 2) * 15));
        final String[] rows = new String[(h / 10 + 2) * 15];
        for (int i = 0; i < rows.length; i++) {
            rows[i] = i % 15 == 0 ? row : "";
        }
        pen.glyph(rows, 5 + fromX * 10, 5 + fromY * 10, pen.colours().dot(), 10.0F / 15.0F);
    }

    /** Where a point of the window is on the drawing. */
    private double[] on(final double mx, final double my) {
        return new double[] {(mx - this.board[0]) / this.zoom + this.acrossX,
                (my - this.board[1]) / this.zoom + this.acrossY};
    }

    /** Where a shape's middle is in the window. */
    final int[] middleOf(final Shape shape) {
        return new int[] {(int) (this.board[0] + (shape.x() + shape.w() / 2.0 - this.acrossX) * this.zoom),
                (int) (this.board[1] + (shape.y() + shape.h() / 2.0 - this.acrossY) * this.zoom)};
    }

    /** The shape on top at a point of the drawing. */
    @Nullable
    Shape at(final double x, final double y) {
        final List<Shape> all = this.drawing.shapes();
        for (int i = all.size() - 1; i >= 0; i--) {
            final Shape one = all.get(i);
            if (x >= one.x() && x < one.x() + one.w() && y >= one.y() && y < one.y() + one.h()) {
                return one;
            }
        }
        return null;
    }

    private boolean inBoard(final double mx, final double my) {
        return mx >= this.board[0] && mx < this.board[0] + this.board[2] && my >= this.board[1]
                && my < this.board[1] + this.board[3];
    }

    // hands

    /** A press on the canvas; whether it was on it. */
    final boolean press(final double mx, final double my, final int button, final boolean twice) {
        if (!this.inBoard(mx, my)) {
            return false;
        }
        final double[] at = this.on(mx, my);
        final Shape under = this.at(at[0], at[1]);
        this.fromX = mx;
        this.fromY = my;
        if (!this.linking.isEmpty()) {
            this.linkTo(under, at[1]);
            return true;
        }
        if (under == null) {
            this.pick(null);
            this.drag = Drag.BOARD;
            return true;
        }
        this.pick(under);
        this.drawing.raise(under);
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            final List<ContextMenu.Item> items = new ArrayList<>(this.itemsOf(under));
            if (!items.isEmpty()) {
                items.add(ContextMenu.Item.separator());
            }
            items.add(ParadoxApp.item(ParadoxTexts.DUPLICATE, "Ctrl+D", true, this::duplicate));
            items.add(ParadoxApp.item(ParadoxTexts.DELETE, "Del", true, this::delete));
            this.app.drop(items, (int) mx, (int) my);
        } else if (twice) {
            this.opened(under);
        } else {
            this.drag = Drag.SHAPE;
            this.before = this.drawing.write();
        }
        return true;
    }

    private void linkTo(@Nullable final Shape under, final double y) {
        final Shape from = this.drawing.shape(this.linkFrom);
        if (under == null) {
            this.linking = "";
        } else if (from == null) {
            this.linkFrom = under.id();
            this.linkBegins = y - under.y();
        } else {
            this.linkEnds = y - under.y();
            final String kind = this.linking;
            this.linking = "";
            this.linkFrom = -1;
            if (from != under) {
                this.linked(kind, from, under);
            }
        }
    }

    final void drag(final double mx, final double my) {
        final double x = (mx - this.fromX) / this.zoom;
        final double y = (my - this.fromY) / this.zoom;
        if (this.drag == Drag.BOARD) {
            this.slide(-x, -y);
            this.fromX = mx;
            this.fromY = my;
        } else if (this.drag == Drag.SHAPE && this.picked() != null) {
            final int stepX = (int) (x / GRID) * GRID;
            final int stepY = (int) (y / GRID) * GRID;
            if (stepX != 0 || stepY != 0) {
                this.moved(this.picked(), stepX, stepY);
                this.fromX += stepX * this.zoom;
                this.fromY += stepY * this.zoom;
            }
        }
    }

    /** A shape is dragged that far. */
    void moved(final Shape shape, final int x, final int y) {
        shape.move(shape.x() + x, shape.y() + y);
    }

    final void release() {
        if (this.drag == Drag.SHAPE && !this.before.isEmpty() && !this.before.equals(this.drawing.write())) {
            final Drawing was = Drawing.read(this.before);
            final Shape one = this.picked();
            final Shape then = was == null || one == null ? null : was.shape(one.id());
            // Only brought to the front is not moved, and nothing to undo.
            if (then != null && (then.x() != one.x() || then.y() != one.y())) {
                this.keep(this.before);
                this.dirty = true;
            }
        }
        this.drag = Drag.NOTHING;
        this.before = "";
    }

    final void scrolled(final double mx, final double my, final double delta, final boolean ctrl,
                        final boolean shift) {
        if (!this.inBoard(mx, my)) {
            this.sideScroll = Math.max(0, this.sideScroll - (int) (delta * 12));
        } else if (ctrl) {
            final double[] was = this.on(mx, my);
            this.zoom(this.zoom * (delta > 0 ? 1.1 : 1 / 1.1));
            final double[] now = this.on(mx, my);
            this.slide(was[0] - now[0], was[1] - now[1]);
        } else {
            this.slide(shift ? -delta * 20 : 0, shift ? 0 : -delta * 20);
        }
    }

    /** How far the panel is scrolled, held to {@code whole} of what it shows in {@code room}. */
    final int sideScroll(final int whole, final int room) {
        this.sideScroll = Math.max(0, Math.min(this.sideScroll, whole - room));
        return this.sideScroll;
    }

    /** Brings the panel to where its bar was dragged. */
    final void sideScrollTo(final int at) {
        this.sideScroll = Math.max(0, at);
    }

    // what every panel may have

    /** The panel of a picked note: its words. */
    final void noteSide(final ParadoxPen pen, final UiContext ctx, final Shape note, final int x, final int y,
                        final int w) {
        pen.bold(PagePen.say(ParadoxTexts.THIS_NOTE), x, y + 6, pen.page().ink(), ShellPen.WORDS);
        pen.section(x, y + 22, w, PagePen.say(ParadoxTexts.WORDS), null);
        this.app.field(pen, ctx, "note.words", note.says("words"), x, y + 30, w, words ->
                this.change(() -> note.say("words", words)));
        this.size(pen, note, x, y + 48, w);
    }

    /* How large a note or an area is drawn: four pushes at its edges. */
    private void size(final ParadoxPen pen, final Shape shape, final int x, final int y, final int w) {
        final int each = (w - 9) / 4;
        final int[][] steps = {{-10, 0}, {10, 0}, {0, -10}, {0, 10}};
        final String[] signs = {"<", ">", "^", "v"};
        for (int i = 0; i < steps.length; i++) {
            final int[] step = steps[i];
            pen.page().button("size." + i, x + i * (each + 3), y, each, signs[i], false, () ->
                    this.change(() -> shape.size(Math.max(40, shape.w() + step[0]), Math.max(18,
                            shape.h() + step[1]))));
        }
    }

    /** The drawing's name on the canvas, over what is under it. */
    final void heading(final ParadoxPen pen) {
        pen.bold(this.title(), 8, 7, pen.colours().ink(), ShellPen.WORDS);
        if (!this.drawing.about().isEmpty()) {
            pen.text(this.drawing.about(), 8, 19, pen.colours().dim(), ShellPen.SMALL);
        }
    }

    /** Has the drawing be another one, which Undo takes back. */
    final void become(final Drawing now) {
        this.keep(this.drawing.write());
        this.drawing = now;
        this.dirty = true;
        this.changed();
    }

    /** What else it can be handed on as, besides a picture, a file, a code and a list. */
    List<ContextMenu.Item> exports() {
        return List.of();
    }

    /** Where the canvas is in the window: its corner and its size. */
    final int[] board() {
        return this.board.clone();
    }
}
