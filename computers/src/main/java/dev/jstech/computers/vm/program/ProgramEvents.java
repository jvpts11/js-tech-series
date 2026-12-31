/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * What the world says to a program, turned into calls waiting their turn.
 *
 * <p>A message from another program, a message through a Gateway, a player's click and a watched stock that changed
 * each become an object on the program's heap and a call to the handler the program gave, queued for the main thread.
 * Handlers run in the order they arrived, in the same slice as the work that was already there and out of the same
 * budget, so a process that fires a great many of them does not get more of the tick than one that fires none. A
 * delegate joined from several handlers queues each of them, in the order they were joined and with the same
 * arguments, so every listener hears the event; one whose method cannot be found is passed over and the rest still
 * run.
 *
 * <p>An event that finds no room for its calls, or for what their arguments hold, is dropped and counted: the widget
 * or the watch behind it already holds the latest value, so the next handler that runs reads what is true now. A
 * message that finds no room is refused instead, so its sender knows. Closing a window always gets in, ahead of the
 * rest.
 */
final class ProgramEvents {

    /** What an event handed to a handler holds before its text: a header and its three fields. */
    static final long EVENT_BYTES = Heap.HEADER + 3L * Heap.REFERENCE;
    /** What an input event handed to a system holds before its text: a header and its six fields. */
    static final long INPUT_BYTES = Heap.HEADER + 6L * Heap.REFERENCE;
    /** What an Operation that settled holds before its text: a header and its twelve fields. */
    static final long OPERATION_BYTES = Heap.HEADER + 12L * Heap.REFERENCE;
    /** What an entry of the network's event log holds before its text: a header and its four fields. */
    static final long NETWORK_EVENT_BYTES = Heap.HEADER + 4L * Heap.REFERENCE;
    /* The most room a window is told it has, whatever a client says. */
    private static final int MOST_ROOM = 4_096;
    /* The most keys taken as held at one window, far more than hands have, whatever a client says. */
    private static final int MOST_HELD = 32;
    /** What a message on a channel weighs, what it holds aside: the header and its four values. */
    static final long CHANNEL_MESSAGE_BYTES = Heap.HEADER + 4L * Heap.REFERENCE;

    private final Process process;
    private final Heap heap;
    private final ProgramImage program;
    private final CallbackQueue callbacks;
    private final ProgramListeners listeners;
    private final ProgramWindows windows;
    private final ProgramWatches watches;
    private final ProgramIdentity identity;
    /**
     * The boxes typed into this tick, so a box tells its handler once a tick however fast it is typed in. Only this
     * tick's matter, so the set is emptied as the tick moves on, and a box closed by any means is soon forgotten.
     */
    private final Set<Long> typedThisTick = new HashSet<>();
    private long typedTick = -1L;
    /* The keys held down at each window, by its number. Nothing is held after a save, so they are not written down. */
    private final Map<Long, Set<Integer>> heldKeys = new HashMap<>();

    ProgramEvents(final Process process) {
        this.process = process;
        this.heap = process.heap0();
        this.program = process.program();
        this.callbacks = process.callbacks();
        this.listeners = process.listeners();
        this.windows = process.windows0();
        this.watches = process.watches();
        this.identity = process.identity();
    }

    /** Puts a handler's calls in the queue with these arguments; false when the event found no room and was dropped. */
    boolean post(final Values.DelegateValue handler, final List<Object> arguments) {
        if (this.offer(handler, this.weigh(arguments), () -> arguments)) {
            return true;
        }
        this.callbacks.drop();
        return false;
    }

