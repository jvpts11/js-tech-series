/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.EventSpec;
import dev.jstech.computers.vm.system.IMemberSpec;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.computers.vm.system.MemberKind;
import dev.jstech.computers.vm.system.PropertySpec;
import dev.jstech.computers.vm.system.SigmaCosts;
import dev.jstech.computers.vm.system.SystemApi;
import dev.jstech.computers.vm.system.TypeSpec;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The values a program reads that its own process or the language's core answers: the program's name and arguments,
 * the thread asking, the world's clock, the length of a text and the size of a collection.
 *
 * <p>A program reaches them through the field it loaded with, never by their names while it runs. Every binding names a
 * value the system declares as the process's on the side of the type it is read from, or one of the core's, and that is
 * checked when the bindings are made.
 */
@TextHolder
final class ProcessValues {

    /**
     * One value the process or the core answers.
     *
     * @param id     the value, taking nothing
     * @param read   the Java that reads it
     * @param write  the Java that writes it, or null when nothing here writes it
     * @param onType whether it is read from the type rather than from an object of it
     */
    record Binding(MemberId id, IProcessValue read, IProcessWrite write, boolean onType) {
    }

    /** The namespace a program's windows and widgets are declared in. */
    private static final String UI = "System.UI";
    private static final String CONSOLE = "Console";
    private static final TextKey NOT_A_COLOUR = TextKey.of("jsc.vm.process_values.not_a_colour",
            "%s is not a colour of the console: use one of ConsoleColor's, write one as #RRGGBB, or name one of these: %s");

    private static final Map<MemberId, Binding> BINDINGS = build();

    private ProcessValues() {
    }

    /** The binding for that value on that side of its type, or null when nothing here reads it. */
    static Binding find(final String owner, final String name, final boolean onType) {
        final Binding found = BINDINGS.get(new MemberId(owner, name, List.of()));
        return found != null && found.onType() == onType ? found : null;
    }

    /** Every binding. */
    static Iterable<Binding> all() {
        return BINDINGS.values();
    }

    private static Map<MemberId, Binding> build() {
        final Map<MemberId, Binding> bindings = new HashMap<>();
        // What a program knows about itself, and which of its threads is asking.
        onType(bindings, "Program", "Name", (process, target, line) -> process.heap().text(process.name(), line));
        onType(bindings, "Program", "Args", (process, target, line) -> process.argsList(line));
        onType(bindings, "Program", "DroppedEvents", (process, target, line) -> process.droppedEvents());
        onType(bindings, "Program", "Current", (process, target, line) -> process.selfToken(line));
        onType(bindings, "Thread", "Current", (process, target, line) -> process.tokenFor(process.current(), line));
        // The world's clock, which the process reads from the machine it runs on.
        onType(bindings, "Time", "Tick", (process, target, line) -> process.host().tick());
        onType(bindings, "Time", "DayTime", (process, target, line) -> process.host().dayTime());
        onType(bindings, "Time", "Day", (process, target, line) -> process.host().day());
        /*
         * What a system a player writes names, which never changes (computers/docs/design/player-systems.md): the eras
         * and the instruction sets, each an object that says its name; the answers to running out of memory; and the
         * process asking, which is the system itself when the system asks.
         */
        for (final String era : SystemApi.ERAS) {
            onType(bindings, "Era", era, (process, target, line) -> named(process, "Era", era, line));
        }
        for (final String isa : SystemApi.ISAS) {
            onType(bindings, "Isa", isa, (process, target, line) -> named(process, "Isa", isa, line));
        }
        for (final SystemApi.KeyName key : SystemApi.KEYS) {
            onType(bindings, "Keys", key.name(), (process, target, line) -> key.code());
        }
        console(bindings);
        onType(bindings, "Math", "PI", (process, target, line) -> Math.PI);
        onType(bindings, "Math", "E", (process, target, line) -> Math.E);
        onType(bindings, "Memory", "Refuse", (process, target, line) -> SystemApi.MEMORY_REFUSE);
        onType(bindings, "Memory", "GoDown", (process, target, line) -> SystemApi.MEMORY_GO_DOWN);
        onType(bindings, "Processes", "Current", (process, target, line) -> process.selfToken(line));
        // What the language's core keeps on a text and on the two collections.
        core(bindings, "string", "Length",
                (process, target, line) -> target instanceof String text ? text.length() : nothing("Length", line));
        core(bindings, "List", "Count", (process, target, line) ->
                target instanceof Values.ListValue list ? list.size() : nothing("Count", line));
        core(bindings, "Map", "Count", (process, target, line) ->
                target instanceof Values.MapValue map ? map.entries().size() : nothing("Count", line));
        // The third version's queue and stack are lists underneath, and its set a map.
        for (final String type : List.of("Queue", "Stack")) {
            core(bindings, type, "Count", (process, target, line) ->
                    target instanceof Values.ListValue list ? list.size() : nothing("Count", line));
        }
        core(bindings, "Set", "Count", (process, target, line) ->
                target instanceof Values.MapValue map ? map.entries().size() : nothing("Count", line));
        // How far the program's clock and its spending have gone since a stopwatch was started.
        onObject(bindings, Stopwatches.TYPE, "Ticks", (process, target, line) ->
                Stopwatches.ticks(process, (Values.Obj) target));
        onObject(bindings, Stopwatches.TYPE, "Credits", (process, target, line) ->
                Stopwatches.credits(process, (Values.Obj) target));
        // How long a text built a piece at a time is, and what a value of JSON is and holds.
        onObject(bindings, TextToolFunctions.BUILDER, "Length", (process, target, line) ->
                TextToolFunctions.length((Values.Obj) target));
        onObject(bindings, JsonFunctions.TYPE, "Kind", (process, target, line) ->
                ((Values.Obj) target).get(JsonFunctions.KIND));
        onObject(bindings, JsonFunctions.TYPE, "Count", (process, target, line) ->
                JsonFunctions.count((Values.Obj) target));
        // Where a file the program opened is up to, and whether that is its end.
        onObject(bindings, OpenFile.TYPE, "Position", (process, target, line) ->
                OpenFile.position((Values.Obj) target, line));
        onObject(bindings, OpenFile.TYPE, "AtEnd", (process, target, line) ->
                OpenFile.atEnd((Values.Obj) target, line));
        // Whether a connection is open is read from what the program holds now, not from what it was handed.
        onObject(bindings, PortObjects.CONNECTION, PortObjects.OPEN, (process, target, line) ->
                process.connectionOpen((Values.Obj) process.heap().alive(target, line)));
        // The rest of what a connection says is what it was handed, kept in the object.
        for (final String kept : List.of(PortObjects.REMOTE, PortObjects.REMOTE_PORT, PortObjects.LOCAL_PORT,
                PortObjects.ERROR)) {
            onObject(bindings, PortObjects.CONNECTION, kept, (process, target, line) ->
                    ((Values.Obj) process.heap().alive(target, line)).get(kept));
        }
        // What a window and its widgets hold, which is read for nothing and written at the price of a draw.
        for (final TypeSpec type : SystemApi.types()) {
            if (UI.equals(type.namespace())) {
                widgetValues(bindings, type);
            }
        }
        return Map.copyOf(bindings);
    }

