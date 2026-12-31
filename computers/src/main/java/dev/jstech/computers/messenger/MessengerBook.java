/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Everything one Messenger Service keeps (computers/docs/design/programs.md): its accounts, its rooms, how it is run
 * and every conversation, with who is signed in where. It belongs to the server that runs it and goes with it.
 *
 * <p>Pure: no part of the game. What touches two services at once, a friend of another network, is done on each of the
 * two by {@link MessengerTies} and by whoever speaks for the network.
 */
@TextHolder
public final class MessengerBook {

    private final Map<String, MessengerAccount> accounts = new LinkedHashMap<>();
    private final Map<String, MessengerRoom> rooms = new LinkedHashMap<>();
    /* The pictures the accounts show that are neither a player's face nor an item, by the mark each is known by. */
    private final Map<String, String> drawings = new LinkedHashMap<>();
    /* What was last known of people of other networks, for when theirs cannot be reached. */
    private final Map<String, Known> known = new LinkedHashMap<>();
    private final MessengerLog log = new MessengerLog();
    private final MessengerSessions sessions = new MessengerSessions();
    private final ServiceClock clock = new ServiceClock();
    private MessengerRules rules = MessengerRules.AT_FIRST;
    private int nextRoom = 1;
    /* Whether it served a network before there were accounts, so everybody there finds theirs already made. */
    private boolean carriedOver;

    /** The longest name an account shows. */
    public static final int MOST_NAME = 24;
    /** What starts a picture that is a player's face, an item, or one of the service's own drawings. */
    public static final String SKIN = "skin:";
    public static final String ITEM = "item:";
    public static final String DRAWING = "pic:";
    /** The largest text a drawing may be: a picture of 32 dots a side, whatever is on it. */
    public static final int MOST_DRAWING = 4_096;

    private static final TextKey EVERYBODY = TextKey.of("jsc.messenger.everybody", "Everybody");
    static final TextKey BAD_ADDRESS = TextKey.of("jsc.messenger.no.bad_address",
            "%s is no address: small letters, digits, dots and hyphens");
    static final TextKey TAKEN = TextKey.of("jsc.messenger.no.taken", "Somebody here already has the address %s");
    static final TextKey NO_NAME = TextKey.of("jsc.messenger.no.name", "The others need a name to know you by");
    static final TextKey NO_ACCOUNT = TextKey.of("jsc.messenger.no.account", "Nobody here has the address %s");
    static final TextKey WRONG = TextKey.of("jsc.messenger.no.password", "That is not the password of %s");
    static final TextKey NOT_YOURS = TextKey.of("jsc.messenger.no.not_yours",
            "%s has no password, and opens only for whoever made it");
    static final TextKey NO_ROOM = TextKey.of("jsc.messenger.no.room", "That room is not there any more");
    static final TextKey NOT_INVITED = TextKey.of("jsc.messenger.no.invited", "Only who is invited comes into %s");
    static final TextKey MAY_NOT = TextKey.of("jsc.messenger.no.may_not", "Only the owner of %s does that");
    static final TextKey MAY_NOT_INVITE = TextKey.of("jsc.messenger.no.may_not_invite", "You may not invite to %s");

    public MessengerBook() {
        openLobby();
    }

    public MessengerLog log() {
        return log;
    }

    /** What the world's clock showed when what it keeps was written. */
    public ServiceClock clock() {
        return clock;
    }

    public MessengerSessions sessions() {
        return sessions;
    }

    public MessengerRules rules() {
        return rules;
    }

    public void rules(final MessengerRules now) {
        this.rules = now;
    }

    public boolean carriedOver() {
        return carriedOver;
    }

    /* The accounts */

    /** Every account, in the order they were made. */
    public Collection<MessengerAccount> accounts() {
        return List.copyOf(accounts.values());
    }

    /** The account at the short address {@code address}, or null. */
    @Nullable
    public MessengerAccount find(final String address) {
        return accounts.get(address.toLowerCase(Locale.ROOT));
    }

