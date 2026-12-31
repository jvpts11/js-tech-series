/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.HttpRefusal;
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
    private static final TextKey TIMED_OUT = TextKey.of("jsc.http.timed_out",
            "Failed to connect to %s port %s: Connection timed out");
    private static final String HEAD = "HEAD";
    /* When a request is forgotten: after its caller's wait, and a second more for an answer already on its way. */
    private static final int FORGOTTEN_AFTER = Process.HTTP_TIMEOUT_TICKS + 20;
    /* When a word is due that has no server to time it by: the next tick there is. */
    private static final int NEXT_TICK = Integer.MIN_VALUE;
    /* How often the exchanges are looked over for a machine that left the world with requests unanswered. */
    private static final int LOOKED_OVER_EVERY = 20;
    private static long nextId = 1L;

    private HttpTraffic() {
    }

    /** A request on its way, and the answer once it is given: who called, who serves, and how far apart they are. */
    private static final class Exchange {

        /* No programs for a caller that has none, a portable's browser. */
        @Nullable
        private final MachinePrograms client;
        private final int clientProgram;
        @Nullable
        private final HttpAnswer.IReceiver receiver;
        private final int ticks;
        private final String method;
        private final String serverAddress;
        private final int port;
        @Nullable
        private MachinePrograms server;
        private int serverProgram;
        private boolean answered;
        /* What was asked for, by whom, and the tick its server took it, which a site's journal reads off its answer. */
        private String target = "";
        private String remote = "";
        private int servedAt;
        /* Who hears how its server met it, or null when nobody asked to. */
        @Nullable
        private IMet heard;

        Exchange(@Nullable final MachinePrograms client, final int clientProgram,
                 @Nullable final HttpAnswer.IReceiver receiver,
                 final int ticks, final String method, final String serverAddress, final int port) {
            this.client = client;
            this.clientProgram = clientProgram;
            this.receiver = receiver;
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

        /* Says its server answered it, or, when {@code full}, turned it away for want of room. */
        void met(final boolean full) {
            if (heard != null) {
                heard.met(full);
            }
        }
    }

    /** Hears how a request was met where it arrived: answered, or turned away by a site with no room for it. */
    @FunctionalInterface
    interface IMet {

        void met(boolean full);
    }

    /* One program of one machine: two machines number their programs alike. */
    private record ProgramKey(MachinePrograms programs, int program) {
    }

    private enum Kind {
        REQUEST,
        REPLY,
        FORGET
    }

    /*
     * Something on its way: a request to a machine's programs, an answer to the program that called, or its end. A
     * request says whether it comes from the server's own network, which a site's status page answers alone.
     */
    private record Packet(Kind kind, long id, @Nullable MachinePrograms to, int port, String method, String target,
                          List<String> headers, String body, String remote, boolean secure, int status,
                          String error, HttpRefusal refusal, boolean own) {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> arrive(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            POSTS.clear();
            EXCHANGES.clear();
            BY_PROGRAM.clear();
            BlazarSites.clear();
            WebSearch.clear();
        });
    }

    /**
     * Sends a request from the program numbered {@code program} of {@code from} to {@code port} of {@code to}'s
     * programs, taking {@code ticks} to get there; or, with a {@code refusal}, answers at once that it could not go.
     * A request made for a window has a {@code receiver} in place of a program, told what comes back; it is never
     * left without an answer, a wait that runs out being one. A caller with no programs, a portable's browser, has
     * no {@code from} and always a receiver.
     *
     * @param remote the address the server sees the caller by
     * @param server the address the caller asked for, which its errors name
     * @param own    whether the caller is on the server's own network
     * @return the number the answer comes back under
     */
    public static long request(final MinecraftServer minecraft, @Nullable final MachinePrograms from,
                               final int program,
                               @Nullable final HttpAnswer.IReceiver receiver, @Nullable final MachinePrograms to,
                               final int port, final int ticks, final String method, final String target,
                               final List<String> headers, final String body, final String remote,
                               final String server, final boolean secure, final boolean own, final String refusal,
                               final HttpRefusal refusalKind) {
        final long id = nextId++;
        final int now = minecraft.getTickCount();
        final int far = Math.max(1, ticks);
        final Exchange exchange = new Exchange(from, program, receiver, far, method, server, port);
        EXCHANGES.put(id, exchange);
        if (from != null) {
            index(from, program, id);
        }
        if (!refusal.isEmpty() || to == null) {
            exchange.answered = true;
            POSTS.add(refusal.isEmpty() ? error(id, REFUSED.with(server, port).english(), HttpRefusal.REFUSED)
                    : error(id, refusal, refusalKind), now + 1);
            return id;
        }
        POSTS.add(new Packet(Kind.REQUEST, id, to, port, method, target, headers, body, remote, secure, 0, "",
                HttpRefusal.NONE, own), now + far);
        if (receiver != null) {
            // a far machine that goes away with the request still owes the window an answer
            POSTS.add(forgetting(id), now + far + FORGOTTEN_AFTER);
        }
        return id;
    }

    /**
     * A request a service of the server answers by itself (a {@link BuiltInSites} site): its answer comes back after
     * the way there and the way back, as one a program gives.
     *
     * @return the number the answer comes back under
     */
    public static long answered(final MinecraftServer minecraft, @Nullable final MachinePrograms from,
                                final int program, @Nullable final HttpAnswer.IReceiver receiver, final int ticks,
                                final String method, final String server, final int port, final int status,
                                final List<String> headers, final String body) {
        final long id = nextId++;
        final Exchange exchange = new Exchange(from, program, receiver, Math.max(1, ticks), method, server, port);
        exchange.answered = true;
        EXCHANGES.put(id, exchange);
        if (from != null) {
            index(from, program, id);
        }
        POSTS.add(reply(id, status, headers, exchange.bodyOf(body)), minecraft.getTickCount() + 2 * exchange.ticks);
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
        final int now = minecraft.getTickCount();
        final HttpDelivery full = BlazarSites.answered(minecraft, from, program, exchange.port, exchange.method,
                exchange.target, status, headers, now - exchange.servedAt, exchange.remote);
        POSTS.add(full == null ? reply(id, status, headers, exchange.bodyOf(body))
                : reply(id, full.status(), full.headers(), exchange.bodyOf(full.body())), now + exchange.ticks);
        exchange.met(full != null);
        return true;
    }

    /** Has {@code heard} told how the request {@code id} is met by the server it is on its way to. */
    static void whenMet(final long id, final IMet heard) {
        final Exchange exchange = EXCHANGES.get(id);
        if (exchange != null) {
            exchange.heard = heard;
        }
    }

    /** Program {@code program} of {@code programs} ended: what it served is reset, what it called dropped. */
    static void ended(final MachinePrograms programs, final int program) {
        BlazarSites.ended(programs, program);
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
                POSTS.add(error(id, RESET.english(), HttpRefusal.RESET), NEXT_TICK);
            }
        }
    }

    /* Hands everything that arrives this tick to the programs it is for. */
    private static void arrive(final MinecraftServer minecraft) {
        final int now = minecraft.getTickCount();
        if (now % LOOKED_OVER_EVERY == 0) {
            resetLost(now);
            BlazarSites.dropGone();
        }
        POSTS.drain(now, packet -> arrive(minecraft, packet, now));
    }

    /*
     * Resets the requests a machine was serving when it left the world with its programs running, as its piece of world
     * being put away takes it: the programs that come back later know nothing of them.
     */
    private static void resetLost(final int now) {
        for (final Map.Entry<Long, Exchange> one : EXCHANGES.entrySet()) {
            final Exchange exchange = one.getValue();
            if (!exchange.answered && exchange.server != null && exchange.server.gone()) {
                exchange.answered = true;
                POSTS.add(error(one.getKey(), RESET.english(), HttpRefusal.RESET), now + exchange.ticks);
            }
        }
    }

    private static void arrive(final MinecraftServer minecraft, final Packet packet, final int now) {
        final Exchange exchange = EXCHANGES.get(packet.id());
        if (exchange == null) {
            return;
        }
        switch (packet.kind()) {
            case REQUEST -> serve(minecraft, packet, exchange, now);
            case REPLY -> {
                forget(packet.id(), exchange);
                deliver(exchange, packet);
            }
            case FORGET -> {
                forget(packet.id(), exchange);
                if (exchange.receiver != null && !exchange.answered) {
                    exchange.receiver.take(HttpAnswer.refused(HttpRefusal.TIMED_OUT,
                            TIMED_OUT.with(exchange.serverAddress, exchange.port).english()));
                }
            }
        }
    }

    /* The answer to whoever asked: the window's receiver, or the program that called. */
    private static void deliver(final Exchange exchange, final Packet packet) {
        if (exchange.receiver != null) {
            exchange.receiver.take(new HttpAnswer(packet.status(), packet.headers(), packet.body(), packet.refusal(),
                    packet.error()));
            return;
        }
        if (exchange.client != null) {
            exchange.client.deliverHttpReply(exchange.clientProgram, packet.id(), packet.status(), packet.body(),
                    packet.headers(), packet.error());
        }
    }

    /*
     * The request arrives: a Blazar site answers it by itself (its status page, or a 503 when its sessions are full),
     * the program serving the port takes it, its server answers it at once, or nothing serves.
     */
    private static void serve(final MinecraftServer minecraft, final Packet packet, final Exchange exchange,
                              final int now) {
        final MachinePrograms there = packet.to();
        if (there == null) {
            return;
        }
        if (there.gone()) {
            exchange.answered = true;
            POSTS.add(error(packet.id(), REFUSED.with(exchange.serverAddress, exchange.port).english(),
                    HttpRefusal.REFUSED), now + exchange.ticks);
            return;
        }
        final HttpDelivery site = BlazarSites.before(minecraft, there, packet.port(), packet.target(),
                packet.headers(), packet.remote(), packet.own());
        if (site != null) {
            exchange.answered = true;
            POSTS.add(reply(packet.id(), site.status(), site.headers(), exchange.bodyOf(site.body())),
                    now + exchange.ticks);
            exchange.met(site.status() == BlazarSites.UNAVAILABLE);
            return;
        }
        final MachinePrograms.HttpHanded handed = there.deliverHttpRequest(packet.port(), packet.id(),
                packet.method(), packet.target(), packet.headers(), packet.body(), packet.remote(), packet.secure());
        if (handed.delivery().status() == HttpDelivery.HANDED) {
            exchange.server = there;
            exchange.serverProgram = handed.program();
            exchange.target = packet.target();
            exchange.remote = packet.remote();
            exchange.servedAt = now;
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
            return error(id, WRONG_VERSION.with(exchange.serverAddress, exchange.port).english(),
                    HttpRefusal.WRONG_VERSION);
        }
        // A port held by a program that takes connections but serves no HTTP answers nothing a caller can read.
        return handed.program() != 0 ? error(id, EMPTY.english(), HttpRefusal.EMPTY)
                : error(id, REFUSED.with(exchange.serverAddress, exchange.port).english(), HttpRefusal.REFUSED);
    }

    /* Drops the exchange {@code id}, and its place under its caller and its server. */
    private static void forget(final long id, final Exchange exchange) {
        EXCHANGES.remove(id);
        if (exchange.client != null) {
            unindex(exchange.client, exchange.clientProgram, id);
        }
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
        return new Packet(Kind.REPLY, id, null, 0, "", "", headers, body, "", false, status, "", HttpRefusal.NONE,
                false);
    }

    private static Packet error(final long id, final String error, final HttpRefusal refusal) {
        return new Packet(Kind.REPLY, id, null, 0, "", "", List.of(), "", "", false, 0, error, refusal, false);
    }

    private static Packet forgetting(final long id) {
        return new Packet(Kind.FORGET, id, null, 0, "", "", List.of(), "", "", false, 0, "", HttpRefusal.NONE,
                false);
    }
}
