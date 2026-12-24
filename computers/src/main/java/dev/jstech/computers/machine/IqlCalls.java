/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.ConnectionString;
import dev.jstech.computers.program.iql.IqlError;
import dev.jstech.computers.program.iql.ProcedureParams;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.IWorldCall;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The network's own language, from a program, through its computer's {@link IqlService}.
 *
 * <p>Every call needs a network with a Mainframe, and stops the program on a machine without one. What a statement
 * answers comes back as rows a program can walk, and every row it brings back adds to what the statement costs,
 * whether the rows are the answer or are held in the record that is. {@code Iql.Connect} opens a connection to one of
 * the network's databases with a connection string (computers/docs/design/databases.md); its statements run in that
 * database, their {@code @parameters} given as values, never as words of the statement.
 */
@TextHolder
final class IqlCalls {

    private static final String STRING = "string";
    private static final String PARAMETERS = "Map<string, object>";
    private static final String CONNECTION = "IqlConnection";

    /** Why a program is stopped: it is said in English, the language a program's run keeps what stopped it in. */
    private static final TextKey NO_MAINFRAME =
            TextKey.of("jsc.service.iql.calls.no_mainframe", "this computer is not on a network with a Mainframe");

    /** The Java that answers a call, the machine on a network with a Mainframe. */
    @FunctionalInterface
    private interface IEngineFunction {
        Object call(IqlService iql, IWorldCall call, Object target, Object[] arguments, int line);
    }