    /**
     * Hands the program what a ComputerCraft computer said through a Gateway.
     *
     * <p>It is queued for the handler the program gave {@code Gateway.OnMessage}. A program that gave none does not
     * hear it, and neither does one with too many calls already waiting to take it; false says so.
     */
    boolean deliverGatewayMessage(final int from, final String text, final long tick) {
        final Values.DelegateValue handler = this.listeners.onGatewayMessage();
        if (this.identity.over() || handler == null) {
            return false;
        }
        final String said = text == null ? "" : text;
        return this.offer(handler, EVENT_BYTES + Heap.sizeOfText(said),
                () -> List.of(this.gatewayMessageOf(from, said, tick)));
    }

    /**
     * Hands an operating system a player wrote what came from the monitor: a key, a character, the mouse moving or a
     * click, queued for its {@code OnInput} (computers/docs/design/player-systems.md). False when it is over, has no
     * {@code OnInput}, or has too many calls waiting to take this one, which a key held down can cause.
     */
    boolean deliverInput(final InputSent sent) {
        final Values.Obj system = this.process.script();
        final Values.DelegateValue handler = system == null ? null : this.handlerFor(system, "OnInput");
        if (this.identity.over() || handler == null) {
            return false;
        }
        return this.offer(handler, INPUT_BYTES + Heap.sizeOfText(sent.kind()) + Heap.sizeOfText(sent.character()),
                () -> List.of(this.inputOf(sent)));
    }

    /**
     * Tells a kernel the player wrote that a code is waiting at its keyboard's port, queuing its {@code OnKey}; false
     * when it has none, or no room for the call.
     */
    boolean deliverKey() {
        final Values.Obj system = this.process.script();
        final Values.DelegateValue handler = system == null ? null : this.handlerFor(system, "OnKey");
        if (this.identity.over() || handler == null) {
            return false;
        }
        return this.offer(handler, EVENT_BYTES, List::of);
    }

    /**
     * Hands the program a line from another program.
     *
     * <p>It is queued for the handler the program gave {@code Program.OnMessage}; a program that gave none simply does
     * not hear it. False when the program is over, or when it has too many calls already waiting to take this one, so
     * the sender knows it was not heard.
     */
    boolean deliverMessage(final int from, final String text, final long tick) {
        if (this.identity.over()) {
            return false;
        }
        final String said = text == null ? "" : text;
        return this.offer(this.listeners.onMessage(), EVENT_BYTES + Heap.sizeOfText(said),
                () -> List.of(this.messageOf(from, said, tick)));
    }

    /**
     * Tells the program an Operation of its network settled: the handler that waited on that one, which is told once
     * and forgotten, then the one that hears every Operation. False when the program is over or has no room for the
     * calls, as for a message.
     */
    boolean deliverSettled(final SettledOperation operation) {
        if (this.identity.over()) {
            return false;
        }
        final long bytes = OPERATION_BYTES + Heap.sizeOfText(operation.id()) + Heap.sizeOfText(operation.type())
                + Heap.sizeOfText(operation.item()) + Heap.sizeOfText(operation.status())
                + Heap.sizeOfText(operation.priority()) + Heap.sizeOfText(operation.cause())
                + Heap.sizeOfText(operation.by());
        final Values.DelegateValue one = this.listeners.takeSettled(operation.id());
        final boolean toOne = this.offer(one, bytes, () -> List.of(this.operationOf(operation)));
        return this.offer(this.listeners.onSettled(), bytes, () -> List.of(this.operationOf(operation))) && toOne;
    }

    /**
     * Tells the program an entry was written to its network's event log: how serious it is, the machine it is about
     * and what it says, and the tick. False when the program is over or has no room for the call.
     */
    boolean deliverNetworkEvent(final String level, final String machine, final String text, final long tick) {
        if (this.identity.over()) {
            return false;
        }
        final long bytes = NETWORK_EVENT_BYTES + Heap.sizeOfText(level) + Heap.sizeOfText(machine)
                + Heap.sizeOfText(text);
        return this.offer(this.listeners.onEvent(), bytes,
                () -> List.of(this.networkEventOf(level, machine, text, tick)));
    }

