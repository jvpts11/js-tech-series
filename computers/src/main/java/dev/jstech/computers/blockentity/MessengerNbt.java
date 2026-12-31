/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerRules;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Writes down what a Messenger Service keeps, on the item of the server that runs it, and reads it back. A row somebody
 * edited into nonsense is dropped rather than keeping the machine from coming back. What a service kept before it had
 * accounts is taken over: whoever spoke has an account in their name, and everything said stays.
 */
final class MessengerNbt {

    private static final String BOOK = "Messenger";
    /* The lines alone, as they were kept before there were accounts. */
    private static final String OLD_LOG = "MessengerLog";
    /* The changes of the world's clock the service noted: from which game times on, and how far ahead it ran. */
    private static final String CLOCK_AT = "ClockAt";
    private static final String CLOCK_AHEAD = "ClockAhead";

    private MessengerNbt() {
    }

    /** Writes the service of a machine that has it installed, or has kept something of it. */
    static void save(final CompoundTag tag, final MessengerBook book, final boolean installed) {
        if (!installed && book.accounts().isEmpty() && book.log().size() == 0) {
            return;
        }
        final CompoundTag out = new CompoundTag();
        out.putBoolean("Open", book.rules().open());
        out.putBoolean("Federated", book.rules().federated());
        out.putInt("NextRoom", book.nextRoom());
        out.putBoolean("Carried", book.carriedOver());
        final ListTag accounts = new ListTag();
        book.accounts().forEach(account -> accounts.add(account(account)));
        out.put("Accounts", accounts);
        final ListTag rooms = new ListTag();
        book.rooms().forEach(room -> rooms.add(room(room)));
        out.put("Rooms", rooms);
        final ListTag lines = new ListTag();
        book.log().all().forEach(line -> lines.add(line(line)));
        out.put("Lines", lines);
        final CompoundTag drawings = new CompoundTag();
        book.drawings().forEach(drawings::putString);
        out.put("Drawings", drawings);
        final ListTag known = new ListTag();
        book.known().forEach((address, far) -> {
            final CompoundTag one = new CompoundTag();
            one.putString("Address", address);
            one.putString("Name", far.name());
            one.putString("Shown", far.shown());
            one.putString("Network", far.network());
            one.putString("Picture", far.picture());
            known.add(one);
        });
        out.put("Known", known);
        out.putLongArray(CLOCK_AT, book.clock().noted().keySet().stream().mapToLong(Long::longValue).toArray());
        out.putLongArray(CLOCK_AHEAD, book.clock().noted().values().stream().mapToLong(Long::longValue).toArray());
        tag.put(BOOK, out);
    }

