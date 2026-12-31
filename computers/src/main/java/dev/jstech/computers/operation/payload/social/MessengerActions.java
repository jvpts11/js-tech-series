/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.MessengerTies;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerPicturePayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.portable.PortableMessenger;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a player does on the Messenger, carried out by the service (computers/docs/design/programs.md): signing in and
 * making an account, the friends, the rooms, what is said and what is sent. A computer's window and a telephone's app
 * ask alike. Each is answered with everything their account sees now, and whoever else it touches is told at once.
 */
@TextHolder
public final class MessengerActions {

    /** What a settings' word says of somebody taken out of the room. */
    public static final String OUT = "out";
    /** What a word of yes or no says yes with. */
    public static final String YES = "yes";

    private static final TextKey UNREACHED = TextKey.of("jsc.messenger.no.reach",
            "There is no way to the network of %s now");
    private static final TextKey NOBODY = TextKey.of("jsc.messenger.no.somebody", "Nobody goes by %s");
    private static final TextKey YOURSELF = TextKey.of("jsc.messenger.no.yourself", "That is you");
    private static final TextKey NOT_FRIENDS = TextKey.of("jsc.messenger.no.friends",
            "Only friends talk from one network to another");
    private static final TextKey ASKED = TextKey.of("jsc.messenger.asked", "%s was asked to be your friend");
    private static final TextKey TOLD = TextKey.of("jsc.messenger.told",
            "Whoever keeps this Messenger was told you want a new password");

    private MessengerActions() {
    }

    /** Does what {@code caller} asked, and answers them. */
    public static void act(final MessengerCaller caller, final MessengerAct act, final String room,
                           final List<String> words) {
        final MessengerPlace place = caller.place();
        if (place == null) {
            /*
             * No server of this network runs it, or the one that did has stopped. The window is told so rather than
             * left waiting: words typed into a service that is not there would look sent and be read by nobody.
             */
            if (act.desk()) {
                PacketDistributor.sendToPlayer(caller.player(), MessengerDeskPayload.none());
            } else if (act != MessengerAct.CLOSE) {
                PacketDistributor.sendToPlayer(caller.player(), MessengerStatePayload.none());
            }
            return;
        }
        if (act.desk()) {
            MessengerDesk.act(caller, place, act, room, words);
            return;
        }
        if (act == MessengerAct.CLOSE) {
            leave(caller, place);
            return;
        }
        enter(caller, place);
        final MessengerAccount me = accountAt(place, caller.seat());
        final Text note = me == null ? atTheDoor(caller, place, act, words)
                : signedIn(caller, place, me, act, room, words);
        if (note != null) {
            answer(caller, place, note);
        }
    }

    /** What the window at {@code seat}, with {@code player} before it, shows of the service at {@code place} now. */
    public static MessengerStatePayload seenAt(final MessengerPlace place, final MessengerSessions.Seat seat,
                                               final String player) {
        return MessengerViews.of(place, seat, player, atServer(place, seat), Text.EMPTY);
    }

    /** What the account {@code address} finds at {@code place} by the words {@code asked}. */
    public static MessengerFoundPayload foundBy(final MessengerPlace place, final String address, final String asked) {
        return MessengerViews.find(place, place.book().find(address), asked);
    }

    /** The network itself says {@code words} in a room, under its own name. */
    public static void announce(final MessengerPlace place, final MessengerRoom room, final String words) {
        final MessengerLine line = place.book().log().add(room.key(), place.networkName(), words, place.now(),
                MessengerLine.Kind.SAID, 0, false, null);
        place.changed();
        tellEveryone(place);
        PortableMessenger.said(place, line);
    }

    /** Sends everybody with the Messenger of {@code place} open what they see of it now. */
    static void tellEveryone(final MessengerPlace place) {
        for (final MessengerSessions.Seat seat : List.copyOf(place.book().sessions().here(place.now()).keySet())) {
            // Whoever left the game without closing it is not here either, once their window has been quiet a while.
            final ServerPlayer player = place.level().getServer().getPlayerList().getPlayer(seat.player());
            if (player != null) {
                PacketDistributor.sendToPlayer(player, seenAt(place, seat, player.getGameProfile().getName()));
            }
        }
    }

