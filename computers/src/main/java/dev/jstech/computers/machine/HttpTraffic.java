/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Carries HTTP between programs (computers/docs/design/internet.md): a request to the program serving the port it is
 * for, and the answer back to the program that called, each taking the ticks its route takes, as the ports' traffic
 * does. A server answers in its own time; one that ends with requests unanswered resets them under their callers, and
 * a request nobody answers is forgotten once its caller has stopped waiting for it.
 */
@TextHolder
public final class HttpTraffic {

    private static final TimedQueue<Packet> POSTS = new TimedQueue<>();
    private static final Map<Long, Exchange> EXCHANGES = new HashMap<>();
    /* Each program's exchanges, as the caller or as the server, so a program that ends looks at its own alone. */
    private static final Map<ProgramKey, Set<Long>> BY_PROGRAM = new HashMap<>();
    private static final TextKey REFUSED = TextKey.of("jsc.http.refused",
            "Failed to connect to %s port %s: Connection refused");
    private static final TextKey EMPTY = TextKey.of("jsc.http.empty", "Empty reply from server");
    private static final TextKey WRONG_VERSION = TextKey.of("jsc.http.wrong_version",
            "SSL routines::wrong version number: %s port %s serves plain HTTP, not HTTPS");
    private static final TextKey RESET = TextKey.of("jsc.http.reset", "Recv failure: Connection reset by peer");
    private static final String HEAD = "HEAD";
    /* When a request is forgotten: after its caller's wait, and a second more for an answer already on its way. */
    private static final int FORGOTTEN_AFTER = Process.HTTP_TIMEOUT_TICKS + 20;
    /* When a word is due that has no server to time it by: the next tick there is. */
    private static final int NEXT_TICK = Integer.MIN_VALUE;
    private static long nextId = 1L;

    private HttpTraffic() {
    }

    /** A request on its way, and the answer once it is given: who called, who serves, and how far apart they are. */
    private static final class Exchange {

        private final MachinePrograms client;
        private final int clientProgram;
        private final int ticks;
        private final String method;
        private final String serverAddress;
        private final int port;
        @Nullable
        private MachinePrograms server;
        private int serverProgram;
        private boolean answered;

        Exchange(final MachinePrograms client, final int clientProgram, final int ticks, final String method,
                 final String serverAddress, final int port) {
            this.client = client;
            this.clientProgram = clientProgram;
            this.ticks = ticks;
            this.method = method;
            this.serverAddress = serverAddress;
            this.port = port;
        }

        boolean calledBy(final MachinePrograms programs, final int program) {
            return client == programs && clientProgram == program;
        }

        boolean servedBy(final MachinePrograms programs, final int program) {
            return server == programs && serverProgram == program;
        }

        /* The body an answer carries: none for a HEAD, which is answered with the headers a GET would have. */
        String bodyOf(final String body) {
            return HEAD.equals(method) ? "" : body;
        }
    }

    /* One program of one machine: two machines number their programs alike. */
    private record ProgramKey(MachinePrograms programs, int program) {
    }

    private enum Kind {
        REQUEST,
        REPLY,
        FORGET
    }

