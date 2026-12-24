/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * A file a program opened, as C's FILE is, held by the program as one of its own objects.
 *
 * <p>Opening it reads what it holds into the program, and everything after that is the program's own: a line, a
 * value or a character read from where it is up to, text written there, the place moved. Nothing reaches the disk
 * until the file is closed, or until the program ends with it still open, which is when what was written is written.
 * Being an object of the program's, it is kept with the program when the world is saved, open and all.
 *
 * <p>The way it was opened says what may be done with it, as C's modes do: {@code "r"} reads a file that has to be
 * there, {@code "w"} writes one from nothing, {@code "a"} adds at its end, and each with a {@code +} does both. The
 * letters C allows for binary and text files are read and mean nothing, since every file here is text.
 */
@TextHolder
public final class OpenFile {

    /** The type a file a program opened has, named as C names it. */
    public static final String TYPE = "FILE";

    private static final String PATH = "Path";
    private static final String MODE = "Mode";
    private static final String TEXT = "Text";
    private static final String AT = "At";
    private static final String CHANGED = "Changed";
    private static final String OPEN = "Open";
    /* What was written at the end since the text was last put together, a piece each, and how many letters it is. */
    private static final String ADDED = "Added";
    private static final String ADDED_LENGTH = "AddedLength";

    private static final TextKey CLOSED = TextKey.of("jsc.vm.open_file.closed", "'%s' is closed");
    private static final TextKey NOT_READ = TextKey.of("jsc.vm.open_file.not_read",
            "'%s' was opened with \"%s\", which does not read");
    private static final TextKey NOT_WRITTEN = TextKey.of("jsc.vm.open_file.not_written",
            "'%s' was opened with \"%s\", which does not write");

    private OpenFile() {
    }

    /**
     * The mode a program asked for, as this runtime reads it: {@code r}, {@code w} or {@code a}, with a {@code +} or
     * without, the binary and text letters left out; null when it is none of those.
     */
    public static String mode(final String asked) {
        final String mode = asked == null ? "" : asked.replace("b", "").replace("t", "");
        return switch (mode) {
            case "r", "w", "a", "r+", "w+", "a+" -> mode;
            default -> null;
        };
    }

    /** Whether a file opened that way has to be there already. */
    public static boolean needsFile(final String mode) {
        return mode.startsWith("r");
    }

    /** Whether a file opened that way starts from nothing, whatever it held. */
    public static boolean startsEmpty(final String mode) {
        return mode.startsWith("w");
    }

    /**
     * A file as it is opened, holding {@code text}: where it is up to is its start, or its end for one opened to add
     * to it.
     */
    public static Values.Obj opened(final String path, final String mode, final String text) {
        final Values.Obj file = new Values.Obj(TYPE);
        file.set(PATH, path);
        file.set(MODE, mode);
        file.set(TEXT, text);
        file.set(AT, mode.startsWith("a") ? text.length() : 0);
        file.set(CHANGED, false);
        file.set(OPEN, true);
        return file;
    }

    /** Whether that is a file a program opened and has not closed. */
    public static boolean isOpen(final Object value) {
        return value instanceof Values.Obj file && TYPE.equals(file.type()) && Boolean.TRUE.equals(file.get(OPEN));
    }

    /** Where the file came from, which it goes back to when it is closed. */
    public static String path(final Values.Obj file) {
        return String.valueOf(file.get(PATH));
    }

    /** What the file holds now, written to and all. */
    public static String text(final Values.Obj file) {
        final String text = String.valueOf(file.get(TEXT));
        if (addedLength(file) == 0) {
            return text;
        }
        final StringBuilder whole = new StringBuilder(length(file)).append(text);
        added(file).items().forEach(whole::append);
        return whole.toString();
    }

    /** Whether anything was written to it since it was opened, and so has to be written back. */
    public static boolean changed(final Values.Obj file) {
        return Boolean.TRUE.equals(file.get(CHANGED)) || startsEmpty(mode(file));
    }

    /** Closes it: nothing more can be done with it, and a second close is nothing. */
    public static void close(final Values.Obj file) {
        file.set(OPEN, false);
    }

    /** The next line, without its line break, into {@code into}; false at the end, with nothing read. */
    static boolean readLine(final Process process, final Values.Obj file, final Object[] into, final int line) {
        final String text = readable(process, file, line);
        final int at = at(file);
        if (at >= text.length()) {
            into[0] = process.text("", line);
            return false;
        }
        final int end = text.indexOf('\n', at);
        into[0] = process.text(text.substring(at, end < 0 ? text.length() : end), line);
        file.set(AT, end < 0 ? text.length() : end + 1);
        return true;
    }

    /** The next character, or -1 at the end, as C's EOF is. */
    static int read(final Process process, final Values.Obj file, final int line) {
        final String text = readable(process, file, line);
        final int at = at(file);
        if (at >= text.length()) {
            return -1;
        }
        file.set(AT, at + 1);
        return text.charAt(at);
    }