    /** Whether the machine at {@code seat} is the very server the service runs on. */
    static boolean atServer(final MessengerPlace place, final MessengerSessions.Seat seat) {
        return seat.machine().equals(serverMachine(place));
    }

    /** What the server of {@code place} goes by as a machine somebody sits at. */
    static String serverMachine(final MessengerPlace place) {
        return place.host().id();
    }

    /* A window was heard of: whoever this machine signs in by itself is in, as is whoever needs no signing in. */
    private static void enter(final MessengerCaller caller, final MessengerPlace place) {
        final MessengerBook book = place.book();
        book.sessions().forgetLongQuiet(place.now());
        final MessengerSessions.Session session = book.sessions().at(caller.seat());
        if (session != null && (!session.address().isEmpty() || !book.rules().open())
                && (session.address().isEmpty() || book.find(session.address()) != null)) {
            return;
        }
        final int before = book.accounts().size();
        MessengerAccount account = MessengerViews.remembered(book, caller.memory(), true);
        if (account == null) {
            account = book.entry(caller.name());
        }
        if (account == null) {
            book.sessions().sign(caller.seat(), "", caller.machine(), place.now());
            return;
        }
        signInAs(caller, place, account);
        if (book.accounts().size() != before) {
            place.changed();
        }
    }

    private static void signInAs(final MessengerCaller caller, final MessengerPlace place,
                                 final MessengerAccount account) {
        place.book().sessions().sign(caller.seat(), account.address(), caller.machine(), place.now());
        account.seen(place.now(), caller.machine());
        tellAround(place, account);
    }

    private static void leave(final MessengerCaller caller, final MessengerPlace place) {
        final MessengerAccount me = accountAt(place, caller.seat());
        place.book().sessions().close(caller.seat());
        if (me != null) {
            me.seen(place.now(), caller.machine());
            place.changed();
            tellAround(place, me);
        }
    }

    /* What somebody not signed in may do: sign in, make an account, or say they forgot their password. */
    @Nullable
    private static Text atTheDoor(final MessengerCaller caller, final MessengerPlace place, final MessengerAct act,
                                  final List<String> words) {
        final MessengerBook book = place.book();
        switch (act) {
            case SIGN_IN -> {
                final String address = place.resolve(word(words, 0));
                final Text refused = book.admits(address == null ? word(words, 0) : address, word(words, 1),
                        caller.name()).orElse(null);
                if (refused != null) {
                    return refused;
                }
                final MessengerAccount account = book.find(MessengerAddress.bare(address));
                remember(caller, book, account, YES.equals(word(words, 2)), YES.equals(word(words, 3)));
                account.mood(Mood.byId(word(words, 4)));
                signInAs(caller, place, account);
                place.changed();
            }
            case MAKE -> {
                final Text refused = book.make(word(words, 0), word(words, 1), word(words, 2), word(words, 3),
                        caller.name()).orElse(null);
                if (refused != null) {
                    return refused;
                }
                final MessengerAccount account = book.find(word(words, 0).strip());
                account.mood(Mood.byId(word(words, 4)));
                remember(caller, book, account, true, true);
                signInAs(caller, place, account);
                for (final String friend : words.subList(Math.min(5, words.size()), words.size())) {
                    ask(place, account, friend, "");
                }
                place.changed();
                tellEveryone(place);
            }
            case FORGOT -> {
                final String address = place.resolve(word(words, 0));
                final MessengerAccount account = address == null ? null : book.find(address);
                if (account != null) {
                    account.askPassword(true);
                    place.changed();
                }
                // Said whether or not there is such an account: a door does not tell who lives there.
                return TOLD.text();
            }
            default -> {
                // Anything else is a window that has not heard yet that it is at the door, and hears it now.
            }
        }
        return Text.EMPTY;
    }