    /**
     * Tells the program something was sent on a channel it hears: the channel, the machine that sent it, the value
     * sent, as it travelled, and the tick it arrived in. False when the program is over, does not hear that channel,
     * or has no room for the call.
     */
    boolean deliverChannel(final String channel, final String from, final String value, final long tick) {
        final Values.DelegateValue handler = this.listeners.channel(channel);
        if (this.identity.over() || handler == null) {
            return false;
        }
        final long bytes = CHANNEL_MESSAGE_BYTES + Heap.sizeOfText(channel) + Heap.sizeOfText(from)
                + Heap.sizeOfText(value);
        return this.offer(handler, bytes, () -> List.of(this.channelMessageOf(channel, from, value, tick)));
    }

    /**
     * Tells the program what a player did to one of its widgets.
     *
     * <p>What the widget holds is changed first, the way the player changed it (a box is ticked, a line is typed), and
     * only then is the program's handler queued: a handler that reads the widget reads what the player sees. A widget
     * with no handler still changes, and so does one whose handler finds no room among the calls waiting and is
     * dropped. Closing a window always gets in, ahead of the rest.
     */
    boolean deliverUiEvent(final long window, final long widget, final String kind, final List<Object> values) {
        final Values.Obj open = this.windows.of(window);
        if (open == null) {
            return false;
        }
        if (this.identity.over()) {
            // The window of a program an error stopped can still be shut; nothing else of it answers.
            if ("close".equals(kind)) {
                this.windows.close(open);
            }
            return false;
        }
        if ("close".equals(kind)) {
            this.heldKeys.remove(window);
            this.windows.close(open);
            this.ahead(handlerOf(open, "OnClose"));
            /*
             * Shutting the last window of a program is how a person ends it, as it is on any desktop. The
             * program hears it first, and one that opens another window in its OnClose carries on.
             */
            this.windows.closedByPerson();
            return true;
        }
        if ("size".equals(kind)) {
            return this.resized(open, values);
        }
        if ("key".equals(kind) || "keydown".equals(kind) || "keyup".equals(kind)) {
            return this.keyed(open, window, kind, values.isEmpty() ? 0 : Numbers.toInt(values.getFirst()));
        }
        final Values.Obj found = UiWidgets.widgetOf(open, widget);
        if (found == null || !Boolean.TRUE.equals(found.get(UiWidgets.ENABLED))
                || !Boolean.TRUE.equals(found.get(UiWidgets.VISIBLE))) {
            return false;
        }
        final UiMutator.Heard heard;
        try {
            heard = this.windows.mutator().accept(found, kind, values);
        } catch (final Halt halt) {
            this.process.halt(halt);
            return false;
        }
        if (heard == null) {
            return false;
        }
        /*
         * A box typed into fast says so once a tick at most: the box already holds every letter, so the one handler
         * that runs reads all of them, and a player typing cannot fill the program's queue with a call a key.
         */
        if ("text".equals(kind)) {
            final long tick = this.process.host().tick();
            if (tick != this.typedTick) {
                this.typedTick = tick;
                this.typedThisTick.clear();
            }
            if (!this.typedThisTick.add(widget)) {
                return true;
            }
        }
        final Values.DelegateValue handler = handlerOf(found, heard.handler());
        if (heard.action() == null) {
            this.post(handler, List.of());
            return true;
        }
        final String name = String.valueOf(heard.action().get(0));
        final Object value = heard.action().get(1);
        if (!this.offer(handler, EVENT_BYTES + Heap.sizeOfText(name) + ComponentValues.encodePlain(value).length(),
                () -> List.of(this.actionOf(name, value)))) {
            this.callbacks.drop();
        }
        return true;
    }

    /**
     * Hands in what the world now holds, and queues a call for every watch that was waiting for it.
     *
     * <p>A watch whose token the program has thrown away is dropped rather than fired: stopping is the program's to
     * decide, and it decided. A call that finds no room among the calls waiting is dropped and counted; the watch
     * already holds the new number, so the next one to fire reads it.
     */
    void deliver(final Map<String, Long> totals) {
        this.watches.deliver(totals, this.heap::isFreed, this::fired);
    }

