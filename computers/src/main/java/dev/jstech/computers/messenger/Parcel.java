/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import org.jetbrains.annotations.Nullable;

/**
 * A file or a picture somebody sent in a conversation. It takes as long to come as the network makes it, and then waits
 * on the service's own disk: a file until the other takes it, a picture and what was sent to a room for as long as the
 * conversation is kept.
 *
 * @param name    what the file is called
 * @param bytes   how large it is
 * @param picture whether it is shown in the conversation, and not only offered
 * @param state   how far it has come
 * @param from    when it set out, in game time
 * @param due     when it has all come
 * @param kept    where on the service's disk it waits, empty when nothing of it is there
 */
public record Parcel(String name, long bytes, boolean picture, State state, long from, long due, String kept) {

    private static final int WHOLE = 100;

    /** How much of it has come at {@code now}, of a hundred. */
    public int come(final long now) {
        if (state != State.COMING || due <= from) {
            return WHOLE;
        }
        return (int) Math.clamp((now - from) * WHOLE / (due - from), 0L, WHOLE);
    }

    /** The same parcel, now {@code next}; one nobody can take any more has nothing kept. */
    public Parcel now(final State next) {
        return new Parcel(name, bytes, picture, next, from, due, next.waits() ? kept : "");
    }

    /** How far a parcel has come. */
    public enum State {

        COMING("coming"),
        /** All of it is on the service's disk, for whoever may take it. */
        HERE("here"),
        TAKEN("taken"),
        REFUSED("refused"),
        CANCELLED("cancelled"),
        /** The service's disk had no room for it, or lost it. */
        LOST("lost");

        private final String id;

        State(final String id) {
            this.id = id;
        }

        /** What it is saved and sent as. */
        public String id() {
            return id;
        }

        /** Whether something of it is on the service's disk. */
        public boolean waits() {
            return this == COMING || this == HERE;
        }

        /** The state saved as {@code id}, or null for none. */
        public static @Nullable State byId(final String id) {
            for (final State state : values()) {
                if (state.id.equals(id)) {
                    return state;
                }
            }
            return null;
        }
    }
}