    /* Something on its way: a request to a machine's programs, an answer to the program that called, or its end. */
    private record Packet(Kind kind, long id, @Nullable MachinePrograms to, int port, String method, String target,
                          List<String> headers, String body, String remote, boolean secure, int status,
                          String error) {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> arrive(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            POSTS.clear();
            EXCHANGES.clear();
            BY_PROGRAM.clear();
        });
    }

    /**
     * Sends a request from the program numbered {@code program} of {@code from} to {@code port} of {@code to}'s
     * programs, taking {@code ticks} to get there; or, with a {@code refusal}, answers at once that it could not go.
     *
     * @param remote the address the server sees the caller by
     * @param server the address the caller asked for, which its errors name
     * @return the number the answer comes back under
     */
    public static long request(final MinecraftServer minecraft, final MachinePrograms from, final int program,
                               @Nullable final MachinePrograms to, final int port, final int ticks,
                               final String method, final String target, final List<String> headers,
                               final String body, final String remote, final String server, final boolean secure,
                               final String refusal) {
        final long id = nextId++;
        final int now = minecraft.getTickCount();
        final int far = Math.max(1, ticks);
        final Exchange exchange = new Exchange(from, program, far, method, server, port);
        EXCHANGES.put(id, exchange);
        index(from, program, id);
        if (!refusal.isEmpty() || to == null) {
            exchange.answered = true;
            POSTS.add(error(id, refusal.isEmpty() ? REFUSED.with(server, port).english() : refusal), now + 1);
            return id;
        }
        POSTS.add(new Packet(Kind.REQUEST, id, to, port, method, target, headers, body, remote, secure, 0, ""),
                now + far);
        return id;
    }

    /**
     * Sends the answer the program numbered {@code program} of {@code from} gives to the request {@code id}; false when
     * there is no such request waiting on it, or it was answered already.
     */
    public static boolean respond(final MinecraftServer minecraft, final long id, final MachinePrograms from,
                                  final int program, final int status, final List<String> headers,
                                  final String body) {
        final Exchange exchange = EXCHANGES.get(id);
        if (exchange == null || exchange.answered || !exchange.servedBy(from, program)) {
            return false;
        }
        exchange.answered = true;
        POSTS.add(reply(id, status, headers, exchange.bodyOf(body)), minecraft.getTickCount() + exchange.ticks);
        return true;
    }

    /** Program {@code program} of {@code programs} ended: what it served is reset, what it called dropped. */
    static void ended(final MachinePrograms programs, final int program) {
        final Set<Long> held = BY_PROGRAM.remove(new ProgramKey(programs, program));
        if (held == null) {
            return;
        }
        for (final long id : held) {
            final Exchange exchange = EXCHANGES.get(id);
            if (exchange == null) {
                continue;
            }
            if (exchange.calledBy(programs, program)) {
                forget(id, exchange);
            } else if (exchange.servedBy(programs, program) && !exchange.answered) {
                exchange.answered = true;
                POSTS.add(error(id, RESET.english()), NEXT_TICK);
            }
        }
    }

    /* Hands everything that arrives this tick to the programs it is for. */
    private static void arrive(final MinecraftServer minecraft) {
        final int now = minecraft.getTickCount();
        POSTS.drain(now, packet -> arrive(packet, now));
    }

    private static void arrive(final Packet packet, final int now) {
        final Exchange exchange = EXCHANGES.get(packet.id());
        if (exchange == null) {
            return;
        }
        switch (packet.kind()) {
            case REQUEST -> serve(packet, exchange, now);
            case REPLY -> {
                forget(packet.id(), exchange);
                exchange.client.deliverHttpReply(exchange.clientProgram, packet.id(), packet.status(), packet.body(),
                        packet.headers(), packet.error());
            }
            case FORGET -> forget(packet.id(), exchange);
        }
    }

    /* The request arrives: the program serving the port takes it, its server answers it at once, or nothing serves. */
    private static void serve(final Packet packet, final Exchange exchange, final int now) {
        final MachinePrograms there = packet.to();
        if (there == null) {
            return;
        }
        final MachinePrograms.HttpHanded handed = there.deliverHttpRequest(packet.port(), packet.id(),
                packet.method(), packet.target(), packet.headers(), packet.body(), packet.remote(), packet.secure());
        if (handed.delivery().status() == HttpDelivery.HANDED) {
            exchange.server = there;
            exchange.serverProgram = handed.program();
            index(there, handed.program(), packet.id());
            // Its handler may never answer: the exchange is let go once its caller can no longer be waiting.
            POSTS.add(forgetting(packet.id()), now + FORGOTTEN_AFTER);
            return;
        }
        exchange.answered = true;
        POSTS.add(answerOf(packet.id(), exchange, handed), now + exchange.ticks);
    }

    /* What the server answers by itself, with no program's handler: its own reply, or the error a caller reads. */
    private static Packet answerOf(final long id, final Exchange exchange, final MachinePrograms.HttpHanded handed) {
        final HttpDelivery delivery = handed.delivery();
        if (delivery.answered()) {
            return reply(id, delivery.status(), delivery.headers(), exchange.bodyOf(delivery.body()));
        }
        if (delivery.status() == HttpDelivery.WRONG_VERSION) {
            return error(id, WRONG_VERSION.with(exchange.serverAddress, exchange.port).english());
        }
        // A port held by a program that takes connections but serves no HTTP answers nothing a caller can read.
        return error(id, handed.program() != 0 ? EMPTY.english()
                : REFUSED.with(exchange.serverAddress, exchange.port).english());
    }

    /* Drops the exchange {@code id}, and its place under its caller and its server. */
    private static void forget(final long id, final Exchange exchange) {
        EXCHANGES.remove(id);
        unindex(exchange.client, exchange.clientProgram, id);
        if (exchange.server != null) {
            unindex(exchange.server, exchange.serverProgram, id);
        }
    }

    private static void index(final MachinePrograms programs, final int program, final long id) {
        BY_PROGRAM.computeIfAbsent(new ProgramKey(programs, program), key -> new LinkedHashSet<>()).add(id);
    }

    private static void unindex(final MachinePrograms programs, final int program, final long id) {
        final ProgramKey key = new ProgramKey(programs, program);
        final Set<Long> held = BY_PROGRAM.get(key);
        if (held != null && held.remove(id) && held.isEmpty()) {
            BY_PROGRAM.remove(key);
        }
    }

    private static Packet reply(final long id, final int status, final List<String> headers, final String body) {
        return new Packet(Kind.REPLY, id, null, 0, "", "", headers, body, "", false, status, "");
    }

    private static Packet error(final long id, final String error) {
        return new Packet(Kind.REPLY, id, null, 0, "", "", List.of(), "", "", false, 0, error);
    }

    private static Packet forgetting(final long id) {
        return new Packet(Kind.FORGET, id, null, 0, "", "", List.of(), "", "", false, 0, "");
    }
}
