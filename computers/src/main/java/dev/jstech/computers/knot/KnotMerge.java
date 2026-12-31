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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.jetbrains.annotations.Nullable;

/**
 * Two versions of a file brought together by what each did to the one they both came from: what only one side touched
 * is taken from it, what both did alike is taken once, and where they did different things to the same lines the two
 * are left side by side for somebody to choose.
 */
public final class KnotMerge {

    private static final String OURS = "<<<<<<< ";
    private static final String BETWEEN = "=======";
    private static final String THEIRS = ">>>>>>> ";

    private KnotMerge() {
    }

    /** Where a stretch of the file came from. */
    public enum From {
        BOTH,
        OURS,
        THEIRS,
        UNSETTLED
    }

    /**
     * A stretch of the file as it comes out.
     *
     * @param ours   the lines this side has there
     * @param theirs the lines the other has; the same ones where the two agree
     */
    public record Part(From from, List<String> ours, List<String> theirs) {

        public Part {
            ours = List.copyOf(ours);
            theirs = List.copyOf(theirs);
        }

        /** The lines that stay, for one there is nothing to choose in. */
        public List<String> lines() {
            return this.from == From.THEIRS ? this.theirs : this.ours;
        }
    }

    /** The stretches of a file both sides changed; {@code base} is what it was before, or null for one new on both. */
    public static List<Part> of(@Nullable final String base, @Nullable final String ours,
                                @Nullable final String theirs) {
        final String[] was = KnotDiff.lines(base);
        final String[] mine = KnotDiff.lines(ours);
        final String[] other = KnotDiff.lines(theirs);
        final int[] inMine = KnotDiff.matches(was, mine);
        final int[] inOther = KnotDiff.matches(was, other);
        final List<Part> out = new ArrayList<>();
        int i = 0;
        int m = 0;
        int o = 0;
        while (true) {
            int next = i;
            while (next < was.length && (inMine[next] < 0 || inOther[next] < 0)) {
                next++;
            }
            final int toMine = next < was.length ? inMine[next] : mine.length;
            final int toOther = next < was.length ? inOther[next] : other.length;
            stretch(out, Arrays.asList(was).subList(i, next), Arrays.asList(mine).subList(m, toMine),
                    Arrays.asList(other).subList(o, toOther));
            if (next >= was.length) {
                return joined(out);
            }
            out.add(new Part(From.BOTH, List.of(was[next]), List.of(was[next])));
            i = next + 1;
            m = toMine + 1;
            o = toOther + 1;
        }
    }

    /**
     * Two whole commits brought together.
     *
     * @param tree      the files as they come out, but for those nobody settled yet, which are as this side has them
     * @param texts     what each file that changes on this side reads now, null for one that goes
     * @param unsettled the files both sides changed in the same place
     */
    public record Trees(Map<String, String> tree, Map<String, String> texts, List<String> unsettled) {
    }

    /** Brings the commit {@code other} together with {@code head}, both in {@code store}. */
    public static Trees trees(final IKnotStore store, final KnotHistory history, final String head,
                              final String other, final String ourName, final String theirName) {
        final Map<String, String> was = history.files(history.parted(head, other));
        final Map<String, String> ours = history.files(head);
        final Map<String, String> theirs = history.files(other);
        final Map<String, String> tree = new TreeMap<>(ours);
        final Map<String, String> texts = new LinkedHashMap<>();
        final List<String> unsettled = new ArrayList<>();
        final Set<String> paths = new TreeSet<>(ours.keySet());
        paths.addAll(theirs.keySet());
        for (final String path : paths) {
            final String base = was.get(path);
            final String mine = ours.get(path);
            final String their = theirs.get(path);
            if (Objects.equals(mine, their) || Objects.equals(their, base)) {
                continue;
            }
            if (Objects.equals(mine, base)) {
                texts.put(path, text(store, their));
                if (their == null) {
                    tree.remove(path);
                } else {
                    tree.put(path, their);
                }
                continue;
            }
            final List<Part> parts = of(text(store, base), text(store, mine), text(store, their));
            final String text = text(parts, ourName, theirName);
            texts.put(path, text);
            if (settled(parts)) {
                final String id = KnotIds.ofFile(text);
                store.keep(id, text);
                tree.put(path, id);
            } else {
                unsettled.add(path);
            }
        }
        return new Trees(tree, texts, unsettled);
    }

    @Nullable
    private static String text(final IKnotStore store, @Nullable final String id) {
        return id == null ? null : store.object(id);
    }

    public static boolean settled(final List<Part> parts) {
        return parts.stream().noneMatch(part -> part.from() == From.UNSETTLED);
    }

    /** The file as it comes out, both sides between marks wherever nobody chose yet. */
    public static String text(final List<Part> parts, final String ourName, final String theirName) {
        final List<String> out = new ArrayList<>();
        for (final Part part : parts) {
            if (part.from() == From.UNSETTLED) {
                out.add(OURS + ourName);
                out.addAll(part.ours());
                out.add(BETWEEN);
                out.addAll(part.theirs());
                out.add(THEIRS + theirName);
            } else {
                out.addAll(part.lines());
            }
        }
        return String.join("\n", out);
    }

    /** Whether a file still has two sides between marks in it. */
    public static boolean marked(final String text) {
        return text.startsWith(OURS) || text.contains("\n" + OURS);
    }

    private static void stretch(final List<Part> out, final List<String> was, final List<String> mine,
                                final List<String> other) {
        if (mine.isEmpty() && other.isEmpty()) {
            return;
        }
        if (mine.equals(other)) {
            out.add(new Part(From.BOTH, mine, other));
        } else if (other.equals(was)) {
            out.add(new Part(From.OURS, mine, other));
        } else if (mine.equals(was)) {
            out.add(new Part(From.THEIRS, mine, other));
        } else {
            out.add(new Part(From.UNSETTLED, mine, other));
        }
    }

    /* One line after another that both have reads as one stretch. */
    private static List<Part> joined(final List<Part> parts) {
        final List<Part> out = new ArrayList<>();
        for (final Part part : parts) {
            final Part last = out.isEmpty() ? null : out.getLast();
            if (last != null && last.from() == From.BOTH && part.from() == From.BOTH) {
                final List<String> lines = new ArrayList<>(last.ours());
                lines.addAll(part.ours());
                out.set(out.size() - 1, new Part(From.BOTH, lines, lines));
            } else {
                out.add(part);
            }
        }
        return out;
    }
}