    /* What somebody signed in did; what to say of it, or null when they were answered with something else. */
    @Nullable
    private static Text signedIn(final MessengerCaller caller, final MessengerPlace place, final MessengerAccount me,
                                 final MessengerAct act, final String room, final List<String> words) {
        final MessengerBook book = place.book();
        final MessengerSessions sessions = book.sessions();
        switch (act) {
            case LOOK -> sessions.look(caller.seat(), words, place.now());
            case SIGN_OUT -> {
                me.remembered().computeIfPresent(caller.memory(), (memory, alone) -> false);
                me.seen(place.now(), caller.machine());
                sessions.sign(caller.seat(), "", caller.machine(), place.now());
                changed(place, me);
            }
            case MOOD -> {
                me.mood(Mood.byId(word(words, 0)));
                changed(place, me);
            }
            case WORDS -> {
                me.words(word(words, 0));
                changed(place, me);
            }
            case SHOW -> {
                book.show(me, word(words, 0), word(words, 1));
                changed(place, me);
            }
            case LOCK -> {
                me.lock(word(words, 0));
                place.changed();
            }
            case SAY, NUDGE, SEND -> {
                return speak(caller, place, me, act, room, words);
            }
            case WRITING -> {
                sessions.writes(caller.seat(), words.isEmpty() && talking(place, me, room) != null ? room : "",
                        place.now());
                tellRoom(place, me, room);
                return null;
            }
            case TAKE, TURN_DOWN, GIVE_UP -> {
                final MessengerPlace.Where where = talking(place, me, room);
                if (where == null) {
                    return Text.EMPTY;
                }
                Text note = Text.EMPTY;
                if (act == MessengerAct.TAKE) {
                    note = MessengerParcels.take(caller, where, number(word(words, 0)));
                } else {
                    MessengerParcels.drop(where, number(word(words, 0)));
                }
                where.place().changed();
                tellRoom(place, me, room);
                return note;
            }
            case ASK, ACCEPT, NOT_NOW, BLOCK, UNBLOCK, DROP -> {
                final Text note = tie(place, me, act, words);
                place.changed();
                tellEveryone(place);
                return note;
            }
            case MAKE_ROOM, ENTER, INVITE, LEAVE, SETTINGS, DELETE_ROOM -> {
                return rooms(place, me, act, room, words);
            }
            case FIND -> {
                PacketDistributor.sendToPlayer(caller.player(), MessengerViews.find(place, me, word(words, 0)));
                return null;
            }
            case PICTURE -> {
                picture(caller, place, me, room, word(words, 0));
                return null;
            }
            default -> {
                // Signing in twice, or something only somebody at the door does.
            }
        }
        return Text.EMPTY;
    }

    /* Something is said, nudged or sent. */
    private static Text speak(final MessengerCaller caller, final MessengerPlace place, final MessengerAccount me,
                              final MessengerAct act, final String room, final List<String> words) {
        final MessengerPlace.Where where = talking(place, me, room);
        if (where == null) {
            return MessengerLog.isPrivate(room) ? UNREACHED.with(MessengerLog.otherIn(room, me.address()))
                    : Text.EMPTY;
        }
        final String other = MessengerLog.otherIn(room, me.address());
        final MessengerPlace theirs = MessengerAddress.far(other) ? place.placeOf(other) : null;
        if (MessengerAddress.far(other)) {
            if (theirs == null) {
                return UNREACHED.with(nameOf(place, other));
            }
            if (me.tieWith(other) != Tie.FRIENDS) {
                return NOT_FRIENDS.text();
            }
        } else if (!other.isEmpty() && place.book().find(other) == null) {
            return NOBODY.with(other);
        }
        final MessengerLine.Kind kind = act == MessengerAct.SAY ? MessengerLine.Kind.SAID
                : act == MessengerAct.NUDGE ? MessengerLine.Kind.NUDGE : MessengerLine.Kind.SENT;
        final String text = act == MessengerAct.SAY ? word(words, 0) : "";
        if (act == MessengerAct.SAY && text.isBlank()) {
            return Text.EMPTY;
        }
        MessengerParcels.Read read = null;
        Parcel parcel = null;
        final boolean picture = YES.equals(word(words, 1));
        if (act == MessengerAct.SEND) {
            read = MessengerParcels.read(caller, word(words, 0), picture);
            if (!read.refused().isEmpty()) {
                return read.refused();
            }
            parcel = MessengerParcels.put(caller, where.place(), read, picture);
            if (parcel == null) {
                return MessengerParcels.noRoom(read);
            }
        }
        final int ink = act == MessengerAct.SAY ? (int) number(word(words, 1)) : 0;
        final MessengerBook book = where.place().book();
        final MessengerLine line = book.log().add(where.room(), where.who(), text, where.place().now(), kind, ink,
                book.unheard(where.room(), where.who()), parcel);
        me.readTo(room, line.id());
        book.sessions().writes(caller.seat(), "", place.now());
        if (theirs != null) {
            deliver(caller, place, me, theirs, MessengerAddress.bare(other), line, read, picture);
        }
        where.place().changed();
        if (where.place() != place) {
            place.changed();
        }
        tellRoom(place, me, room);
        PortableMessenger.said(where.place(), line);
        if (act == MessengerAct.SAY) {
            JscEvents.award(caller.player(), JscEvents.MESSAGE_SENT);
        }
        return Text.EMPTY;
    }

