/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.jstech.core.guide.ReaderMarks;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.text.TextBounds;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/**
 * What a reader keeps of the manuals, on this client's disk. Of each manual, whichever book they read it in: the
 * entries they have seen, so the contents say what is new since. Of each copy of it, by the number the world gave it
 * ({@code ManualCopies}), left in that book and no other: their bookmarks, each a ribbon of a colour hanging over its
 * page, and the notes they wrote in pages' margins. A manual read with no book of it at hand, from an item's page say,
 * keeps its bookmarks and notes by the manual's id. A page is kept as where it stands in its entry, section or chapter
 * ({@link ManualPlaces.Place}), so a mark stays on its words when a resource pack or another language lays the pages
 * out differently.
 */
public final class ManualMarks {

    /** How many colours the ribbons come in. */
    public static final int COLOURS = 3;
    /** The most bookmarks a manual keeps. */
    public static final int MOST_BOOKMARKS = 8;
    /** The longest note, in characters. */
    public static final int MOST_NOTE = 160;

    private static final Logger LOGGER = CoreLogs.GUIDE.logger();
    private static final String FOLDER = "jstech";
    private static final String FILE = "manual_marks.json";
    private static final String SEEN = "seen";
    private static final String BOOKMARKS = "bookmarks";
    private static final String NOTES = "notes";
    private static final String AT = "at";
    private static final String PAGES = "pages";
    private static final String COLOUR = "colour";
    private static final String TEXT = "text";
    private static final String HANDED_OVER = "handed_over";
    /* How long a file held by another program is left alone before it is tried again. */
    private static final long RETRY_MILLIS = 5000L;

    private static final Map<String, Kept> KEPT = new HashMap<>();
    private static boolean read;
    private static long retryAt;

    private ManualMarks() {
    }

    /**
     * Whether the manual of that id was ever opened on this client, so what it held then is known. While what the disk
     * holds cannot be read it is taken to have been, so its reader is not said to have seen everything in it.
     */
    public static synchronized boolean opened(final String manual) {
        readOnce();
        return !read || KEPT.containsKey(manual);
    }

    /** The entries of the manual of that id the reader has seen. */
    public static synchronized Set<String> seen(final String manual) {
        readOnce();
        final Kept kept = KEPT.get(manual);
        return kept == null ? Set.of() : Set.copyOf(kept.seen);
    }

    /** Notes the entries as seen, and writes the disk when one was not. */
    public static synchronized void see(final String manual, final Collection<String> entries) {
        readOnce();
        final boolean known = KEPT.containsKey(manual);
        final Kept kept = KEPT.computeIfAbsent(manual, id -> new Kept());
        if (kept.seen.addAll(entries) || !known) {
            write();
        }
    }

    /**
     * Hands the bookmarks and notes kept by a manual's id to the first copy of it that is opened: they were left in it
     * when every book of a manual shared them, or before its reader had a book of it. No other copy is given them.
     */
    public static synchronized void handOver(final String manual, final String copy) {
        readOnce();
        final Kept loose = KEPT.get(manual);
        if (!read || loose == null || loose.handedOver || loose.bookmarks.isEmpty() && loose.notes.isEmpty()) {
            return;
        }
        loose.handedOver = true;
        final Kept kept = KEPT.computeIfAbsent(copy, id -> new Kept());
        for (final Bookmark bookmark : loose.bookmarks) {
            if (kept.bookmarks.size() < MOST_BOOKMARKS
                    && kept.bookmarks.stream().noneMatch(one -> one.place().equals(bookmark.place()))) {
                kept.bookmarks.add(bookmark);
            }
        }
        loose.notes.forEach(kept.notes::putIfAbsent);
        write();
    }

    /** The bookmarks of that book, a copy's number or a manual's id, in the order they were made. */
    public static synchronized List<Bookmark> bookmarks(final String book) {
        readOnce();
        final Kept kept = KEPT.get(book);
        return kept == null ? List.of() : List.copyOf(kept.bookmarks);
    }

