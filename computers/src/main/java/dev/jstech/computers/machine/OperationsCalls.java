/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import java.util.Map;

/**
 * A program asking the network to move and make things, through its computer's {@link OperationsService}.
 *
 * <p>Every ask is signed with the script that made it, so the row it leaves in the network's log says which of a
 * base's programs to go and look at. Asking is dear, and deliberately so: it is the network's time being spent. A
 * refusal is answered rather than thrown, so a script can carry on and try something else.
 */
@TextHolder
final class OperationsCalls {

    private static final String STRING = "string";
    private static final String LONG = "long";

    /** Why a program is stopped: it is said in English, the language a program's run keeps what stopped it in. */
    private static final TextKey NO_NETWORK =
            TextKey.of("jsc.service.operations.calls.no_network", "this computer is not on a network");

    private OperationsCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        operations(bindings, "Pull", (ops, call, target, arguments, line) -> started(ops,
                ops.pull(item(arguments), amount(arguments), MoveLabels.sigma(call.caller()))), STRING, LONG);
        operations(bindings, "Push", (ops, call, target, arguments, line) -> started(ops,
                ops.push(item(arguments), amount(arguments), MoveLabels.sigma(call.caller()))), STRING, LONG);
        operations(bindings, "Craft", (ops, call, target, arguments, line) -> started(ops,
                ops.craft(item(arguments), amount(arguments), MoveLabels.sigma(call.caller()))), STRING, LONG);
        operations(bindings, "Cancel",
                (ops, call, target, arguments, line) -> asked(ops.cancel(item(arguments))), STRING);
        operations(bindings, "Reprioritise", (ops, call, target, arguments, line) -> asked(ops.reprioritise(
                item(arguments), arguments.length < 2 ? "" : String.valueOf(arguments[1]))), STRING, STRING);
        operations(bindings, "Get", (ops, call, target, arguments, line) -> {
            // An Operation that has settled is no longer in flight, and saying so is the answer.
            final ICliComputer.ActiveOp op = ops.get(item(arguments));
            return op == null ? null : shot(op);
        }, STRING);
        operations(bindings, "List", (ops, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            for (final ICliComputer.ActiveOp op : ops.list()) {
                all.items().add(shot(op));
            }
            return all;
        });
        /*
         * The action is written as the SET of the network's language writes it (SMELT, ENCHANT OFFER 2, REPAIR WITH
         * diamond, NAME 'Old Faithful'), so the call asks exactly what the statement would.
         */
        MachineCalls.bind(bindings, services -> services, "Operations", "Update",
                (services, call, target, arguments, line) -> {
                    if (!services.operations().onNetwork()) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, NO_NETWORK.text());
                    }
                    services.operations().takeLastStarted();
                    final long amount = amount(arguments, 2);
                    final IqlParseResult parsed = IqlParser.tryParse("UPDATE " + (amount > 0L ? amount + " " : "")
                            + item(arguments) + " SET " + (arguments.length < 2 ? "" : String.valueOf(arguments[1])));
                    if (!parsed.ok() || parsed.operation() == null) {
                        return asked(ICliComputer.OpResult.fail(parsed.error()));
                    }
                    return started(services.operations(), services.iql().update(parsed.operation()));
                }, STRING, STRING, LONG);
        // The AI's asks, each written as its statement is, so a program asks exactly what IQL would.
        operations(bindings, "Sample", (ops, call, target, arguments, line) -> ai(ops, "SAMPLE "
                + amount(arguments) + " " + item(arguments) + " INTO '" + text(arguments, 2) + "'",
                MoveLabels.sigma(call.caller())), STRING, LONG, STRING);
        operations(bindings, "Train", (ops, call, target, arguments, line) -> ai(ops, "TRAIN MODEL '"
                + item(arguments) + "' ON '" + text(arguments, 1) + "'", MoveLabels.sigma(call.caller())),
                STRING, STRING);
        operations(bindings, "Infer", (ops, call, target, arguments, line) -> ai(ops, "INFER "
                + amount(arguments) + " " + item(arguments), MoveLabels.sigma(call.caller())), STRING, LONG);
        operations(bindings, "Load", (ops, call, target, arguments, line) -> ai(ops, "LOAD MODEL '"
                + item(arguments) + "' ON " + text(arguments, 1), MoveLabels.sigma(call.caller())), STRING, STRING);
        operations(bindings, "Unload", (ops, call, target, arguments, line) -> ai(ops, "UNLOAD MODEL '"
                + item(arguments) + "' FROM " + text(arguments, 1), MoveLabels.sigma(call.caller())),
                STRING, STRING);
    }

    /* One of the AI's asks, read as its statement and asked through the AI's door. */
    private static Values.Obj ai(final OperationsService ops, final String statement, final String label) {
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        if (!parsed.ok() || !parsed.isAi()) {
            return asked(ICliComputer.OpResult.fail(parsed.ok() ? Text.literal(statement) : parsed.error()));
        }
        return started(ops, ops.ai(parsed.ai(), label));
    }

    /* The argument at {@code index} as words, empty when it was not given. */
    private static String text(final Object[] arguments, final int index) {
        return arguments.length > index && arguments[index] != null ? String.valueOf(arguments[index]) : "";
    }

    /** Binds one of the calls, every one of which needs the machine to be on a network. */
    private static void operations(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                   final MachineCalls.IServiceFunction<OperationsService> function,
                                   final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::operations, "Operations", name,
                (ops, call, target, arguments, line) -> {
                    if (!ops.onNetwork()) {
                        throw new Halt(Halt.Reason.NO_NETWORK, line, NO_NETWORK.text());
                    }
                    // What an ask answers with is the Operation it set going itself, never one asked before it.
                    ops.takeLastStarted();
                    return function.call(ops, call, target, arguments, line);
                }, parameters);
    }

    /* The answer to a call that sets an Operation going, which is what a program running one has earned. */
    private static Values.Obj started(final OperationsService ops, final ICliComputer.OpResult result) {
        final String id = ops.takeLastStarted();
        if (result.ok()) {
            ops.creditProgram();
        }
        final Values.Obj made = asked(result);
        // The Operation it set going, which Operations.OnSettled can wait on by this.
        made.set("Id", result.ok() ? id : "");
        return made;
    }

    /** What came of asking: whether the network took it, and why not when it did not. */
    private static Values.Obj asked(final ICliComputer.OpResult result) {
        final Values.Obj made = new Values.Obj("AskResult");
        made.set("Ok", result.ok());
        // A program reads in the machine's language, and keeps only strings on its heap.
        made.set("Message", result.message().english());
        made.set("Id", "");
        return made;
    }

    private static Values.Obj shot(final ICliComputer.ActiveOp op) {
        final Values.Obj made = new Values.Obj("OperationInfo");
        made.set("Id", op.id());
        made.set("Type", op.type().toLowerCase(Locale.ROOT));
        made.set("Item", op.item());
        made.set("Moved", op.progress());
        made.set("Requested", op.total());
        made.set("Status", op.status().toLowerCase(Locale.ROOT));
        made.set("Priority", op.priority().toLowerCase(Locale.ROOT));
        made.set("Cause", op.cause());
        made.set("Waited", op.waited());
        made.set("Ran", op.ran());
        made.set("Settled", op.settled());
        made.set("By", op.by());
        return made;
    }

    private static String item(final Object[] arguments) {
        return arguments.length == 0 ? "" : String.valueOf(arguments[0]);
    }

    private static long amount(final Object[] arguments) {
        return amount(arguments, 1);
    }

    private static long amount(final Object[] arguments, final int at) {
        return arguments.length > at && arguments[at] instanceof Number number ? number.longValue() : 0L;
    }
}