    /**
     * The next value of {@code kind}, read from where the file is up to as scanf reads one; null when what is there is
     * not one, and then the file is left where it was, as C leaves it.
     */
    static Object scan(final Process process, final Values.Obj file, final String kind, final int line) {
        final String text = readable(process, file, line);
        final int at = at(file);
        if (at >= text.length()) {
            return null;
        }
        final ScanReading.Found read = ScanReading.in(kind, text, at);
        if (read.value() == null) {
            return null;
        }
        process.heap0().worked(read.end() - at, line);
        file.set(AT, read.end());
        return read.value() instanceof String word ? process.text(word, line) : read.value();
    }

    /**
     * Writes {@code piece} where the file is up to, over what was there, or at its end for one opened to add to it,
     * as C writes.
     */
    static void write(final Process process, final Values.Obj file, final String piece, final int line) {
        open(file, line);
        final String mode = mode(file);
        if ("r".equals(mode)) {
            throw new Halt(Halt.Reason.REFUSED, line, NOT_WRITTEN.with(path(file), mode), Halt.Thrown.IO);
        }
        final int end = length(file);
        final int at = mode.startsWith("a") ? end : Math.min(at(file), end);
        if (at == end) {
            // Most of what is written goes at the end, where a piece is added without the rest being copied.
            add(process, file, piece, line);
        } else {
            final String text = together(process, file, line);
            final String after = text.substring(Math.min(text.length(), at + piece.length()));
            replace(process, file, text.substring(0, at) + piece + after, line);
        }
        file.set(AT, at + piece.length());
        file.set(CHANGED, true);
    }

    /** Moves where the file is up to, kept between its start and its end. */
    static void seek(final Values.Obj file, final int place, final int line) {
        open(file, line);
        file.set(AT, Math.max(0, Math.min(length(file), place)));
    }

    /** Where the file is up to, in characters from its start. */
    static int position(final Values.Obj file, final int line) {
        open(file, line);
        return at(file);
    }

    /** Whether the file is up to its end, with nothing more to read. */
    static boolean atEnd(final Values.Obj file, final int line) {
        open(file, line);
        return at(file) >= length(file);
    }

    private static String readable(final Process process, final Values.Obj file, final int line) {
        open(file, line);
        final String mode = mode(file);
        if ("w".equals(mode) || "a".equals(mode)) {
            throw new Halt(Halt.Reason.REFUSED, line, NOT_READ.with(path(file), mode), Halt.Thrown.IO);
        }
        return together(process, file, line);
    }

    /* A halt for a file that is closed. */
    private static void open(final Values.Obj file, final int line) {
        if (!Boolean.TRUE.equals(file.get(OPEN))) {
            throw new Halt(Halt.Reason.REFUSED, line, CLOSED.with(path(file)), Halt.Thrown.IO);
        }
    }

    /* Puts a piece at the end, on the program's heap as its own text and a place among the others. */
    private static void add(final Process process, final Values.Obj file, final String piece, final int line) {
        if (piece.isEmpty()) {
            return;
        }
        final Heap heap = process.heap0();
        Values.ListValue added = added(file);
        if (added == null) {
            added = heap.allocate(new Values.ListValue(), Heap.HEADER, line);
            file.set(ADDED, added);
        }
        final List<Object> pieces = added.items();
        String last = heap.text(piece, line);
        /*
         * A piece takes in the one before it when it is as long, so a file written a letter at a time is a few pieces
         * rather than as many as it has letters, each letter copied a handful of times however long the file gets.
         */
        while (!pieces.isEmpty() && pieces.getLast() instanceof String before && before.length() <= last.length()) {
            final String joined = heap.text(before + last, line);
            heap.release(before);
            heap.release(last);
            pieces.removeLast();
            last = joined;
        }
        pieces.add(last);
        heap.resize(added, added.bytes(), line);
        file.set(ADDED_LENGTH, addedLength(file) + piece.length());
    }

    /* The whole text as one, what was written at its end put together with it first. */
    private static String together(final Process process, final Values.Obj file, final int line) {
        if (addedLength(file) > 0) {
            replace(process, file, text(file), line);
        }
        return (String) file.get(TEXT);
    }

    /*
     * The file's text made another. The one it replaces and the pieces that were at its end are the runtime's own,
     * which the program cannot reach, so their cost goes with them; the heap holds things by identity, so only those
     * very copies are let go of.
     */
    private static void replace(final Process process, final Values.Obj file, final String whole, final int line) {
        final Heap heap = process.heap0();
        final Object before = file.get(TEXT);
        file.set(TEXT, heap.text(whole, line));
        heap.release(before);
        final Values.ListValue added = added(file);
        if (added != null) {
            added.items().forEach(heap::release);
            added.items().clear();
            heap.resize(added, added.bytes(), line);
            file.set(ADDED_LENGTH, 0);
        }
    }

    private static int length(final Values.Obj file) {
        return String.valueOf(file.get(TEXT)).length() + addedLength(file);
    }

    /* The pieces written at the end, or null for a file nothing was added to. */
    private static Values.ListValue added(final Values.Obj file) {
        return file.get(ADDED) instanceof Values.ListValue pieces ? pieces : null;
    }

    private static int addedLength(final Values.Obj file) {
        return Numbers.toInt(file.get(ADDED_LENGTH));
    }

    private static String mode(final Values.Obj file) {
        return String.valueOf(file.get(MODE)).toLowerCase(Locale.ROOT);
    }

    private static int at(final Values.Obj file) {
        return Numbers.toInt(file.get(AT));
    }
}
