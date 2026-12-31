/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * One person's account on a Messenger Service: the name and the picture the others see, how they show themselves, their
 * friends and who asks to be one, whom they keep out, and how far they have read. The others are named by address: the
 * short one for somebody of the same service, {@code kai}, and the whole one for somebody of another network's,
 * {@code rosa@old-iron.com}.
 */
public final class MessengerAccount {

    /** The longest words somebody puts beside their name, or sends with an ask to be friends. */
    public static final int MOST_WORDS = 60;

    private final String address;
    private String name;
    private String picture;
    private String lock = "";
    private String player = "";
    private Mood mood = Mood.FREE;
    private String words = "";
    private long lastAt;
    private String lastPlace = "";
    private boolean asksPassword;
    private final Set<String> friends = new LinkedHashSet<>();
    private final Map<String, String> asks = new LinkedHashMap<>();
    private final Map<String, Long> asked = new LinkedHashMap<>();
    private final Set<String> blocked = new LinkedHashSet<>();
    private final Map<String, Long> read = new LinkedHashMap<>();
    private final Set<String> farRooms = new LinkedHashSet<>();
    private final Map<String, Boolean> remembered = new LinkedHashMap<>();

    public MessengerAccount(final String address, final String name, final String picture) {
        this.address = address;
        this.name = name;
        this.picture = picture;
    }

    /** Its short address, which never changes: what the service knows it by. */
    public String address() {
        return address;
    }

    public String name() {
        return name;
    }

    /** What the others see beside its name: {@code skin:<player>}, {@code item:<id>} or a picture's own text. */
    public String picture() {
        return picture;
    }

    /** Changes how it is shown: its name, when there is one, and its picture. */
    public void show(final String newName, final String newPicture) {
        if (!newName.isBlank()) {
            this.name = newName.strip();
        }
        if (!newPicture.isBlank()) {
            this.picture = newPicture;
        }
    }

    /** What its password is kept as, empty for an account with none, which its own player alone signs in to. */
    public String lock() {
        return lock;
    }

    /** Gives it a password, or takes it away; an old one asked for is answered with it. */
    public void lock(final String hash) {
        this.lock = hash;
        this.asksPassword = false;
    }

    /** The player it was made for, by name: an account with no password opens for them alone. */
    public String player() {
        return player;
    }

    public void player(final String owner) {
        this.player = owner;
    }

    public Mood mood() {
        return mood;
    }

    public void mood(final Mood now) {
        this.mood = now;
    }

    /** The words beside its name, empty for none. */
    public String words() {
        return words;
    }

    public void words(final String said) {
        final String plain = said.strip();
        this.words = plain.length() > MOST_WORDS ? plain.substring(0, MOST_WORDS) : plain;
    }

    /** When it was last here, in game time, and where. */
    public long lastAt() {
        return lastAt;
    }

    public String lastPlace() {
        return lastPlace;
    }

    public void seen(final long at, final String place) {
        this.lastAt = at;
        this.lastPlace = place;
    }

    /** Whether somebody at the door asked for a new password, which the service's keeper is told. */
    public boolean asksPassword() {
        return asksPassword;
    }

    public void askPassword(final boolean asking) {
        this.asksPassword = asking;
    }

    public Set<String> friends() {
        return friends;
    }

    /** Who asks to be friends, each with the words they sent. */
    public Map<String, String> asks() {
        return asks;
    }

    /** Whom it asked, each with when. */
    public Map<String, Long> asked() {
        return asked;
    }

    public Set<String> blocked() {
        return blocked;
    }

    /** How far it has read each conversation: the number of the newest line seen there. */
    public Map<String, Long> read() {
        return read;
    }

    /** The rooms of other networks' services it is in, each by its key with where it is after it. */
    public Set<String> farRooms() {
        return farRooms;
    }

    /** Where it is remembered: a machine with the player it is remembered for, and whether it signs in by itself. */
    public Map<String, Boolean> remembered() {
        return remembered;
    }

    /** What {@code other} is to it. */
    public Tie tieWith(final String other) {
        if (blocked.contains(other)) {
            return Tie.BLOCKED;
        }
        if (friends.contains(other)) {
            return Tie.FRIENDS;
        }
        if (asks.containsKey(other)) {
            return Tie.ASKS;
        }
        return asked.containsKey(other) ? Tie.ASKED : Tie.NONE;
    }

    /** It is friends with {@code other} now, whoever asked. */
    public void befriend(final String other) {
        asks.remove(other);
        asked.remove(other);
        blocked.remove(other);
        friends.add(other);
    }

    /** It asks {@code other} at {@code at}. */
    public void ask(final String other, final long at) {
        blocked.remove(other);
        asked.put(other, at);
    }

    /** {@code other} asks it, with {@code said}; somebody it keeps out is not heard, and not told so. */
    public void askedBy(final String other, final String said) {
        if (!blocked.contains(other) && !friends.contains(other)) {
            asks.put(other, said.length() > MOST_WORDS ? said.substring(0, MOST_WORDS) : said);
        }
    }

    /** Nothing is between it and {@code other} any more: no friendship and no ask. */
    public void drop(final String other) {
        friends.remove(other);
        asks.remove(other);
        asked.remove(other);
    }

    /** Keeps {@code other} out. */
    public void block(final String other) {
        drop(other);
        blocked.add(other);
    }

    /** It has read {@code room} as far as the line numbered {@code line}. */
    public void readTo(final String room, final long line) {
        read.merge(room, line, Math::max);
    }

    /** The number of the newest line it has seen in {@code room}, 0 for none. */
    public long readTo(final String room) {
        return read.getOrDefault(room, 0L);
    }
}
