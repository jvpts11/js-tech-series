/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.nio.charset.StandardCharsets;
import org.jetbrains.annotations.Nullable;

/**
 * One line of a conversation: something said, a nudge, a file or a picture, or somebody coming in or going.
 *
 * @param id      its number, which no other line of the service has
 * @param room    the conversation it is in
 * @param from    who it is from, by address
 * @param text    what was said, empty for a line with no words
 * @param at      when, in game time
 * @param kind    what sort of line it is
 * @param ink     the colour its writer chose, 0 for the reader's own
 * @param unheard whether only its writer sees it, having been kept out by the other
 * @param parcel  what was sent with it, or null
 */
public record MessengerLine(long id, String room, String from, String text, long at, Kind kind, int ink,
                            boolean unheard, @Nullable Parcel parcel) {

    /** What a line costs on the disk beyond its words, for its number, its time and what it is. */
    private static final int OVERHEAD_BYTES = 24;

    public MessengerLine {
        if (room.isBlank()) {
            throw new IllegalArgumentException("a line belongs to a conversation");
        }
        if (from.isBlank()) {
            throw new IllegalArgumentException("a line has somebody who wrote it");
        }
    }

    /** What it takes on the disk, with whatever of its file is waiting there. */
    public long bytes() {
        return (long) text.getBytes(StandardCharsets.UTF_8).length + from.getBytes(StandardCharsets.UTF_8).length
                + room.getBytes(StandardCharsets.UTF_8).length + OVERHEAD_BYTES
                + (parcel != null && parcel.state().waits() ? parcel.bytes() : 0L);
    }

    /** Whether {@code address} is shown it. */
    public boolean shownTo(final String address) {
        return !unheard || from.equals(address);
    }

    /** The same line with its file now {@code next}. */
    public MessengerLine with(final Parcel next) {
        return new MessengerLine(id, room, from, text, at, kind, ink, unheard, next);
    }

    /** What sort of line it is. */
    public enum Kind {

        SAID("said"),
        NUDGE("nudge"),
        /** A file or a picture. */
        SENT("sent"),
        /** Somebody came into the room. */
        CAME("came"),
        /** Somebody left it, or was taken out. */
        WENT("went");

        private final String id;

        Kind(final String id) {
            this.id = id;
        }

        /** What it is saved and sent as. */
        public String id() {
            return id;
        }

        /** Whether it is somebody speaking, which counts as unread, and not the room telling who comes and goes. */
        public boolean speaks() {
            return this != CAME && this != WENT;
        }

        /** The kind saved as {@code id}; something said for anything else. */
        public static Kind byId(final String id) {
            for (final Kind kind : values()) {
                if (kind.id.equals(id)) {
                    return kind;
                }
            }
            return SAID;
        }
    }
}
