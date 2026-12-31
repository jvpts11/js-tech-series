/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.web.PagePictures;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerActionPayload;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerPicturePayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What one computer's Messenger windows share: the service's state as it last came, asked for again every couple of
 * seconds while any of them is open, and the line everything they ask goes out on. The list of friends and each
 * conversation may be windows of their own, and all of them are one Messenger, signed in once.
 */
public final class MessengerLink implements MessengerPictures.IAsker {

    private final IHostAddress host;
    private final IHostAddress monitor;
    /* The windows open, each with the conversations it shows now. */
    private final Map<Object, Supplier<List<String>>> windows = new LinkedHashMap<>();
    private MessengerStatePayload state = MessengerStatePayload.none();
    private boolean heard;
    private Text note = Text.EMPTY;
    private MessengerFoundPayload found = new MessengerFoundPayload("", List.of(), List.of());
    private MessengerDeskPayload desk = MessengerDeskPayload.none();
    private boolean deskHeard;
    private long askedAt;
    private boolean deskWanted;

    private static final Map<IHostAddress, MessengerLink> LINKS = new HashMap<>();
    /* The one the server's answers are for: whichever asked last. */
    @Nullable
    private static MessengerLink last;
    /** How often the state is asked for again, so what others say arrives with nothing asked. */
    private static final long POLL_MS = 1_500L;

    private MessengerLink(final IHostAddress host, final IHostAddress monitor) {
        this.host = host;
        this.monitor = monitor;
    }

    /** The Messenger of the computer at {@code host}, seen on the glass at {@code monitor}. */
    static MessengerLink of(final IHostAddress host, final IHostAddress monitor) {
        return LINKS.computeIfAbsent(host, key -> new MessengerLink(key, monitor));
    }

    /** Takes the service's state, for a computer's windows and for a telephone's app alike. */
    public static void accept(final MessengerStatePayload payload) {
        PortableApps.take(payload);
        final MessengerLink link = last;
        if (link != null && !link.windows.isEmpty()) {
            final MessengerStatePayload before = link.state;
            link.state = payload;
            if (!payload.note().isEmpty()) {
                link.note = payload.note();
            }
            if (link.heard) {
                link.tellNews(before, payload);
            }
            link.heard = true;
        }
    }

    public static void accept(final MessengerFoundPayload payload) {
        PortableApps.take(payload);
        if (last != null) {
            last.found = payload;
        }
    }

    public static void accept(final MessengerPicturePayload payload) {
        MessengerPictures.accept(payload);
    }

    public static void accept(final MessengerDeskPayload payload) {
        if (last != null) {
            last.desk = payload;
            last.deskHeard = true;
        }
    }

    /** Forgets every Messenger, as the world is left. */
    static void forgetAll() {
        LINKS.clear();
        last = null;
        MessengerPictures.clear();
        PagePictures.forgetAll();
    }

    /** A window opened: {@code rooms} says which conversations it shows whenever it is asked. */
    void attach(final Object window, final Supplier<List<String>> rooms) {
        windows.put(window, rooms);
        last = this;
        ask();
    }

    /** A window closed; with the last of them whoever was signed in here has gone. */
    void detach(final Object window) {
        if (windows.remove(window) != null && windows.isEmpty()) {
            send(MessengerAct.CLOSE, "");
            state = MessengerStatePayload.none();
            heard = false;
        }
    }

    /** Called as a window is drawn: asks for the state again once it is old. */
    void beat(final Object window, final Supplier<List<String>> rooms) {
        windows.putIfAbsent(window, rooms);
        last = this;
        if (System.currentTimeMillis() - askedAt >= POLL_MS) {
            ask();
        }
    }

    /** The service's own window is drawn: it is asked what it keeps as often. */
    void beatDesk() {
        last = this;
        if (!deskWanted || System.currentTimeMillis() - askedAt >= POLL_MS) {
            deskWanted = true;
            askedAt = System.currentTimeMillis();
            send(MessengerAct.DESK, "");
        }
    }

    /** Asks for the state now, with what the windows have open. */
    void ask() {
        askedAt = System.currentTimeMillis();
        final Set<String> open = new LinkedHashSet<>();
        windows.values().forEach(rooms -> open.addAll(rooms.get()));
        open.remove("");
        final List<String> all = List.copyOf(open);
        send(MessengerAct.LOOK, "", all.subList(0, Math.min(all.size(), MessengerActionPayload.MOST_WORDS))
                .toArray(new String[0]));
    }

