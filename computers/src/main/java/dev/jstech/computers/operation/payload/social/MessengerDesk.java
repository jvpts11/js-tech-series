/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Messenger Service's own window, at the server that runs it (computers/docs/design/programs.md): its accounts, its
 * rooms, what it keeps and how it is run. Whoever keeps the server gives a new password, signs somebody out, deletes;
 * what two people said to each other they never read, only how much of it there is.
 */
@TextHolder
final class MessengerDesk {

    private static final TextKey LOCKED = TextKey.of("jsc.messenger.desk.locked", "%s has a new password");
    private static final TextKey SENT_OUT = TextKey.of("jsc.messenger.desk.sent_out", "%s was signed out everywhere");
    private static final TextKey DELETED = TextKey.of("jsc.messenger.desk.deleted", "The account %s is deleted");
    private static final TextKey MADE = TextKey.of("jsc.messenger.desk.made", "%s may sign in now");

    private static final long NEVER = -1L;

    private MessengerDesk() {
    }

    /** Does what whoever is at the service's own server asked of it, and shows them what it keeps now. */
    static void act(final MessengerCaller caller, final MessengerPlace place, final MessengerAct act, final String room,
                    final List<String> words) {
        if (!caller.atServer()) {
            PacketDistributor.sendToPlayer(caller.player(), MessengerDeskPayload.none());
            return;
        }
        final MessengerBook book = place.book();
        final String first = words.isEmpty() ? "" : words.getFirst();
        final String second = words.size() < 2 ? "" : words.get(1);
        Text note = Text.EMPTY;
        switch (act) {
            case DESK_MAKE -> note = book.make(first, second, "", words.size() < 3 ? "" : words.get(2), second)
                    .orElseGet(() -> MADE.with(second));
            case DESK_LOCK -> {
                final MessengerAccount account = book.find(first);
                if (account != null) {
                    account.lock(second);
                    account.remembered().clear(); // whoever was signed in by the old one signs in again
                    note = LOCKED.with(account.name());
                }
            }
            case DESK_SEND_OUT -> {
                final MessengerAccount account = book.find(first);
                if (account != null) {
                    account.remembered().replaceAll((where, alone) -> false);
                    book.sessions().sendOut(account.address());
                    note = SENT_OUT.with(account.name());
                }
            }
            case DESK_DELETE_ACCOUNT -> {
                final MessengerAccount account = book.find(first);
                if (account != null) {
                    book.deleteAccount(account.address());
                    note = DELETED.with(account.name());
                }
            }
            case DESK_DELETE_ROOM -> book.deleteRoom(room);
            case DESK_DELETE_KEPT -> book.log().delete(room);
            case DESK_DELETE_ALL -> book.log().deleteAll();
            case DESK_RULE -> {
                final boolean yes = MessengerActions.YES.equals(second);
                book.rules("open".equals(first) ? book.rules().withOpen(yes) : book.rules().withFederated(yes));
            }
            default -> {
                show(caller, place, note);
                return; // only looking
            }
        }
        place.changed();
        MessengerActions.tellEveryone(place);
        show(caller, place, note);
    }

    private static void show(final MessengerCaller caller, final MessengerPlace place, final Text note) {
        final MessengerBook book = place.book();
        final Set<String> here = book.sessions().people(place.now());
        final Map<String, MessengerLog.Conversation> said = new HashMap<>();
        book.log().conversations().forEach(conversation -> said.put(conversation.room(), conversation));
        final List<MessengerDeskPayload.Account> accounts = new ArrayList<>();
        for (final MessengerAccount account : book.accounts()) {
            final boolean in = here.contains(account.address());
            accounts.add(new MessengerDeskPayload.Account(account.address(), account.name(), account.picture(),
                    in ? account.mood() : Mood.OFF, account.friends().size(),
                    in ? place.level().getDayTime() : account.lastAt() <= 0L ? NEVER : place.clockAt(account.lastAt()),
                    in ? book.sessions().placeOf(account.address(), place.now()) : account.lastPlace(),
                    account.asksPassword()));
        }
        final List<MessengerDeskPayload.Room> rooms = new ArrayList<>();
        for (final MessengerRoom room : book.rooms()) {
            final MessengerLog.Conversation kept = said.get(room.key());
            final String owner = room.people().entrySet().stream()
                    .filter(one -> one.getValue() == MessengerRoom.Role.OWNER).map(one -> book.nameAt(one.getKey()))
                    .findFirst().orElse("");
            rooms.add(new MessengerDeskPayload.Room(room.key(), room.name(), room.reach(), owner, room.people().size(),
                    kept == null ? 0 : kept.lines(), kept == null ? 0L : kept.bytes()));
        }
        final List<MessengerDeskPayload.Kept> kept = new ArrayList<>();
        for (final MessengerLog.Conversation conversation : book.log().conversations()) {
            kept.add(new MessengerDeskPayload.Kept(conversation.room(), book.nameOf(conversation.room()),
                    MessengerLog.isPrivate(conversation.room()), conversation.lines(), conversation.bytes(),
                    place.clockAt(conversation.lastAt())));
        }
        PacketDistributor.sendToPlayer(caller.player(), new MessengerDeskPayload(true, place.host().hostname(),
                place.domain(), book.bytes(), here.size(), book.rules().open(), book.rules().federated(),
                place.level().getDayTime(), accounts, rooms, kept, note));
    }
}
