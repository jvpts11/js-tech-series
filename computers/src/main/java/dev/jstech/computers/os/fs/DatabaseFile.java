/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A file a network engine keeps a database in, on a server's disk (computers/docs/design/databases.md): a data file, a
 * log or a control file, of the database it names, weighing on its disk what the engine has written into it, whatever
 * its name and extension (Midsoft's {@code .mdf}, NextgreIQL's segments, YourIQL's {@code .ibd}, the Prophet Database's
 * {@code .dbf}). The file holds only what it is; what the database holds is kept by the world, so a new Mainframe finds
 * its databases again by these files on its servers.
 *
 * <p>Pure: no part of the game.
 *
 * @param database the database it belongs to
 * @param name     the database's name
 * @param kind     what it holds of the database
 * @param bytes    what it weighs on its disk
 */
public record DatabaseFile(UUID database, String name, Kind kind, long bytes) {

    /* The first line of every database file, which tells one from any other text. */
    private static final String HEADER = "-- IQL database file";

    /** What a database file holds. */
    public enum Kind implements IStableName {
        /** Rows, items' records and kept files. */
        DATA("data"),
        /** Each change, until a checkpoint or a backup empties it. */
        LOG("log"),
        /** The database's own definitions, the Prophet Database's control file. */
        CONTROL("control");

        private final String name;

        private static final StableNames<Kind> NAMES = StableNames.of(Kind.class);

        Kind(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return name;
        }
    }

    /** The file's text: what it is, of which database, and what it weighs. */
    public String write() {
        return HEADER + "\ndatabase=" + database + "\nname=" + name + "\nkind=" + kind.serializedName() + "\nbytes="
                + bytes + "\n";
    }

    /** A database file read back from its text; null for any other text. */
    @Nullable
    public static DatabaseFile read(@Nullable final String content) {
        if (content == null || !content.startsWith(HEADER)) {
            return null;
        }
        UUID database = null;
        String name = "";
        Kind kind = Kind.DATA;
        long bytes = 0L;
        try {
            for (final String line : content.split("\n")) {
                final int equals = line.indexOf('=');
                if (equals < 0) {
                    continue;
                }
                final String value = line.substring(equals + 1).trim();
                switch (line.substring(0, equals).trim()) {
                    case "database" -> database = UUID.fromString(value);
                    case "name" -> name = value;
                    case "kind" -> {
                        final Kind named = Kind.NAMES.find(value);
                        kind = named == null ? Kind.DATA : named;
                    }
                    case "bytes" -> bytes = Math.max(0L, Long.parseLong(value));
                    default -> {
                        // A line it does not know is left as it is.
                    }
                }
            }
        } catch (final IllegalArgumentException unreadable) {
            return null;
        }
        return database == null ? null : new DatabaseFile(database, name, kind, bytes);
    }
}
