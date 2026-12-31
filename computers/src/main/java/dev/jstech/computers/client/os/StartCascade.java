/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.CascadeLayout;
import dev.jstech.core.client.gui.component.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * A cascade of a Start menu's folders: the panel of the entries it was opened on, and beside it the panel of each
 * folder opened from there. A folder opens under the cursor after the moment the real menus waited, or at once when it
 * is clicked, and stays open while the cursor crosses to it.
 */
final class StartCascade {

    private final DesktopState desktop;
    private final IStartCascadeLook look;
    private List<StartNode> roots = List.of();
    /** The folder opened in each panel, by its place in it, from the first panel on. */
    private final List<Integer> open = new ArrayList<>();
    /** Where the first panel stands, worked out as the menu under it is drawn. */
    @Nullable
    private IFirst first;
    /* The entry the cursor came onto last, as the panel and the place in it, and when. */
    private int restingPanel = -1;
    private int restingItem = -1;
    private double restingSince;

    /* What a panel's entry is made of: the margin before its picture, the picture, the gap, the arrow's room. */
    private static final int ICON_X = 5;
    private static final int LABEL_X = 20;
    private static final int ARROW_W = 12;
    private static final int ICON = 11;
    private static final int LEAST_W = 90;
    private static final int MOST_W = 150;
    /* How long the cursor rests on a folder before it opens, in milliseconds. */
    private static final double REST_MS = 250.0;

    StartCascade(final DesktopState desktop, final IStartCascadeLook look) {
        this.desktop = desktop;
        this.look = look;
    }

    /** Where the first panel stands, given which of its items are rules and how wide an entry is. */
    interface IFirst {
        CascadeLayout.Panel place(boolean[] rules, int rowW);
    }

    boolean isOpen() {
        return this.first != null;
    }

    /** Opens the cascade on {@code entries}, the first panel standing where {@code at} says. */
    void open(final List<StartNode> entries, final IFirst at) {
        this.roots = entries;
        this.first = at;
        this.open.clear();
        this.restingPanel = -1;
        this.restingItem = -1;
    }

    void close() {
        this.first = null;
        this.roots = List.of();
        this.open.clear();
    }

    void render(final GuiGraphics g) {
        if (this.first == null) {
            return;
        }
        this.follow();
        final Font font = this.desktop.textFont();
        final List<Shown> shown = this.shown();
        for (int k = 0; k < shown.size(); k++) {
            final CascadeLayout.Panel panel = shown.get(k).panel();
            this.look.panel(g, panel);
            for (int i = 0; i < shown.get(k).nodes().size(); i++) {
                final StartNode node = shown.get(k).nodes().get(i);
                final int[] cell = panel.cells().get(i);
                if (node.rule()) {
                    this.look.rule(g, cell);
                    continue;
                }
                final boolean lit = this.desktop.hoverIn(cell[0], cell[1], cell[2], cell[3])
                        && this.topAt(shown) == k || k < this.open.size() && this.open.get(k) == i;
                this.look.row(g, cell, lit, node.fresh());
                node.icon().draw(g, cell[0] + ICON_X, cell[1] + 1, ICON);
                final int room = cell[2] - LABEL_X - (node.folder() ? ARROW_W : 4);
                Draw.textScaled(g, font, cut(font, node.label(), room, this.look.scale()), cell[0] + LABEL_X,
                        cell[1] + 4, this.look.ink(lit), this.look.scale());
                if (node.folder()) {
                    final int ax = cell[0] + cell[2] - 7;
                    for (int j = 0; j < 3; j++) {
                        g.fill(ax + j, cell[1] + 4 + j, ax + j + 1, cell[1] + 9 - j, this.look.ink(lit));
                    }
                }
            }
        }
    }

    /**
     * A click at the point: a folder opens at once, a program starts and the menu closes behind it. Whether it was on
     * the cascade at all; a rule and a margin take the click and do nothing.
     */
    boolean click(final int mx, final int my) {
        if (this.first == null) {
            return false;
        }
        final List<Shown> shown = this.shown();
        for (int k = shown.size() - 1; k >= 0; k--) {
            if (!shown.get(k).panel().holds(mx, my)) {
                continue;
            }
            final int item = shown.get(k).panel().itemAt(mx, my);
            final StartNode node = item < 0 ? null : shown.get(k).nodes().get(item);
            if (node == null || node.rule()) {
                return true;
            }
            if (node.folder()) {
                this.openAt(k, item);
            } else if (node.run() != null) {
                node.run().run();
                this.desktop.start().close();
            }
            return true;
        }
        return false;
    }