    /* The same line on the other's own service, with what came with it on that server's disk as well. */
    private static void deliver(final MessengerCaller caller, final MessengerPlace place, final MessengerAccount me,
                                final MessengerPlace theirs, final String other, final MessengerLine line,
                                @Nullable final MessengerParcels.Read read, final boolean picture) {
        final String mine = theirs.seen(place, me.address());
        final String room = MessengerLog.privateRoom(other, mine);
        final Parcel parcel = read == null ? null : MessengerParcels.put(caller, theirs, read, picture);
        final MessengerBook book = theirs.book();
        final MessengerLine there = book.log().add(room, mine, line.text(), line.at(), line.kind(), line.ink(),
                book.unheard(room, mine), parcel == null && read != null
                        ? new Parcel(read.name(), read.bytes(), picture, Parcel.State.LOST, line.at(), line.at(), "")
                        : parcel);
        theirs.changed();
        tellEveryone(theirs);
        PortableMessenger.said(theirs, there);
    }

    /* Friends asked, taken, let go and kept out. */
    private static Text tie(final MessengerPlace place, final MessengerAccount me, final MessengerAct act,
                            final List<String> words) {
        if (act == MessengerAct.ASK) {
            return ask(place, me, word(words, 0), word(words, 1));
        }
        final String other = word(words, 0);
        final MessengerTies.Side theirs = place.side(other);
        if (theirs == null) {
            // Out of reach, or gone: what is on this side alone is all there is to change.
            if (act == MessengerAct.BLOCK) {
                me.block(other);
            } else {
                me.drop(other);
                me.blocked().remove(other);
            }
            return Text.EMPTY;
        }
        final MessengerPlace far = place.placeOf(other);
        final MessengerTies.Side mine = new MessengerTies.Side(me, far.seen(place, me.address()));
        switch (act) {
            case ACCEPT -> MessengerTies.accept(mine, theirs);
            case NOT_NOW -> MessengerTies.refuse(mine, theirs);
            case BLOCK -> MessengerTies.block(mine, theirs);
            case UNBLOCK -> MessengerTies.unblock(mine, theirs);
            default -> MessengerTies.drop(mine, theirs);
        }
        if (far != place) {
            far.changed();
            tellEveryone(far);
        }
        return Text.EMPTY;
    }

    private static Text ask(final MessengerPlace place, final MessengerAccount me, final String typed,
                            final String words) {
        final String other = place.resolve(typed);
        if (other == null) {
            return UNREACHED.with(typed.strip());
        }
        if (other.equals(me.address())) {
            return YOURSELF.text();
        }
        final MessengerTies.Side theirs = place.side(other);
        if (theirs == null) {
            return NOBODY.with(typed.strip());
        }
        final MessengerPlace far = place.placeOf(other);
        MessengerTies.ask(new MessengerTies.Side(me, far.seen(place, me.address())), theirs, words, place.now());
        if (far != place) {
            far.changed();
            tellEveryone(far);
        }
        PortableMessenger.asked(far, theirs.account(), me.name());
        return ASKED.with(theirs.account().name());
    }

