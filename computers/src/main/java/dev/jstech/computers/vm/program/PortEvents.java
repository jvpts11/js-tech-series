/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.List;

/**
 * What arrives at a program's ports, handed to the handlers it gave (computers/docs/design/internet.md): a connection
 * made to a port it listens on, the connection it asked for opening or refused, a value arriving on a connection, a
 * connection ended at the other end, and a single message sent to a port it is bound to. Each is queued as the other
 * events of a program are, and turned away the same way when there is no room for it.
 */
final class PortEvents {

    private final ProgramEvents events;
    private final ProgramPorts ports;
    private final Heap heap;
    private final ProgramIdentity identity;

    PortEvents(final Process process, final ProgramEvents events) {
        this.events = events;
        this.ports = process.ports();
        this.heap = process.heap0();
        this.identity = process.identity();
    }

    /**
     * Hands the handler listening on {@code port} the connection {@code id}, which the program holds from then on.
     * False when nobody listens there or there is no room for the call, so the other end is refused.
     */
    boolean deliverConnection(final int port, final long id, final String remote, final int remotePort) {
        final Values.DelegateValue handler = this.ports.listener(port);
        if (this.identity.over() || handler == null) {
            return false;
        }
        final long bytes = PortObjects.CONNECTION_BYTES + Heap.sizeOfText(remote);
        final boolean queued = this.events.offer(handler, bytes, () -> {
            final Values.Obj connection = PortObjects.connection(this.heap, id, remote, remotePort, port, true, "");
            this.ports.hold(id, connection);
            return List.of(connection);
        });
        return queued && this.ports.held(id) != null;
    }

    /**
     * Tells the program the connection {@code id} it asked for opened, handing it the connection it holds from then
     * on, or that it was refused and why. False when nobody waits on it any more.
     */
    boolean deliverOpened(final long id, final String remote, final int remotePort, final int localPort,
                          final String refusal) {
        final Values.DelegateValue handler = this.ports.takeOpening(id);
        if (this.identity.over() || handler == null) {
            return false;
        }
        final boolean open = refusal.isEmpty();
        final long bytes = PortObjects.CONNECTION_BYTES + Heap.sizeOfText(remote) + Heap.sizeOfText(refusal);
        final boolean queued = this.events.offer(handler, bytes, () -> {
            final Values.Obj connection = PortObjects.connection(this.heap, id, remote, remotePort, localPort, open,
                    refusal);
            if (open) {
                this.ports.hold(id, connection);
            }
            return List.of(connection);
        });
        return queued && (!open || this.ports.held(id) != null);
    }

    /** Hands the program's handler a value that arrived on the connection {@code id}; false when it was not heard. */
    boolean deliverReceived(final long id, final String value, final long tick) {
        final ProgramPorts.Held held = this.ports.held(id);
        if (this.identity.over() || held == null || held.onReceive() == null) {
            return false;
        }
        final long bytes = PortObjects.MESSAGE_BYTES + Heap.sizeOfText(value);
        return this.events.offer(held.onReceive(), bytes,
                () -> List.of(PortObjects.message(this.heap, held.connection(), value, tick)));
    }

    /**
     * Tells the program the connection {@code id} ended at the other end: the connection it holds reads closed from
     * then on, and its handler is told. False when the program held none by that id.
     */
    boolean deliverClosed(final long id) {
        final ProgramPorts.Held held = this.ports.release(id);
        if (held == null) {
            return false;
        }
        held.connection().set(PortObjects.OPEN, false);
        if (!this.identity.over() && held.onClose() != null) {
            this.events.offer(held.onClose(), Heap.REFERENCE, () -> List.of(held.connection()));
        }
        return true;
    }

    /** Hands the handler bound to {@code port} a single message sent to it; false when it was not heard. */
    boolean deliverDatagram(final int port, final String from, final int fromPort, final String value,
                            final long tick) {
        final Values.DelegateValue handler = this.ports.binder(port);
        if (this.identity.over() || handler == null) {
            return false;
        }
        final long bytes = PortObjects.DATAGRAM_BYTES + Heap.sizeOfText(from) + Heap.sizeOfText(value);
        return this.events.offer(handler, bytes,
                () -> List.of(PortObjects.datagram(this.heap, port, from, fromPort, value, tick)));
    }
}