    /**
     * Makes an account for {@code player}, who keeps it behind {@code lock}, a password's own mark, or behind nothing
     * and then alone; the reason it was not made, if it was not.
     */
    public Optional<Text> make(final String address, final String name, final String picture, final String lock,
                               final String player) {
        final String plain = address.strip().toLowerCase(Locale.ROOT);
        if (!MessengerAddress.valid(plain)) {
            return Optional.of(BAD_ADDRESS.with(address));
        }
        if (accounts.containsKey(plain)) {
            return Optional.of(TAKEN.with(plain));
        }
        if (name.isBlank()) {
            return Optional.of(NO_NAME.text());
        }
        final MessengerAccount account = new MessengerAccount(plain, clip(name.strip()), this.pictureOf(picture,
                player));
        account.lock(lock);
        account.player(player);
        accounts.put(plain, account);
        final MessengerRoom lobby = rooms.get(MessengerLog.LOBBY);
        if (lobby != null) {
            lobby.people().put(plain, MessengerRoom.Role.TALKS);
        }
        return Optional.empty();
    }

    /**
     * The account {@code player} opens without being asked for anything: theirs, with no password, or with one that a
     * service asking for no account does not ask for either; or null.
     */
    @Nullable
    public MessengerAccount openTo(final String player) {
        for (final MessengerAccount account : accounts.values()) {
            if ((account.lock().isEmpty() || rules.open()) && account.player().equalsIgnoreCase(player)) {
                return account;
            }
        }
        return null;
    }

    /**
     * The account {@code player} is in here without signing in, made now when the service asks for none or served this
     * network before there were any; null when they have to sign in.
     */
    @Nullable
    public MessengerAccount entry(final String player) {
        final MessengerAccount theirs = openTo(player);
        if (theirs != null || !rules.open() && !carriedOver) {
            return theirs;
        }
        final String wanted = MessengerAddress.of(player);
        String address = wanted.isEmpty() ? "player" : wanted;
        for (int n = 2; accounts.containsKey(address); n++) {
            address = (wanted.length() > MessengerAddress.MOST - 4 ? wanted.substring(0, MessengerAddress.MOST - 4)
                    : wanted) + n;
        }
        make(address, player, SKIN + player, "", player);
        return find(address);
    }

    /** Whether {@code player} may sign in as {@code address} with {@code lock}; the reason not, if not. */
    public Optional<Text> admits(final String address, final String lock, final String player) {
        final MessengerAccount account = find(MessengerAddress.bare(address.strip()));
        if (account == null) {
            return Optional.of(NO_ACCOUNT.with(address.strip()));
        }
        if (account.lock().isEmpty()) {
            return account.player().equalsIgnoreCase(player) ? Optional.empty()
                    : Optional.of(NOT_YOURS.with(account.address()));
        }
        return account.lock().equals(lock) ? Optional.empty() : Optional.of(WRONG.with(account.address()));
    }

    /** Deletes the account {@code address}: out of every room, off everybody's list, signed out wherever it is. */
    public void deleteAccount(final String address) {
        final MessengerAccount gone = accounts.remove(address);
        if (gone == null) {
            return;
        }
        sessions.sendOut(address);
        accounts.values().forEach(other -> {
            other.drop(address);
            other.blocked().remove(address);
        });
        new ArrayList<>(rooms.values()).forEach(room -> room.leave(address));
        keepDrawings();
    }

    /** Changes how {@code account} is shown. */
    public void show(final MessengerAccount account, final String name, final String picture) {
        account.show(clip(name.strip()), picture.isBlank() ? "" : pictureOf(picture, account.player()));
        keepDrawings();
    }

    /** The drawing known by {@code mark}, or empty for none. */
    public String drawing(final String mark) {
        return drawings.getOrDefault(mark, "");
    }

    public Map<String, String> drawings() {
        return drawings;
    }

    /** What is known of people of other networks. */
    public Map<String, Known> known() {
        return known;
    }

    /* The rooms */

    /** Every room, in the order they were made. */
    public Collection<MessengerRoom> rooms() {
        return List.copyOf(rooms.values());
    }

    /** The room known by {@code key}, or null. */
    @Nullable
    public MessengerRoom room(final String key) {
        return rooms.get(key);
    }

    /** Makes a room of {@code owner}'s and puts them in it. */
    public MessengerRoom makeRoom(final String owner, final String name, final String about,
                                  final MessengerRoom.Reach reach) {
        final MessengerRoom room = new MessengerRoom(MessengerRoom.MARK + nextRoom++, name, "", reach);
        room.set(name, about, reach);
        room.people().put(owner, MessengerRoom.Role.OWNER);
        rooms.put(room.key(), room);
        return room;
    }

