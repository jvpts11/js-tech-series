/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What one account sees of the Messenger: its people, its rooms, its conversations and the ones it has open, gathered
 * from its own service and from those of the networks its friends and its rooms are on. Whoever is named anywhere in it
 * is described once.
 */
final class MessengerViews {

    private final MessengerPlace place;
    private final MessengerAccount me;
    private final Map<String, MessengerStatePayload.Person> people = new LinkedHashMap<>();
    /* Who is here on each service met, looked up once. */
    private final Map<String, Set<String>> here = new HashMap<>();
    private boolean learned;

    private static final long NEVER = -1L;

    private MessengerViews(final MessengerPlace place, final MessengerAccount me) {
        this.place = place;
        this.me = me;
    }

    /** What the window at {@code seat} is shown of the service at {@code place}, and what became of what it asked. */
    static MessengerStatePayload of(final MessengerPlace place, final MessengerSessions.Seat seat, final String player,
                                    final boolean atServer, final Text note) {
        final MessengerBook book = place.book();
        final MessengerSessions.Session session = book.sessions().at(seat);
        final MessengerAccount account = session == null ? null : book.find(session.address());
        final MessengerStatePayload.Service service = new MessengerStatePayload.Service(true, place.host().name(),
                place.networkName(), place.domain(), book.bytes(), book.sessions().ramMb(place.now()), atServer,
                book.rules().open(), book.accounts().size(), book.sessions().people(place.now()).size(),
                place.level().getDayTime());
        if (account == null) {
            return new MessengerStatePayload(service, Optional.empty(), door(place, seat, player), List.of(),
                    List.of(), List.of(), List.of(), note);
        }
        return new MessengerViews(place, account).build(service, session.rooms(), note);
    }

    /** What goes by {@code asked}: people and rooms of this service, and the rooms open to it on those it reaches. */
    static MessengerFoundPayload find(final MessengerPlace place, final MessengerAccount me, final String asked) {
        final MessengerViews view = new MessengerViews(place, me);
        final String wanted = asked.strip().toLowerCase(Locale.ROOT);
        final List<MessengerStatePayload.Room> rooms = new ArrayList<>();
        final Set<String> met = new LinkedHashSet<>();
        for (final MessengerAccount account : place.book().accounts()) {
            if (account != me && (account.address().contains(wanted)
                    || account.name().toLowerCase(Locale.ROOT).contains(wanted))) {
                met.add(account.address());
            }
        }
        final String whole = MessengerAddress.far(wanted) ? place.resolve(wanted) : null;
        if (whole != null && !whole.equals(me.address()) && place.side(whole) != null) {
            met.add(whole);
        }
        met.forEach(view::person);
        view.rooms(place, wanted, rooms);
        for (final MessengerPlace far : place.allFar()) {
            view.rooms(far, wanted, rooms);
        }
        // Describing whoever asks to be a friend describes the friends both have too, and those were not looked for.
        return new MessengerFoundPayload(asked, met.stream().map(view.people::get).toList(), rooms);
    }

    private void rooms(final MessengerPlace from, final String wanted, final List<MessengerStatePayload.Room> out) {
        final String as = from.seen(place, me.address());
        for (final MessengerRoom room : from.book().rooms()) {
            final boolean shown = room.roleOf(as) != null || room.opensTo(as);
            if (shown && room.name().toLowerCase(Locale.ROOT).contains(wanted)) {
                out.add(room(from, room, as));
            }
        }
    }

