/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * A room of a Messenger Service: what it is called and what it is for, who can find it, and who is in it with what they
 * may do there. Its people are named by address, the whole one for somebody of another network.
 */
public final class MessengerRoom {

    /** What starts the key of every room but the one everybody is in: {@code #3}. */
    public static final String MARK = "#";
    public static final int MOST_NAME = 32;
    public static final int MOST_ABOUT = 80;

    private final String key;
    private String name;
    private String about;
    private Reach reach;
    private final Map<String, Role> people = new LinkedHashMap<>();

    public MessengerRoom(final String key, final String name, final String about, final Reach reach) {
        this.key = key;
        this.name = name;
        this.about = about;
        this.reach = reach;
    }

    /** What the service and its messages know it by. */
    public String key() {
        return key;
    }

    public String name() {
        return name;
    }

    public String about() {
        return about;
    }

    public Reach reach() {
        return reach;
    }

    /** Changes what it is called, what it is for and who can find it; a blank name leaves the one it has. */
    public void set(final String newName, final String newAbout, final Reach newReach) {
        final String plain = newName.strip();
        if (!plain.isEmpty()) {
            this.name = plain.length() > MOST_NAME ? plain.substring(0, MOST_NAME) : plain;
        }
        final String said = newAbout.strip();
        this.about = said.length() > MOST_ABOUT ? said.substring(0, MOST_ABOUT) : said;
        this.reach = newReach;
    }

    /** Who is in it, in the order they came, each with what they may do. */
    public Map<String, Role> people() {
        return people;
    }

    /** What {@code address} may do in it, or null when they are not in it. */
    public @Nullable Role roleOf(final String address) {
        return people.get(address);
    }

    /** Whether {@code address} may bring somebody in. */
    public boolean mayInvite(final String address) {
        final Role role = roleOf(address);
        return role == Role.OWNER || role == Role.INVITES;
    }

    /** Whether {@code address} may come in without being invited. */
    public boolean opensTo(final String address) {
        return reach == Reach.WIDE || reach == Reach.OPEN && address.indexOf('@') < 0;
    }

    /** Takes {@code address} out; the room of an owner who leaves passes to who has been in it the longest. */
    public void leave(final String address) {
        final Role was = people.remove(address);
        if (was == Role.OWNER && !people.isEmpty()) {
            people.put(people.keySet().iterator().next(), Role.OWNER);
        }
    }

    /** Who can find a room. */
    @TextHolder
    public enum Reach {

        PRIVATE("private", TextKey.of("jsc.messenger.reach.private", "Private"),
                TextKey.of("jsc.messenger.reach.private.about", "Only who is invited")),
        OPEN("open", TextKey.of("jsc.messenger.reach.open", "Open"),
                TextKey.of("jsc.messenger.reach.open.about", "Anyone on this network")),
        WIDE("wide", TextKey.of("jsc.messenger.reach.wide", "Wide open"),
                TextKey.of("jsc.messenger.reach.wide.about", "Trusted networks too"));

        private final String id;
        private final TextKey label;
        private final TextKey told;

        Reach(final String id, final TextKey label, final TextKey told) {
            this.id = id;
            this.label = label;
            this.told = told;
        }

        public String id() {
            return id;
        }

        public TextKey label() {
            return label;
        }

        /** Who that is, in a few words. */
        public TextKey told() {
            return told;
        }

        /** The reach saved as {@code id}; private for anything else, so nothing opens by mistake. */
        public static Reach byId(final String id) {
            for (final Reach reach : values()) {
                if (reach.id.equals(id)) {
                    return reach;
                }
            }
            return PRIVATE;
        }
    }

    /** What somebody may do in a room. */
    @TextHolder
    public enum Role {

        OWNER("owner", TextKey.of("jsc.messenger.role.owner", "Owner")),
        INVITES("invites", TextKey.of("jsc.messenger.role.invites", "Can invite")),
        TALKS("talks", TextKey.of("jsc.messenger.role.talks", "Can talk"));

        private final String id;
        private final TextKey label;

        Role(final String id, final TextKey label) {
            this.id = id;
            this.label = label;
        }

        public String id() {
            return id;
        }

        public TextKey label() {
            return label;
        }

        /** The role saved as {@code id}; the least for anything else. */
        public static Role byId(final String id) {
            for (final Role role : values()) {
                if (role.id.equals(id)) {
                    return role;
                }
            }
            return TALKS;
        }
    }
}