    /** Puts {@code who} into the room {@code key}, which has to be open to them; the reason not, if not. */
    public Optional<Text> enter(final String key, final String who, final long at) {
        final MessengerRoom room = rooms.get(key);
        if (room == null) {
            return Optional.of(NO_ROOM.text());
        }
        if (room.roleOf(who) != null) {
            return Optional.empty();
        }
        if (!room.opensTo(who)) {
            return Optional.of(NOT_INVITED.with(room.name()));
        }
        bringIn(room, who, at);
        return Optional.empty();
    }

    /** {@code by} brings {@code who} into the room {@code key}; the reason not, if not. */
    public Optional<Text> invite(final String key, final String by, final String who, final long at) {
        final MessengerRoom room = rooms.get(key);
        if (room == null) {
            return Optional.of(NO_ROOM.text());
        }
        if (!room.mayInvite(by) && !room.opensTo(who)) {
            return Optional.of(MAY_NOT_INVITE.with(room.name()));
        }
        final MessengerAccount invited = find(who);
        // Whoever keeps the other out is not brought anywhere by them, and the one inviting is not told.
        if (room.roleOf(who) == null && (invited == null || invited.tieWith(by) != Tie.BLOCKED)) {
            bringIn(room, who, at);
        }
        return Optional.empty();
    }

    /** {@code who} leaves the room {@code key}, or its owner takes them out. */
    public Optional<Text> takeOut(final String key, final String by, final String who, final long at) {
        final MessengerRoom room = rooms.get(key);
        if (room == null || room.roleOf(who) == null) {
            return Optional.empty();
        }
        if (!by.equals(who) && room.roleOf(by) != MessengerRoom.Role.OWNER) {
            return Optional.of(MAY_NOT.with(room.name()));
        }
        room.leave(who);
        if (room.people().isEmpty() && !MessengerLog.LOBBY.equals(key)) {
            deleteRoom(key);
        } else {
            log.add(key, who, "", at, MessengerLine.Kind.WENT, 0, false, null);
        }
        return Optional.empty();
    }

    /** Whether {@code by} may change the room {@code key}; the reason not, if not. */
    public Optional<Text> runs(final String key, final String by) {
        final MessengerRoom room = rooms.get(key);
        if (room == null) {
            return Optional.of(NO_ROOM.text());
        }
        return room.roleOf(by) == MessengerRoom.Role.OWNER ? Optional.empty() : Optional.of(MAY_NOT.with(room.name()));
    }

    /** Deletes the room {@code key} and everything said in it. */
    public void deleteRoom(final String key) {
        if (rooms.remove(key) != null) {
            log.delete(key);
            accounts.values().forEach(account -> account.read().remove(key));
        }
    }

    /** What whoever {@code address} names is called: their account's name, or the address of one that is gone. */
    public String nameAt(final String address) {
        final MessengerAccount account = find(address);
        final Known far = known.get(address);
        return account != null ? account.name() : far != null ? far.name() : MessengerAddress.bare(address);
    }

    /** What the conversation {@code room} is called to whoever is not in it: the room's name, or its two people's. */
    public String nameOf(final String room) {
        final MessengerRoom kept = rooms.get(room);
        if (kept != null) {
            return kept.name();
        }
        final String first = MessengerLog.otherIn(room, "");
        return first.isEmpty() ? room : nameAt(first) + ", " + nameAt(MessengerLog.otherIn(room, first));
    }

    /* The conversations */

    /** Whether {@code who} may read and write in {@code room}: one of its two, or somebody in it. */
    public boolean mayTalk(final String room, final String who) {
        if (MessengerLog.isPrivate(room)) {
            return MessengerLog.between(room, who);
        }
        final MessengerRoom kept = rooms.get(room);
        return kept != null && kept.roleOf(who) != null;
    }

    /** The conversations of {@code account}, the one spoken in last first: its rooms and the people it talked with. */
    public List<String> talksOf(final MessengerAccount account) {
        final Set<String> found = new LinkedHashSet<>();
        for (final String room : log.rooms()) {
            if (mayTalk(room, account.address()) && log.last(room, account.address()) != null) {
                found.add(room);
            }
        }
        final List<String> out = new ArrayList<>(found);
        out.sort((a, b) -> Long.compare(log.last(b, account.address()).id(), log.last(a, account.address()).id()));
        for (final MessengerRoom room : rooms.values()) {
            if (room.roleOf(account.address()) != null && !found.contains(room.key())) {
                out.add(room.key());
            }
        }
        return List.copyOf(out);
    }

