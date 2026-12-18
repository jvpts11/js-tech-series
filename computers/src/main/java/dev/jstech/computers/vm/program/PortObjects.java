/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

/**
 * What a program is handed of its ports (computers/docs/design/internet.md): a {@code Connection}, which it sends on
 * and is told of, a {@code PortMessage} that arrived on one, and a {@code Datagram}, a single message sent to a port it
 * is bound to. A connection is known by an id the machine gave it; the rest of what it says is kept in the object
 * itself, so it is the program's to read, and is saved with it.
 */
final class PortObjects {

    /** The type of a connection, as the program names it. */
    static final String CONNECTION = "Connection";
    /** The type of a value that arrived on a connection. */
    static final String MESSAGE = "PortMessage";
    /** The type of a single message. */
    static final String DATAGRAM = "Datagram";
    static final String ID = "Id";
    static final String REMOTE = "Remote";
    static final String REMOTE_PORT = "RemotePort";
    static final String LOCAL_PORT = "LocalPort";
    static final String OPEN = "Open";
    static final String ERROR = "Error";
    static final String VALUE = "Value";
    static final String TICK = "Tick";
    static final String FROM = "From";
    static final String FROM_PORT = "FromPort";
    static final String PORT = "Port";
    /** What a connection weighs, what it holds aside: the header and its six values. */
    static final long CONNECTION_BYTES = Heap.HEADER + 6L * Heap.REFERENCE;
    /** What a value that arrived on a connection weighs aside from the value: the header and its three fields. */
    static final long MESSAGE_BYTES = Heap.HEADER + 3L * Heap.REFERENCE;
    /** What a single message weighs aside from its text: the header and its five fields. */
    static final long DATAGRAM_BYTES = Heap.HEADER + 5L * Heap.REFERENCE;

    private PortObjects() {
    }

    /** The id the machine knows the connection {@code connection} by. */
    static long id(final Values.Obj connection) {
        return connection.get(ID) instanceof Number number ? number.longValue() : 0L;
    }

    /** A connection as the program holds it, put on its heap. */
    static Values.Obj connection(final Heap heap, final long id, final String remote, final int remotePort,
                                 final int localPort, final boolean open, final String error) {
        final Values.Obj made = new Values.Obj(CONNECTION);
        made.set(ID, id);
        made.set(REMOTE, heap.text(remote, 0));
        made.set(REMOTE_PORT, remotePort);
        made.set(LOCAL_PORT, localPort);
        made.set(OPEN, open);
        made.set(ERROR, heap.text(error, 0));
        heap.allocate(made, CONNECTION_BYTES, 0);
        return made;
    }

    /**
     * A value that arrived on {@code connection}: made anew from the run of letters it travelled as, so the receiver
     * holds its own copy, as a value sent on a channel does. It names the connection, so its handler answers on it.
     */
    static Values.Obj message(final Heap heap, final Values.Obj connection, final String value, final long tick) {
        final Values.Obj made = new Values.Obj(MESSAGE);
        made.set(CONNECTION, connection);
        made.set(VALUE, heap.adopt(ComponentValues.toSigma(ComponentValues.decode(value)), 0));
        made.set(TICK, tick);
        heap.allocate(made, MESSAGE_BYTES, 0);
        return made;
    }

    /** A single message sent to a port the program is bound to, with the address and port it came from. */
    static Values.Obj datagram(final Heap heap, final int port, final String from, final int fromPort,
                               final String value, final long tick) {
        final Values.Obj made = new Values.Obj(DATAGRAM);
        made.set(FROM, heap.text(from, 0));
        made.set(FROM_PORT, fromPort);
        made.set(PORT, port);
        made.set(VALUE, heap.adopt(ComponentValues.toSigma(ComponentValues.decode(value)), 0));
        made.set(TICK, tick);
        heap.allocate(made, DATAGRAM_BYTES, 0);
        return made;
    }
}
