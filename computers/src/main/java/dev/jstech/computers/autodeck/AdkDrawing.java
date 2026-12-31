/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * An AutodeckCAD drawing: a structure drawn block by block in a box {@value #SIDE} blocks a side, each cell holding a
 * block by its id; its name; the layer being worked on and how the others show; and how its 3D view was left. Every
 * change is part of an action, and an action can be undone whole, as a drafting program's Undo takes back a whole Fill.
 * It holds no game types: the blocks are their ids, so the drawing reads and writes the same on a server, in a file
 * and in a window.
 */
public final class AdkDrawing {

    private final List<String> blocks = new ArrayList<>();
    private final Map<Integer, Integer> cells = new LinkedHashMap<>();
    private final Deque<Action> undo = new ArrayDeque<>();
    private List<Change> action;
    /* The cells picked when the action under way began, or, just after an Undo, when the one taken back did. */
    private Set<Integer> picked = Set.of();
    private String name;
    private int layer;
    private boolean hideAbove = true;
    private boolean ghostBelow;
    private String view = "";

    /** How many blocks the drawing's box is a side: across, up and in depth. */
    public static final int SIDE = 64;
    /** The most blocks a drawing holds, what a projector can be sent. */
    public static final int MOST_BLOCKS = 32_768;
    /** The most kinds of block a drawing uses. */
    public static final int MOST_KINDS = 255;
    /** The longest name a drawing has. */
    public static final int LONGEST_NAME = 48;
    /* How many actions Undo can take back. */
    private static final int UNDO_DEPTH = 64;

    /** An empty drawing called {@code name}. */
    public AdkDrawing(final String name) {
        this.name = cleanName(name);
    }

    /** What the drawing is called. */
    public String name() {
        return this.name;
    }

    /** Calls it something else. */
    public void rename(final String other) {
        this.name = cleanName(other);
    }

    /** Whether {@code (x, y, z)} lies in the drawing's box. */
    public static boolean inside(final int x, final int y, final int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < SIDE && y < SIDE && z < SIDE;
    }

    /** The key a cell is kept by. */
    public static int key(final int x, final int y, final int z) {
        return x | (y << 6) | (z << 12);
    }

    public static int xOf(final int key) {
        return key & 0x3F;
    }

    public static int yOf(final int key) {
        return (key >>> 6) & 0x3F;
    }

    public static int zOf(final int key) {
        return (key >>> 12) & 0x3F;
    }

    /** The block in a cell, by id, or null for an empty one. */
    public String blockAt(final int x, final int y, final int z) {
        if (!inside(x, y, z)) {
            return null;
        }
        final Integer kind = this.cells.get(key(x, y, z));
        return kind == null ? null : this.blocks.get(kind);
    }

    /**
     * Puts {@code block}, by id, in a cell, as part of the action under way; false when the cell is outside the box,
     * or the drawing is full of blocks or of kinds.
     */
    public boolean put(final int x, final int y, final int z, final String block) {
        Objects.requireNonNull(block, "block");
        if (!inside(x, y, z)) {
            return false;
        }
        final int key = key(x, y, z);
        final Integer was = this.cells.get(key);
        if (was == null && this.cells.size() >= MOST_BLOCKS) {
            return false;
        }
        int kind = this.blocks.indexOf(block);
        if (kind < 0) {
            if (this.blocks.size() >= MOST_KINDS) {
                return false;
            }
            this.blocks.add(block);
            kind = this.blocks.size() - 1;
        }
        if (was != null && was == kind) {
            return true;
        }
        this.record(key, was);
        this.cells.put(key, kind);
        return true;
    }

    /** Empties a cell, as part of the action under way; false when it was empty already. */
    public boolean erase(final int x, final int y, final int z) {
        if (!inside(x, y, z)) {
            return false;
        }
        final int key = key(x, y, z);
        final Integer was = this.cells.remove(key);
        if (was == null) {
            return false;
        }
        this.record(key, was);
        return true;
    }

    /** Starts an action: every change until {@link #end()} is undone together. */
    public void begin() {
        if (this.action == null) {
            this.action = new ArrayList<>();
        }
    }

    /** Ends the action under way, keeping it for Undo when it changed anything. */
    public void end() {
        if (this.action != null && !this.action.isEmpty()) {
            this.undo.push(new Action(this.action, this.picked));
            while (this.undo.size() > UNDO_DEPTH) {
                this.undo.removeLast();
            }
        }
        this.action = null;
    }

    /** Takes back the last action; false when there is none. */
    public boolean undo() {
        this.end();
        if (this.undo.isEmpty()) {
            return false;
        }
        final Action taken = this.undo.pop();
        final List<Change> last = taken.changes();
        this.picked = taken.picked();
        for (int i = last.size() - 1; i >= 0; i--) {
            final Change change = last.get(i);
            if (change.kind() == null) {
                this.cells.remove(change.key());
            } else {
                this.cells.put(change.key(), change.kind());
            }
        }
        return true;
    }

    /** Says what is picked as the next action begins, so taking it back picks the same blocks again. */
    public void picking(final Set<Integer> cells) {
        this.picked = Set.copyOf(cells);
    }

    /** What was picked when the action last taken back began. */
    public Set<Integer> pickedBefore() {
        return this.picked;
    }

    /** How many blocks it holds. */
    public int count() {
        return this.cells.size();
    }

    /** The blocks it uses, by id, in the order they were first drawn. */
    public List<String> blocks() {
        return Collections.unmodifiableList(this.blocks);
    }

    /** Every block it holds, by cell key, with its index in {@link #blocks()}. */
    public Map<Integer, Integer> cells() {
        return Collections.unmodifiableMap(this.cells);
    }

    /** The box its blocks fill, low corner then high, both included; all zero when empty. */
    public int[] bounds() {
        if (this.cells.isEmpty()) {
            return new int[6];
        }
        final int[] box = {SIDE, SIDE, SIDE, -1, -1, -1};
        for (final int key : this.cells.keySet()) {
            final int[] at = {xOf(key), yOf(key), zOf(key)};
            for (int axis = 0; axis < 3; axis++) {
                box[axis] = Math.min(box[axis], at[axis]);
                box[axis + 3] = Math.max(box[axis + 3], at[axis]);
            }
        }
        return box;
    }

    /** How many layers it stands: one more than its highest block. */
    public int layers() {
        return this.cells.isEmpty() ? 1 : this.bounds()[4] + 1;
    }

    /** How many of each block it takes, the most first, then by the order first drawn. */
    public Map<String, Integer> materials() {
        final int[] counts = new int[this.blocks.size()];
        for (final int kind : this.cells.values()) {
            counts[kind]++;
        }
        final List<Integer> order = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) {
                order.add(i);
            }
        }
        order.sort((a, b) -> counts[b] != counts[a] ? Integer.compare(counts[b], counts[a]) : Integer.compare(a, b));
        final Map<String, Integer> materials = new LinkedHashMap<>();
        for (final int kind : order) {
            materials.put(this.blocks.get(kind), counts[kind]);
        }
        return materials;
    }

    /** The layer being worked on, from 0 at the bottom. */
    public int layer() {
        return this.layer;
    }

    /** Works on another layer, kept within the box. */
    public void layer(final int other) {
        this.layer = Math.max(0, Math.min(SIDE - 1, other));
    }

    public boolean hideAbove() {
        return this.hideAbove;
    }

    public void hideAbove(final boolean hide) {
        this.hideAbove = hide;
    }

    public boolean ghostBelow() {
        return this.ghostBelow;
    }

    public void ghostBelow(final boolean ghost) {
        this.ghostBelow = ghost;
    }

    /** How its 3D view was left, as a line of text; empty for none. */
    public String view() {
        return this.view;
    }

    public void view(final String line) {
        this.view = line == null ? "" : line.replace('\n', ' ').trim();
    }

    /** A copy of the drawing, with no actions to undo. */
    public AdkDrawing copy() {
        final AdkDrawing copy = new AdkDrawing(this.name);
        copy.blocks.addAll(this.blocks);
        copy.cells.putAll(this.cells);
        copy.layer = this.layer;
        copy.hideAbove = this.hideAbove;
        copy.ghostBelow = this.ghostBelow;
        copy.view = this.view;
        return copy;
    }

    /* Keeps what a cell held before a change, for the action under way, or as an action of its own. */
    private void record(final int key, final Integer was) {
        final boolean alone = this.action == null;
        if (alone) {
            this.begin();
        }
        this.action.add(new Change(key, was));
        if (alone) {
            this.end();
        }
    }

    private static String cleanName(final String name) {
        final String clean = name == null ? "" : name.replaceAll("[\\r\\n\\t]", " ").trim();
        return clean.length() > LONGEST_NAME ? clean.substring(0, LONGEST_NAME) : clean;
    }

    /* A cell's key and what it held before, null when it was empty. */
    private record Change(int key, Integer kind) {
    }

    /* An action as Undo keeps it: what it changed, and what was picked when it began. */
    private record Action(List<Change> changes, Set<Integer> picked) {
    }
}