    /**
     * The middle of the entry that starts {@code target}, every folder on the way to it opened as a hand crossing them
     * does; null when the cascade does not hold it.
     */
    int @Nullable [] reveal(final Launcher target) {
        if (this.first == null) {
            return null;
        }
        this.open.clear();
        List<StartNode> nodes = this.roots;
        while (true) {
            int at = -1;
            for (int i = 0; i < nodes.size() && at < 0; i++) {
                at = nodes.get(i).holds(target) ? i : -1;
            }
            if (at < 0) {
                return null;
            }
            if (!nodes.get(at).folder()) {
                final int[] cell = this.shown().getLast().panel().cells().get(at);
                return new int[] {cell[0] + cell[2] / 2, cell[1] + cell[3] / 2};
            }
            this.open.add(at);
            nodes = nodes.get(at).under();
        }
    }

    /* Opens the folder the cursor has rested on, or shuts what stood open past the entry it rests on. */
    private void follow() {
        final List<Shown> shown = this.shown();
        final int k = this.topAt(shown);
        int item = -1;
        if (k >= 0) {
            final CascadeLayout.Panel panel = shown.get(k).panel();
            for (int i = 0; i < panel.cells().size(); i++) {
                final int[] cell = panel.cells().get(i);
                if (this.desktop.hoverIn(cell[0], cell[1], cell[2], cell[3])) {
                    item = i;
                }
            }
        }
        final double now = DesktopMotion.now();
        if (k != this.restingPanel || item != this.restingItem) {
            this.restingPanel = k;
            this.restingItem = item;
            this.restingSince = now;
            return;
        }
        if (item < 0 || now - this.restingSince < REST_MS || shown.get(k).nodes().get(item).rule()) {
            return;
        }
        if (shown.get(k).nodes().get(item).folder()) {
            if (this.open.size() <= k || this.open.get(k) != item) {
                this.openAt(k, item);
            }
        } else if (this.open.size() > k) {
            this.open.subList(k, this.open.size()).clear();
        }
    }

    private void openAt(final int panel, final int item) {
        if (this.open.size() > panel) {
            this.open.subList(panel, this.open.size()).clear();
        }
        this.open.add(item);
    }

    /* The panel on top under the cursor, or -1. */
    private int topAt(final List<Shown> shown) {
        for (int k = shown.size() - 1; k >= 0; k--) {
            final CascadeLayout.Panel panel = shown.get(k).panel();
            if (this.desktop.hoverIn(panel.x(), panel.y(), panel.w(), panel.h())) {
                return k;
            }
        }
        return -1;
    }

    /* Every panel standing, from the first on, with what each lists. */
    private List<Shown> shown() {
        final List<Shown> out = new ArrayList<>();
        final IFirst at = this.first;
        if (at == null || this.roots.isEmpty()) {
            return out;
        }
        out.add(new Shown(this.roots, at.place(rules(this.roots), this.rowW(this.roots))));
        final int bottom = this.desktop.view().height() - DesktopScreen.TASKBAR_H;
        for (final int item : this.open) {
            final Shown last = out.getLast();
            if (item >= last.nodes().size() || last.nodes().get(item).under().isEmpty()) {
                break;
            }
            final List<StartNode> under = last.nodes().get(item).under();
            out.add(new Shown(under, CascadeLayout.beside(last.panel(), rules(under), this.rowW(under),
                    last.panel().cells().get(item)[1], this.desktop.view().width(), bottom)));
        }
        return out;
    }

    /* As wide as the longest of the entries needs, within what a panel is. */
    private int rowW(final List<StartNode> nodes) {
        int longest = 0;
        for (final StartNode node : nodes) {
            longest = Math.max(longest,
                    (int) Math.ceil(this.desktop.textFont().width(node.label()) * this.look.scale()));
        }
        return Math.max(LEAST_W, Math.min(MOST_W, LABEL_X + longest + ARROW_W + 2));
    }

    private static boolean[] rules(final List<StartNode> nodes) {
        final boolean[] out = new boolean[nodes.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = nodes.get(i).rule();
        }
        return out;
    }

    /** {@code text} cut to {@code room} pixels at that scale, whole while it fits. */
    static String cut(final Font font, final String text, final int room, final float scale) {
        final int wide = (int) (room / scale);
        return font.width(text) <= wide ? text
                : font.plainSubstrByWidth(text, Math.max(0, wide - font.width(".."))) + "..";
    }

    /* A panel standing and the entries it lists. */
    private record Shown(List<StartNode> nodes, CascadeLayout.Panel panel) {
    }
}