    private MessengerStatePayload build(final MessengerStatePayload.Service service, final List<String> open,
                                        final Text note) {
        final List<MessengerStatePayload.Room> rooms = new ArrayList<>();
        final List<MessengerStatePayload.Talk> talks = new ArrayList<>();
        final Set<String> named = new LinkedHashSet<>(me.friends());
        named.addAll(me.asks().keySet());
        named.addAll(me.asked().keySet());
        named.addAll(me.blocked());
        if (place.book().rules().open()) {
            // With no accounts to be friends of, whoever is on the network is who there is to talk to.
            place.book().accounts().stream().filter(other -> other != me).forEach(other -> named.add(other.address()));
        }
        named.forEach(this::person);
        for (final MessengerRoom room : place.book().rooms()) {
            if (room.roleOf(me.address()) != null) {
                rooms.add(room(place, room, me.address()));
            }
        }
        for (final String key : place.book().talksOf(me)) {
            talks.add(talk(key, new MessengerPlace.Where(place, key, me.address())));
        }
        for (final String key : List.copyOf(me.farRooms())) {
            final MessengerPlace.Where where = place.where(key, me.address());
            if (where == null) {
                continue; // their network cannot be reached now: the room is there again once it can
            }
            final MessengerRoom room = where.kept();
            if (room == null || room.roleOf(where.who()) == null) {
                me.farRooms().remove(key);
                learned = true;
                continue;
            }
            rooms.add(room(where.place(), room, where.who()));
            talks.add(talk(key, where));
        }
        talks.sort(Comparator.comparingLong((MessengerStatePayload.Talk talk) ->
                talk.last().map(MessengerStatePayload.Line::at).orElse(Long.MIN_VALUE)).reversed());
        final List<MessengerStatePayload.Open> shown = new ArrayList<>();
        for (final String key : open) {
            final MessengerPlace.Where where = place.where(key, me.address());
            if (where != null && where.place().book().mayTalk(where.room(), where.who())) {
                shown.add(open(key, where));
            }
        }
        if (learned) {
            place.changed();
        }
        return new MessengerStatePayload(service, Optional.of(new MessengerStatePayload.Me(me.address(), me.name(),
                me.picture(), me.mood(), me.words(), !me.lock().isEmpty())), new MessengerStatePayload.Door("", ""),
                List.copyOf(people.values()), rooms, talks, shown, note);
    }

    /* A conversation in the list, by its last line and how much of it is new. */
    private MessengerStatePayload.Talk talk(final String key, final MessengerPlace.Where where) {
        final MessengerLog log = where.place().book().log();
        final MessengerLine last = log.last(where.room(), where.who());
        if (MessengerLog.isPrivate(key)) {
            person(MessengerLog.otherIn(key, me.address()));
        }
        return new MessengerStatePayload.Talk(key, Optional.ofNullable(last).map(line -> line(where.place(), line)),
                log.unread(where.room(), where.who(), me.readTo(key)));
    }

    private MessengerStatePayload.Open open(final String key, final MessengerPlace.Where where) {
        final MessengerBook book = where.place().book();
        final List<MessengerStatePayload.Line> lines = new ArrayList<>();
        for (final MessengerLine line : book.log().room(where.room(), where.who(), MessengerStatePayload.MAX_LINES)) {
            lines.add(line(where.place(), line));
        }
        if (!lines.isEmpty() && lines.getLast().id() > me.readTo(key)) {
            me.readTo(key, lines.getLast().id());
            learned = true;
        }
        final List<MessengerStatePayload.Member> members = new ArrayList<>();
        final MessengerRoom room = where.kept();
        if (room != null) {
            room.people().forEach((address, role) -> members.add(
                    new MessengerStatePayload.Member(known(where.place(), address), role)));
        } else {
            person(MessengerLog.otherIn(key, me.address()));
        }
        final List<String> writing = new ArrayList<>();
        for (final String address : book.sessions().writers(where.room(), where.place().now())) {
            if (!address.equals(where.who())) {
                writing.add(known(where.place(), address));
            }
        }
        // Somebody of another network writes on their own service, which has the conversation by its own name.
        final String other = room == null ? MessengerLog.otherIn(key, me.address()) : "";
        final MessengerPlace theirs = MessengerAddress.far(other) ? place.placeOf(other) : null;
        if (theirs != null && theirs.book().sessions().writers(MessengerLog.privateRoom(MessengerAddress.bare(other),
                theirs.seen(place, me.address())), theirs.now()).contains(MessengerAddress.bare(other))) {
            writing.add(other);
        }
        return new MessengerStatePayload.Open(key, lines, members, writing);
    }

    private MessengerStatePayload.Line line(final MessengerPlace from, final MessengerLine line) {
        final Parcel parcel = line.parcel();
        final long now = from.now();
        return new MessengerStatePayload.Line(line.id(), known(from, line.from()), line.text(),
                from.clockAt(line.at()), line.kind(), line.ink(), Optional.ofNullable(parcel).map(p ->
                new MessengerStatePayload.Sent(p.name(), p.bytes(), p.picture(),
                        p.state() == Parcel.State.COMING && now >= p.due() ? Parcel.State.HERE : p.state(),
                        p.come(now), (int) Math.max(0L, p.due() - now))));
    }

