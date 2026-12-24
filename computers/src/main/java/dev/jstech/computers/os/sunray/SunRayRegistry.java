/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.sunray;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * What a Sun Ray server knows of its desktop units and its sessions (computers/docs/design/operating-systems.md): each
 * unit that has spoken to it, with the card in it, and each session, kept under its card's number, which follows the
 * card from unit to unit. A session lives on the server; a unit only shows it. Kept for the server's run.
 */
public final class SunRayRegistry {

    private final Map<String, Unit> units = new LinkedHashMap<>();
    private final Map<UUID, Session> sessions = new LinkedHashMap<>();
    /* The unit each card was last in, kept while it is out, so going back into the same one is no move. */
    private final Map<UUID, String> lastUnits = new LinkedHashMap<>();

    /** The most units one server keeps. */
    public static final int MOST_UNITS = 32;

    /**
     * One desktop unit, as the server knows it.
     *
     * @param name     the unit's name
     * @param pos      where it stands, packed
     * @param ethernet its card's hardware address
     * @param card     the card in it, or null for none
     */
    public record Unit(String name, long pos, String ethernet, @Nullable UUID card) {
    }

    /**
     * One session, kept under its card.
     *
     * @param card      the card's number
     * @param user      whose card it is
     * @param startedAt the game tick it started at
     * @param startedOn the unit it started on
     * @param movedAt   the game tick it last moved to another unit, or -1 for never
     * @param unit      the unit showing it now, or empty while its card is out
     */
    public record Session(UUID card, String user, long startedAt, String startedOn, long movedAt, String unit) {
    }

    /**
     * That the card {@code card} of {@code user} went into the unit {@code name} at {@code now}: a session it had goes
     * on at this unit, moved; a card the server never saw starts one.
     */
    public Session insert(final String name, final long pos, final String ethernet, final UUID card,
                          final String user, final long now) {
        if (units.size() < MOST_UNITS || units.containsKey(name)) {
            units.put(name, new Unit(name, pos, ethernet, card));
        }
        final Session had = sessions.get(card);
        final Session now1 = had == null ? new Session(card, user, now, name, -1L, name)
                : new Session(card, had.user(), had.startedAt(), had.startedOn(),
                        name.equals(lastUnits.get(card)) ? had.movedAt() : now, name);
        sessions.put(card, now1);
        lastUnits.put(card, name);
        return now1;
    }

    /** That the card came out of the unit {@code name}: the unit waits, its session waits for the card. */
    public void eject(final String name, final long pos, final String ethernet) {
        final Unit was = units.get(name);
        if (was != null || units.size() < MOST_UNITS) {
            units.put(name, new Unit(name, pos, ethernet, null));
        }
        if (was != null && was.card() != null) {
            final Session session = sessions.get(was.card());
            // Two cards of one number open one session: the one coming out here leaves it to the unit showing it.
            if (session != null && name.equals(session.unit())) {
                sessions.put(was.card(), new Session(session.card(), session.user(), session.startedAt(),
                        session.startedOn(), session.movedAt(), ""));
            }
        }
    }

    /** That the unit {@code name} spoke to the server, card or none, as a unit does when it starts. */
    public void seen(final String name, final long pos, final String ethernet) {
        if (!units.containsKey(name) && units.size() < MOST_UNITS) {
            units.put(name, new Unit(name, pos, ethernet, null));
        }
    }

    /** Ends the session of the card {@code card}: whatever it had open goes, the next insert starts another. */
    public boolean end(final UUID card) {
        lastUnits.remove(card);
        return sessions.remove(card) != null;
    }

    /** The units, in the order they first spoke. */
    public List<Unit> units() {
        return new ArrayList<>(units.values());
    }

    /** The sessions, in the order they started. */
    public List<Session> sessions() {
        return new ArrayList<>(sessions.values());
    }

    /** The session the card {@code card} has, or null. */
    @Nullable
    public Session sessionOf(final UUID card) {
        return sessions.get(card);
    }

    /** Forgets every unit and session, as when the server starts over. */
    public void clear() {
        units.clear();
        sessions.clear();
        lastUnits.clear();
    }
}
