/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** What changed between two texts, line by line, and the stretches of it worth showing. */
public final class KnotDiff {

    /** The most cells of comparison table built; past it the changed stretch reads as written over whole. */
    private static final int MOST_CELLS = 4_000_000;
    /** How many lines nothing happened to are shown round each change. */
    private static final int AROUND = 3;

    private KnotDiff() {
    }

    /** Whether a line came, went, or is only there for company; a stretch's head says which line it begins at. */
    public enum Kind {
        SAME,
        ADDED,
        REMOVED,
        HEAD
    }

    /**
     * One line of a comparison.
     *
     * @param before its number in the older text, counted from one, or 0 for one that is not in it
     * @param after  its number in the newer
     */
    public record Line(Kind kind, int before, int after, String text) {
    }

    /** Every line of both texts, either of which may be no file at all. */
    public static List<Line> of(@Nullable final String older, @Nullable final String newer) {
        final String[] old = lines(older);
        final String[] now = lines(newer);
        final int[] match = matches(old, now);
        final List<Line> out = new ArrayList<>();
        int j = 0;
        for (int i = 0; i < old.length; i++) {
            if (match[i] < 0) {
                out.add(new Line(Kind.REMOVED, i + 1, 0, old[i]));
                continue;
            }
            for (; j < match[i]; j++) {
                out.add(new Line(Kind.ADDED, 0, j + 1, now[j]));
            }
            out.add(new Line(Kind.SAME, i + 1, j + 1, old[i]));
            j++;
        }
        for (; j < now.length; j++) {
            out.add(new Line(Kind.ADDED, 0, j + 1, now[j]));
        }
        return out;
    }

    /** The changes with a few lines round each, a head before every stretch that follows something left out. */
    public static List<Line> shown(final List<Line> all) {
        final boolean[] keep = new boolean[all.size()];
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).kind() != Kind.SAME) {
                for (int k = Math.max(0, i - AROUND); k <= Math.min(all.size() - 1, i + AROUND); k++) {
                    keep[k] = true;
                }
            }
        }
        final List<Line> out = new ArrayList<>();
        boolean cut = false;
        for (int i = 0; i < all.size(); i++) {
            if (!keep[i]) {
                cut = true;
                continue;
            }
            if (cut && !out.isEmpty()) {
                int end = i;
                while (end < all.size() && keep[end]) {
                    end++;
                }
                final Line first = all.get(i);
                out.add(new Line(Kind.HEAD, 0, 0, Math.max(first.before(), first.after()) + ", " + (end - i)));
            }
            cut = false;
            out.add(all.get(i));
        }
        return out;
    }

    public static int count(final List<Line> lines, final Kind kind) {
        return (int) lines.stream().filter(line -> line.kind() == kind).count();
    }

    /** The lines of a text; none for no file, and none for one with nothing in it. */
    static String[] lines(@Nullable final String text) {
        return text == null || text.isEmpty() ? new String[0] : text.split("\n", -1);
    }

    /** For each line of {@code old}, which of {@code now} it still is, or -1 for one that went. */
    static int[] matches(final String[] old, final String[] now) {
        final int[] out = new int[old.length];
        Arrays.fill(out, -1);
        // Most of an edit is what both begin and end with, which needs no table.
        int head = 0;
        while (head < old.length && head < now.length && old[head].equals(now[head])) {
            out[head] = head;
            head++;
        }
        int tail = 0;
        while (tail < old.length - head && tail < now.length - head
                && old[old.length - 1 - tail].equals(now[now.length - 1 - tail])) {
            out[old.length - 1 - tail] = now.length - 1 - tail;
            tail++;
        }
        final int left = old.length - head - tail;
        final int right = now.length - head - tail;
        if (left == 0 || right == 0 || (long) (left + 1) * (right + 1) > MOST_CELLS) {
            return out;
        }
        final int[][] common = new int[left + 1][right + 1];
        for (int i = left - 1; i >= 0; i--) {
            for (int j = right - 1; j >= 0; j--) {
                common[i][j] = old[head + i].equals(now[head + j]) ? common[i + 1][j + 1] + 1
                        : Math.max(common[i + 1][j], common[i][j + 1]);
            }
        }
        int i = 0;
        int j = 0;
        while (i < left && j < right) {
            if (old[head + i].equals(now[head + j])) {
                out[head + i++] = head + j++;
            } else if (common[i + 1][j] >= common[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        return out;
    }
}
