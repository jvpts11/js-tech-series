/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.ComponentValues;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.PortNumbers;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import java.util.Optional;

/**
 * The calls of a program's ports that ask the network to carry something, through its {@link PortService}: asking for
 * a connection, sending a single message, sending on a connection and closing it (computers/docs/design/internet.md).
 * A machine on no network stops the program, as sending on a channel does; so does a name nothing answers to, for a
 * single message, and sending on a connection that is closed.
 */
@TextHolder
final class PortCalls {

    private static final String STRING = "string";
    private static final String INT = "int";
    private static final String OBJECT = "object";
    private static final String CONNECTION = "Connection";
    private static final TextKey CLOSED = TextKey.of("jsc.service.ports.closed", "the connection is closed");

    private PortCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::ports, "Port", "Connect",
                (ports, call, target, arguments, line) -> {
                    final String host = String.valueOf(arguments[0]);
                    final int port = PortNumbers.checked(Numbers.toInt(arguments[1]), line);
                    final Optional<Long> id = ports.connect(call.callerId(), host, port);
                    if (id.isEmpty()) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, MachineCalls.NOT_ON_NETWORK.text());
                    }
                    call.expectConnection(id.get(),
                            arguments[2] instanceof Values.DelegateValue handler ? handler : null);
                    return null;
                }, STRING, INT, "Action<Connection>");
        MachineCalls.bind(bindings, MachineServices::ports, "Port", "SendTo",
                (ports, call, target, arguments, line) -> {
                    final String host = String.valueOf(arguments[0]);
                    final int port = PortNumbers.checked(Numbers.toInt(arguments[1]), line);
                    final String value = ComponentValues.travelling(arguments[2], line);
                    final PortService.Sent sent = ports.sendTo(host, port, call.sendingPort(), value);
                    if (!sent.onNetwork()) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, MachineCalls.NOT_ON_NETWORK.text());
                    }
                    if (sent.refusal() != null) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, sent.refusal());
                    }
                    return null;
                }, STRING, INT, OBJECT);
        MachineCalls.bind(bindings, MachineServices::ports, CONNECTION, "Send",
                (ports, call, target, arguments, line) -> {
                    final Values.Obj connection = (Values.Obj) target;
                    final String value = ComponentValues.travelling(arguments[0], line);
                    if (!call.holdsOpen(connection) || !ports.send(id(connection), call.callerId(), value)) {
                        throw new Halt(Halt.Reason.USE_AFTER_DISPOSE, line, CLOSED.text());
                    }
                    return null;
                }, OBJECT);
        MachineCalls.bind(bindings, MachineServices::ports, CONNECTION, "Close",
                (ports, call, target, arguments, line) -> {
                    final Values.Obj connection = (Values.Obj) target;
                    if (call.holdsOpen(connection)) {
                        ports.close(id(connection), call.callerId());
                    }
                    call.closedHere(connection);
                    return null;
                });
    }

    /* The id the machine knows a connection by. */
    private static long id(final Values.Obj connection) {
        return connection.get("Id") instanceof Number number ? number.longValue() : 0L;
    }
}
