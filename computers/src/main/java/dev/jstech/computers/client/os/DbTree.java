/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.Util;
import org.jetbrains.annotations.Nullable;

/** The tree of a database program's window: what the network has, opened and closed branch by branch. */
final class DbTree {

    private final Set<String> open = new HashSet<>();
    private final Consumer<Node> twice;
    private final Consumer<Node> right;
    private final Consumer<Node> once;
    private Node root = new Node("", Kind.NETWORK, "", "");
    private String picked = "";
    private int scroll;
    private long pressedAt;
    /** Whether the root is left out, its branches standing at the left themselves. */
    private boolean bare;
    private int shown = 1;
    static final int ROW_H = 13;
    private static final long DOUBLE = 400L;
    private static final String[] DISKS = {".XXX.", "X...X", ".XXX.", "X...X", ".XXX."};
    private static final String[] GRID = {"XXXXXXX", "X..X..X", "XXXXXXX", "X..X..X", "XXXXXXX"};
    private static final String[] KEY = {".XX....", "X..XXXX", ".XX..X."};
    private static final String[] COLUMN = {"XXX", "X.X", "X.X", "X.X", "XXX"};
    private static final String[] EYE = {".XXXX.", "XX..XX", ".XXXX."};
    private static final String[] CODE = {".X.X.", "XX.XX", ".X.X.", "XX.XX", ".X.X."};
    private static final String[] BOLT = {"..XX.", ".XX..", "XXXX.", "..X..", ".X..."};
    private static final String[] CLOCK = {".XXX.", "X.X.X", "X.XXX", "X...X", ".XXX."};
    private static final String[] PERSON = {"..XX..", "..XX..", "......", "XXXXXX"};
    private static final String[] BOX = {"XXXXX", "X...X", "XXXXX", "X.X.X", "XXXXX"};
    static final String[] CLOSED = {"X..", ".X.", "..X", ".X.", "X.."};

    /** What a branch is, which says its sign. */
    enum Kind {
        NETWORK,
        ENGINE,
        FOLDER,
        DATABASE,
        TABLE,
        KEY,
        COLUMN,
        VIEW,
        PROCEDURE,
        EXTENSION,
        JOB,
        ROLE,
        SERVER,
        INDEX
    }

    /**
     * A branch.
     *
     * @param key   what tells it from every other, so it stays open and chosen as the tree is made again
     * @param value what a statement calls it
     */
    record Node(String key, Kind kind, String label, String value, List<Node> children) {

        Node(final String key, final Kind kind, final String label, final String value) {
            this(key, kind, label, value, new ArrayList<>());
        }

        /** Adds a branch under it; gives that one. */
        Node with(final Node child) {
            this.children.add(child);
            return child;
        }
    }

    /** @param once what a press does, {@code twice} two, and {@code right} the right button */
    DbTree(final Consumer<Node> once, final Consumer<Node> twice, final Consumer<Node> right) {
        this.once = once;
        this.twice = twice;
        this.right = right;
    }

    /** Shows {@code made}, what was open and chosen staying so. */
    void show(final Node made) {
        final boolean first = this.root.children().isEmpty();
        this.root = made;
        if (first) {
            this.open.add(made.key());
        }
    }

    /** Shows the branches of {@code made} and not itself. */
    void showUnder(final Node made) {
        this.bare = true;
        this.show(made);
    }

    void open(final String key) {
        this.open.add(key);
    }

    @Nullable
    Node picked() {
        return this.find(node -> node.key().equals(this.picked));
    }

    void pick(final String key) {
        this.picked = key;
    }

    @Nullable
    Node find(final Predicate<Node> which) {
        return find(this.root, which);
    }

    @Nullable
    private static Node find(final Node from, final Predicate<Node> which) {
        if (which.test(from)) {
            return from;
        }
        for (final Node child : from.children()) {
            final Node found = find(child, which);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    void scroll(final double delta) {
        this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta) * 3);
    }