    /**
     * Marks the page at {@code place} with a ribbon of the colour the fewest wear; nothing when it is marked already or
     * the book holds as many bookmarks as it keeps.
     *
     * @return the page's bookmark, made now or before; none when there is no room for one
     */
    public static synchronized Optional<Bookmark> mark(final String book, final ManualPlaces.Place place) {
        readOnce();
        final Kept kept = KEPT.computeIfAbsent(book, id -> new Kept());
        for (final Bookmark bookmark : kept.bookmarks) {
            if (bookmark.place().equals(place)) {
                return Optional.of(bookmark);
            }
        }
        if (kept.bookmarks.size() >= MOST_BOOKMARKS) {
            return Optional.empty();
        }
        final Bookmark made = new Bookmark(place, ReaderMarks.nextColour(kept.bookmarks.stream()
                .map(Bookmark::colour).toList(), COLOURS));
        kept.bookmarks.add(made);
        write();
        return Optional.of(made);
    }

    /** Takes the bookmark off the page at {@code place}, if it has one. */
    public static synchronized void unmark(final String book, final ManualPlaces.Place place) {
        readOnce();
        final Kept kept = KEPT.get(book);
        if (kept != null && kept.bookmarks.removeIf(bookmark -> bookmark.place().equals(place))) {
            write();
        }
    }

    /** The note written on the page at {@code place}, if any. */
    public static synchronized Optional<String> note(final String book, final ManualPlaces.Place place) {
        readOnce();
        final Kept kept = KEPT.get(book);
        return kept == null ? Optional.empty() : Optional.ofNullable(kept.notes.get(place));
    }

    /** Writes {@code text} on the page at {@code place}, cut to the longest a note is; nothing written takes it off. */
    public static synchronized void write(final String book, final ManualPlaces.Place place, final String text) {
        readOnce();
        final Kept kept = KEPT.computeIfAbsent(book, id -> new Kept());
        final String written = TextBounds.clip(withoutHalves(text.strip()), MOST_NOTE);
        final String before = written.isEmpty() ? kept.notes.remove(place) : kept.notes.put(place, written);
        if (!written.equals(before)) {
            write();
        }
    }

    /** Forgets that the reader saw an entry, as when it came into the book after they read it (client tests do). */
    public static synchronized void unsee(final String manual, final String entry) {
        readOnce();
        final Kept kept = KEPT.get(manual);
        if (kept != null && kept.seen.remove(entry)) {
            write();
        }
    }

    /** Forgets the manual of that id, as a reader who never opened it (client tests do). */
    public static synchronized void forget(final String manual) {
        readOnce();
        if (KEPT.remove(manual) != null) {
            write();
        }
    }

    /** Forgets what is held and reads the disk again, as a game opened anew would (client tests do). */
    public static synchronized void readAgain() {
        KEPT.clear();
        read = false;
        retryAt = 0L;
        readOnce();
    }

    /* The words without the halves of characters that lost their other half, which no file can be written with. */
    private static String withoutHalves(final String text) {
        final StringBuilder whole = new StringBuilder(text.length());
        text.codePoints().filter(point -> point < Character.MIN_SURROGATE || point > Character.MAX_SURROGATE)
                .forEach(whole::appendCodePoint);
        return whole.toString();
    }

    /*
     * Reads the disk the first time anything is asked. While the file is held by another program nothing in it is
     * known: it is tried again a little later, and what the reader marks in the meantime joins it then.
     */
    private static void readOnce() {
        if (read || Util.getMillis() < retryAt) {
            return;
        }
        final Path file = path();
        final JsonObject all;
        try {
            all = ReaderFile.read(file);
        } catch (final IOException held) {
            retryAt = Util.getMillis() + RETRY_MILLIS;
            LOGGER.warn("The manuals' bookmarks and notes cannot be read from {} now; they are tried again", file,
                    held);
            return;
        }
        read = true;
        final boolean marked = !KEPT.isEmpty();
        boolean spoiled = false;
        for (final Map.Entry<String, JsonElement> manual : all.entrySet()) {
            try {
                final Kept kept = Kept.read(manual.getValue().getAsJsonObject());
                final Kept since = KEPT.put(manual.getKey(), kept);
                if (since != null) {
                    kept.join(since);
                }
            } catch (final RuntimeException notMarks) {
                // One manual's marks spoiled by hand lose that manual's alone.
                spoiled = true;
                LOGGER.warn("The bookmarks and notes of {} could not be read from {}", manual.getKey(), file, notMarks);
            }
        }
        if (spoiled) {
            try {
                ReaderFile.keepCopy(file);
            } catch (final IOException cannotCopy) {
                LOGGER.warn("{} could not be copied before it is written again", file, cannotCopy);
            }
        }
        if (marked) {
            write();
        }
    }

