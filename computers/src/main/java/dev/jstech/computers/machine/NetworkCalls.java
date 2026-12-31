/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import java.util.Map;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * The data network, as a program on one of its computers reads it through its {@link NetworkReadService}.
 *
 * <p>Whether there is a network, and which, is a fair question on any machine. Everything else needs one: asking it
 * of a machine with no cable stops the program, which is the honest answer to a question that has none. Reading the
 * network is far dearer than the program's own arithmetic, and a read that brings back rows is priced by how many.
 * Sending what the network keeps to a network it is federated with is asked as a MOVE to that network asks it.
 */
final class NetworkCalls {

    private static final String STRING = "string";
    private static final String LONG = "long";

    private NetworkCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        network(bindings, "Online", (net, call, target, arguments, line) -> net.online());
        network(bindings, "Current", (net, call, target, arguments, line) -> net.current());
        onNetwork(bindings, "Capacity", (net, call, target, arguments, line) -> net.capacity());
        onNetwork(bindings, "Used", (net, call, target, arguments, line) -> net.used());
        onNetwork(bindings, "Total", (net, call, target, arguments, line) -> net.total(name(arguments)), STRING);
        onNetwork(bindings, "Types", (net, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            all.items().addAll(net.types());
            return all;
        });
        onNetwork(bindings, "Find", (net, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            for (final ICliComputer.Holding holding : net.find(name(arguments))) {
                final Values.Obj made = new Values.Obj("HoldingInfo");
                made.set("Server", holding.server());
                made.set("Quantity", holding.quantity());
                all.items().add(made);
            }
            return all;
        }, STRING);
        onNetwork(bindings, "Stock", (net, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            for (final ICliComputer.StoredItem held : net.everything()) {
                final Values.Obj made = new Values.Obj("StockInfo");
                made.set("Item", held.name().english());
                made.set("Amount", held.quantity());
                made.set("Id", held.id());
                all.items().add(made);
            }
            return all;
        });
        onNetwork(bindings, "Servers", (net, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            for (final ICliComputer.ServerUse row : net.servers()) {
                final Values.Obj made = new Values.Obj("ServerInfo");
                made.set("Name", row.name());
                made.set("Stored", row.stored());
                made.set("Capacity", row.capacity());
                all.items().add(made);
            }
            return all;
        });
        onNetwork(bindings, "Computers", (net, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            for (final ICliComputer.RemoteHost host : net.computers()) {
                all.items().add(remote(host));
            }
            return all;
        });
        onNetwork(bindings, "Computer", (net, call, target, arguments, line) -> {
            final ICliComputer.RemoteHost host = net.computer(name(arguments));
            return host == null ? null : remote(host);
        }, STRING);
        // Sending across a federation does what a MOVE to that network does: the item and how many, or everything.
        sending(bindings, "SendTo", arguments -> new Send(name(arguments), text(arguments, 1), number(arguments, 2)),
                STRING, STRING, LONG);
        sending(bindings, "SendAllTo", arguments -> new Send(name(arguments), null, 0L), STRING);
    }

    /*
     * Binds a call that sends what the network keeps to a network it is federated with: it answers whether the network
     * took it and why not, as the Operations calls do, and needs a network as they do.
     */
    private static void sending(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                final Function<Object[], Send> asked, final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::operations, "Network", name,
                (ops, call, target, arguments, line) -> {
                    if (!ops.onNetwork()) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, MachineCalls.NOT_ON_NETWORK.text());
                    }
                    final Send send = asked.apply(arguments);
                    final ICliComputer.OpResult sent = ops.sendAcross(send.network(), send.item(), send.amount());
                    final Values.Obj made = new Values.Obj("AskResult");
                    made.set("Ok", sent.ok());
                    // A program reads in the machine's language, and keeps only strings on its heap.
                    made.set("Message", sent.message().english());
                    made.set("Id", "");
                    return made;
                }, parameters);
    }

    private static void network(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                final MachineCalls.IServiceFunction<NetworkReadService> function,
                                final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::network, "Network", name, function, parameters);
    }

    /** Binds a call or value that needs the machine to be on a network, and stops the program when it is on none. */
    private static void onNetwork(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                  final MachineCalls.IServiceFunction<NetworkReadService> function,
                                  final String... parameters) {
        network(bindings, name, (net, call, target, arguments, line) -> {
            if (!net.online()) {
                throw new Halt(Halt.Reason.NO_NETWORK, line, MachineCalls.NOT_ON_NETWORK.text());
            }
            return function.call(net, call, target, arguments, line);
        }, parameters);
    }

    /** What a program holds another computer by: its host name, and a picture of what it is. */
    private static Values.Obj remote(final ICliComputer.RemoteHost host) {
        final Values.Obj made = new Values.Obj("RemoteComputer");
        made.set("Host", host.hostname());
        made.set("Name", host.name().isEmpty() ? host.hostname() : host.name());
        made.set("Type", host.type());
        made.set("Os", host.os());
        made.set("Online", host.running());
        return made;
    }

    /** The item or computer a call was asked about. */
    private static String name(final Object[] arguments) {
        return text(arguments, 0);
    }

    private static String text(final Object[] arguments, final int at) {
        return arguments.length > at ? String.valueOf(arguments[at]) : "";
    }

    private static long number(final Object[] arguments, final int at) {
        return arguments.length > at && arguments[at] instanceof Number count ? count.longValue() : 0L;
    }

    /* What a program asked to send: to which network, the item (null for everything) and how many. */
    private record Send(String network, @Nullable String item, long amount) {
    }
}
