/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * The pure rules of Kubiki, the falling-blocks game: a well ten cells wide and twenty deep, pieces of four squares in
 * seven shapes that fall a row at a time, slide and turn on the way, and settle where they land. A row filled from
 * wall to wall is cleared and everything above it drops a row; every ten rows cleared is a level, and each level the
 * pieces fall faster. A piece that has no room to come in at the top ends the game.
 *
 * <p>The seed decides the order of the pieces, so a test can play a whole game and get the same one back. They are
 * dealt from bags of all seven, shuffled, so no shape is missing for long.
 *
 * <p>It touches no Minecraft type, so the whole of it runs under plain JUnit.
 */
public final class KubikiGame {

    private final Random random;
    /* What lies settled in the well, row by row from the top: the shape each square came from, null where empty. */
    private final Shape[] well = new Shape[COLS * ROWS];
    /* The shapes still to be dealt from the bag in hand. */
    private final List<Shape> bag = new ArrayList<>();
    /* A fixed order to deal in, round and round, for a test; empty for a game dealt from shuffled bags. */
    private final List<Shape> dealt;
    private int dealtAt;
    private Shape piece;
    private Shape next;
    private int turned;
    private int column;
    private int row;
    private State state = State.PLAYING;
    private int score;
    private int lines;
    private int level;
    private int lastCleared;