    /** Reads it back into {@code book}; {@code installed} says the machine had the service when it was saved. */
    static void load(final CompoundTag tag, final MessengerBook book, final boolean installed) {
        if (!tag.contains(BOOK)) {
            if (installed || tag.contains(OLD_LOG)) {
                carryOver(tag.getList(OLD_LOG, Tag.TAG_COMPOUND), book);
            }
            return;
        }
        final CompoundTag saved = tag.getCompound(BOOK);
        book.restore(new MessengerRules(saved.getBoolean("Open"), saved.getBoolean("Federated")),
                saved.getInt("NextRoom"), saved.getBoolean("Carried"));
        for (final Tag each : saved.getList("Accounts", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            if (!one.getString("Address").isBlank()) {
                book.restore(account(one));
            }
        }
        for (final Tag each : saved.getList("Rooms", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            if (!one.getString("Key").isBlank()) {
                book.restore(room(one));
            }
        }
        for (final Tag each : saved.getList("Lines", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            if (!one.getString("Room").isBlank() && !one.getString("From").isBlank()) {
                book.log().restore(line(one));
            }
        }
        final CompoundTag drawings = saved.getCompound("Drawings");
        drawings.getAllKeys().forEach(mark -> book.drawings().put(mark, drawings.getString(mark)));
        for (final Tag each : saved.getList("Known", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            book.known().put(one.getString("Address"), new MessengerBook.Known(one.getString("Name"),
                    one.getString("Shown"), one.getString("Network"), one.getString("Picture")));
        }
        final long[] at = saved.getLongArray(CLOCK_AT);
        final long[] ahead = saved.getLongArray(CLOCK_AHEAD);
        for (int i = 0; i < Math.min(at.length, ahead.length); i++) {
            book.clock().restore(at[i], ahead[i]);
        }
    }

    private static void carryOver(final ListTag old, final MessengerBook book) {
        final Set<String> people = new LinkedHashSet<>();
        long id = 1L;
        for (final Tag each : old) {
            final CompoundTag one = (CompoundTag) each;
            final String from = one.getString("From");
            final String room = one.getString("Room");
            if (from.isBlank() || room.isBlank()) {
                continue;
            }
            people.add(from);
            book.log().restore(new MessengerLine(id++, room, from.toLowerCase(Locale.ROOT),
                    one.getString("Text"), one.getLong("At"), one.getBoolean("Nudge") ? MessengerLine.Kind.NUDGE
                            : MessengerLine.Kind.SAID, 0, false, null));
        }
        book.carryOver(people);
    }

    private static CompoundTag account(final MessengerAccount account) {
        final CompoundTag out = new CompoundTag();
        out.putString("Address", account.address());
        out.putString("Name", account.name());
        out.putString("Picture", account.picture());
        out.putString("Lock", account.lock());
        out.putString("Player", account.player());
        out.putString("Mood", account.mood().id());
        out.putString("Words", account.words());
        out.putLong("LastAt", account.lastAt());
        out.putString("LastPlace", account.lastPlace());
        out.putBoolean("AsksPassword", account.asksPassword());
        out.put("Friends", names(account.friends()));
        out.put("Blocked", names(account.blocked()));
        out.put("FarRooms", names(account.farRooms()));
        final CompoundTag asks = new CompoundTag();
        account.asks().forEach(asks::putString);
        out.put("Asks", asks);
        final CompoundTag asked = new CompoundTag();
        account.asked().forEach(asked::putLong);
        out.put("Asked", asked);
        final CompoundTag read = new CompoundTag();
        account.read().forEach(read::putLong);
        out.put("Read", read);
        final CompoundTag remembered = new CompoundTag();
        account.remembered().forEach(remembered::putBoolean);
        out.put("Remembered", remembered);
        return out;
    }

    private static MessengerAccount account(final CompoundTag saved) {
        final MessengerAccount out = new MessengerAccount(saved.getString("Address"), saved.getString("Name"),
                saved.getString("Picture"));
        out.lock(saved.getString("Lock"));
        out.player(saved.getString("Player"));
        out.mood(Mood.byId(saved.getString("Mood")));
        out.words(saved.getString("Words"));
        out.seen(saved.getLong("LastAt"), saved.getString("LastPlace"));
        out.askPassword(saved.getBoolean("AsksPassword"));
        saved.getList("Friends", Tag.TAG_STRING).forEach(one -> out.friends().add(one.getAsString()));
        saved.getList("Blocked", Tag.TAG_STRING).forEach(one -> out.blocked().add(one.getAsString()));
        saved.getList("FarRooms", Tag.TAG_STRING).forEach(one -> out.farRooms().add(one.getAsString()));
        final CompoundTag asks = saved.getCompound("Asks");
        asks.getAllKeys().forEach(who -> out.asks().put(who, asks.getString(who)));
        final CompoundTag asked = saved.getCompound("Asked");
        asked.getAllKeys().forEach(who -> out.asked().put(who, asked.getLong(who)));
        final CompoundTag read = saved.getCompound("Read");
        read.getAllKeys().forEach(room -> out.read().put(room, read.getLong(room)));
        final CompoundTag remembered = saved.getCompound("Remembered");
        remembered.getAllKeys().forEach(where -> out.remembered().put(where, remembered.getBoolean(where)));
        return out;
    }

    private static CompoundTag room(final MessengerRoom room) {
        final CompoundTag out = new CompoundTag();
        out.putString("Key", room.key());
        out.putString("Name", room.name());
        out.putString("About", room.about());
        out.putString("Reach", room.reach().id());
        // In the order they came, which is the order the room passes on in: a list, and not a tag's own keys.
        final ListTag people = new ListTag();
        room.people().forEach((address, role) -> {
            final CompoundTag one = new CompoundTag();
            one.putString("Address", address);
            one.putString("Role", role.id());
            people.add(one);
        });
        out.put("People", people);
        return out;
    }

    private static MessengerRoom room(final CompoundTag saved) {
        final MessengerRoom out = new MessengerRoom(saved.getString("Key"), saved.getString("Name"),
                saved.getString("About"), MessengerRoom.Reach.byId(saved.getString("Reach")));
        for (final Tag each : saved.getList("People", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            out.people().put(one.getString("Address"), MessengerRoom.Role.byId(one.getString("Role")));
        }
        return out;
    }

    private static CompoundTag line(final MessengerLine line) {
        final CompoundTag out = new CompoundTag();
        out.putLong("Id", line.id());
        out.putString("Room", line.room());
        out.putString("From", line.from());
        out.putString("Text", line.text());
        out.putLong("At", line.at());
        out.putString("Kind", line.kind().id());
        if (line.ink() != 0) {
            out.putInt("Ink", line.ink());
        }
        if (line.unheard()) {
            out.putBoolean("Unheard", true);
        }
        if (line.parcel() != null) {
            final Parcel parcel = line.parcel();
            final CompoundTag sent = new CompoundTag();
            sent.putString("Name", parcel.name());
            sent.putLong("Bytes", parcel.bytes());
            sent.putBoolean("Picture", parcel.picture());
            sent.putString("State", parcel.state().id());
            sent.putLong("From", parcel.from());
            sent.putLong("Due", parcel.due());
            sent.putString("Kept", parcel.kept());
            out.put("Sent", sent);
        }
        return out;
    }

    private static MessengerLine line(final CompoundTag saved) {
        Parcel parcel = null;
        if (saved.contains("Sent")) {
            final CompoundTag sent = saved.getCompound("Sent");
            final Parcel.State state = Parcel.State.byId(sent.getString("State"));
            parcel = new Parcel(sent.getString("Name"), sent.getLong("Bytes"), sent.getBoolean("Picture"),
                    state == null ? Parcel.State.LOST : state, sent.getLong("From"), sent.getLong("Due"),
                    sent.getString("Kept"));
        }
        return new MessengerLine(saved.getLong("Id"), saved.getString("Room"), saved.getString("From"),
                saved.getString("Text"), saved.getLong("At"), MessengerLine.Kind.byId(saved.getString("Kind")),
                saved.getInt("Ink"), saved.getBoolean("Unheard"), parcel);
    }

    private static ListTag names(final Collection<String> names) {
        final ListTag out = new ListTag();
        names.forEach(name -> out.add(StringTag.valueOf(name)));
        return out;
    }
}