    /* What somebody {@code from} names is here, with them described. */
    private String known(final MessengerPlace from, final String address) {
        final String mine = place.seen(from, address);
        if (!mine.equals(me.address())) {
            person(mine);
        }
        return mine;
    }

    private MessengerStatePayload.Room room(final MessengerPlace from, final MessengerRoom room, final String as) {
        final boolean own = from.network().equals(place.network());
        final Set<String> there = hereOn(from);
        int in = 0;
        for (final String address : room.people().keySet()) {
            final MessengerPlace theirs = from.placeOf(address);
            final boolean here = MessengerAddress.far(address)
                    ? theirs != null && hereOn(theirs).contains(MessengerAddress.bare(address)) : there.contains(address);
            if (here) {
                in++;
            }
        }
        final MessengerRoom.Role role = room.roleOf(as);
        return new MessengerStatePayload.Room(own ? room.key() : MessengerAddress.at(room.key(), from.home()),
                room.name(), room.about(), room.reach(), own ? "" : from.networkName(), room.people().size(), in,
                role == null ? "" : role.id());
    }

    private Set<String> hereOn(final MessengerPlace from) {
        return here.computeIfAbsent(from.home(), home -> from.book().sessions().people(from.now()));
    }

    /* Describes {@code address}, once: from their own service, or as they were last seen while it is out of reach. */
    private void person(final String address) {
        if (address.isEmpty() || people.containsKey(address)) {
            return;
        }
        final Tie tie = me.tieWith(address);
        final MessengerPlace theirs = place.placeOf(address);
        final MessengerAccount account = theirs == null ? null : theirs.book().find(MessengerAddress.bare(address));
        if (account == null) {
            final MessengerBook.Known last = place.book().known().get(address);
            final String bare = MessengerAddress.bare(address);
            people.put(address, new MessengerStatePayload.Person(address, last == null ? bare : last.shown(),
                    last == null ? bare : last.name(), last == null ? "" : last.picture(),
                    last == null ? "" : last.network(), Mood.OFF, me.asks().getOrDefault(address, ""), tie, NEVER, ""));
            return;
        }
        final boolean far = MessengerAddress.far(address);
        final String shown = MessengerAddress.at(account.address(), theirs.domain());
        final String network = far ? theirs.networkName() : "";
        // Somebody who keeps this account out is, to it, only never here.
        final boolean out = account.tieWith(theirs.seen(place, me.address())) == Tie.BLOCKED;
        final Mood mood = out || !hereOn(theirs).contains(account.address()) ? Mood.OFF : account.mood();
        people.put(address, new MessengerStatePayload.Person(address, shown, account.name(), account.picture(),
                network, mood, tie == Tie.ASKS ? me.asks().get(address) : out ? "" : account.words(), tie,
                account.lastAt() <= 0L ? NEVER : theirs.clockAt(account.lastAt()),
                tie == Tie.ASKS ? common(theirs, account) : ""));
        if (far) {
            final MessengerBook.Known now = new MessengerBook.Known(account.name(), shown, network, account.picture());
            if (!now.equals(place.book().known().put(address, now))) {
                learned = true;
            }
        }
    }

    /* The friends both have, by name. */
    private String common(final MessengerPlace theirs, final MessengerAccount other) {
        final List<String> names = new ArrayList<>();
        for (final String friend : other.friends()) {
            final String mine = place.seen(theirs, friend);
            if (me.friends().contains(mine)) {
                person(mine);
                names.add(people.get(mine).name());
            }
        }
        return String.join(", ", names);
    }

    /* Who this machine remembers for the player before it. */
    private static MessengerStatePayload.Door door(final MessengerPlace place, final MessengerSessions.Seat seat,
                                                   final String player) {
        final MessengerAccount kept = remembered(place.book(), MessengerCaller.memory(seat.machine(), player), false);
        return kept == null ? new MessengerStatePayload.Door("", "") : new MessengerStatePayload.Door(
                MessengerAddress.at(kept.address(), place.domain()), kept.picture());
    }

    /** The account {@code memory} remembers, or null; with {@code alone}, only one that signs in there by itself. */
    @Nullable
    static MessengerAccount remembered(final MessengerBook book, final String memory, final boolean alone) {
        for (final MessengerAccount account : book.accounts()) {
            final Boolean byItself = account.remembered().get(memory);
            if (byItself != null && (byItself || !alone)) {
                return account;
            }
        }
        return null;
    }
}
