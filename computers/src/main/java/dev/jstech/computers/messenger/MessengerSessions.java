/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * Who has a Messenger open now and where: each window by the player before it and the computer or the telephone it is
 * on, with the account signed in there. Never saved. A window that has not been heard of for a while is nobody's
 * presence, but whoever signed in there still is, and is here again as soon as it speaks.
 */
public final class MessengerSessions {

    private final Map<Seat, Session> seats = new LinkedHashMap<>();

    /** How long a window may keep quiet before whoever is at it counts as gone. */
    public static final long IDLE_TICKS = 200L;
    /** What the service takes in memory with nobody there, in megabytes, and what each window there adds. */
    public static final int BASE_RAM_MB = 8;
    public static final int RAM_PER_PERSON_MB = 2;
    private static final long LONG_QUIET_TICKS = 48_000L;
    /* How long after the last letter somebody is still said to be writing. */
    private static final long WRITING_TICKS = 60L;

    /** Signs {@code address} in at {@code seat}, whose machine others see as {@code place}; empty signs out. */
    public void sign(final Seat seat, final String address, final String place, final long at) {
        seats.put(seat, new Session(address, place, List.of(), at, "", Long.MIN_VALUE));
    }

    /** Says the window at {@code seat} is there, with the conversations {@code rooms} open. */
    public void look(final Seat seat, final List<String> rooms, final long at) {
        seats.computeIfPresent(seat, (key, was) -> new Session(was.address(), was.place(), rooms, at, was.writingIn(),
                was.writingAt()));
    }

    /** Whoever is at {@code seat} is writing something in {@code room}; an empty room is having stopped. */
    public void writes(final Seat seat, final String room, final long at) {
        seats.computeIfPresent(seat, (key, was) -> new Session(was.address(), was.place(), was.rooms(), at, room, at));
    }

    /** The window at {@code seat} was closed. */
    public void close(final Seat seat) {
        seats.remove(seat);
    }

    /** Lets go of the windows nothing was heard of for the better part of an hour, whoever was signed in there out. */
    public void forgetLongQuiet(final long now) {
        seats.values().removeIf(session -> now - session.at() > LONG_QUIET_TICKS);
    }

    /** Signs {@code address} out wherever it is; the seats it was at. */
    public List<Seat> sendOut(final String address) {
        final List<Seat> out = new ArrayList<>();
        seats.replaceAll((seat, was) -> {
            if (!was.address().equals(address)) {
                return was;
            }
            out.add(seat);
            return new Session("", was.place(), List.of(), was.at(), "", Long.MIN_VALUE);
        });
        return out;
    }

    /** What is at {@code seat}, or null when nothing has been opened there. */
    @Nullable
    public Session at(final Seat seat) {
        return seats.get(seat);
    }

    /** Every seat with somebody signed in that was heard of lately. */
    public Map<Seat, Session> here(final long now) {
        final Map<Seat, Session> out = new LinkedHashMap<>();
        seats.forEach((seat, session) -> {
            if (!session.address().isEmpty() && now - session.at() <= IDLE_TICKS) {
                out.put(seat, session);
            }
        });
        return out;
    }

    /** The accounts here now, each once. */
    public Set<String> people(final long now) {
        final Set<String> out = new LinkedHashSet<>();
        here(now).values().forEach(session -> out.add(session.address()));
        return out;
    }

    /** Where {@code address} is now, by the name of the machine it was heard of from last; empty for nowhere. */
    public String placeOf(final String address, final long now) {
        Session latest = null;
        for (final Session session : here(now).values()) {
            if (session.address().equals(address) && (latest == null || session.at() > latest.at())) {
                latest = session;
            }
        }
        return latest == null ? "" : latest.place();
    }

    /** Who is writing in {@code room} now. */
    public Set<String> writers(final String room, final long now) {
        final Set<String> out = new LinkedHashSet<>();
        for (final Session session : seats.values()) {
            if (session.writingIn().equals(room) && now - session.writingAt() <= WRITING_TICKS) {
                out.add(session.address());
            }
        }
        return out;
    }

    /** Whether {@code address} has {@code room} open before them now. */
    public boolean watches(final String address, final String room, final long now) {
        return here(now).values().stream().anyMatch(s -> s.address().equals(address) && s.rooms().contains(room));
    }

    /** What the service takes in memory now, in megabytes: a floor, and a share for each window it answers. */
    public int ramMb(final long now) {
        return BASE_RAM_MB + here(now).size() * RAM_PER_PERSON_MB;
    }

    /**
     * Where a Messenger is open: who sits before it and what on, a computer by where it stands or a telephone by its
     * own id.
     */
    public record Seat(UUID player, String machine) {
    }

    /**
     * What is at a seat.
     *
     * @param address   the account signed in, empty for none
     * @param place     what the others see the machine as
     * @param rooms     the conversations open there
     * @param at        when it was last heard of
     * @param writingIn the conversation something is being written in, and since when
     */
    public record Session(String address, String place, List<String> rooms, long at, String writingIn,
                          long writingAt) {

        public Session {
            rooms = List.copyOf(rooms);
        }
    }
}
