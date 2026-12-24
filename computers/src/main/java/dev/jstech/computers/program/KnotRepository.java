/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * What a source repository keeps: a file's revisions, who wrote each of them, and what changed.
 *
 * <p>It sits under the package manager rather than beside it. A package is a finished thing one player
 * hands to another; this is the source while it is still being argued over, which is a different job and
 * the reason both exist.
 *
 * <p>Every revision is kept whole rather than as what changed from the one before it. That is the more
 * expensive of the two and it is chosen on purpose: a history bounded at sixty-four revisions of files
 * this size is a few kilobytes either way, and keeping them whole means a damaged revision costs one
 * revision rather than every one after it. What it costs is reported honestly, so the machine holding the
 * repository pays for it in disk space the player can see.
 *
 * <p>This class is pure and carries no Minecraft dependency.
 */
public final class KnotRepository {

    /** How many revisions one file keeps before the oldest start falling off the end. */
    public static final int MAX_REVISIONS = 64;

    /** How many files one KnotHub holds, across every repository it keeps. */
    public static final int MAX_FILES = 256;

    /** What one revision costs beyond its own text, for the author, the message and the time. */
    private static final int OVERHEAD_BYTES = 48;

    /** The most cells of comparison table a diff builds; past it the changed stretch reads as rewritten whole. */
    private static final int MAX_DIFF_CELLS = 4_000_000;

    /**
     * One saved state of a file.
     *
     * @param gone whether the commit took the file out of the repository; an empty text alone says only that the
     *             file has nothing written in it
     */
    public record Revision(int number, String author, String message, long at, String content, boolean gone) {

        /** The file as it stood in that commit. */
        public Revision(final int number, final String author, final String message, final long at,
                        final String content) {
            this(number, author, message, at, content, false);
        }

        public Revision {
            if (number < 1) {
                throw new IllegalArgumentException("revisions are numbered from one");
            }
            if (author == null || author.isBlank()) {
                throw new IllegalArgumentException("a revision has somebody who made it");
            }
            if (content == null) {
                throw new IllegalArgumentException("a revision has content, even if none");
            }
        }

        /** The name it is listed under. */
        public String label() {
            return "r" + number;
        }
    }

    /** One line of a comparison between two revisions. */
    public record DiffLine(Kind kind, String text) {

        /** Whether a line was added, taken away, or is only there for company. */
        public enum Kind { ADDED, REMOVED, CONTEXT }
    }

    private final String name;
    private final List<String> files = new ArrayList<>();
    private final List<List<Revision>> history = new ArrayList<>();
    private int nextNumber = 1;