    /* Rooms made, entered, left and changed. */
    private static Text rooms(final MessengerPlace place, final MessengerAccount me, final MessengerAct act,
                              final String room, final List<String> words) {
        if (act == MessengerAct.MAKE_ROOM) {
            final String name = word(words, 0).isBlank() ? me.name() : word(words, 0);
            final MessengerRoom made = place.book().makeRoom(me.address(), name, word(words, 1),
                    MessengerRoom.Reach.byId(word(words, 2)));
            for (final String friend : words.subList(Math.min(3, words.size()), words.size())) {
                bring(place, new MessengerPlace.Where(place, made.key(), me.address()), me.address(), friend);
            }
            place.changed();
            tellEveryone(place);
            return Text.EMPTY;
        }
        final MessengerPlace.Where where = place.where(room, me.address());
        if (where == null) {
            return UNREACHED.with(room);
        }
        final MessengerPlace there = where.place();
        final MessengerBook book = there.book();
        Text note = Text.EMPTY;
        switch (act) {
            case ENTER -> {
                note = book.enter(where.room(), where.who(), there.now()).orElse(Text.EMPTY);
                if (note.isEmpty() && there != place) {
                    me.farRooms().add(room);
                }
            }
            case INVITE -> note = bring(place, where, me.address(), word(words, 0));
            case LEAVE -> {
                note = book.takeOut(where.room(), where.who(), where.who(), there.now()).orElse(Text.EMPTY);
                me.farRooms().remove(room);
            }
            case DELETE_ROOM -> {
                note = book.runs(where.room(), where.who()).orElse(Text.EMPTY);
                if (note.isEmpty()) {
                    book.deleteRoom(where.room());
                }
            }
            default -> note = settle(where, words);
        }
        there.changed();
        tellEveryone(there);
        if (there != place) {
            place.changed();
            tellEveryone(place);
        }
        return note;
    }

    /* The room's settings as its owner left them: what it is called and is for, who finds it, who may do what. */
    private static Text settle(final MessengerPlace.Where where, final List<String> words) {
        final MessengerBook book = where.place().book();
        final Text refused = book.runs(where.room(), where.who()).orElse(null);
        final MessengerRoom room = where.kept();
        if (refused != null || room == null) {
            return refused == null ? Text.EMPTY : refused;
        }
        room.set(word(words, 0), word(words, 1), MessengerRoom.Reach.byId(word(words, 2)));
        final Map<String, String> roles = new LinkedHashMap<>();
        for (int at = 3; at + 1 < words.size(); at += 2) {
            roles.put(words.get(at), words.get(at + 1));
        }
        roles.forEach((who, role) -> {
            if (who.equals(where.who()) || room.roleOf(who) == null) {
                return; // the owner stays one, and nobody is made up who is not in it
            }
            if (OUT.equals(role)) {
                book.takeOut(where.room(), where.who(), who, where.place().now());
            } else if (!MessengerRoom.Role.OWNER.id().equals(role)) {
                room.people().put(who, MessengerRoom.Role.byId(role));
            }
        });
        return Text.EMPTY;
    }

    /* {@code by} brings somebody, as {@code by}'s own service names them, into a room wherever it is kept. */
    private static Text bring(final MessengerPlace place, final MessengerPlace.Where where, final String by,
                              final String typed) {
        final String who = place.resolve(typed);
        final MessengerTies.Side side = who == null ? null : place.side(who);
        if (side == null) {
            return NOBODY.with(typed);
        }
        final MessengerPlace home = place.placeOf(who);
        final MessengerPlace there = where.place();
        final String named = there.seen(home, side.account().address());
        if (side.account().tieWith(home.seen(place, by)) == Tie.BLOCKED) {
            return Text.EMPTY;
        }
        final Text note = there.book().invite(where.room(), where.who(), named, there.now()).orElse(Text.EMPTY);
        final MessengerRoom room = where.kept();
        if (room != null && room.roleOf(named) != null && !home.network().equals(there.network())) {
            side.account().farRooms().add(MessengerAddress.at(where.room(), there.home()));
            home.changed();
            tellEveryone(home);
        }
        return note;
    }

