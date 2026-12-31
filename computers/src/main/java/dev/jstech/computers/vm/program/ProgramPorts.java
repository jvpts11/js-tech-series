/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The ports a process has open (computers/docs/design/internet.md): the ports it takes connections on, the ports it
 * takes single messages on, and the connections it holds, each with who it tells of what arrives on it.
 *
 * <p>The ports it listens on come back with it from a save, as the channels it hears do. A connection does not: a
 * machine brought back has none open, as a real one that restarts has none, and a program still holding one finds it
 * closed.
 */
final class ProgramPorts {

    /** Who to tell of a connection made to each port the program listens on, by the port. */
    private final Map<Integer, Values.DelegateValue> listening = new LinkedHashMap<>();
    /** Who to tell of a single message sent to each port the program is bound to, by the port. */
    private final Map<Integer, Values.DelegateValue> bound = new LinkedHashMap<>();
    /** Who to tell when each connection the program asked for opens, or is refused, by its id. */
    private final Map<Long, Values.DelegateValue> opening = new LinkedHashMap<>();
    /** The connections the program holds, by their id. */
    private final Map<Long, Held> connections = new LinkedHashMap<>();

    /**
     * A connection the program holds: the object it was handed, and who it tells of what arrives on it and of its end.
     */
    static final class Held {

        private final Values.Obj connection;
        private Values.DelegateValue onReceive;
        private Values.DelegateValue onClose;

        Held(final Values.Obj connection) {
            this.connection = connection;
        }

        /** The object the program was handed for it. */
        Values.Obj connection() {
            return this.connection;
        }

        /** Who hears what arrives, or null for nobody. */
        Values.DelegateValue onReceive() {
            return this.onReceive;
        }

        /** Who hears the connection end, or null for nobody. */
        Values.DelegateValue onClose() {
            return this.onClose;
        }
    }

    /** Who to tell of a connection made to {@code port}; null stops listening on it. */
    void listen(final int port, final Values.DelegateValue handler) {
        if (handler == null) {
            this.listening.remove(port);
        } else {
            this.listening.put(port, handler);
        }
    }

    /** Who to tell of a single message sent to {@code port}; null stops taking them. */
    void bind(final int port, final Values.DelegateValue handler) {
        if (handler == null) {
            this.bound.remove(port);
        } else {
            this.bound.put(port, handler);
        }
    }

    /** Who listens for connections on {@code port}, or null for nobody. */
    Values.DelegateValue listener(final int port) {
        return this.listening.get(port);
    }

    /** Who takes single messages on {@code port}, or null for nobody. */
    Values.DelegateValue binder(final int port) {
        return this.bound.get(port);
    }

    /** Whether the program has {@code port} open, for connections or for single messages. */
    boolean holds(final int port, final boolean datagrams) {
        return datagrams ? this.bound.containsKey(port) : this.listening.containsKey(port);
    }

    /** The port the program's single messages go out from: the first it is bound to, or 0 for none. */
    int firstBound() {
        return this.bound.isEmpty() ? 0 : this.bound.keySet().iterator().next();
    }

    /** Remembers who to tell when the connection {@code id} the program asked for opens or is refused. */
    void opening(final long id, final Values.DelegateValue handler) {
        if (handler != null) {
            this.opening.put(id, handler);
        }
    }

    /** Takes away and gives who waits on the connection {@code id} opening, or null for nobody. */
    Values.DelegateValue takeOpening(final long id) {
        return this.opening.remove(id);
    }

    /** Begins to hold the connection {@code id}, handed to the program as {@code connection}. */
    void hold(final long id, final Values.Obj connection) {
        this.connections.put(id, new Held(connection));
    }

    /** The connection {@code id} the program holds, or null when it holds none by that id. */
    Held held(final long id) {
        return this.connections.get(id);
    }

    /** Lets go of the connection {@code id}, giving what was held of it, or null when nothing was. */
    Held release(final long id) {
        return this.connections.remove(id);
    }

    /** Who to tell of what arrives on the connection {@code id}; false when the program holds none by that id. */
    boolean onReceive(final long id, final Values.DelegateValue handler) {
        final Held held = held(id);
        if (held != null) {
            held.onReceive = handler;
        }
        return held != null;
    }

    /** Who to tell when the connection {@code id} ends; false when the program holds none by that id. */
    boolean onClose(final long id, final Values.DelegateValue handler) {
        final Held held = held(id);
        if (held != null) {
            held.onClose = handler;
        }
        return held != null;
    }

    /** The ids of every connection the program holds or is opening, for its machine to end with it. */
    List<Long> connectionIds() {
        final List<Long> out = new ArrayList<>(this.connections.keySet());
        out.addAll(this.opening.keySet());
        return out;
    }

    /**
     * Everything of the program's kept here: who hears each port, each connection it holds or asked for, and the
     * connections themselves; null among it for a connection nobody hears.
     */
    List<Object> kept() {
        final List<Object> out = new ArrayList<>(this.listening.values());
        out.addAll(this.bound.values());
        out.addAll(this.opening.values());
        for (final Held held : this.connections.values()) {
            out.add(held.connection);
            out.add(held.onReceive);
            out.add(held.onClose);
        }
        return out;
    }

    /** Whether the program waits on anything of its ports: one it listens on or is bound to, or a connection. */
    boolean any() {
        return !this.listening.isEmpty() || !this.bound.isEmpty() || !this.opening.isEmpty()
                || !this.connections.isEmpty();
    }

    /** The ports it listens on, as the save writes them down. */
    Map<Integer, Values.DelegateValue> listening() {
        return Map.copyOf(this.listening);
    }

    /** The ports it is bound to, as the save writes them down. */
    Map<Integer, Values.DelegateValue> bound() {
        return Map.copyOf(this.bound);
    }

    /** Puts back the ports it listened on and was bound to when it was saved; it holds no connection. */
    void restore(final Map<Integer, Values.DelegateValue> listened, final Map<Integer, Values.DelegateValue> bind) {
        this.listening.clear();
        this.listening.putAll(listened);
        this.bound.clear();
        this.bound.putAll(bind);
        this.opening.clear();
        this.connections.clear();
    }
}
