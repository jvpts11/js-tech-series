/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.Text;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A running program, frozen.
 *
 * <p>A process that stopped because the world was put away should carry on where it left off when the
 * world comes back, which means everything it was holding has to be written down: what it had
 * allocated, what each frame was doing, and where each of them was in its method. It is written in the
 * same parts the process keeps itself in: its heap, who it is, its console, the lines typed ahead, the
 * calls waiting their turn, its windows, its watches, who it tells when something is said to it, its
 * threads, the locks they hold, the fields its types keep, and the object its script runs on.
 *
 * <p>Everything here is plain data with no Minecraft in it, so freezing and thawing can be tested on
 * its own, and whatever writes it to a save file is a thin layer over records that already hold the
 * whole truth. References between allocated things become numbers, because two objects can point at
 * each other and a tree cannot say that.
 *
 * <p>A snapshot names the format it is written in and the listing it was taken from, by a checksum of that
 * listing's text. A save of any other format is not read back, and neither is one taken from a listing that has
 * changed since, because its calls in progress would point into a program that is no longer there.
 */
public record Snapshot(int format, String listing, HeapShot heap, IdentityShot identity, ConsoleShot console,
                       List<String> input, CallbacksShot callbacks, WindowsShot windows, List<WatchShot> watches,
                       ListenersShot listeners, ThreadsShot threads, List<MonitorShot> monitors,
                       Map<String, Map<String, IValue>> statics, IValue script, IntercalShot intercal) {

    /** The format this runtime writes, and the only one it reads back: an older save is never migrated. */
    public static final int FORMAT = 1;

    public Snapshot {
        listing = listing == null ? "" : listing;
        input = input == null ? List.of() : List.copyOf(input);
        watches = List.copyOf(watches);
        monitors = List.copyOf(monitors);
        statics = Map.copyOf(statics);
        intercal = intercal == null ? IntercalShot.NONE : intercal;
    }

    /**
     * What INTERCAL's words left switched: the regions abstain switched off, by method and label, and the fields of
     * each type that ignore holds, by type. A save written before these words has none of either.
     */
    public record IntercalShot(List<String> switchedOff, Map<String, List<String>> staticsIgnored) {

        /** Nothing switched off and nothing ignored. */
        public static final IntercalShot NONE = new IntercalShot(List.of(), Map.of());

        public IntercalShot {
            switchedOff = List.copyOf(switchedOff);
            final Map<String, List<String>> copied = new LinkedHashMap<>();
            staticsIgnored.forEach((owner, names) -> copied.put(owner, List.copyOf(names)));
            staticsIgnored = Collections.unmodifiableMap(copied);
        }
    }

    /**
     * What the program had allocated, the most it may allocate, and the address its raw memory gives the next block,
     * which is kept because an address is never given out twice.
     */
    public record HeapShot(long budget, List<IHeld> held, long nextAddress) {

        public HeapShot {
            held = List.copyOf(held);
        }

        /** A heap with no raw memory ever asked for. */
        public HeapShot(final long budget, final List<IHeld> held) {
            this(budget, held, 0);
        }
    }

    /** Who the program is, what it has spent, and how it ended if it did. */
    public record IdentityShot(String state, Text message, long spent, String name, List<String> args,
                               int machineId, boolean exited, int exitCode) {

        public IdentityShot {
            message = message == null ? Text.EMPTY : message;
            name = name == null ? "" : name;
            args = args == null ? List.of() : List.copyOf(args);
        }
    }

    /**
     * What the program printed, how much it has ever written, where its random numbers stand, the line it had left
     * open, and the keys it reads with the glass it draws on.
     */
    public record ConsoleShot(List<Text> lines, long written, long random, String open, ProgramGlass.Shot glass) {

        public ConsoleShot {
            lines = List.copyOf(lines);
            open = open == null ? "" : open;
            glass = glass == null ? ProgramGlass.Shot.NONE : glass;
        }

        /** A console of a program that only prints lines and reads them. */
        public ConsoleShot(final List<Text> lines, final long written, final long random, final String open) {
            this(lines, written, random, open, ProgramGlass.Shot.NONE);
        }

        /** A console with no line left open. */
        public ConsoleShot(final List<Text> lines, final long written, final long random) {
            this(lines, written, random, "");
        }
    }

    /** The calls waiting their turn, and how many found no room among them. */
    public record CallbacksShot(List<FrameShot> waiting, long dropped) {

        public CallbacksShot {
            waiting = List.copyOf(waiting);
        }
    }

    /** The windows the program has open, the numbers the next window and widget get, and whether it ends with them. */
    public record WindowsShot(List<IValue> open, long nextWindow, long nextWidget, boolean endWithWindows) {

        public WindowsShot {
            open = open == null ? List.of() : List.copyOf(open);
        }
    }

    /**
     * Who the program tells when something is said to it, and the Gateway it chose to reach through; and who it tells
     * of what happens on its network: any Operation that settles, the ones waiting on one Operation by its short id,
     * the network's event log, and each channel it hears, by its name; and the ports it listens on for connections and
     * is bound to for single messages, each by its number written out.
     */
    public record ListenersShot(IValue onMessage, IValue onGatewayMessage, String gateway, IValue onSettled,
                                Map<String, IValue> settledFor, IValue onEvent, Map<String, IValue> channels,
                                Map<String, IValue> ports, Map<String, IValue> datagrams, Map<String, IValue> http) {

        public ListenersShot {
            onMessage = onMessage == null ? new IValue.Nothing() : onMessage;
            onGatewayMessage = onGatewayMessage == null ? new IValue.Nothing() : onGatewayMessage;
            gateway = gateway == null ? "" : gateway;
            onSettled = onSettled == null ? new IValue.Nothing() : onSettled;
            settledFor = settledFor == null ? Map.of() : Map.copyOf(settledFor);
            onEvent = onEvent == null ? new IValue.Nothing() : onEvent;
            channels = channels == null ? Map.of() : Map.copyOf(channels);
            ports = ports == null ? Map.of() : Map.copyOf(ports);
            datagrams = datagrams == null ? Map.of() : Map.copyOf(datagrams);
            http = http == null ? Map.of() : Map.copyOf(http);
        }

        /** A program that waits on nothing of its network, as every one written before it could did. */
        public ListenersShot(final IValue onMessage, final IValue onGatewayMessage, final String gateway) {
            this(onMessage, onGatewayMessage, gateway, null, Map.of(), null, Map.of(), Map.of(), Map.of(), Map.of());
        }
    }

    /** The program's threads, and the number the next one it starts gets. */
    public record ThreadsShot(List<ThreadShot> running, int nextThread) {

        public ThreadsShot {
            running = List.copyOf(running);
        }
    }

    /**
     * One thread: its calls in progress, bottom first, and what it was waiting for if anything.
     *
     * <p>{@code on} is the object whose lock it waits for, or the number of the thread it is joined to;
     * {@code until} the tick a sleep ends or a timed join gives up on, or zero for never; {@code card} what it computes
     * on the graphics card, or the thread there it is stopped for.
     */
    public record ThreadShot(int id, List<FrameShot> frames, String parked, long until, IValue on,
                             IValue token, boolean timedOut, String onHost, CardShot card) {

        public ThreadShot {
            frames = List.copyOf(frames);
            onHost = onHost == null ? "" : onHost;
        }

        /** A thread that has nothing to do with the card. */
        public ThreadShot(final int id, final List<FrameShot> frames, final String parked, final long until,
                          final IValue on, final IValue token, final boolean timedOut, final String onHost) {
            this(id, frames, parked, until, on, token, timedOut, onHost, CardShot.NONE);
        }
    }

    /**
     * What a thread has to do with the graphics card: what it computes there, over how many cells and which is next;
     * and for one stopped at a {@code Gpu.Run}, the number of the thread it put to work, or 0.
     */
    public record CardShot(IValue work, int cells, int next, int runs) {

        /** Nothing: a thread of the processor's that waits for none on the card. */
        public static final CardShot NONE = new CardShot(null, 0, 0, 0);
    }

    /** One lock held: the object, the thread holding it, and how many times over it took it. */
    public record MonitorShot(IValue target, int owner, int count) {
    }

    /**
     * One thing the program asked to be told about.
     *
     * <p>{@code last} and {@code armed} travel with it, because a watch that fires on a crossing has to
     * remember which side of the number it was on. Without them, a world that came back would tell a
     * program the iron had just run low when it had been low for a week.
     */
    public record WatchShot(int id, String item, String kind, long threshold, IValue handler, IValue token,
                            long last, boolean armed, boolean seen) {
    }

    /**
     * One value, as a slot or a stack holds it.
     *
     * <p>A number is written as itself; anything allocated is written as the number of the thing it
     * points at, so two names for one object come back as two names for one object.
     */
    public sealed interface IValue {

        /** Nothing at all. */
        record Nothing() implements IValue {
        }

        /** A whole number of four bytes, which is also how a bool and a character travel. */
        record I4(int value) implements IValue {
        }

        /** A whole number of eight bytes. */
        record I8(long value) implements IValue {
        }

        /** A real of four bytes. */
        record R4(float value) implements IValue {
        }

        /** A real of eight bytes. */
        record R8(double value) implements IValue {
        }

        /** True or false. */
        record Bool(boolean value) implements IValue {
        }

        /** One character. */
        record Ch(char value) implements IValue {
        }

        /** Something on the heap, by the number it was written down under. */
        record Ref(int id) implements IValue {
        }
    }

    /** One method bound to what it belongs to, as a delegate holds it. */
    public record BoundShot(IValue target, String owner, String method, List<String> parameters,
                            String returns) {

        public BoundShot {
            parameters = List.copyOf(parameters);
        }
    }

    /** One thing the program had allocated, with what it costs and where it was made. */
    public sealed interface IHeld {

        /** The number this thing is written down under. */
        int id();

        /** What it costs. */
        long bytes();

        /** The line of the assembly it was made on. */
        int line();

        /** Whether the program has already freed it. */
        boolean freed();

        /** A piece of text. */
        record Text(int id, long bytes, int line, boolean freed, String value) implements IHeld {
        }

        /** An instance of a class, with what each of its fields holds. */
        record Object(int id, long bytes, int line, boolean freed, String type,
                      Map<String, IValue> fields, List<String> ignored) implements IHeld {

            public Object {
                fields = Map.copyOf(fields);
                ignored = ignored == null ? List.of() : List.copyOf(ignored);
            }
        }

        /** A fixed run of values. */
        record Array(int id, long bytes, int line, boolean freed, String element, List<IValue> values)
                implements IHeld {

            public Array {
                values = List.copyOf(values);
            }
        }

        /** A fixed run of numbers or letters, kept as the numbers they are. */
        record Packed(int id, long bytes, int line, boolean freed, PackedPlaces places) implements IHeld {
        }

        /** A run of values that grows. */
        record Listing(int id, long bytes, int line, boolean freed, List<IValue> items) implements IHeld {

            public Listing {
                items = List.copyOf(items);
            }
        }

        /** Values reached by a key, written as two runs that line up. */
        record Keyed(int id, long bytes, int line, boolean freed, List<IValue> keys, List<IValue> values)
                implements IHeld {

            public Keyed {
                keys = List.copyOf(keys);
                values = List.copyOf(values);
            }
        }

        /** A handler, or a run of them. */
        record Handler(int id, long bytes, int line, boolean freed, String type, List<BoundShot> chain)
                implements IHeld {

            public Handler {
                chain = List.copyOf(chain);
            }
        }

        /**
         * A block of raw memory: the address it starts at, every byte it holds, and whether a call frees it.
         *
         * <p>The bytes are kept as text of one character each, from 0 to 255, which never changes and compares by
         * what it holds, and which the JVM keeps at one byte a character.
         */
        record Memory(int id, long bytes, int line, boolean freed, long address, String contents, boolean onStack)
                implements IHeld {

            /** The block holding a copy of those bytes. */
            public static Memory of(final int id, final long bytes, final int line, final boolean freed,
                                    final long address, final byte[] held, final boolean onStack) {
                return new Memory(id, bytes, line, freed, address, new String(held, StandardCharsets.ISO_8859_1),
                        onStack);
            }

            /** The bytes it holds, in an array of their own. */
            public byte[] held() {
                return this.contents.getBytes(StandardCharsets.ISO_8859_1);
            }
        }
    }

    /** One call in progress: which method, how far into it, and everything it was holding. */
    public record FrameShot(String owner, String name, List<String> parameters, int at, IValue self,
                            List<IValue> slots, List<IValue> stack, boolean discard, List<Integer> ignored,
                            List<PendingShot> pendings, List<Long> blocks) {

        public FrameShot {
            parameters = List.copyOf(parameters);
            slots = List.copyOf(slots);
            stack = List.copyOf(stack);
            ignored = ignored == null ? List.of() : List.copyOf(ignored);
            pendings = pendings == null ? List.of() : List.copyOf(pendings);
            blocks = blocks == null ? List.of() : List.copyOf(blocks);
        }

        /** A call that made no block of raw memory with stackalloc. */
        public FrameShot(final String owner, final String name, final List<String> parameters, final int at,
                         final IValue self, final List<IValue> slots, final List<IValue> stack, final boolean discard,
                         final List<Integer> ignored, final List<PendingShot> pendings) {
            this(owner, name, parameters, at, self, slots, stack, discard, ignored, pendings, List.of());
        }

        /** A call with no finally running in it. */
        public FrameShot(final String owner, final String name, final List<String> parameters, final int at,
                         final IValue self, final List<IValue> slots, final List<IValue> stack, final boolean discard,
                         final List<Integer> ignored) {
            this(owner, name, parameters, at, self, slots, stack, discard, ignored, List.of());
        }
    }

    /**
     * What a finally running in a call goes on with when it ends: a way out to the line {@code line}, with the finally
     * blocks it runs on the way and the one at {@code next} running now; or an exception thrown from the line
     * {@code line}, whose search takes up again after the handler {@code running}. The exception of a process being
     * stopped is written as nothing, since no exception a program throws is.
     */
    public record PendingShot(boolean leaving, int line, List<Integer> finallies, int next, IValue exception,
                              int running) {

        public PendingShot {
            finallies = List.copyOf(finallies);
        }
    }
}