    private IqlCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        iql(bindings, "Iql", "Run", (iql, call, target, arguments, line) -> result(call, iql.run(text(arguments, 0))),
                STRING);
        iql(bindings, "Iql", "Query", (iql, call, target, arguments, line) ->
                rows(call, read(iql.run(text(arguments, 0)), line)), STRING);
        final IEngineFunction exec = (iql, call, target, arguments, line) -> {
            final StringBuilder statement = new StringBuilder("EXEC ").append(text(arguments, 0));
            if (arguments.length > 1 && arguments[1] instanceof Values.ListValue given) {
                // By place, one comma between two, each written as the kind of value it is.
                String before = " ";
                for (final Object each : given.items()) {
                    statement.append(before).append(literal(ProcedureParams.boundOf(each)));
                    before = ", ";
                }
            }
            return result(call, iql.run(statement.toString()));
        };
        iql(bindings, "Iql", "Exec", exec, STRING);
        iql(bindings, "Iql", "Exec", exec, STRING, "List<string>");
        iql(bindings, "Iql", "RunFile", (iql, call, target, arguments, line) -> {
            final ICliComputer.FsResult read = iql.read(text(arguments, 0));
            if (!read.ok()) {
                throw new Halt(Halt.Reason.NO_OBJECT, line, read.message());
            }
            return result(call, iql.runEach(read.message().english()));
        }, STRING);
        iql(bindings, "Iql", "Connect", (iql, call, target, arguments, line) -> connect(iql, text(arguments, 0),
                line), STRING);
        connection(bindings);
    }

    /* A connection's statements: run, read and procedures, with or without parameters, in its database. */
    private static void connection(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        final IEngineFunction run = (iql, call, target, arguments, line) -> result(call,
                iql.runIn(databaseOf(target), statementOf(arguments, line)));
        iql(bindings, CONNECTION, "Run", run, STRING);
        iql(bindings, CONNECTION, "Run", run, STRING, PARAMETERS);
        final IEngineFunction query = (iql, call, target, arguments, line) -> rows(call,
                read(iql.runIn(databaseOf(target), statementOf(arguments, line)), line));
        iql(bindings, CONNECTION, "Query", query, STRING);
        iql(bindings, CONNECTION, "Query", query, STRING, PARAMETERS);
        final IEngineFunction exec = (iql, call, target, arguments, line) -> {
            final StringBuilder statement = new StringBuilder("EXEC ").append(text(arguments, 0));
            if (arguments.length > 1 && arguments[1] instanceof Values.MapValue given) {
                final StringBuilder named = new StringBuilder();
                given.entries().forEach((name, value) -> {
                    named.append(named.isEmpty() ? " " : ", ").append(ProcedureParams.keyOf(String.valueOf(name)))
                            .append(" = ").append(literal(ProcedureParams.boundOf(value)));
                });
                statement.append(named);
            }
            return result(call, iql.runIn(databaseOf(target), statement.toString()));
        };
        iql(bindings, CONNECTION, "Exec", exec, STRING);
        iql(bindings, CONNECTION, "Exec", exec, STRING, PARAMETERS);
    }

    /* Opens a connection: its string read, its server this network's Mainframe and its database one it has. */
    private static Values.Obj connect(final IqlService iql, final String text, final int line) {
        final ConnectionString connection;
        try {
            connection = ConnectionString.parse(text);
        } catch (final IqlError wrong) {
            throw new Halt(Halt.Reason.REFUSED, line, wrong.text());
        }
        final Text refused = iql.refusedConnection(connection);
        if (refused != null) {
            throw new Halt(Halt.Reason.REFUSED, line, refused);
        }
        final Values.Obj made = new Values.Obj(CONNECTION);
        made.set("Server", connection.server());
        made.set("Database", connection.database());
        made.set("User", connection.user());
        return made;
    }

    /* The statement a call names, its parameters given as values when the call gives them. */
    private static String statementOf(final Object[] arguments, final int line) {
        final String statement = text(arguments, 0);
        if (arguments.length < 2 || !(arguments[1] instanceof Values.MapValue given)) {
            return statement;
        }
        final Map<String, ProcedureParams.Bound> values = new LinkedHashMap<>();
        given.entries().forEach((name, value) -> values.put(ProcedureParams.keyOf(String.valueOf(name)),
                ProcedureParams.boundOf(value)));
        try {
            return ProcedureParams.substitute(statement, values);
        } catch (final IqlError wrong) {
            throw new Halt(Halt.Reason.REFUSED, line, wrong.text());
        }
    }

    /* A value as a statement writes it: a text quoted, its quotes doubled; anything else as it is. */
    private static String literal(final ProcedureParams.Bound bound) {
        return switch (bound.type()) {
            case TEXT, FILEPOINTER -> "'" + bound.value().replace("'", "''") + "'";
            default -> bound.value();
        };
    }

    private static String databaseOf(final Object target) {
        return target instanceof Values.Obj held && held.get("Database") instanceof String named ? named : "master";
    }

    /** Binds a call that needs a network with a Mainframe, and stops the program on a machine without one. */
    private static void iql(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String type,
                            final String name, final IEngineFunction function, final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::iql, type, name, (iql, call, target, arguments, line) -> {
            if (!iql.onNetwork()) {
                throw new Halt(Halt.Reason.NO_NETWORK, line, NO_MAINFRAME.text());
            }
            return function.call(iql, call, target, arguments, line);
        }, parameters);
    }

    private static String text(final Object[] arguments, final int index) {
        return arguments.length > index && arguments[index] != null ? String.valueOf(arguments[index]) : "";
    }

    /* A read that went wrong stops the program, as a query that cannot be answered does. */
    private static IqlEngine.Outcome read(final IqlEngine.Outcome outcome, final int line) {
        if (!outcome.ok()) {
            throw new Halt(Halt.Reason.REFUSED, line, outcome.said());
        }
        return outcome;
    }

    /** What a statement answered, its rows held in the record and counted towards what it costs. */
    private static Values.Obj result(final IWorldCall call, final IqlEngine.Outcome outcome) {
        final Values.Obj made = new Values.Obj("IqlResult");
        made.set("Ok", outcome.ok());
        made.set("Message", outcome.message());
        made.set("Rows", rows(call, outcome));
        return made;
    }

    /*
     * The rows a read brought back, each a map keyed by its columns: a QUERY's table as its columns name them, the
     * items of an item verb by name, quantity and detail. Each row counts towards what the statement costs.
     */
    private static Values.ListValue rows(final IWorldCall call, final IqlEngine.Outcome outcome) {
        final Values.ListValue all = new Values.ListValue();
        // Today's QUERY of items answers its items as it always has, by name and quantity; a QUERY in full and a
        // table's rows, which bring no items, answer by the table's own columns.
        if (outcome.rows().isEmpty() && !outcome.table().columns().isEmpty()) {
            final List<String> columns = outcome.table().columns();
            for (final List<Text> cells : outcome.table().rows()) {
                final Values.MapValue row = new Values.MapValue();
                for (int c = 0; c < columns.size() && c < cells.size(); c++) {
                    row.entries().put(columns.get(c), cells.get(c).english());
                }
                all.items().add(row);
            }
        } else {
            // An Operation's row carries its id beside them, which CANCEL and the other statements about it take.
            final boolean named = outcome.table().columns().contains("id");
            for (final ICliComputer.StoredItem item : outcome.rows()) {
                final Values.MapValue row = new Values.MapValue();
                if (named && !item.id().isEmpty()) {
                    row.entries().put("id", item.id());
                }
                row.entries().put("name", item.name().english());
                row.entries().put("quantity", item.quantity());
                row.entries().put("detail", item.detail() == null ? "" : item.detail().english());
                all.items().add(row);
            }
        }
        call.rows(all.items().size());
        return all;
    }
}
