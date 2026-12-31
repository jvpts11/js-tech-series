/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Everybody and every room of one account, as a Messenger lists them: whoever asks to be a friend, the friends who are
 * here, those of each other network, the rooms, whoever else is talked to, and who is not here.
 *
 * @param key   what the group is known by, for one that was folded away
 * @param title what it says over it
 * @param rows  who and what is in it
 */
record MessengerGroup(String key, String title, List<Row> rows) {

    MessengerGroup {
        rows = List.copyOf(rows);
    }

    /** Somebody, or a room: one of the two is there. */
    record Row(@Nullable MessengerStatePayload.Person person, @Nullable MessengerStatePayload.Room room) {

        /** What the row is known by to a click and a test. */
        String id() {
            return person != null ? person.address() : room.key();
        }

        String name() {
            return person != null ? person.name() : MessengerWords.roomName(room);
        }

        /** The words beside the name. */
        String beside(final long now) {
            return person != null ? MessengerWords.beside(person, now)
                    : PagePen.say(MessengerTexts.HERE_COUNT.with(room.here()));
        }

        /** The conversation the row opens, in {@code link}'s Messenger. */
        String talk(final MessengerLink link) {
            return person != null ? link.talkWith(person.address()) : room.key();
        }
    }

    /** The groups of {@code state}, those with nobody in them left out. */
    static List<MessengerGroup> of(final MessengerStatePayload state) {
        final List<Row> asking = new ArrayList<>();
        final List<Row> here = new ArrayList<>();
        final Map<String, List<Row>> far = new LinkedHashMap<>();
        final Map<String, Integer> farAll = new LinkedHashMap<>();
        final List<Row> others = new ArrayList<>();
        final List<Row> away = new ArrayList<>();
        final String me = state.me().map(MessengerStatePayload.Me::address).orElse("");
        int friends = 0;
        for (final MessengerStatePayload.Person person : sorted(state.people())) {
            final Row row = new Row(person, null);
            switch (person.tie()) {
                case ASKS -> asking.add(row);
                case FRIENDS -> {
                    if (person.network().isEmpty()) {
                        friends++;
                    } else {
                        farAll.merge(person.network(), 1, Integer::sum);
                    }
                    (!person.here() ? away : person.network().isEmpty() ? here
                            : far.computeIfAbsent(person.network(), network -> new ArrayList<>())).add(row);
                }
                case ASKED, BLOCKED -> away.add(row);
                default -> {
                    // Somebody met in a room is no row of the list until the two have talked.
                    if (state.service().open() || talked(state, MessengerLog.privateRoom(me, person.address()))) {
                        (person.here() ? others : away).add(row);
                    }
                }
            }
        }
        final List<Row> rooms = new ArrayList<>();
        state.rooms().forEach(room -> rooms.add(new Row(null, room)));
        final List<MessengerGroup> out = new ArrayList<>();
        add(out, "asking", PagePen.say(MessengerTexts.ASKING.with(asking.size())), asking);
        add(out, "here", PagePen.say(MessengerTexts.FRIENDS_HERE.with(here.size(), friends)), here);
        far.forEach((network, rows) -> add(out, "far." + network,
                PagePen.say(MessengerTexts.FRIENDS_FAR.with(network, rows.size(), farAll.get(network))), rows));
        add(out, "others", PagePen.say(MessengerTexts.OTHERS.with(others.size())), others);
        add(out, "rooms", PagePen.say(MessengerTexts.ROOMS_COUNT.with(rooms.size())), rooms);
        add(out, "away", PagePen.say(MessengerTexts.NOT_HERE.with(away.size())), away);
        return out;
    }

    /**
     * Whoever {@code state} may write to and has no conversation with yet: the friends, and on a service that asks for
     * no account everybody, those who are here first.
     */
    static List<Row> quiet(final MessengerStatePayload state) {
        final String me = state.me().map(MessengerStatePayload.Me::address).orElse("");
        final List<Row> here = new ArrayList<>();
        final List<Row> away = new ArrayList<>();
        for (final MessengerStatePayload.Person person : sorted(state.people())) {
            final boolean known = person.tie() == Tie.FRIENDS || state.service().open() && person.tie() == Tie.NONE;
            final String room = MessengerLog.privateRoom(me, person.address());
            if (known && state.talks().stream().noneMatch(talk -> talk.room().equals(room))) {
                (person.here() ? here : away).add(new Row(person, null));
            }
        }
        here.addAll(away);
        return List.copyOf(here);
    }

    /** What was looked for and found, as one group. */
    static MessengerGroup found(final List<MessengerStatePayload.Person> people,
                                final List<MessengerStatePayload.Room> rooms) {
        final List<Row> rows = new ArrayList<>();
        sorted(people).forEach(person -> rows.add(new Row(person, null)));
        rooms.forEach(room -> rows.add(new Row(null, room)));
        return new MessengerGroup("found", PagePen.say(MessengerTexts.FOUND.with(rows.size())), rows);
    }

    private static void add(final List<MessengerGroup> out, final String key, final String title,
                            final List<Row> rows) {
        if (!rows.isEmpty()) {
            out.add(new MessengerGroup(key, title, rows));
        }
    }

    private static boolean talked(final MessengerStatePayload state, final String room) {
        return state.talks().stream().anyMatch(talk -> talk.room().equals(room) && talk.last().isPresent());
    }

    private static List<MessengerStatePayload.Person> sorted(final List<MessengerStatePayload.Person> people) {
        final List<MessengerStatePayload.Person> out = new ArrayList<>(people);
        out.sort(Comparator.comparing(person -> person.name().toLowerCase(Locale.ROOT)));
        return out;
    }
}