    /** The program's method of that name bound to {@code self}, as a handler, or null when its type has none. */
    Values.DelegateValue handlerFor(final Values.Obj self, final String name) {
        final TypeImage type = this.program.type(self.type());
        for (final MethodImage method : type.methods().values()) {
            if (method.name().equals(name)) {
                return new Values.DelegateValue(self.type(), List.of(new Values.Bound(self,
                        method.owner(), method.name(), method.parameters(), method.returns())));
            }
        }
        return null;
    }

    /* What a call read back out of a save holds on the heap: what it was handed sits in its frame's first slots. */
    long weigh(final Frame call) {
        final int handed = Math.min(call.method.parameters().size(), call.slots.length);
        return this.weigh(Arrays.asList(call.slots).subList(0, handed));
    }

    private void fired(final ProgramWatches.Watch watch, final long before, final long now, final boolean first) {
        final String item = watch.item();
        final boolean file = item.startsWith(Process.WATCHED_FILE);
        final String path = file ? item.substring(Process.WATCHED_FILE.length()) : "";
        // A file's event holds its path as a text of its own, which the room asked for has to count too.
        final long bytes = file ? EVENT_BYTES + Heap.sizeOfText(path) : EVENT_BYTES;
        if (!this.offer(watch.handler(), bytes, () -> List.of(file ? this.fileEvent(path, before, now, first)
                : this.stockEvent(item, before, now, first)))) {
            this.callbacks.drop();
        } else {
            this.process.reached(ProgramMilestone.WATCH_FIRED);
        }
    }

    private Values.Obj stockEvent(final String item, final long before, final long now, final boolean first) {
        final Values.Obj made = new Values.Obj("StockEvent");
        made.set("Item", item);
        made.set("Total", now);
        made.set("Previous", first ? now : before);
        this.heap.allocate(made, EVENT_BYTES, 0);
        return made;
    }

    /*
     * A watched file changing, as its handler is handed it: the path, and the tick it changed in now and before, -1
     * for a file that is not there.
     */
    private Values.Obj fileEvent(final String path, final long before, final long now, final boolean first) {
        final Values.Obj made = new Values.Obj("FileEvent");
        made.set("Path", this.heap.text(path, 0));
        made.set("Changed", now);
        made.set("Previous", first ? now : before);
        this.heap.allocate(made, EVENT_BYTES, 0);
        return made;
    }

    /** What a Gateway message is as a value the program holds. */
    private Values.Obj gatewayMessageOf(final int from, final String text, final long tick) {
        final Values.Obj made = new Values.Obj("GatewayMessage");
        made.set("From", (long) from);
        made.set("Text", this.heap.text(text == null ? "" : text, 0));
        made.set("Tick", tick);
        this.heap.allocate(made, EVENT_BYTES, 0);
        return made;
    }

    /** What a player did to a generic component, as the value its handler is handed: a name and what came with it. */
    private Values.Obj actionOf(final String name, final Object value) {
        final Values.Obj made = new Values.Obj(UiWidgets.COMPONENT_ACTION);
        made.set("Name", this.heap.text(name, 0));
        made.set("Value", this.heap.adopt(ComponentValues.toSigma(value), 0));
        this.heap.allocate(made, Heap.HEADER + 2L * Heap.REFERENCE, 0);
        return made;
    }

    private Values.Obj inputOf(final InputSent sent) {
        final Values.Obj made = new Values.Obj("InputEvent");
        made.set("Kind", this.heap.text(sent.kind(), 0));
        made.set("Key", sent.key());
        made.set("Char", this.heap.text(sent.character(), 0));
        made.set("X", sent.x());
        made.set("Y", sent.y());
        made.set("Button", sent.button());
        this.heap.allocate(made, INPUT_BYTES, 0);
        return made;
    }