    /* Nothing is written over a file that has not been read: it would lose what every other manual keeps in it. */
    private static void write() {
        if (!read) {
            return;
        }
        final JsonObject all = new JsonObject();
        KEPT.forEach((manual, kept) -> all.add(manual, kept.json()));
        final Path file = path();
        try {
            ReaderFile.write(file, all);
        } catch (final IOException e) {
            LOGGER.warn("The manuals' bookmarks and notes could not be written to {}", file, e);
        }
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve(FOLDER).resolve(FILE);
    }

    /**
     * A page marked with a ribbon.
     *
     * @param place  where the page stands
     * @param colour the ribbon's colour, from 0
     */
    public record Bookmark(ManualPlaces.Place place, int colour) {
    }

    /* What one manual keeps. */
    private static final class Kept {

        private final Set<String> seen = new LinkedHashSet<>();
        private final List<Bookmark> bookmarks = new ArrayList<>();
        private final Map<ManualPlaces.Place, String> notes = new LinkedHashMap<>();
        /* Of a manual's id: whether a copy of it was given what is kept here. */
        private boolean handedOver;

        private static Kept read(final JsonObject json) {
            final Kept kept = new Kept();
            kept.handedOver = json.has(HANDED_OVER) && json.get(HANDED_OVER).getAsBoolean();
            if (json.has(SEEN) && json.get(SEEN).isJsonArray()) {
                json.getAsJsonArray(SEEN).forEach(entry -> kept.seen.add(entry.getAsString()));
            }
            if (json.has(BOOKMARKS) && json.get(BOOKMARKS).isJsonArray()) {
                for (final JsonElement one : json.getAsJsonArray(BOOKMARKS)) {
                    final JsonObject bookmark = one.getAsJsonObject();
                    kept.bookmarks.add(new Bookmark(place(bookmark), Math.floorMod(bookmark.get(COLOUR).getAsInt(),
                            COLOURS)));
                }
            }
            if (json.has(NOTES) && json.get(NOTES).isJsonArray()) {
                for (final JsonElement one : json.getAsJsonArray(NOTES)) {
                    final JsonObject note = one.getAsJsonObject();
                    kept.notes.put(place(note), note.get(TEXT).getAsString());
                }
            }
            return kept;
        }

        /* Takes in what was marked while these could not be read. */
        private void join(final Kept since) {
            this.seen.addAll(since.seen);
            for (final Bookmark bookmark : since.bookmarks) {
                if (this.bookmarks.size() < MOST_BOOKMARKS
                        && this.bookmarks.stream().noneMatch(one -> one.place().equals(bookmark.place()))) {
                    this.bookmarks.add(bookmark);
                }
            }
            this.notes.putAll(since.notes);
        }

        private static ManualPlaces.Place place(final JsonObject json) {
            return new ManualPlaces.Place(json.has(AT) ? json.get(AT).getAsString() : "",
                    json.has(PAGES) ? json.get(PAGES).getAsInt() : 0);
        }

        private JsonObject json() {
            final JsonObject json = new JsonObject();
            final JsonArray seenJson = new JsonArray();
            this.seen.forEach(seenJson::add);
            json.add(SEEN, seenJson);
            final JsonArray bookmarksJson = new JsonArray();
            for (final Bookmark bookmark : this.bookmarks) {
                final JsonObject one = at(bookmark.place());
                one.addProperty(COLOUR, bookmark.colour());
                bookmarksJson.add(one);
            }
            json.add(BOOKMARKS, bookmarksJson);
            final JsonArray notesJson = new JsonArray();
            this.notes.forEach((place, text) -> {
                final JsonObject one = at(place);
                one.addProperty(TEXT, text);
                notesJson.add(one);
            });
            json.add(NOTES, notesJson);
            if (this.handedOver) {
                json.addProperty(HANDED_OVER, true);
            }
            return json;
        }

        private static JsonObject at(final ManualPlaces.Place place) {
            final JsonObject json = new JsonObject();
            json.addProperty(AT, place.target());
            json.addProperty(PAGES, place.pagesIn());
            return json;
        }
    }
}
