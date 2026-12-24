/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.jstech.core.log.CoreLogs;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/**
 * Where the player left each copy of a manual, by the number the world gave it ({@code ManualCopies}), kept on this
 * client's disk so a book opens again where it was closed, the game closed and opened in between, and no other book of
 * the same manual does. A place is the entry, section or chapter whose pages were open and how many pages into it,
 * rather than a page's number, so the book still opens at the right words when a resource pack or another language
 * lays its pages out differently; a book closed at its cover opens at its cover.
 */
public final class ManualPlaces {

    private static final Logger LOGGER = CoreLogs.GUIDE.logger();
    private static final String FOLDER = "jstech";
    private static final String FILE = "manuals.json";
    private static final String AT = "at";
    private static final String PAGES = "pages";
    /* What stands in a manual's id, namespace:path, and in no copy's number. */
    private static final char OF_A_MANUAL = ':';
    /* How long a file held by another program is left alone before it is tried again. */
    private static final long RETRY_MILLIS = 5000L;

    /* The most copies kept, the ones put down longest ago forgotten first: worlds come and go, and their books. */
    private static final int MOST_COPIES = 1024;

    /* By the copy's number, the one put down longest ago first. */
    private static final Map<String, Place> PLACES = new LinkedHashMap<>();
    private static boolean read;
    private static long retryAt;

    private ManualPlaces() {
    }

    /** Where the copy of that number was left, if it was ever closed on this client. */
    public static synchronized Optional<Place> of(final String copy) {
        readOnce();
        return Optional.ofNullable(PLACES.get(copy));
    }

    /** Keeps where the copy of that number was left, and writes it to the disk at once. */
    public static synchronized void leave(final String copy, final Place place) {
        readOnce();
        final Place before = PLACES.remove(copy);
        PLACES.put(copy, place);
        while (PLACES.size() > MOST_COPIES) {
            PLACES.remove(PLACES.keySet().iterator().next());
        }
        if (!place.equals(before)) {
            write();
        }
    }

    /** Forgets what is held and reads the disk again, as a game opened anew would (client tests do). */
    public static synchronized void readAgain() {
        PLACES.clear();
        read = false;
        retryAt = 0L;
        readOnce();
    }

    /*
     * Reads the disk the first time anything is asked. While the file is held by another program nothing in it is
     * known: it is tried again a little later, and the books closed in the meantime join it then.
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
            LOGGER.warn("Where the manuals were left cannot be read from {} now; it is tried again", file, held);
            return;
        }
        read = true;
        // The books closed while the file could not be read were put down last, so they stand after the file's.
        final Map<String, Place> since = new LinkedHashMap<>(PLACES);
        PLACES.clear();
        for (final Map.Entry<String, JsonElement> copy : all.entrySet()) {
            if (copy.getKey().indexOf(OF_A_MANUAL) >= 0) {
                // Kept by an earlier version for every book of a manual at once, whichever it was: no book's own.
                continue;
            }
            try {
                final JsonObject place = copy.getValue().getAsJsonObject();
                PLACES.put(copy.getKey(), new Place(place.has(AT) ? place.get(AT).getAsString() : "",
                        place.has(PAGES) ? place.get(PAGES).getAsInt() : 0));
            } catch (final RuntimeException notAPlace) {
                // One place spoiled by hand only sends that book back to its cover.
                LOGGER.warn("Where the book {} was left could not be read from {}", copy.getKey(), file, notAPlace);
            }
        }
        since.forEach((copy, place) -> {
            PLACES.remove(copy);
            PLACES.put(copy, place);
        });
        if (!since.isEmpty()) {
            write();
        }
    }

    /* Nothing is written over a file that has not been read: it would lose where every other book was left. */
    private static void write() {
        if (!read) {
            return;
        }
        final JsonObject all = new JsonObject();
        PLACES.forEach((copy, place) -> {
            final JsonObject written = new JsonObject();
            written.addProperty(AT, place.target());
            written.addProperty(PAGES, place.pagesIn());
            all.add(copy, written);
        });
        final Path file = path();
        try {
            ReaderFile.write(file, all);
        } catch (final IOException e) {
            LOGGER.warn("Where the manuals were left could not be written to {}", file, e);
        }
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve(FOLDER).resolve(FILE);
    }

    /**
     * Where a manual was left.
     *
     * @param target  the entry, section or chapter whose pages were open, or empty for the cover
     * @param pagesIn how many pages past where it starts
     */
    public record Place(String target, int pagesIn) {

        /** A book closed at its cover. */
        public static final Place COVER = new Place("", 0);

        public Place {
            target = target == null ? "" : target;
            pagesIn = Math.max(0, pagesIn);
        }

        /** Whether the book was closed at its cover. */
        public boolean cover() {
            return this.target.isEmpty();
        }
    }
}