    /** How wide and deep the well is, which is the same on every machine that runs this. */
    public static final int COLS = 10;
    public static final int ROWS = 20;
    /** How many rows cleared make a level. */
    public static final int LINES_PER_LEVEL = 10;
    /* What clearing one, two, three or four rows at once is worth, before it is multiplied by the level. */
    private static final int[] CLEARED_SCORE = {0, 100, 300, 500, 800};
    /* What each row a piece is pushed down is worth, and each row it is dropped. */
    private static final int SOFT_ROW_SCORE = 1;
    private static final int DROPPED_ROW_SCORE = 2;
    /* How long a piece takes to fall a row at the first level, the fastest it ever falls, and how much each level
     * takes off it. */
    private static final long FIRST_FALL_MILLIS = 800L;
    private static final long FASTEST_FALL_MILLIS = 50L;
    private static final double FALL_SPEEDUP = 0.85;
    /* Where a turned piece is tried when it would overlap: where it is, a cell to either side, a row up, two cells
     * to either side. The first place it fits is where it goes, so a piece against a wall still turns. */
    private static final int[][] KICKS = {{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {-2, 0}, {2, 0}};
    /* How many words a game written down is, the last of them the well. */
    private static final int WORDS = 9;

    /** A game whose pieces come in the order {@code seed} gives. */
    public KubikiGame(final long seed) {
        this(new Random(seed), List.of());
    }

    private KubikiGame(final Random random, final List<Shape> dealt) {
        this.random = random;
        this.dealt = dealt;
        this.next = deal();
        spawn();
    }

    /** Whether the game goes on or is over. */
    public enum State {
        PLAYING, OVER
    }

    /**
     * The seven shapes of four squares. Each lies in a box of its own size, and turning it a quarter is turning the
     * box: the three-wide ones in a box of three, the long one in a box of four, the square one in a box of two that
     * it fills, so turning it leaves it where it was.
     */
    public enum Shape {
        I(4, new int[][]{{0, 1}, {1, 1}, {2, 1}, {3, 1}}),
        O(2, new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}}),
        T(3, new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}}),
        S(3, new int[][]{{1, 0}, {2, 0}, {0, 1}, {1, 1}}),
        Z(3, new int[][]{{0, 0}, {1, 0}, {1, 1}, {2, 1}}),
        J(3, new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}}),
        L(3, new int[][]{{2, 0}, {0, 1}, {1, 1}, {2, 1}});

        private final int box;
        private final int[][][] turns = new int[4][][];

        Shape(final int box, final int[][] upright) {
            this.box = box;
            this.turns[0] = upright;
            for (int quarter = 1; quarter < 4; quarter++) {
                final int[][] from = this.turns[quarter - 1];
                final int[][] to = new int[from.length][];
                for (int cell = 0; cell < from.length; cell++) {
                    // A quarter turn clockwise in the box: what was the top row is the right column.
                    to[cell] = new int[]{box - 1 - from[cell][1], from[cell][0]};
                }
                this.turns[quarter] = to;
            }
        }

        /** The squares of this shape turned {@code quarters} clockwise, each as {column, row} in its box. */
        public int[][] cells(final int quarters) {
            return turns[Math.floorMod(quarters, 4)];
        }

        /** How wide and tall the box it turns in is. */
        public int box() {
            return box;
        }
    }

    /** How long a piece takes to fall one row at {@code level}: quicker every level, never quicker than the fastest. */
    public static long fallMillisAt(final int level) {
        return Math.max(FASTEST_FALL_MILLIS, Math.round(FIRST_FALL_MILLIS * Math.pow(FALL_SPEEDUP, level)));
    }

    /** How long the piece falling now takes to fall a row. */
    public long fallMillis() {
        return fallMillisAt(level);
    }

    /** Slides the piece a cell sideways, {@code -1} to the left and {@code 1} to the right; false when it has no room. */
    public boolean slide(final int columns) {
        if (state != State.PLAYING || !fits(piece, turned, column + columns, row)) {
            return false;
        }
        column += columns;
        return true;
    }

    /**
     * Turns the piece a quarter, clockwise or back, nudged aside or up when it would otherwise overlap a wall or what
     * has settled; false when no nudge makes room.
     */
    public boolean turn(final boolean clockwise) {
        if (state != State.PLAYING) {
            return false;
        }
        final int to = Math.floorMod(turned + (clockwise ? 1 : -1), 4);
        for (final int[] kick : KICKS) {
            if (fits(piece, to, column + kick[0], row + kick[1])) {
                turned = to;
                column += kick[0];
                row += kick[1];
                return true;
            }
        }
        return false;
    }

    /** The piece falls a row by itself; one that cannot settles where it is. */
    public void step() {
        fall();
    }

    /** The player pushes the piece down a row, which scores a little; false when it settled instead. */
    public boolean push() {
        final boolean fell = fall();
        if (fell) {
            score += SOFT_ROW_SCORE;
        }
        return fell;
    }

    /** Drops the piece straight to where it lands and settles it there, scoring each row it fell; how many it fell. */
    public int drop() {
        if (state != State.PLAYING) {
            return 0;
        }
        final int rows = landingRow() - row;
        row += rows;
        score += rows * DROPPED_ROW_SCORE;
        settle();
        return rows;
    }

    /** The row the top of the piece's box would come to rest at if it were dropped now. */
    public int landingRow() {
        int at = row;
        while (fits(piece, turned, column, at + 1)) {
            at++;
        }
        return at;
    }

    /** The shape a square at a cell belongs to, the falling piece included, or null where there is none. */
    public Shape at(final int atColumn, final int atRow) {
        if (atColumn < 0 || atColumn >= COLS || atRow < 0 || atRow >= ROWS) {
            return null;
        }
        if (state == State.PLAYING && isPiece(atColumn, atRow)) {
            return piece;
        }
        return well[atRow * COLS + atColumn];
    }

    /** Whether the falling piece covers that cell. */
    public boolean isPiece(final int atColumn, final int atRow) {
        return covers(piece, turned, column, row, atColumn, atRow);
    }

    /** Whether the falling piece, dropped now, would cover that cell: where it will land, for the player to see. */
    public boolean isLanding(final int atColumn, final int atRow) {
        return state == State.PLAYING && covers(piece, turned, column, landingRow(), atColumn, atRow);
    }

    public State state() {
        return state;
    }

    public boolean isOver() {
        return state == State.OVER;
    }

    public int score() {
        return score;
    }

    /** How many rows have been cleared in the whole game. */
    public int lines() {
        return lines;
    }

    /** The level, from 0, which is how many tens of rows have been cleared. */
    public int level() {
        return level;
    }

    /** How many rows the last piece to settle cleared. */
    public int lastCleared() {
        return lastCleared;
    }

    /** The shape falling now. */
    public Shape piece() {
        return piece;
    }

    /** The shape that comes in after it. */
    public Shape next() {
        return next;
    }

    /**
     * The game {@code written} is, as {@link #write} wrote it, or nothing for what nobody wrote. The pieces after the
     * next one are dealt from a fresh bag.
     */
    public static Optional<KubikiGame> read(final String written) {
        final String[] words = written.split(" ");
        if (words.length != WORDS || words[WORDS - 1].length() != COLS * ROWS || words[0].length() != 1
                || words[1].length() != 1) {
            return Optional.empty();
        }
        final KubikiGame game = new KubikiGame(System.nanoTime());
        final Shape falling = shapeOf(words[0].charAt(0));
        final Shape coming = shapeOf(words[1].charAt(0));
        if (falling == null || coming == null) {
            return Optional.empty();
        }
        try {
            game.piece = falling;
            game.next = coming;
            game.turned = Math.floorMod(Integer.parseInt(words[2]), 4);
            game.column = Integer.parseInt(words[3]);
            game.row = Integer.parseInt(words[4]);
            game.state = State.OVER.name().equals(words[5]) ? State.OVER : State.PLAYING;
            game.score = Math.max(0, Integer.parseInt(words[6]));
            game.lines = Math.max(0, Integer.parseInt(words[7]));
        } catch (final NumberFormatException unreadable) {
            return Optional.empty();
        }
        game.level = game.lines / LINES_PER_LEVEL;
        for (int i = 0; i < game.well.length; i++) {
            game.well[i] = shapeOf(words[WORDS - 1].charAt(i));
        }
        return game.state == State.OVER || game.fits(game.piece, game.turned, game.column, game.row)
                ? Optional.of(game) : Optional.empty();
    }

    /** The game as it stands, in one line: whoever else has the window sees it, and it is there later. */
    public String write() {
        final StringBuilder out = new StringBuilder(String.join(" ", piece.name(), next.name(),
                Integer.toString(turned), Integer.toString(column), Integer.toString(row), state.name(),
                Integer.toString(score), Integer.toString(lines))).append(' ');
        for (final Shape settled : well) {
            out.append(settled == null ? "." : settled.name());
        }
        return out.toString();
    }

    /** A game that deals {@code shapes} in that order, round and round, for a test that needs to know what comes. */
    static KubikiGame dealing(final Shape... shapes) {
        return new KubikiGame(new Random(0L), List.of(shapes));
    }

    /* The shape of that letter, null for none. */
    private static Shape shapeOf(final char letter) {
        for (final Shape each : Shape.values()) {
            if (each.name().charAt(0) == letter) {
                return each;
            }
        }
        return null;
    }

    /* The piece falls a row; one that cannot settles. Whether it fell. */
    private boolean fall() {
        if (state != State.PLAYING) {
            return false;
        }
        if (fits(piece, turned, column, row + 1)) {
            row++;
            return true;
        }
        settle();
        return false;
    }

    /* The piece becomes part of what has settled, the full rows are cleared, and the next one comes in. */
    private void settle() {
        for (final int[] cell : piece.cells(turned)) {
            final int atRow = row + cell[1];
            if (atRow < 0) {
                // Settled above the top of the well: there is no room left to play.
                state = State.OVER;
                return;
            }
            well[atRow * COLS + column + cell[0]] = piece;
        }
        lastCleared = clearFullRows();
        if (lastCleared > 0) {
            score += CLEARED_SCORE[lastCleared] * (level + 1);
            lines += lastCleared;
            level = lines / LINES_PER_LEVEL;
        }
        spawn();
    }

    /* Clears every row filled from wall to wall and drops what is above; how many were cleared. */
    private int clearFullRows() {
        int cleared = 0;
        for (int atRow = ROWS - 1; atRow >= 0; atRow--) {
            if (isFull(atRow)) {
                System.arraycopy(well, 0, well, COLS, atRow * COLS);
                Arrays.fill(well, 0, COLS, null);
                cleared++;
                atRow++; // the row that dropped into this one is looked at again
            }
        }
        return cleared;
    }

    private boolean isFull(final int atRow) {
        for (int atColumn = 0; atColumn < COLS; atColumn++) {
            if (well[atRow * COLS + atColumn] == null) {
                return false;
            }
        }
        return true;
    }

    /* The next piece comes in at the top, in the middle, upright; one that does not fit ends the game. */
    private void spawn() {
        piece = next;
        next = deal();
        turned = 0;
        column = (COLS - piece.box()) / 2;
        row = -topOf(piece.cells(0));
        if (!fits(piece, turned, column, row)) {
            state = State.OVER;
        }
    }

    /* The next shape: from the fixed order a test gave, or from the bag, a fresh shuffled one when it is empty. */
    private Shape deal() {
        if (!dealt.isEmpty()) {
            final Shape shape = dealt.get(dealtAt % dealt.size());
            dealtAt++;
            return shape;
        }
        if (bag.isEmpty()) {
            bag.addAll(List.of(Shape.values()));
            Collections.shuffle(bag, random);
        }
        return bag.removeFirst();
    }

    /* Whether the shape turned so, with its box's corner at that cell, lies inside the well and on nothing settled. */
    private boolean fits(final Shape shape, final int quarters, final int atColumn, final int atRow) {
        for (final int[] cell : shape.cells(quarters)) {
            final int x = atColumn + cell[0];
            final int y = atRow + cell[1];
            if (x < 0 || x >= COLS || y >= ROWS) {
                return false;
            }
            // Above the top is open air: a piece may turn with part of it there.
            if (y >= 0 && well[y * COLS + x] != null) {
                return false;
            }
        }
        return true;
    }

    private static boolean covers(final Shape shape, final int quarters, final int boxColumn, final int boxRow,
                                  final int atColumn, final int atRow) {
        for (final int[] cell : shape.cells(quarters)) {
            if (boxColumn + cell[0] == atColumn && boxRow + cell[1] == atRow) {
                return true;
            }
        }
        return false;
    }

    /* The highest row any square of these cells is in. */
    private static int topOf(final int[][] cells) {
        int top = Integer.MAX_VALUE;
        for (final int[] cell : cells) {
            top = Math.min(top, cell[1]);
        }
        return top;
    }
}