    /** Draws it; {@code sought} leaves only the branches with those words in them, and what leads to them. */
    void draw(final PagePen pen, final DbLook.Colours c, final String sought, final int x, final int y, final int w,
              final int h) {
        final List<Row> rows = new ArrayList<>();
        for (final Node top : this.bare ? this.root.children() : List.of(this.root)) {
            this.rows(rows, top, 0, sought.toLowerCase(Locale.ROOT));
        }
        this.shown = Math.max(1, h / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, rows.size() - this.shown));
        for (int i = this.scroll; i < rows.size() && (i - this.scroll) * ROW_H < h; i++) {
            this.row(pen, c, rows.get(i), x, y + (i - this.scroll) * ROW_H, w);
        }
        pen.scrolled(x + w - 4, y + 1, h - 2, this.scroll, rows.size(), this.shown, to -> this.scroll = to);
    }

    private void row(final PagePen pen, final DbLook.Colours c, final Row row, final int x, final int y, final int w) {
        final Node node = row.node();
        final boolean chosen = node.key().equals(this.picked);
        if (chosen) {
            pen.fill(x, y, w, ROW_H, c.pick());
        } else if (pen.over(x, y, w, ROW_H)) {
            pen.fill(x, y, w, ROW_H, PagePen.mix(c.side(), c.pick(), 0.4));
        }
        final int left = x + 4 + row.depth() * 8;
        pen.spot("tree." + node.key(), x, y, w, ROW_H, () -> this.press(node), () -> {
            this.picked = node.key();
            this.right.accept(node);
        });
        if (!node.children().isEmpty()) {
            final boolean isOpen = row.forced() || this.open.contains(node.key());
            pen.glyph(isOpen ? KnotPaint.OPENS : CLOSED, left + (isOpen ? 0 : 1), y + (isOpen ? 5 : 4), c.dim());
            pen.spot("twist." + node.key(), left - 3, y, 11, ROW_H, () -> this.turn(node));
        }
        final String[] sign = sign(node.kind());
        pen.glyph(sign, left + 12 - sign[0].length() / 2, y + 7 - sign.length / 2, colour(c, node.kind()));
        pen.small(pen.cut(node.label(), x + w - left - 19), left + 17, y + 3, chosen ? c.onPick() : c.ink());
    }

    private void press(final Node node) {
        final long now = Util.getMillis();
        final boolean again = node.key().equals(this.picked) && now - this.pressedAt < DOUBLE;
        this.pressedAt = again ? 0L : now;
        this.picked = node.key();
        if (again) {
            this.twice.accept(node);
        } else {
            this.once.accept(node);
        }
    }

    private void turn(final Node node) {
        if (!this.open.remove(node.key())) {
            this.open.add(node.key());
        }
    }

    private boolean rows(final List<Row> out, final Node node, final int depth, final String sought) {
        final int at = out.size();
        final boolean itself = sought.isEmpty() || node.label().toLowerCase(Locale.ROOT).contains(sought);
        out.add(new Row(node, depth, !sought.isEmpty()));
        boolean any = itself;
        if (!sought.isEmpty() || this.open.contains(node.key())) {
            for (final Node child : node.children()) {
                any |= this.rows(out, child, depth + 1, sought);
            }
        }
        if (!any) {
            while (out.size() > at) {
                out.removeLast();
            }
        }
        return any;
    }

    static String[] sign(final Kind kind) {
        return switch (kind) {
            case NETWORK, ENGINE, DATABASE -> DISKS;
            case FOLDER -> KnotHubLook.FOLDER;
            case TABLE, INDEX -> GRID;
            case KEY -> KEY;
            case COLUMN -> COLUMN;
            case VIEW -> EYE;
            case PROCEDURE -> CODE;
            case EXTENSION -> BOLT;
            case JOB -> CLOCK;
            case ROLE -> PERSON;
            case SERVER -> BOX;
        };
    }

    static int colour(final DbLook.Colours c, final Kind kind) {
        return switch (kind) {
            case NETWORK, DATABASE -> c.database();
            case ENGINE -> c.engine();
            case FOLDER, KEY, EXTENSION -> c.folder();
            case TABLE, INDEX -> c.table();
            case COLUMN, SERVER -> c.column();
            case VIEW -> c.view();
            case PROCEDURE -> c.procedure();
            case JOB -> c.job();
            case ROLE -> c.role();
        };
    }

    /** A branch as it is listed: how deep, and whether a search has it open whatever was pressed. */
    private record Row(Node node, int depth, boolean forced) {
    }
}
