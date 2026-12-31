/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Mood;
import java.util.EnumMap;
import java.util.Map;

/**
 * Where a telephone's Messenger is: which of its pages, the conversation open in it, whose ask is being read, and what
 * is being typed in each of its fields.
 */
public final class MessengerState implements IMobileTyping {

    private final Map<Field, String> typed = new EnumMap<>(Field.class);
    private Page page = Page.TALKS;
    private Field typing = Field.NONE;
    private String room = "";
    private String asking = "";
    private boolean making;
    private Mood mood = Mood.FREE;
    private boolean alone = true;
    private String found = "";
    private boolean entered;

    /** The page open. */
    public Page page() {
        return page;
    }

    /** Opens {@code to}, whatever was open in the last one let go. */
    public void page(final Page to) {
        page = to;
        room = "";
        asking = "";
        typing = Field.NONE;
    }

    /** The conversation open, empty for none. */
    public String room() {
        return room;
    }

    /** Opens the conversation {@code named}, its field taking the keys; empty for the page it was opened from. */
    public void room(final String named) {
        // What was being written was for the conversation it was written in, never sent on to another.
        if (!named.equals(room)) {
            typed.remove(Field.MESSAGE);
        }
        room = named;
        asking = "";
        typing = named.isEmpty() ? Field.NONE : Field.MESSAGE;
    }

    /** Whoever's ask to be friends is being read, by their address; empty for nobody's. */
    public String asking() {
        return asking;
    }

    public void asking(final String who) {
        asking = who;
        typing = Field.NONE;
    }

    /** Whether an account is being made, at the door. */
    public boolean making() {
        return making;
    }

    public void making(final boolean now) {
        making = now;
        typing = now ? Field.NAME : Field.NONE;
        typed.remove(Field.PASSWORD);
    }

    /** How one comes in, chosen at the door. */
    public Mood mood() {
        return mood;
    }

    /** The next of the ways somebody shows themselves, after {@code from}. */
    public static Mood after(final Mood from) {
        return switch (from) {
            case FREE -> Mood.BUSY;
            case BUSY -> Mood.AWAY;
            case AWAY -> Mood.OFF;
            case OFF -> Mood.FREE;
        };
    }

    public void turnMood() {
        mood = after(mood);
    }

    /** Whether it signs in by itself from now on. */
    public boolean alone() {
        return alone;
    }

    public void turnAlone() {
        alone = !alone;
    }

    /** What is typed in {@code field}. */
    public String words(final Field field) {
        return typed.getOrDefault(field, "");
    }

    public void words(final Field field, final String now) {
        typed.put(field, now);
    }

    public Field typing() {
        return typing;
    }

    public void typeInto(final Field field) {
        typing = field;
    }

    /** What was last looked for on the service, so each search is asked once. */
    public String found() {
        return found;
    }

    public void found(final String asked) {
        found = asked;
    }

    @Override
    public boolean type(final char letter) {
        if (typing == Field.NONE) {
            return false;
        }
        final String now = words(typing);
        if (now.length() < typing.most) {
            typed.put(typing, now + letter);
        }
        return true;
    }

    @Override
    public boolean erase() {
        if (typing == Field.NONE) {
            return false;
        }
        final String now = words(typing);
        typed.put(typing, now.isEmpty() ? now : now.substring(0, now.length() - 1));
        return true;
    }

    /** Enter was pressed in a field: the app does what the field is for when it is drawn next. */
    @Override
    public boolean enter() {
        entered = typing != Field.NONE;
        return entered;
    }

    /** Whether Enter was pressed since this was last asked. */
    boolean entered() {
        final boolean was = entered;
        entered = false;
        return was;
    }

    @Override
    public boolean back() {
        if (!room.isEmpty()) {
            room("");
            return true;
        }
        if (!asking.isEmpty()) {
            asking("");
            return true;
        }
        if (making) {
            making(false);
            return true;
        }
        if (page != Page.TALKS) {
            page(Page.TALKS);
            return true;
        }
        return false;
    }

    /** The pages of the app, as its foot or its tabs name them. */
    public enum Page {
        TALKS, PEOPLE, ROOMS, YOU
    }

    /** What is typed into, each as long as it may be. */
    public enum Field {
        NONE(0),
        MESSAGE(MessengerLog.MOST_TEXT),
        FIND(MessengerAddress.MOST * 2),
        ADDRESS(MessengerAddress.MOST * 2),
        PASSWORD(MessengerAddress.MOST_PASSWORD),
        NAME(MessengerBook.MOST_NAME),
        WORDS(MessengerAccount.MOST_WORDS);

        private final int most;

        Field(final int most) {
            this.most = most;
        }
    }
}
