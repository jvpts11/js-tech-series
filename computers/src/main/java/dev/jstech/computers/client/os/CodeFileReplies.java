/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.files.FileUnansweredPayload;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Where a file the server sent back belongs, when more than one window could have asked for it.
 *
 * <p>The Editor and the file explorer each kept the one instance of themselves and took whatever
 * arrived, which worked while they were the only two. A code editor asks for the same things, so an
 * answer meant for it would have landed in the Editor's buffer and quietly replaced what the player had
 * open there.
 *
 * <p>An editor says here what it is waiting for, by name, before it asks. An answer is handed over only
 * when it is the answer to that question; anything else falls through to the explorer and the Editor
 * exactly as it did before. Waiting on a name rather than on the next reply matters because the two ask
 * for different things at the same time: a listing the explorer wanted must never satisfy an editor
 * that asked about another folder, or the editor takes an answer that was not its and the explorer is
 * left with none.
 */
public final class CodeFileReplies {

    /** A window that asked the server for something on the disk. */
    public interface IReader {

        /** The file it asked to open. */
        default void onContent(String path, String content, boolean exists) {
        }

        /**
         * The file is there but is past what a packet may carry, so nothing came with it.
         *
         * <p>A window that can save has to answer this, or it shows an empty page and saving that page
         * writes the real file away. Doing nothing leaves the window as it was, which is the safe default
         * for one that only reads.
         */
        default void onContentTooLarge(String path) {
        }

        /** The folder it asked to list. */
        default void onListing(DiskFilesPayload listing) {
        }

        /** The whole folder it asked to read. */
        default void onFolder(FolderContentPayload folder) {
        }

        /** What came of the save it asked for. */
        default void onSaved(boolean ok, Text message) {
        }
    }

    /** A window waiting to hear how its save went, and when it asked. */
    private record Saving(IReader reader, long askedAt) {
    }

    /** A window waiting for one particular file, listing or whole folder, by its path, and when it asked. */
    private record Reading(IReader reader, String about, long askedAt) {
    }

    /* Who stands in for a window that closed while its answer was on its way: the answer still has to be taken. */
    private static final IReader GONE = new IReader() {
    };
    /* How long an answer is waited for before it is taken as never to come, in milliseconds. */
    private static final long ANSWER_WAIT_MS = 30_000L;
    /* The saves asked for, the oldest first: the server answers them in the order they were asked. */
    private static final List<Saving> SAVES = new ArrayList<>();
    /*
     * The files, the listings and the whole folders asked for, the oldest first. Several can be waited on at once, a
     * studio reading its project while the player opens a picture beside it, and the server answers them in the order
     * they were asked, so each answer goes to the first that asked for that path and has not heard yet.
     */
    private static final List<Reading> CONTENTS = new ArrayList<>();
    private static final List<Reading> LISTINGS = new ArrayList<>();
    private static final List<Reading> FOLDERS = new ArrayList<>();

    private CodeFileReplies() {
    }

    /**
     * Says a window is about to ask for the content of {@code path}. A window that asks again for a file it is still
     * waiting for waits for it once, so a file clicked twice opens once.
     */
    public static void expectContent(final IReader reader, final String path) {
        final long now = System.currentTimeMillis();
        CONTENTS.removeIf(waiting -> now - waiting.askedAt() > ANSWER_WAIT_MS);
        for (int i = 0; i < CONTENTS.size(); i++) {
            if (CONTENTS.get(i).reader() == reader && CONTENTS.get(i).about().equals(path)) {
                CONTENTS.set(i, new Reading(reader, path, now));
                return;
            }
        }
        CONTENTS.add(new Reading(reader, path, now));
    }

    /** Says a window is about to ask for the listing of {@code dir}. */
    public static void expectListing(final IReader reader, final String dir) {
        LISTINGS.add(new Reading(reader, dir, System.currentTimeMillis()));
    }

    /** Says a window is about to ask for everything in {@code dir}. */
    public static void expectFolder(final IReader reader, final String dir) {
        FOLDERS.add(new Reading(reader, dir, System.currentTimeMillis()));
    }

