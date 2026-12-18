/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

/**
 * The switches of one port of a WAN Gateway Computer, as Nouvell BorderLink sets them: what the network at the far end
 * of its line may do on this one when the two are federated (see its items, take them, send items here, have them
 * crafted here, have its orders filled from here or crafted here, keep here what it has no room for), whether the port
 * passes requests from that network on to the other networks this one is federated with, and whether the port is on at
 * all (computers/docs/design/network.md).
 *
 * <p>Ten bits a port on the wire. A gateway keeps them in three numbers: the six switches every port had first, six
 * bits a port as they were always kept, the three for orders and overflow that came after, three bits a port, and the
 * one for calling this network's servers that came last, a bit a port, so a gateway saved before any of them reads as
 * it was, with those off.
 *
 * @param see      the far network sees this one's items
 * @param take     the far network takes items from this one
 * @param send     the far network sends items into this one
 * @param craft    the far network has items crafted here
 * @param fill     the far network's orders take here, from its stock, what they lack
 * @param craftFor the far network's orders have here crafted what they lack and no network holds
 * @param store    the far network keeps here what it has no room for
 * @param relay    requests from the far network pass on through this one to the networks beyond it
 * @param on       the port is on; a port off carries nothing
 * @param call     the far network's programs call this network's servers, by their ports
 */
public record PortSettings(boolean see, boolean take, boolean send, boolean craft, boolean fill, boolean craftFor,
                           boolean store, boolean relay, boolean on, boolean call) {

    /** A new port: on, its far network seeing this one's items and doing nothing else, relaying nothing. */
    public static final PortSettings NEW = new PortSettings(true, false, false, false, false, false, false, false,
            true, false);
    /** How many bits a port's switches take on the wire. */
    public static final int BITS = 10;
    private static final int SEE = 1;
    private static final int TAKE = 2;
    private static final int SEND = 4;
    private static final int CRAFT = 8;
    private static final int RELAY = 16;
    private static final int ON = 32;
    private static final int FILL = 64;
    private static final int CRAFT_FOR = 128;
    private static final int STORE = 256;
    private static final int CALL = 512;
    /* The six first switches as a gateway keeps them, six bits a port, and the three after, three bits a port. */
    private static final int FIRST_BITS = 6;
    private static final int LATER_BITS = 3;
    private static final int FIRST_MASK = (1 << FIRST_BITS) - 1;
    private static final int LATER_MASK = (1 << LATER_BITS) - 1;

    /** The switches written in {@code bits}. */
    public static PortSettings of(final int bits) {
        return new PortSettings((bits & SEE) != 0, (bits & TAKE) != 0, (bits & SEND) != 0, (bits & CRAFT) != 0,
                (bits & FILL) != 0, (bits & CRAFT_FOR) != 0, (bits & STORE) != 0, (bits & RELAY) != 0,
                (bits & ON) != 0, (bits & CALL) != 0);
    }

    /**
     * The switches of port {@code port}, 1 to 4, out of a gateway's two first numbers: {@code first}, every port's
     * first six switches side by side, and {@code later}, every port's three later ones; the last switch off.
     */
    public static PortSettings ofPort(final int first, final int later, final int port) {
        return ofPort(first, later, 0, port);
    }

    /** The same, with {@code calls}, every port's last switch, a bit a port. */
    public static PortSettings ofPort(final int first, final int later, final int calls, final int port) {
        final int low = first >>> (FIRST_BITS * (port - 1)) & FIRST_MASK;
        final int high = later >>> (LATER_BITS * (port - 1)) & LATER_MASK;
        final int call = calls >>> (port - 1) & 1;
        return of(low | high << FIRST_BITS | (call == 0 ? 0 : CALL));
    }

    /** The first switches of all the ports of a new gateway; the later ones of a new gateway are all off. */
    public static int newPorts(final int ports) {
        int first = 0;
        for (int port = 1; port <= ports; port++) {
            first = NEW.intoFirst(first, port);
        }
        return first;
    }

    /** {@code first} with port {@code port}'s first six switches set to these. */
    public int intoFirst(final int first, final int port) {
        final int shift = FIRST_BITS * (port - 1);
        return first & ~(FIRST_MASK << shift) | (bits() & FIRST_MASK) << shift;
    }

    /** {@code later} with port {@code port}'s three later switches set to these. */
    public int intoLater(final int later, final int port) {
        final int shift = LATER_BITS * (port - 1);
        return later & ~(LATER_MASK << shift) | (bits() >>> FIRST_BITS & LATER_MASK) << shift;
    }

    /** {@code calls} with port {@code port}'s last switch set to this one's. */
    public int intoCalls(final int calls, final int port) {
        final int bit = 1 << (port - 1);
        return call ? calls | bit : calls & ~bit;
    }

    /** These switches as ten bits. */
    public int bits() {
        return (see ? SEE : 0) | (take ? TAKE : 0) | (send ? SEND : 0) | (craft ? CRAFT : 0) | (relay ? RELAY : 0)
                | (on ? ON : 0) | (fill ? FILL : 0) | (craftFor ? CRAFT_FOR : 0) | (store ? STORE : 0)
                | (call ? CALL : 0);
    }

    /** Whether the far network may do {@code right} here. */
    public boolean allows(final WanRight right) {
        return (bits() & bitOf(right)) != 0;
    }

    /** These switches with {@code right} set to {@code allowed}. */
    public PortSettings with(final WanRight right, final boolean allowed) {
        return switched(bitOf(right), allowed);
    }

    public PortSettings withRelay(final boolean relaying) {
        return switched(RELAY, relaying);
    }

    public PortSettings withOn(final boolean switchedOn) {
        return switched(ON, switchedOn);
    }

    private PortSettings switched(final int bit, final boolean set) {
        return of(set ? bits() | bit : bits() & ~bit);
    }

    private static int bitOf(final WanRight right) {
        return switch (right) {
            case SEE -> SEE;
            case TAKE -> TAKE;
            case SEND -> SEND;
            case CRAFT -> CRAFT;
            case FILL -> FILL;
            case CRAFT_FOR -> CRAFT_FOR;
            case STORE -> STORE;
            case CALL -> CALL;
        };
    }
}
