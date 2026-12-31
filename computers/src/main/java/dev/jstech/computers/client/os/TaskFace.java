/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * One edition's Task Manager: how its pages are laid out and drawn. The machine it is about, the process that is
 * picked and what a right button opens are the window's, the same for all of them.
 */
abstract class TaskFace {

    private final TaskMachine machine;
    private final TaskHits hits = new TaskHits();
    private final IWindow window;
    /* The table of each page that has one, which keeps its order, its widths and what is picked. */
    private final Map<Integer, TaskTable> tables = new HashMap<>();
    private OsSkin skin = OsSkin.fallback();
    private Font font;
    private int page;
    private int mouseX;
    private int mouseY;
    /** What was typed to look for a process, on those with a box for it, and whether letters go there now. */
    private final TypedText sought = new TypedText(MOST_TYPED);
    private boolean seeking;

    private static final int MOST_TYPED = 40;
    /** The size the lesser words are written at, against the desktop's own. */
    static final float SMALL = 0.85F;
    /** The size of the figures the later editions write large. */
    static final float LARGE = 1.33F;

    TaskFace(final TaskMachine machine, final IWindow window) {
        this.machine = machine;
        this.window = window;
    }

    /** What the window does for the page drawn in it. */
    interface IWindow {

        /** Ends the picked process, or asks first. */
        void end(int pid);

        /** Opens the menu of a process where the cursor is. */
        TaskTable.IMenu menu();

        /** Opens Run, as New Task does. */
        void newTask();

        /** Opens a program of the system's by its id's path. */
        void open(String program);

        /** Puts the window away. */
        void close();

        /** Opens a menu of its own where the cursor is. */
        void unfold(List<ContextMenu.Item> items, int mx, int my);
    }

    abstract List<TextKey> pages();

    /** Draws the page in front in that room. */
    abstract void draw(GuiGraphics g, int x, int y, int w, int h);

    abstract int defaultWidth();

    abstract int defaultHeight();

    int minWidth() {
        return Math.min(240, this.defaultWidth());
    }

    int minHeight() {
        return Math.min(150, this.defaultHeight());
    }

    /** What the window is called. */
    TextKey title() {
        return TaskManagerTexts.TITLE;
    }

    final void render(final GuiGraphics g, final Font with, final OsSkin wearing, final int x, final int y,
                      final int w, final int h, final int mx, final int my) {
        this.font = with;
        this.skin = wearing;
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.draw(g, x, y, w, h);
    }

    final TaskMachine machine() {
        return this.machine;
    }

    final TaskHits hits() {
        return this.hits;
    }

    final IWindow window() {
        return this.window;
    }

    final OsSkin skin() {
        return this.skin;
    }

    final Font font() {
        return this.font;
    }

    final int page() {
        return this.page;
    }

    final void turnTo(final int next) {
        this.page = next;
    }

    /** The page in front, what is looked for, and the order, the place and the pick of every table. */
    void shares(final SharedFields fields) {
        fields.number("page", this::page, told -> this.turnTo(Math.clamp(told, 0, Math.max(0, pages().size() - 1))))
                .text("sought", this::sought, this.sought::follow);
        this.tables.forEach((ofPage, table) -> fields.numbers("table_" + ofPage, table::told, table::follow));
    }

    final int mouseX() {
        return this.mouseX;
    }

    final int mouseY() {
        return this.mouseY;
    }

    final IHostAddress host() {
        return this.machine.host();
    }

    /** The table of the page in front, or null for a page of none. */
    @Nullable
    final TaskTable table() {
        return this.tables.get(this.tablePage());
    }

    /** What the list in front reads, top to bottom. */
    List<String> listed() {
        return this.table() == null ? List.of() : this.table().names();
    }

    /** The page whose table is in front: a compact form may show another page's. */
    int tablePage() {
        return this.page;
    }

    final void keep(final int ofPage, final TaskTable table) {
        this.tables.put(ofPage, table);
    }

    /** The process picked in the table in front, 0 for none. */
    final int picked() {
        return this.table() == null ? 0 : this.table().selected();
    }

    /** What was typed to look for a process, empty while nothing was. */
    final String sought() {
        return this.sought.text();
    }

    /** Draws what is looked for in the box for it, or {@code hint} before anything is, in {@code ink} or {@code dim}. */
    final void drawSought(final GuiGraphics g, final TextKey hint, final int x, final int y, final int w,
                          final int ink, final int dim) {
        if (this.sought.isEmpty() && !this.seeking) {
            this.small(g, this.cut(this.words(hint), w), x, y, dim);
        } else {
            this.sought.draw(g, this.font, x, y, w, SMALL, ink, this.seeking && TypedText.blinks());
        }
    }

    final boolean seeking() {
        return this.seeking;
    }

    /** Hands what is typed to the box that looks for a process, or takes it back. */
    final void seek(final boolean on) {
        this.seeking = on;
    }

    /** A press begins: a box that was being typed in is left, unless it is the one pressed. */
    final void pressed() {
        this.seeking = false;
    }

    /** A notch of the wheel. */
    void scrollBy(final int rows) {
        if (this.table() != null) {
            this.table().scrollBy(rows);
        }
    }

    /** Takes a letter for the box that looks for a process; whether it did. */
    final boolean typed(final char letter) {
        return this.seeking && this.sought.type(letter);
    }

    final boolean key(final int key, final int modifiers) {
        if (!this.seeking) {
            return false;
        }
        if (!this.sought.press(key, modifiers) && key == GLFW.GLFW_KEY_ESCAPE) {
            this.sought.clear();
            this.seeking = false;
        }
        return true;
    }

    final boolean over(final int x, final int y, final int w, final int h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    final String words(final TextKey key) {
        return GameText.resolve(key);
    }

    final int smallW(final String text) {
        return (int) Math.ceil(this.font.width(text) * SMALL);
    }

    final void small(final GuiGraphics g, final String text, final int x, final int y, final int colour) {
        Draw.textScaled(g, this.font, text, x, y, colour, SMALL);
    }

    /** The same, ending at {@code right}. */
    final void smallTo(final GuiGraphics g, final String text, final int right, final int y, final int colour) {
        this.small(g, text, right - this.smallW(text), y, colour);
    }

    final void large(final GuiGraphics g, final String text, final int x, final int y, final int colour) {
        Draw.textScaled(g, this.font, text, x, y, colour, LARGE);
    }

    final int largeW(final String text) {
        return (int) Math.ceil(this.font.width(text) * LARGE);
    }

    /** {@code text} cut to that room at the size the lesser words are written. */
    final String cut(final String text, final int room) {
        return StartCascade.cut(this.font, text, room, SMALL);
    }

    /** A button of the system's own, its word in the lesser size; pressed, it does {@code run}. */
    final void button(final GuiGraphics g, final String id, final int x, final int y, final int w, final int h,
                      final TextKey word, final boolean enabled, final Runnable run) {
        if (enabled) {
            this.skin.button(g, this.font, x, y, w, h, "", this.over(x, y, w, h), false, false);
        } else {
            this.skin.deadButton(g, x, y, w, h);
        }
        final String said = this.cut(this.words(word), w - 4);
        this.small(g, said, x + (w - this.smallW(said)) / 2, y + (h - 6) / 2,
                enabled ? this.skin.text() : this.skin.dim());
        this.hits.add(id, x, y, w, h, enabled ? run : () -> { });
    }
}