    public KnotRepository(final String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a repository has a name");
        }
        this.name = name.toLowerCase(Locale.ROOT);
    }

    public String name() {
        return name;
    }

    /**
     * Every file this repository is keeping, in the order they were first committed. One a commit took out is not
     * among them, though its history stays.
     */
    public List<String> files() {
        final List<String> out = new ArrayList<>(files.size());
        for (int i = 0; i < files.size(); i++) {
            if (!history.get(i).getLast().gone()) {
                out.add(files.get(i));
            }
        }
        return List.copyOf(out);
    }

    /** Every file with a history here, those a commit took out too, which is what is written to the disk. */
    public List<String> everFiles() {
        return List.copyOf(files);
    }

    /**
     * Saves a file as it stands now.
     *
     * <p>Answers the revision made, or null when nothing had changed since the last one: committing the
     * same text twice makes a history nobody can read.
     */
    public Revision commit(final String file, final String author, final String message,
                           final String content, final long at) {
        if (file == null || file.isBlank() || content == null) {
            return null;
        }
        final int index = indexOf(file);
        if (index < 0 && files.size() >= MAX_FILES) {
            return null;
        }
        final List<Revision> revisions = index < 0 ? new ArrayList<>() : history.get(index);
        if (content.equals(head(file))) {
            return null;
        }
        final Revision revision = new Revision(nextNumber++, author,
                message == null || message.isBlank() ? "no message" : message, at, content);
        revisions.add(revision);
        while (revisions.size() > MAX_REVISIONS) {
            revisions.remove(0);
        }
        if (index < 0) {
            files.add(file);
            history.add(revisions);
        }
        return revision;
    }

    /**
     * Saves many files as they stand now in one commit, under one number, the way a commit of a whole folder is one
     * thing in its history. Only the files that changed are kept; a commit where none did makes nothing.
     *
     * @param changed each file's path and its text now, null for one that is gone
     * @return the commit's number, or 0 when nothing changed or the repository has no room
     */
    public int commitAll(final Map<String, String> changed, final String author, final String message,
                         final long at) {
        final Map<String, String> kept = new LinkedHashMap<>();
        int added = 0;
        for (final Map.Entry<String, String> file : changed.entrySet()) {
            // The same text as the newest, or gone from both: nothing to save.
            if (Objects.equals(file.getValue(), head(file.getKey()))) {
                continue;
            }
            if (indexOf(file.getKey()) < 0) {
                added++;
            }
            kept.put(file.getKey(), file.getValue());
        }
        if (kept.isEmpty() || files.size() + added > MAX_FILES) {
            return 0;
        }
        final int number = nextNumber++;
        final String said = message == null || message.isBlank() ? "no message" : message;
        for (final Map.Entry<String, String> file : kept.entrySet()) {
            final int index = indexOf(file.getKey());
            final List<Revision> revisions = index < 0 ? new ArrayList<>() : history.get(index);
            final boolean gone = file.getValue() == null;
            revisions.add(new Revision(number, author, said, at, gone ? "" : file.getValue(), gone));
            while (revisions.size() > MAX_REVISIONS) {
                revisions.remove(0);
            }
            if (index < 0) {
                files.add(file.getKey());
                history.add(revisions);
            }
        }
        return number;
    }

    /**
     * The repositories this one keeps, a top folder each ({@code farm} for {@code farm/Farm.sln}): who started it, how
     * many commits it has and when the last was, newest first.
     */
    public List<Hosted> repositories() {
        final Map<String, Hosted> out = new LinkedHashMap<>();
        for (int i = 0; i < files.size(); i++) {
            final String top = topOf(files.get(i));
            for (final Revision revision : history.get(i)) {
                final Hosted was = out.get(top);
                out.put(top, was == null ? new Hosted(top, revision.author(), 1, revision.at(), revision.number())
                        : was.with(revision));
            }
        }
        final List<Hosted> sorted = new ArrayList<>(out.values());
        for (int i = 0; i < sorted.size(); i++) {
            sorted.set(i, sorted.get(i).counted(commits(sorted.get(i).name()).size()));
        }
        sorted.sort((a, b) -> Long.compare(b.lastAt(), a.lastAt()));
        return sorted;
    }

    /** The commits of the repository whose top folder is {@code top}, newest first. */
    public List<Commit> commits(final String top) {
        final Map<Integer, Commit> out = new LinkedHashMap<>();
        for (int i = 0; i < files.size(); i++) {
            if (!topOf(files.get(i)).equals(top)) {
                continue;
            }
            for (final Revision revision : history.get(i)) {
                final Commit was = out.get(revision.number());
                out.put(revision.number(), was == null ? new Commit(revision.number(), revision.author(),
                        revision.message(), revision.at(), 1) : was.oneMore());
            }
        }
        final List<Commit> sorted = new ArrayList<>(out.values());
        sorted.sort((a, b) -> Integer.compare(b.number(), a.number()));
        return sorted;
    }

    /** The files a commit saved, each with whether it came new in that commit, was changed by it or went away. */
    public List<Changed> filesOf(final int number) {
        final List<Changed> out = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            final List<Revision> revisions = history.get(i);
            for (int r = 0; r < revisions.size(); r++) {
                if (revisions.get(r).number() == number) {
                    final boolean isNew = r == 0 || revisions.get(r - 1).gone();
                    out.add(new Changed(files.get(i), revisions.get(r).gone() ? Changed.DELETED
                            : isNew ? Changed.ADDED : Changed.MODIFIED));
                }
            }
        }
        return out;
    }

    /**
     * The text a file had when that commit was made: its revision of that number, or the one before it; null when the
     * file was not in here then.
     */
    public String at(final String file, final int number) {
        String found = null;
        for (final Revision revision : revisionsOf(file)) {
            if (revision.number() <= number) {
                found = revision.gone() ? null : revision.content();
            }
        }
        return found;
    }

    /** The top folder a file of this repository is in, which names the repository it belongs to. */
    public static String topOf(final String file) {
        final int slash = file.indexOf('/');
        return slash < 0 ? "" : file.substring(0, slash);
    }

    /** A repository kept here: its top folder, who started it, its commits, and its newest one's time. */
    public record Hosted(String name, String owner, int commits, long lastAt, int lastNumber) {

        Hosted with(final Revision revision) {
            return revision.number() > this.lastNumber
                    ? new Hosted(this.name, this.owner, this.commits, revision.at(), revision.number()) : this;
        }

        Hosted counted(final int count) {
            return new Hosted(this.name, this.owner, count, this.lastAt, this.lastNumber);
        }
    }

    /** One commit: its number, who made it, what they said, when, and how many files it saved. */
    public record Commit(int number, String author, String message, long at, int files) {

        Commit oneMore() {
            return new Commit(this.number, this.author, this.message, this.at, this.files + 1);
        }
    }

    /** A file a commit saved, or one the working folder changed: its path and what happened to it. */
    public record Changed(String path, int kind) {

        public static final int ADDED = 0;
        public static final int MODIFIED = 1;
        public static final int DELETED = 2;
    }

    /** What a file looked like at its newest revision, or null when it is not in here, or no longer is. */
    public String head(final String file) {
        final List<Revision> revisions = revisionsOf(file);
        return revisions.isEmpty() || revisions.getLast().gone() ? null : revisions.getLast().content();
    }

    /** Every revision of a file, oldest first. */
    public List<Revision> revisionsOf(final String file) {
        final int index = indexOf(file);
        return index < 0 ? List.of() : List.copyOf(history.get(index));
    }

    /** Every revision of every file, newest first, which is what a history panel lists. */
    public List<Revision> recent(final int limit) {
        final List<Revision> out = new ArrayList<>();
        for (final List<Revision> revisions : history) {
            out.addAll(revisions);
        }
        out.sort((a, b) -> Integer.compare(b.number(), a.number()));
        return out.size() > limit ? List.copyOf(out.subList(0, limit)) : List.copyOf(out);
    }

    /** Which file a revision number belongs to, or null when no file has it. */
    public String fileOf(final int number) {
        for (int i = 0; i < files.size(); i++) {
            for (final Revision revision : history.get(i)) {
                if (revision.number() == number) {
                    return files.get(i);
                }
            }
        }
        return null;
    }

    /** One revision by its number, or null when there is no such one. */
    public Revision revision(final int number) {
        for (final List<Revision> revisions : history) {
            for (final Revision revision : revisions) {
                if (revision.number() == number) {
                    return revision;
                }
            }
        }
        return null;
    }

    /** What this repository weighs, which is what the service reports to the machine holding it. */
    public long bytes() {
        long total = 0L;
        for (final List<Revision> revisions : history) {
            for (final Revision revision : revisions) {
                total += revision.content().getBytes(StandardCharsets.UTF_8).length
                        + revision.message().getBytes(StandardCharsets.UTF_8).length + OVERHEAD_BYTES;
            }
        }
        return total;
    }

    /** Takes a whole history back, for a repository being read off a disk. */
    public void restore(final String file, final List<Revision> revisions) {
        if (file == null || revisions == null || revisions.isEmpty()) {
            return;
        }
        final int index = indexOf(file);
        final List<Revision> kept = new ArrayList<>(revisions);
        if (index < 0) {
            files.add(file);
            history.add(kept);
        } else {
            history.set(index, kept);
        }
        /*
         * Held below the largest a number holds, because a revision read back from a file somebody edited
         * could name one right at it, and the next number after that wraps round to a negative one, which
         * the next commit would then refuse by throwing rather than by answering.
         */
        for (final Revision revision : kept) {
            nextNumber = Math.max(nextNumber, Math.min(Integer.MAX_VALUE - 1, revision.number()) + 1);
        }
    }

    /**
     * Throws away every file and every revision of it, and starts numbering again.
     *
     * <p>This is what taking the service off does: source nobody can reach any more is not kept, and the
     * numbering starts over because the history the old numbers belonged to is gone with it.
     */
    public void clear() {
        files.clear();
        history.clear();
        nextNumber = 1;
    }

    /**
     * What changed between two texts, line by line.
     *
     * <p>The simplest comparison that tells the truth: a line in both is context, a line only in the older
     * one went away, a line only in the newer one arrived. It is not the shortest possible list of
     * changes, and it does not pretend to be; it is the one a reader can follow.
     */
    public static List<DiffLine> diff(final String before, final String after) {
        final String[] old = (before == null ? "" : before).split("\n", -1);
        final String[] now = (after == null ? "" : after).split("\n", -1);
        /*
         * Lines both texts start and end with are context without any comparison, which is most of a typical
         * edit; only the stretch in between needs the table, and the table is the one part that grows with the
         * product of the two lengths.
         */
        int head = 0;
        while (head < old.length && head < now.length && old[head].equals(now[head])) {
            head++;
        }
        int tail = 0;
        while (tail < old.length - head && tail < now.length - head
                && old[old.length - 1 - tail].equals(now[now.length - 1 - tail])) {
            tail++;
        }
        final List<DiffLine> out = new ArrayList<>();
        for (int k = 0; k < head; k++) {
            out.add(new DiffLine(DiffLine.Kind.CONTEXT, old[k]));
        }
        diffMiddle(old, head, old.length - tail, now, head, now.length - tail, out);
        for (int k = old.length - tail; k < old.length; k++) {
            out.add(new DiffLine(DiffLine.Kind.CONTEXT, old[k]));
        }
        return out;
    }

    /*
     * Compares old[oldFrom, oldTo) with now[nowFrom, nowTo). Past the cell budget the table is not built and
     * the whole stretch reads as removed and then added, which is still true, only coarser: a huge rewrite
     * must not cost the server tens of megabytes of table for a view.
     */
    private static void diffMiddle(final String[] old, final int oldFrom, final int oldTo, final String[] now,
                                   final int nowFrom, final int nowTo, final List<DiffLine> out) {
        final int oldCount = oldTo - oldFrom;
        final int nowCount = nowTo - nowFrom;
        if ((long) (oldCount + 1) * (nowCount + 1) > MAX_DIFF_CELLS) {
            for (int i = oldFrom; i < oldTo; i++) {
                out.add(new DiffLine(DiffLine.Kind.REMOVED, old[i]));
            }
            for (int j = nowFrom; j < nowTo; j++) {
                out.add(new DiffLine(DiffLine.Kind.ADDED, now[j]));
            }
            return;
        }
        final int[][] common = longestCommon(old, oldFrom, oldTo, now, nowFrom, nowTo);
        int i = 0;
        int j = 0;
        while (i < oldCount && j < nowCount) {
            if (old[oldFrom + i].equals(now[nowFrom + j])) {
                out.add(new DiffLine(DiffLine.Kind.CONTEXT, old[oldFrom + i]));
                i++;
                j++;
            } else if (common[i + 1][j] >= common[i][j + 1]) {
                out.add(new DiffLine(DiffLine.Kind.REMOVED, old[oldFrom + i]));
                i++;
            } else {
                out.add(new DiffLine(DiffLine.Kind.ADDED, now[nowFrom + j]));
                j++;
            }
        }
        while (i < oldCount) {
            out.add(new DiffLine(DiffLine.Kind.REMOVED, old[oldFrom + i++]));
        }
        while (j < nowCount) {
            out.add(new DiffLine(DiffLine.Kind.ADDED, now[nowFrom + j++]));
        }
    }

    /** The table behind the comparison: how many lines the two stretches still have in common from each point on. */
    private static int[][] longestCommon(final String[] old, final int oldFrom, final int oldTo,
                                         final String[] now, final int nowFrom, final int nowTo) {
        final int oldCount = oldTo - oldFrom;
        final int nowCount = nowTo - nowFrom;
        final int[][] table = new int[oldCount + 1][nowCount + 1];
        for (int i = oldCount - 1; i >= 0; i--) {
            for (int j = nowCount - 1; j >= 0; j--) {
                table[i][j] = old[oldFrom + i].equals(now[nowFrom + j])
                        ? table[i + 1][j + 1] + 1
                        : Math.max(table[i + 1][j], table[i][j + 1]);
            }
        }
        return table;
    }

    private int indexOf(final String file) {
        return files.indexOf(file);
    }
}
