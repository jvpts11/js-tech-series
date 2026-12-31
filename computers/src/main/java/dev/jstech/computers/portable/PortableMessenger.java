/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.social.MessengerActions;
import dev.jstech.computers.operation.payload.social.MessengerCaller;
import dev.jstech.computers.operation.payload.social.MessengerPlace;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A telephone's Messenger on the server (computers/docs/design/wireless.md): the same accounts, rooms and friends as a
 * computer's, on the service a server of the network the device is on runs; and what is said to its owner, which comes
 * as an alert while they are not looking at it.
 */
@TextHolder
public final class PortableMessenger {

    /* Who wrote, and in which room. */
    static final TextKey IN_A_ROOM = TextKey.of("jsc.portable.messenger.in_a_room", "%s in %s");
    static final TextKey NUDGED = TextKey.of("jsc.portable.messenger.nudged", "sent you a nudge");
    static final TextKey SENT_FILE = TextKey.of("jsc.portable.messenger.sent_file", "sent %s");
    static final TextKey SENT_PICTURE = TextKey.of("jsc.portable.messenger.sent_picture", "sent a picture");
    static final TextKey ASKS = TextKey.of("jsc.portable.messenger.asks", "wants to be your friend");
    /* What stands between an act and each of its words on their way from the device. */
    private static final String BREAK = "\n";

    private PortableMessenger() {
    }

    /** An act with its words as one text, which a device sends it as. */
    public static String text(final MessengerAct act, final List<String> words) {
        final List<String> parts = new ArrayList<>(List.of(act.id()));
        words.forEach(word -> parts.add(word.replace(BREAK, " ")));
        return String.join(BREAK, parts);
    }

    /**
     * Does what {@code player} asked on the device {@code device}, which the others see as {@code name}, about
     * {@code room}: an act {@link #text} wrote.
     */
    public static void act(final ServerPlayer player, final ServerLevel level, final UUID device, final String name,
                           final String room, final String text) {
        final List<String> parts = List.of(text.split(BREAK, -1));
        final MessengerAct act = MessengerAct.byId(parts.getFirst());
        if (act == null || act.desk()) {
            return;
        }
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        final MessengerPlace place = joined == null ? null : MessengerPlace.on(level, joined.network());
        MessengerActions.act(new MessengerCaller(player, level, place,
                new MessengerSessions.Seat(player.getUUID(), device.toString()), name, null, device, false), act, room,
                parts.subList(1, parts.size()));
    }

    /** {@code line} was written in the service at {@code place}: whoever may read it hears of it on their devices. */
    public static void said(final MessengerPlace place, final MessengerLine line) {
        if (line.unheard() || !line.kind().speaks()) {
            return;
        }
        final MessengerBook book = place.book();
        final MessengerRoom room = book.room(line.room());
        final String writer = book.nameAt(line.from());
        final Text from = room == null ? Text.literal(writer) : IN_A_ROOM.with(writer, room.name());
        final Text words = switch (line.kind()) {
            case NUDGE -> NUDGED.text();
            case SENT -> line.parcel() != null && !line.parcel().picture() ? SENT_FILE.with(line.parcel().name())
                    : SENT_PICTURE.text();
            default -> Text.literal(line.text());
        };
        final Collection<String> readers = room == null ? List.of(MessengerLog.otherIn(line.room(), line.from()))
                : room.people().keySet();
        for (final String reader : Set.copyOf(readers)) {
            final MessengerPlace theirs = MessengerAddress.far(reader) ? room == null ? null
                    : place.far(MessengerAddress.homeOf(reader)) : place;
            final MessengerAccount account = theirs == null || reader.equals(line.from()) ? null
                    : theirs.book().find(MessengerAddress.bare(reader));
            if (account != null) {
                final String key = theirs == place ? line.room() : MessengerAddress.at(line.room(), place.home());
                if (!theirs.book().sessions().watches(account.address(), key, theirs.now())) {
                    alert(theirs, account, from, words);
                }
            }
        }
    }

    /** {@code name} asked {@code account}, of the service at {@code place}, to be friends. */
    public static void asked(final MessengerPlace place, final MessengerAccount account, final String name) {
        alert(place, account, Text.literal(name), ASKS.text());
    }

    private static void alert(final MessengerPlace place, final MessengerAccount account, final Text from,
                              final Text words) {
        final PortableDevices devices = PortableDevices.get(place.level().getServer());
        for (final PortableLinks.Joined joined : PortableLinks.on(place.level(), place.network())) {
            final PortableState state = devices.find(joined.device());
            if (state != null && state.installed().contains(MobileApp.MESSENGER)
                    && account.equals(accountOn(place.book(), joined.device(), state.ownerName()))) {
                devices.deliver(joined.device(), PortableAlert.ofApp(MobileApp.MESSENGER.serializedName(), from, words,
                        place.now()));
            }
        }
    }

    /* The account a device's Messenger is for: the one it signs in by itself, or its owner's own with no password. */
    @Nullable
    private static MessengerAccount accountOn(final MessengerBook book, final UUID device, final String owner) {
        if (owner.isEmpty()) {
            return null;
        }
        for (final MessengerAccount account : book.accounts()) {
            if (Boolean.TRUE.equals(account.remembered().get(MessengerCaller.memory(device.toString(), owner)))) {
                return account;
            }
        }
        return book.openTo(owner);
    }
}