    /** Whether what {@code from} writes in {@code room} is kept from the other, who will not hear of them. */
    public boolean unheard(final String room, final String from) {
        if (!MessengerLog.isPrivate(room)) {
            return false;
        }
        final MessengerAccount other = find(MessengerLog.otherIn(room, from));
        return other != null && other.tieWith(from) == Tie.BLOCKED;
    }

    /** What the service weighs on its server's disk, in bytes: what was said, and the pictures its people show. */
    public long bytes() {
        long weight = log.bytes();
        for (final String drawing : drawings.values()) {
            weight += drawing.length();
        }
        return weight;
    }

    /** Forgets it all, as a service just installed: the service was removed from its server. */
    public void clear() {
        accounts.clear();
        rooms.clear();
        drawings.clear();
        known.clear();
        log.deleteAll();
        rules = MessengerRules.AT_FIRST;
        nextRoom = 1;
        carriedOver = false;
        openLobby();
    }

    /* Being read back */

    /** Takes back what was saved of the service itself, before its accounts and rooms. */
    public void restore(final MessengerRules saved, final int next, final boolean carried) {
        accounts.clear();
        rooms.clear();
        rules = saved;
        nextRoom = Math.max(1, next);
        carriedOver = carried;
    }

    public void restore(final MessengerAccount account) {
        accounts.put(account.address(), account);
    }

    public void restore(final MessengerRoom room) {
        rooms.put(room.key(), room);
    }

    public int nextRoom() {
        return nextRoom;
    }

    /**
     * Takes over what a service of before there were accounts kept: everybody who spoke has an account in their name,
     * friends with whoever they talked to alone, all of it read; the room everybody was in is an open one.
     */
    public void carryOver(final Collection<String> people) {
        carriedOver = true;
        for (final String person : people) {
            final String address = MessengerAddress.of(person);
            if (MessengerAddress.valid(address) && !accounts.containsKey(address)) {
                make(address, person, SKIN + person, "", person);
            }
        }
        for (final String room : log.rooms()) {
            for (final MessengerAccount account : accounts.values()) {
                final MessengerLine last = log.last(room, account.address());
                if (last != null && mayTalk(room, account.address())) {
                    account.readTo(room, last.id());
                }
                final String other = MessengerLog.between(room, account.address())
                        ? MessengerLog.otherIn(room, account.address()) : "";
                if (!other.isEmpty() && !other.equals(account.address()) && accounts.containsKey(other)) {
                    account.befriend(other);
                }
            }
        }
    }

    private void openLobby() {
        rooms.put(MessengerLog.LOBBY, new MessengerRoom(MessengerLog.LOBBY, EVERYBODY.english(), "",
                MessengerRoom.Reach.OPEN));
    }

    private void bringIn(final MessengerRoom room, final String who, final long at) {
        room.people().put(who, room.people().isEmpty() && !MessengerLog.LOBBY.equals(room.key())
                ? MessengerRoom.Role.OWNER : MessengerRoom.Role.TALKS);
        final MessengerLine came = log.add(room.key(), who, "", at, MessengerLine.Kind.CAME, 0, false, null);
        final MessengerAccount account = find(who);
        if (account != null) {
            // What was said before they came is not news to them.
            account.readTo(room.key(), came.id());
        }
    }

    /* The picture an account is given: one of its own drawings by its mark, and the player's face for anything odd. */
    private String pictureOf(final String asked, final String player) {
        if (asked.startsWith(ITEM) || asked.startsWith(SKIN)
                || asked.startsWith(DRAWING) && drawings.containsKey(asked.substring(DRAWING.length()))) {
            return asked;
        }
        if (asked.isBlank() || asked.length() > MOST_DRAWING) {
            return SKIN + player;
        }
        final String mark = MessengerAddress.mark(asked);
        drawings.put(mark, asked);
        return DRAWING + mark;
    }

    /* Lets go of the drawings no account shows any more. */
    private void keepDrawings() {
        final Set<String> shown = new LinkedHashSet<>();
        for (final MessengerAccount account : accounts.values()) {
            if (account.picture().startsWith(DRAWING)) {
                shown.add(account.picture().substring(DRAWING.length()));
            }
        }
        drawings.keySet().retainAll(shown);
    }

    private static String clip(final String name) {
        return name.length() > MOST_NAME ? name.substring(0, MOST_NAME) : name;
    }

    /**
     * What was last seen of somebody of another network.
     *
     * @param name    the name they showed
     * @param shown   their whole address as a player reads it, with their network's domain
     * @param network what their network was called
     * @param picture the picture they showed
     */
    public record Known(String name, String shown, String network, String picture) {
    }
}