    /*
     * The terminal's glass as the program reads and sets it: its size, where the cursor is and whether it shows, and
     * the two colours what is printed next is in. Setting one of them gives the program the glass, as moving the
     * cursor does; reading them does not.
     */
    private static void console(final Map<MemberId, Binding> bindings) {
        for (final SystemApi.ColourName one : SystemApi.COLOURS) {
            onType(bindings, "ConsoleColor", one.name(), (process, target, line) ->
                    process.heap().text(one.colour(), line));
        }
        onType(bindings, CONSOLE, "KeyAvailable", (process, target, line) -> process.glass().hasKey());
        onType(bindings, CONSOLE, "WindowWidth", (process, target, line) -> SystemScreen.COLUMNS);
        onType(bindings, CONSOLE, "WindowHeight", (process, target, line) -> SystemScreen.ROWS);
        onType(bindings, CONSOLE, "CursorLeft", (process, target, line) -> process.glass().drawing()
                ? process.glass().screen().cursorAt()[0] : process.openLine().length());
        onType(bindings, CONSOLE, "CursorTop", (process, target, line) -> process.glass().drawing()
                ? process.glass().screen().cursorAt()[1]
                : Math.min(SystemScreen.ROWS - 1, process.consoleText().size()));
        setOnType(bindings, "CursorVisible", (process, target, line) -> process.glass().cursorShown(),
                (process, target, value, line) -> {
                    process.takeGlass();
                    process.glass().showCursor(Boolean.TRUE.equals(value));
                });
        setOnType(bindings, "ForegroundColor", (process, target, line) -> colour(process, true, line),
                (process, target, value, line) -> choose(process, true, value, line));
        setOnType(bindings, "BackgroundColor", (process, target, line) -> colour(process, false, line),
                (process, target, value, line) -> choose(process, false, value, line));
    }

    private static String colour(final Process process, final boolean letters, final int line) {
        final SystemScreen on = process.glass().screen();
        return process.heap().text(on != null ? on.called(letters) : SystemScreen.startingColour(letters), line);
    }