    /**
     * Says a window is about to ask for a file to be saved.
     *
     * <p>The reply says only whether it worked, so there is nothing to match it against; the server answers
     * the saves in the order they were asked, so each answer goes to the window that asked first and has not
     * heard yet. Two windows saving at once, a code editor and the desktop packing a file, each hear their own.
     */
    public static void expectSaved(final IReader reader) {
        SAVES.add(new Saving(reader, System.currentTimeMillis()));
    }

    /**
     * Says a file is about to be saved that no window waits to hear of, a build's output or a list of recent folders.
     * The server answers for it all the same, and that answer must not be taken for the one of the save sent next.
     */
    public static void expectSavedUnheard() {
        expectSaved(GONE);
    }

    /** Stops a window that is closing from being handed anything it asked for. */
    public static void forget(final IReader reader) {
        // What it asked for keeps its place, so the answers after its own still reach whoever asked for them.
        SAVES.replaceAll(saving -> saving.reader() == reader ? new Saving(GONE, saving.askedAt()) : saving);
        forget(CONTENTS, reader);
        forget(LISTINGS, reader);
        forget(FOLDERS, reader);
    }

    /** Delivers a file's content, and says whether it was the one somebody was waiting for. */
    public static boolean content(final String path, final String text, final boolean exists) {
        return content(path, text, exists, false);
    }

    /** The same, for a file the machine could not hand over because of its size. */
    public static boolean content(final String path, final String text, final boolean exists,
                                  final boolean tooLarge) {
        final IReader reader = firstFor(CONTENTS, path);
        if (reader == null) {
            return false;
        }
        if (tooLarge) {
            reader.onContentTooLarge(path);
        } else {
            reader.onContent(path, text, exists);
        }
        return true;
    }

    /** Delivers a folder listing, and says whether it was the one somebody was waiting for. */
    public static boolean listing(final DiskFilesPayload payload) {
        final IReader reader = firstFor(LISTINGS, payload.dir());
        if (reader == null) {
            return false;
        }
        reader.onListing(payload);
        return true;
    }

    /** Delivers a whole folder, and says whether it was the one somebody was waiting for. */
    public static boolean folder(final FolderContentPayload payload) {
        final IReader reader = firstFor(FOLDERS, payload.dir());
        if (reader == null) {
            return false;
        }
        reader.onFolder(payload);
        return true;
    }

    /**
     * Takes note that a file, a listing or a folder is not going to come: whoever asked first for it was refused, and
     * keeps its place no longer, so the next answer about it goes to the window that asked after.
     */
    public static void unanswered(final FileUnansweredPayload payload) {
        switch (payload.asked()) {
            case FileUnansweredPayload.CONTENT -> firstFor(CONTENTS, payload.about());
            case FileUnansweredPayload.LISTING -> firstFor(LISTINGS, payload.about());
            case FileUnansweredPayload.FOLDER -> firstFor(FOLDERS, payload.about());
            default -> {
                // Nothing else is asked by a path.
            }
        }
    }

    /** Delivers the result of a save, and says whether anyone was waiting for it. */
    public static boolean saved(final boolean ok, final Text message) {
        // A save the server never answered, its window gone from the machine's screen, holds no place for long.
        final long now = System.currentTimeMillis();
        SAVES.removeIf(saving -> now - saving.askedAt() > ANSWER_WAIT_MS);
        if (SAVES.isEmpty()) {
            return false;
        }
        final IReader reader = SAVES.removeFirst().reader();
        if (reader == GONE) {
            return false;
        }
        reader.onSaved(ok, message);
        return true;
    }

    /*
     * Whoever asked first for {@code about} and has not heard yet, taken off the list; null when nobody did, or when
     * whoever did has closed since. One the server never answered holds no place for long.
     */
    @Nullable
    private static IReader firstFor(final List<Reading> asked, final String about) {
        final long now = System.currentTimeMillis();
        asked.removeIf(reading -> now - reading.askedAt() > ANSWER_WAIT_MS);
        for (int i = 0; i < asked.size(); i++) {
            if (asked.get(i).about().equals(about)) {
                final IReader reader = asked.remove(i).reader();
                return reader == GONE ? null : reader;
            }
        }
        return null;
    }

    private static void forget(final List<Reading> asked, final IReader reader) {
        asked.replaceAll(reading -> reading.reader() == reader
                ? new Reading(GONE, reading.about(), reading.askedAt()) : reading);
    }
}