    /* A picture asked for: one an account is known by, or one that came with a line of {@code room}. */
    private static void picture(final MessengerCaller caller, final MessengerPlace place, final MessengerAccount me,
                                final String room, final String what) {
        String content = "";
        if (room.isEmpty()) {
            content = place.book().drawing(what);
            for (final MessengerPlace far : content.isEmpty() ? place.allFar() : List.<MessengerPlace>of()) {
                content = content.isEmpty() ? far.book().drawing(what) : content;
            }
        } else {
            final MessengerPlace.Where where = talking(place, me, room);
            final MessengerLine line = where == null ? null
                    : where.place().book().log().find(where.room(), number(what));
            if (line != null && line.shownTo(where.who()) && line.parcel() != null && line.parcel().picture()) {
                final String kept = MessengerParcels.content(where.place(), line.parcel());
                content = kept == null || kept.length() > MessengerPicturePayload.MOST ? "" : kept;
            }
        }
        PacketDistributor.sendToPlayer(caller.player(), new MessengerPicturePayload(
                room.isEmpty() ? what : room + "/" + what, content));
    }

    /* Where {@code room} is kept, when this account may speak in it; or null. */
    @Nullable
    private static MessengerPlace.Where talking(final MessengerPlace place, final MessengerAccount me,
                                                final String room) {
        final MessengerPlace.Where where = place.where(room, me.address());
        return where != null && where.place().book().mayTalk(where.room(), where.who()) ? where : null;
    }

    /* Everybody who may have that conversation before them sees it as it is now. */
    private static void tellRoom(final MessengerPlace place, final MessengerAccount me, final String room) {
        final List<MessengerPlace> told = new ArrayList<>(List.of(place));
        final MessengerPlace.Where where = place.where(room, me.address());
        if (where != null && where.place() != place) {
            told.add(where.place());
        }
        final String other = MessengerLog.otherIn(room, me.address());
        final MessengerPlace theirs = MessengerAddress.far(other) ? place.placeOf(other) : null;
        if (theirs != null) {
            told.add(theirs);
        }
        told.forEach(MessengerActions::tellEveryone);
    }

    /* The account changed how it is seen: written down, and told to everybody who may see it. */
    private static void changed(final MessengerPlace place, final MessengerAccount me) {
        place.changed();
        tellAround(place, me);
    }

    private static void tellAround(final MessengerPlace place, final MessengerAccount me) {
        tellEveryone(place);
        final Map<String, MessengerPlace> theirs = new LinkedHashMap<>();
        for (final String friend : me.friends()) {
            final MessengerPlace far = MessengerAddress.far(friend) ? place.placeOf(friend) : null;
            if (far != null) {
                theirs.put(far.home(), far);
            }
        }
        theirs.values().forEach(MessengerActions::tellEveryone);
    }

    /* Remembers the account on this machine for this player, in place of whichever it remembered. */
    private static void remember(final MessengerCaller caller, final MessengerBook book, final MessengerAccount account,
                                 final boolean here, final boolean alone) {
        book.accounts().forEach(other -> other.remembered().remove(caller.memory()));
        if (here || alone) {
            account.remembered().put(caller.memory(), alone);
        }
    }

    @Nullable
    private static MessengerAccount accountAt(final MessengerPlace place, final MessengerSessions.Seat seat) {
        final MessengerSessions.Session session = place.book().sessions().at(seat);
        return session == null ? null : place.book().find(session.address());
    }

    private static void answer(final MessengerCaller caller, final MessengerPlace place, final Text note) {
        PacketDistributor.sendToPlayer(caller.player(), MessengerViews.of(place, caller.seat(), caller.name(),
                caller.atServer(), note));
    }

    private static String nameOf(final MessengerPlace place, final String address) {
        final MessengerBook.Known known = place.book().known().get(address);
        return known == null ? MessengerAddress.bare(address) : known.name();
    }

    private static String word(final List<String> words, final int at) {
        return at < words.size() ? words.get(at) : "";
    }

    private static long number(final String word) {
        try {
            return Long.parseLong(word.strip());
        } catch (final NumberFormatException notOne) {
            return 0L;
        }
    }
}