    private static void choose(final Process process, final boolean letters, final Object value, final int line) {
        if (!process.takeGlass().colour(letters, String.valueOf(value))) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NOT_A_COLOUR.with(value, SystemScreen.names()));
        }
    }

    /**
     * Binds what a window or a widget of that type holds, its events included. Reading hands out what it holds, a text
     * as a copy that stays the program's; writing costs a draw and goes through the windows' one door, which keeps what
     * a widget holds within its bounds and refuses the fields the runtime keeps for itself.
     */
    private static void widgetValues(final Map<MemberId, Binding> bindings, final TypeSpec type) {
        for (final IMemberSpec member : type.members()) {
            if (member instanceof PropertySpec || member instanceof EventSpec) {
                final String name = member.id().name();
                final IProcessValue read = (process, target, line) -> readWidget(process, target, name, line);
                final IProcessWrite write =
                        (process, target, value, line) -> writeWidget(process, target, name, value, line);
                add(bindings, new Binding(member.id(), read, write, false));
            }
        }
    }

    /* One of the library's named values, an era or an instruction set: an object of that type that says its name. */
    private static Values.Obj named(final Process process, final String type, final String name, final int line) {
        final Values.Obj made = new Values.Obj(type);
        made.set("Name", process.heap().text(name, line));
        return process.heap0().allocate(made, Heap.HEADER + Heap.REFERENCE, line);
    }

    private static Object readWidget(final Process process, final Object target, final String name, final int line) {
        if (!(target instanceof Values.Obj widget)) {
            return nothing(name, line);
        }
        final Object held = widget.get(name);
        // What a generic component holds is its own: the program reads a copy, as it handed one over.
        if (UiWidgets.DATA.equals(name) && UiWidgets.GENERIC.equals(widget.type())) {
            return ComponentValues.copy(held, process.heap0(), line).value();
        }
        return held instanceof String said ? process.heap().text(said, line) : held;
    }

    private static void writeWidget(final Process process, final Object target, final String name,
                                    final Object value, final int line) {
        if (!(target instanceof Values.Obj widget)) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, FieldAccess.NOTHING_TO_WRITE_ON.with(name));
        }
        process.charge(SigmaCosts.DRAW);
        final long bytes = process.windows0().mutator().write(widget, name, value, line);
        if (bytes > 0) {
            // The per-block part of the declared price, so the editor tooltip and the charge agree.
            process.charge(SigmaCosts.DRAW_DATA.at(0, bytes) - SigmaCosts.DRAW_DATA.fixed());
        }
    }

    /** Binds a value the system declares as the process's, read from the type. */
    private static void onType(final Map<MemberId, Binding> bindings, final String owner, final String name,
                               final IProcessValue read) {
        boolean declared = false;
        for (final IMemberSpec member : SystemApi.members(owner, name)) {
            declared |= member instanceof PropertySpec && member.kind() == MemberKind.PROCESS && member.isStatic();
        }
        if (!declared) {
            throw new IllegalStateException(
                    owner + "." + name + " is not a value the system declares as the process's");
        }
        add(bindings, new Binding(new MemberId(owner, name, List.of()), read, null, true));
    }

    /** The same for a value of the console, which a program sets as well. */
    private static void setOnType(final Map<MemberId, Binding> bindings, final String name, final IProcessValue read,
                                  final IProcessWrite write) {
        final MemberId id = new MemberId(CONSOLE, name, List.of());
        if (!(SystemApi.member(CONSOLE, name, List.of()) instanceof PropertySpec value) || !value.writable()) {
            throw new IllegalStateException(id.describe() + " is not a value the system lets a program set");
        }
        add(bindings, new Binding(id, read, write, true));
    }

    /** Binds a value the system declares as the process's, read from an object of the type. */
    private static void onObject(final Map<MemberId, Binding> bindings, final String owner, final String name,
                                 final IProcessValue read) {
        boolean declared = false;
        for (final IMemberSpec member : SystemApi.members(owner, name)) {
            declared |= member instanceof PropertySpec && member.kind() == MemberKind.PROCESS && !member.isStatic();
        }
        if (!declared) {
            throw new IllegalStateException(
                    owner + "." + name + " is not a value the system declares as the process's");
        }
        add(bindings, new Binding(new MemberId(owner, name, List.of()), read, null, false));
    }

    /** Binds one of the values the language's core keeps on its own objects. */
    private static void core(final Map<MemberId, Binding> bindings, final String owner, final String name,
                             final IProcessValue read) {
        if (!ProgramImage.CORE_VALUES.contains(owner + "." + name)) {
            throw new IllegalStateException(owner + "." + name + " is not a value of the language's core");
        }
        add(bindings, new Binding(new MemberId(owner, name, List.of()), read, null, false));
    }

    private static void add(final Map<MemberId, Binding> bindings, final Binding binding) {
        if (bindings.putIfAbsent(binding.id(), binding) != null) {
            throw new IllegalStateException(binding.id().describe() + " is bound twice");
        }
    }

    private static Object nothing(final String name, final int line) {
        throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, FieldAccess.NOTHING_TO_READ.with(name));
    }
}