    private Values.Obj operationOf(final SettledOperation operation) {
        final Values.Obj made = new Values.Obj("OperationInfo");
        made.set("Id", this.heap.text(operation.id(), 0));
        made.set("Type", this.heap.text(operation.type(), 0));
        made.set("Item", this.heap.text(operation.item(), 0));
        made.set("Moved", operation.moved());
        made.set("Requested", operation.requested());
        made.set("Status", this.heap.text(operation.status(), 0));
        made.set("Priority", this.heap.text(operation.priority(), 0));
        made.set("Cause", this.heap.text(operation.cause(), 0));
        made.set("Waited", operation.waited());
        made.set("Ran", operation.ran());
        made.set("Settled", operation.settled());
        made.set("By", this.heap.text(operation.by(), 0));
        this.heap.allocate(made, OPERATION_BYTES, 0);
        return made;
    }

    private Values.Obj networkEventOf(final String level, final String machine, final String text, final long tick) {
        final Values.Obj made = new Values.Obj("NetworkEvent");
        made.set("Level", this.heap.text(level, 0));
        made.set("Machine", this.heap.text(machine, 0));
        made.set("Text", this.heap.text(text, 0));
        made.set("Tick", tick);
        this.heap.allocate(made, NETWORK_EVENT_BYTES, 0);
        return made;
    }

    /*
     * A message on a channel as the program holds it: the value is made anew from the run of letters it travelled as,
     * so the receiver holds its own copy, as a generic component's data is copied.
     */
    private Values.Obj channelMessageOf(final String channel, final String from, final String value,
                                       final long tick) {
        final Values.Obj made = new Values.Obj("ChannelMessage");
        made.set("Channel", this.heap.text(channel, 0));
        made.set("From", this.heap.text(from, 0));
        made.set("Value", this.heap.adopt(ComponentValues.toSigma(ComponentValues.decode(value)), 0));
        made.set("Tick", tick);
        this.heap.allocate(made, CHANNEL_MESSAGE_BYTES, 0);
        return made;
    }

    private Values.Obj messageOf(final int from, final String text, final long tick) {
        final Values.Obj made = new Values.Obj("ProcessMessage");
        made.set("From", from);
        made.set("Text", this.heap.text(text == null ? "" : text, 0));
        made.set("Tick", tick);
        this.heap.allocate(made, EVENT_BYTES, 0);
        return made;
    }

    /**
     * Queues a handler's calls when there is room for them and for what their arguments hold, each call
     * counted with all of them, and only then builds the arguments, so a call turned away leaves nothing
     * behind on the heap. False when there was no room; a handler with nothing to call always fits.
     *
     * <p>Room means room on the heap as well as in the queue: the arguments are built outside any instruction, so a
     * program too full to hold them would otherwise stop the tick of the machine running it rather than itself. Such a
     * call is turned away like one with no place in the queue.
     */
    boolean offer(final Values.DelegateValue handler, final long bytes, final Supplier<List<Object>> arguments) {
        final List<Frame> queued = this.callsOf(handler);
        if (queued.isEmpty()) {
            return true;
        }
        if (!this.callbacks.fits(queued.size(), bytes * queued.size()) || this.heap.free() < bytes) {
            return false;
        }
        final List<Object> handed;
        try {
            // Whole or not at all: what a request turned away had already put on the heap nothing would ever free.
            handed = this.heap.whole(arguments);
        } catch (final Halt noRoom) {
            return false;
        }
        for (final Frame call : queued) {
            CallDispatch.fill(call, handed);
            this.callbacks.add(call, bytes);
        }
        return true;
    }

