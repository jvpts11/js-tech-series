/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.Text;
import java.util.List;

/**
 * A running program as a machine's program table knows it, whatever runs it.
 *
 * <p>The table and the machine reach every program through this and never ask what language it is in. What only the
 * machine's own language can do (be told a message, a Gateway's message or a player's click, show windows, end with a
 * code of its own) has an answer here for every program: a program whose language has none of it takes a message and
 * does nothing with it, hears nothing else, shows nothing, and ends with one for a halt and zero otherwise.
 */
public interface IProgramRuntime {

    /** The name the program gave itself, or empty when it gave none. */
    String name();

    /** How the program ended: the code it gave, one for a halt, zero otherwise. */
    int exitCode();

    /** Hands the program a line from another program on the machine; false when it cannot take it. */
    default boolean deliverMessage(final int from, final String text, final long tick) {
        return true;
    }

    /** Hands the program what a ComputerCraft computer said through a Gateway; false when it did not hear it. */
    default boolean deliverGatewayMessage(final int from, final String text, final long tick) {
        return false;
    }

    /** Whether the program waits on its network: an Operation settling, or the network's event log. */
    default boolean listensToNetwork() {
        return false;
    }

    /** Hands the program an Operation of its network that settled; false when it did not hear it. */
    default boolean deliverSettled(final SettledOperation operation) {
        return false;
    }

    /** Hands the program an entry written to its network's event log; false when it did not hear it. */
    default boolean deliverNetworkEvent(final String level, final String machine, final String text,
                                        final long tick) {
        return false;
    }

    /** Hands the program a value sent on a channel; false when it did not hear it. */
    default boolean deliverChannel(final String channel, final String from, final String value, final long tick) {
        return false;
    }

    /** Whether the program has {@code port} open, for connections or for single messages. */
    default boolean holdsPort(final int port, final boolean datagrams) {
        return false;
    }

    /** The ids of every connection the program holds or is opening. */
    default List<Long> connectionIds() {
        return List.of();
    }

    /** The ports the program has open, for connections or, with {@code datagrams}, for single messages. */
    default List<Integer> openPorts(final boolean datagrams) {
        return List.of();
    }

    /** Hands the program a connection made to a port it listens on; false when nobody took it. */
    default boolean deliverConnection(final int port, final long id, final String remote, final int remotePort) {
        return false;
    }

    /** Tells the program the connection it asked for opened, or why not; false when nobody waits on it. */
    default boolean deliverOpened(final long id, final String remote, final int remotePort, final int localPort,
                                  final String refusal) {
        return false;
    }

    /** Hands the program a value that arrived on one of its connections; false when it was not heard. */
    default boolean deliverReceived(final long id, final String value, final long tick) {
        return false;
    }

    /** Tells the program one of its connections ended at the other end; false when it held none such. */
    default boolean deliverClosed(final long id) {
        return false;
    }

    /** Hands the program a single message sent to a port it is bound to; false when it was not heard. */
    default boolean deliverDatagram(final int port, final String from, final int fromPort, final String value,
                                    final long tick) {
        return false;
    }

    /** Hands the program an HTTP request sent to a port it serves, or says how its server answers it at once. */
    default HttpDelivery deliverHttpRequest(final int port, final long id, final String method, final String target,
                                            final List<String> headers, final String body, final String remote,
                                            final boolean secure) {
        return new HttpDelivery(HttpDelivery.NOT_SERVED, List.of(), "");
    }

    /** Hands the thread that called the answer to its HTTP request; false when nobody waits on it. */
    default boolean deliverHttpReply(final long id, final int status, final String body, final List<String> headers,
                                     final String error) {
        return false;
    }

    /** Tells the program what a player did to one of its widgets; false when no part of it heard. */
    default boolean deliverUiEvent(final long window, final long widget, final String kind,
                                   final List<Object> values) {
        return false;
    }

    /** The windows the program has open, in the order it opened them. */
    default List<Values.Obj> windows() {
        return List.of();
    }

    /**
     * Why the program was stopped by an error, whose windows go on standing until somebody shuts them; empty while it
     * runs, and for one that ended by itself.
     */
    default Text fallen() {
        return Text.EMPTY;
    }

    /** Tells the program that another program has ended, so whatever of it waits on that one runs again. */
    default void programEnded(final int program) {
    }
}
