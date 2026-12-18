/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;

/**
 * The calls of a program's ports that are the process's own (computers/docs/design/internet.md): opening a port to
 * listen on or to be bound to, closing it, and saying who hears what arrives on a connection and its end. Each costs
 * nothing, as hearing a channel does; what travels is the machine's to carry.
 */
@TextHolder
final class PortProcessCalls {

    private static final String INT = "int";
    private static final String CONNECTION_HANDLER = "Action<Connection>";
    private static final TextKey TAKEN = TextKey.of("jsc.vm.port.taken",
            "port %s is already open on this machine for another program");
    private static final TextKey CLOSED = TextKey.of("jsc.vm.port.closed", "the connection is closed");

    private PortProcessCalls() {
    }

    static void bind(final Map<MemberId, ProcessCalls.Binding> bindings) {
        ProcessCalls.bind(bindings, "Port", "Listen", null, (process, target, arguments, line) ->
                open(process, arguments, false, line), INT, CONNECTION_HANDLER);
        ProcessCalls.bind(bindings, "Port", "Bind", null, (process, target, arguments, line) ->
                open(process, arguments, true, line), INT, "Action<Datagram>");
        ProcessCalls.bind(bindings, "Port", "Close", null, (process, target, arguments, line) -> {
            final int port = PortNumbers.checked(Numbers.toInt(arguments[0]), line);
            process.openPort(port, false, null);
            process.openPort(port, true, null);
            return null;
        }, INT);
        ProcessCalls.bind(bindings, PortObjects.CONNECTION, "OnReceive", null, (process, target, arguments, line) ->
                stillOpen(process.onReceive((Values.Obj) target, handler(arguments[0])), line),
                "Action<PortMessage>");
        ProcessCalls.bind(bindings, PortObjects.CONNECTION, "OnClose", null, (process, target, arguments, line) ->
                stillOpen(process.onClose((Values.Obj) target, handler(arguments[0])), line), CONNECTION_HANDLER);
    }

    /* A handler set on a connection that has ended stops the program, as using a closed one does. */
    private static Object stillOpen(final boolean held, final int line) {
        if (!held) {
            throw new Halt(Halt.Reason.USE_AFTER_DISPOSE, line, CLOSED.text());
        }
        return null;
    }

    /* Opens the port the call names for its handler, or stops the program when another of the machine has it. */
    private static Object open(final Process process, final Object[] arguments, final boolean datagrams,
                               final int line) {
        final int port = PortNumbers.checked(Numbers.toInt(arguments[0]), line);
        if (!process.openPort(port, datagrams, handler(arguments[1]))) {
            throw new Halt(Halt.Reason.REFUSED, line, TAKEN.with(port), Halt.Thrown.IO);
        }
        return null;
    }

    private static Values.DelegateValue handler(final Object argument) {
        return argument instanceof Values.DelegateValue handler ? handler : null;
    }
}