    /** Puts a handler's calls ahead of everything waiting, in their own order; nothing turns these away. */
    private void ahead(final Values.DelegateValue handler) {
        final List<Frame> queued = this.callsOf(handler);
        for (int i = queued.size() - 1; i >= 0; i--) {
            this.callbacks.addFirst(queued.get(i), 0);
        }
    }

    /* One call for each method joined to the handler, in order, passing over any that cannot be found. */
    private List<Frame> callsOf(final Values.DelegateValue handler) {
        if (handler == null) {
            return List.of();
        }
        final List<Frame> made = new ArrayList<>(handler.chain().size());
        for (final Values.Bound bound : handler.chain()) {
            final MethodImage method =
                    this.program.method(bound.owner(), bound.method(), bound.parameters());
            if (method != null && method.hasCode()) {
                made.add(new Frame(method, bound.target()));
            }
        }
        return made;
    }

    /* What the arguments handed to a call hold on the heap: each one, and whatever its fields hold. */
    private long weigh(final List<Object> arguments) {
        long bytes = 0;
        for (final Object argument : arguments) {
            bytes += this.heap.bytesOf(argument);
            if (argument instanceof Values.Obj object) {
                for (final Object field : object.all().values()) {
                    bytes += this.heap.bytesOf(field);
                }
            }
        }
        return bytes;
    }

    /* The window has another room inside it: what the program reads of it changes first, and then it is told. */
    private boolean resized(final Values.Obj window, final List<Object> values) {
        if (values.size() != 2) {
            return false;
        }
        final int wide = Math.clamp(Numbers.toInt(values.get(0)), 0, MOST_ROOM);
        final int tall = Math.clamp(Numbers.toInt(values.get(1)), 0, MOST_ROOM);
        final boolean same = Integer.valueOf(wide).equals(window.get(UiWidgets.ROOM_WIDTH))
                && Integer.valueOf(tall).equals(window.get(UiWidgets.ROOM_HEIGHT));
        if (!same) {
            window.set(UiWidgets.ROOM_WIDTH, wide);
            window.set(UiWidgets.ROOM_HEIGHT, tall);
            this.post(handlerOf(window, "OnResize"), List.of());
        }
        return !same;
    }

    /*
     * A key at a window: one pressed is what its handler is given, and one going down or up is what the program is told
     * when it asks which are held. A key let go with no number is all of them, which a window that lost the keyboard
     * says, since it hears of nothing let go from then on.
     */
    private boolean keyed(final Values.Obj open, final long window, final String kind, final int key) {
        if (key < 0 || key > Character.MAX_VALUE) {
            return false;
        }
        final Set<Integer> held = this.heldKeys.computeIfAbsent(window, number -> new HashSet<>());
        switch (kind) {
            case "keydown" -> {
                return held.size() < MOST_HELD && held.add(key);
            }
            case "keyup" -> {
                if (key != 0) {
                    return held.remove(key);
                }
                held.clear();
                return true;
            }
            default -> {
                final Values.DelegateValue handler = handlerOf(open, UiWidgets.ON_KEY);
                return key != 0 && handler != null && this.post(handler, List.of(key));
            }
        }
    }

    /**
     * Whether that key is held down at a window now, by a letter's code, in either case, or by its number in
     * {@code Keys}. A window whose program asks has its screen say what goes down and up from the first time on.
     */
    boolean isDown(final Values.Obj window, final int key) {
        if (!Boolean.TRUE.equals(window.get(UiWidgets.READS_KEYS))) {
            window.set(UiWidgets.READS_KEYS, Boolean.TRUE);
            UiWidgets.touch(window);
        }
        final Set<Integer> held = this.heldKeys.get(Numbers.toLong(window.get(UiWidgets.ID)));
        return held != null && held.contains(key <= Character.MAX_VALUE ? Character.toLowerCase(key) : key);
    }

    private static Values.DelegateValue handlerOf(final Values.Obj widget, final String name) {
        return widget.get(name) instanceof Values.DelegateValue handler ? handler : null;
    }
}