    /** Asks {@code act} about {@code room}, with its words. */
    void send(final MessengerAct act, final String room, final String... words) {
        last = this;
        if (act != MessengerAct.LOOK && act != MessengerAct.WRITING && act != MessengerAct.PICTURE) {
            note = Text.EMPTY;
        }
        PacketDistributor.sendToServer(MessengerActionPayload.of(host, monitor, act, room, List.of(words)));
    }

    /** The same with words gathered in a list. */
    void send(final MessengerAct act, final String room, final List<String> words) {
        send(act, room, words.toArray(new String[0]));
    }

    IHostAddress host() {
        return host;
    }

    MessengerStatePayload state() {
        return state;
    }

    /** Whether the service, or that there is none, has been heard of since the first window opened. */
    boolean heard() {
        return heard;
    }

    /** What became of what was last asked, empty when it went well or nothing was. */
    Text note() {
        return note;
    }

    void clearNote() {
        note = Text.EMPTY;
    }

    MessengerFoundPayload found() {
        return found;
    }

    MessengerDeskPayload desk() {
        return desk;
    }

    boolean deskHeard() {
        return deskHeard;
    }

    /** Whoever is signed in here, or null at the door. */
    @Nullable
    MessengerStatePayload.Me me() {
        return state.me().orElse(null);
    }

    /** What the conversation {@code room} is called: the room, or the other one in it. */
    String nameOf(final String room) {
        final MessengerStatePayload.Room kept = state.room(room);
        if (kept != null) {
            return MessengerWords.roomName(kept);
        }
        final MessengerStatePayload.Me me = me();
        final MessengerStatePayload.Person other = me == null || !MessengerLog.isPrivate(room) ? null
                : state.person(MessengerLog.otherIn(room, me.address()));
        return other == null ? "" : other.name();
    }

    /** The conversation this account has with {@code address}. */
    String talkWith(final String address) {
        final MessengerStatePayload.Me me = me();
        return me == null ? "" : MessengerLog.privateRoom(me.address(), address);
    }

    /** How many people ask to be friends. */
    int asks() {
        int count = 0;
        for (final MessengerStatePayload.Person person : state.people()) {
            count += person.tie() == Tie.ASKS ? 1 : 0;
        }
        return count;
    }

    /* What came in a conversation nobody here is looking at, and who asks to be a friend, said in the corner. */
    private void tellNews(final MessengerStatePayload before, final MessengerStatePayload now) {
        if (before.me().isEmpty() || now.me().isEmpty()
                || !before.me().get().address().equals(now.me().get().address())) {
            return;
        }
        final Set<String> watched = new LinkedHashSet<>();
        windows.values().forEach(rooms -> watched.addAll(rooms.get()));
        final Map<String, Long> known = new HashMap<>();
        before.talks().forEach(talk -> talk.last().ifPresent(line -> known.put(talk.room(), line.id())));
        final String me = now.me().get().address();
        for (final MessengerStatePayload.Talk talk : now.talks()) {
            final MessengerStatePayload.Line line = talk.last().orElse(null);
            if (line != null && line.kind().speaks() && !line.from().equals(me) && !watched.contains(talk.room())
                    && line.id() > known.getOrDefault(talk.room(), 0L)) {
                final MessengerStatePayload.Person from = now.person(line.from());
                final String name = from == null ? line.from() : from.name();
                final MessengerStatePayload.Room room = now.room(talk.room());
                raise(room == null ? name : PagePen.say(MessengerTexts.IN_A_ROOM.with(name,
                        MessengerWords.roomName(room))), line.kind() == MessengerLine.Kind.NUDGE
                        ? PagePen.say(MessengerTexts.NUDGED.with(name)) : MessengerWords.gist(line),
                        MessengerTalkApp.keyOf(talk.room()));
            }
        }
        final List<String> asked = new ArrayList<>();
        before.people().stream().filter(person -> person.tie() == Tie.ASKS).forEach(p -> asked.add(p.address()));
        for (final MessengerStatePayload.Person person : now.people()) {
            if (person.tie() == Tie.ASKS && !asked.contains(person.address())) {
                raise(person.name(), PagePen.say(MessengerTexts.WANTS_FRIEND), MessengerApp.KEY);
            }
        }
    }

    private void raise(final String title, final String body, final String opens) {
        final String program = ProgramClient.nameOf("messenger");
        ActiveDesktop.raise(host, title, body, opens, -1, 0L, program, "");
    }

    /** Hands {@code use} the picture that came with a line of {@code room}, once it has come here too. */
    void picture(final String room, final String line, final Consumer<MessengerPictures.Drawn> use) {
        MessengerPictures.with(this, room, line, use);
    }

    @Override
    public void ask(final String room, final String what) {
        send(MessengerAct.PICTURE, room, what);
    }
}
