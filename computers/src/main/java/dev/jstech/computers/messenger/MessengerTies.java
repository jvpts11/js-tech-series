/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

/**
 * What two people are to each other, changed on both sides at once: each is an account of a service, the same one or
 * two of federated networks, and knows the other by the address it has from there.
 */
public final class MessengerTies {

    private MessengerTies() {
    }

    /**
     * One of the two: an account, and the address the other knows it by.
     *
     * @param account the account
     * @param known   what the other side names it: its short address, or the whole one from another network
     */
    public record Side(MessengerAccount account, String known) {
    }

    /**
     * {@code one} asks {@code other} to be friends, with {@code words}. Two who ask each other are friends at once.
     * Somebody kept out is left waiting, as if the other never answered.
     */
    public static void ask(final Side one, final Side other, final String words, final long at) {
        if (one.account().tieWith(other.known()) == Tie.FRIENDS) {
            return;
        }
        if (one.account().tieWith(other.known()) == Tie.ASKS) {
            accept(one, other);
            return;
        }
        one.account().ask(other.known(), at);
        other.account().askedBy(one.known(), words.strip());
    }

    /** {@code one} takes {@code other}, who asked, as a friend. */
    public static void accept(final Side one, final Side other) {
        if (one.account().tieWith(other.known()) == Tie.ASKS) {
            one.account().befriend(other.known());
            other.account().befriend(one.known());
        }
    }

    /** {@code one} will not be friends now: the ask is gone from both, and the other may ask again. */
    public static void refuse(final Side one, final Side other) {
        if (one.account().tieWith(other.known()) == Tie.ASKS) {
            one.account().asks().remove(other.known());
            other.account().asked().remove(one.known());
        }
    }

    /** They are friends no more, or {@code one} takes an ask of its own back. */
    public static void drop(final Side one, final Side other) {
        one.account().drop(other.known());
        other.account().drop(one.known());
    }

    /**
     * {@code one} keeps {@code other} out, who is not told: to them the friendship stands, and {@code one} is only
     * never here.
     */
    public static void block(final Side one, final Side other) {
        one.account().block(other.known());
    }

    /** {@code one} lets {@code other} in again; to be friends they ask anew. */
    public static void unblock(final Side one, final Side other) {
        one.account().blocked().remove(other.known());
        other.account().drop(one.known());
    }
}
