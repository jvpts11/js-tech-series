/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.PortNat;
import dev.jstech.computers.vm.program.PortNumbers;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * What travels between programs' ports, and the connections open between them (computers/docs/design/internet.md).
 * A connection is asked for, taken or refused at the far end, then carries values both ways until one end closes it or
 * its program ends; a single message is sent and arrives, or is lost. Each takes the ticks of its way, as a value sent
 * on a channel does, and arrives in a later tick of the server than the one it was sent in.
 *
 * <p>An end is a machine's programs and the number of one of them, never the number alone: two machines number their
 * programs alike. Nothing here is saved: a server that stops drops every connection, as a machine that restarts does.
 */
@TextHolder
public final class PortTraffic {

    /** What travels on its way, each until the server's tick it arrives in. */
    private static final TimedQueue<Packet> POSTS = new TimedQueue<>();
    /**
     * The connections asked for or open, by their id, in the order they were asked for: ids only grow, and taking a
     * connection puts it back under its own id, where it stood.
     */
    private static final Map<Long, Link> LINKS = new LinkedHashMap<>();
    private static final TextKey REFUSED = TextKey.of("jsc.ports.refused", "connection refused by %s on port %s");
    private static final TextKey NOTHING_RUNS = TextKey.of("jsc.ports.nothing_runs",
            "%s runs no programs to answer on port %s");
    private static final TextKey CLOSED_BY = TextKey.of("jsc.ports.closed_by",
            "connection closed by %s on port %s before it opened");
    /* When a word is due that has no server to time it by: the next tick there is. */
    private static final int NEXT_TICK = Integer.MIN_VALUE;
    /* How often the connections are looked over for a machine that left the world without closing its own. */
    private static final int LOOKED_OVER_EVERY = 20;
    private static long nextLink = 1L;
    private static int nextPicked = PortNumbers.FIRST_PICKED;

    private PortTraffic() {
    }

    /** One end of a connection: a machine's programs, the number of one of them, and its port. */
    private record End(MachinePrograms programs, int program, int port) {

        boolean is(final MachinePrograms there, final int number) {
            return this.programs == there && this.program == number;
        }
    }

    /**
     * A connection asked for or open: who asked, who took it (numbered 0 until it is taken), the ticks a value takes
     * between them, and the address each end sees the other by.
     */
    private record Link(End client, End server, int ticks, String clientAddress, String serverAddress) {

        Link taken(final int program) {
            return new Link(client, new End(server.programs(), program, server.port()), ticks, clientAddress,
                    serverAddress);
        }

        /* The end that is not the one at {@code there}, numbered {@code number}. */
        End other(final MachinePrograms there, final int number) {
            return client.is(there, number) ? server : client;
        }

        boolean has(final MachinePrograms there, final int number) {
            return client.is(there, number) || server.is(there, number);
        }

        boolean open() {
            return server.program() != 0;
        }
    }

    private enum Kind {
        OPEN, TAKEN, REFUSED, DATA, CLOSED, DATAGRAM
    }

    /** Something on its way to a machine's programs, for the program numbered {@code program} or the one on a port. */
    private record Packet(Kind kind, long link, MachinePrograms to, int program, int port, String from, int fromPort,
                          String text) {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> arrive(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            POSTS.clear();
            LINKS.clear();
            PortNat.clear();
        });
    }

    /** A port for what goes out from a program that named none, picked from the high ports in turn. */
    public static int picked() {
        final int port = nextPicked;
        nextPicked = nextPicked >= PortNumbers.LAST ? PortNumbers.FIRST_PICKED : nextPicked + 1;
        return port;
    }

    /**
     * Asks for a connection from the program numbered {@code program} of {@code from}: to {@code port} of
     * {@code to}'s programs, the ask taking {@code ticks} to get there, or refused at once with {@code refusal} when
     * there is no way there. The program is told what came of it, either way, in a later tick.
     *
     * @param clientAddress the address the far end sees the asker by
     * @param serverAddress the address the asker sees the far end by
     * @return the id of the connection
     */
    public static long connect(final MinecraftServer server, final MachinePrograms from, final int program,
                               @Nullable final MachinePrograms to, final int port, final int ticks,
                               final String clientAddress, final String serverAddress, final String refusal) {
        final long id = nextLink++;
        final int now = server.getTickCount();
        final End client = new End(from, program, picked());
        if (to == null || !refusal.isEmpty()) {
            final String why = refusal.isEmpty() ? NOTHING_RUNS.with(serverAddress, port).english() : refusal;
            post(new Packet(Kind.REFUSED, id, from, program, port, serverAddress, client.port(), why), now + 1);
            return id;
        }
        final int far = Math.max(1, ticks);
        LINKS.put(id, new Link(client, new End(to, 0, port), far, clientAddress, serverAddress));
        post(new Packet(Kind.OPEN, id, to, 0, port, clientAddress, client.port(), ""), now + far);
        return id;
    }

    /**
     * Sends {@code value}, as it travels, on the connection {@code id} from its end at {@code from}; false when the
     * connection is not open there.
     */
    public static boolean send(final MinecraftServer server, final long id, final MachinePrograms from,
                               final int program, final String value) {
        final Link link = LINKS.get(id);
        if (link == null || !link.open() || !link.has(from, program)) {
            return false;
        }
        final End other = link.other(from, program);
        post(new Packet(Kind.DATA, id, other.programs(), other.program(), other.port(), "", 0, value),
                server.getTickCount() + link.ticks());
        return true;
    }

    /** Closes the connection {@code id} from its end at {@code from}: the other end is told when word arrives. */
    public static void close(final MinecraftServer server, final long id, final MachinePrograms from,
                             final int program) {
        final Link link = LINKS.get(id);
        if (link != null && link.has(from, program)) {
            close(from, program, id, link, server.getTickCount());
        }
    }

    /**
     * Sends a single message to {@code port} of {@code to}'s programs, arriving after {@code ticks}: from
     * {@code fromAddress}, port {@code fromPort}, as the program bound there sees it. Nobody bound there, and it is
     * lost, as a datagram is.
     */
    public static void datagram(final MinecraftServer server, final MachinePrograms to, final int port,
                                final String fromAddress, final int fromPort, final String value, final int ticks) {
        post(new Packet(Kind.DATAGRAM, 0L, to, 0, port, fromAddress, fromPort, value),
                server.getTickCount() + Math.max(1, ticks));
    }

    /**
     * A connection one of a machine's programs holds, as {@code netstat} lists it.
     *
     * @param program    the number of the program at this end
     * @param localPort  its port at this end
     * @param remote     the address it sees the other end by
     * @param remotePort the port at the other end
     * @param open       whether the other end has taken it, rather than being asked still
     */
    public record Open(int program, int localPort, String remote, int remotePort, boolean open) {
    }

    /** The connections the programs of {@code programs} hold or are asking for, in the order they were asked for. */
    public static List<Open> connectionsOf(final MachinePrograms programs) {
        final List<Open> out = new ArrayList<>();
        for (final Link link : LINKS.values()) {
            if (link.client().programs() == programs) {
                out.add(new Open(link.client().program(), link.client().port(), link.serverAddress(),
                        link.server().port(), link.open()));
            }
            if (link.open() && link.server().programs() == programs) {
                out.add(new Open(link.server().program(), link.server().port(), link.clientAddress(),
                        link.client().port(), true));
            }
        }
        return out;
    }

    /** Ends the connections the program numbered {@code program} of {@code programs} held, as it ends. */
    static void ended(final MachinePrograms programs, final int program, final List<Long> connections) {
        for (final long id : connections) {
            final Link link = LINKS.get(id);
            if (link != null && !link.other(programs, program).is(programs, program)) {
                close(programs, program, id, link, NEXT_TICK);
            } else {
                LINKS.remove(id);
            }
        }
    }

    /* Hands everything that arrives this tick to the programs it is for. */
    private static void arrive(final MinecraftServer server) {
        final int now = server.getTickCount();
        if (now % LOOKED_OVER_EVERY == 0 && !LINKS.isEmpty()) {
            dropLost(now);
        }
        POSTS.drain(now, packet -> arrive(packet, now, server.overworld().getGameTime()));
    }

    /*
     * Closes the connections with an end on a machine that left the world with its programs running, as its piece of
     * world being put away takes it: the programs come back later without them, and the other end would go on sending
     * to nobody.
     */
    private static void dropLost(final int now) {
        final List<Long> lost = new ArrayList<>();
        for (final Map.Entry<Long, Link> one : LINKS.entrySet()) {
            if (one.getValue().client().programs().gone() || one.getValue().server().programs().gone()) {
                lost.add(one.getKey());
            }
        }
        for (final long id : lost) {
            final Link link = LINKS.get(id);
            if (link.client().programs().gone()) {
                close(link.client().programs(), link.client().program(), id, link, now);
            } else if (link.open()) {
                close(link.server().programs(), link.server().program(), id, link, now);
            } else {
                // Asked for and never taken: the asker waits for a yes or a no, not for a close.
                LINKS.remove(id);
                refuse(link, id, link.server().port(), now);
            }
        }
    }

    private static void arrive(final Packet packet, final int now, final long tick) {
        switch (packet.kind()) {
            case OPEN -> open(packet, now);
            case TAKEN -> taken(packet, now);
            case REFUSED -> refused(packet);
            case DATA -> data(packet, now, tick);
            case CLOSED -> closed(packet);
            case DATAGRAM -> packet.to().deliverDatagram(packet.port(), packet.from(), packet.fromPort(),
                    packet.text(), tick);
        }
    }

    /* The ask for a connection arrives: a program listening on the port takes it, or the asker is refused. */
    private static void open(final Packet packet, final int now) {
        final Link link = LINKS.get(packet.link());
        if (link == null) {
            return;
        }
        final End client = link.client();
        final int taker = packet.to().gone() ? 0 : packet.to().acceptConnection(packet.port(), packet.link(),
                link.clientAddress(), client.port());
        if (taker == 0) {
            LINKS.remove(packet.link());
            refuse(link, packet.link(), packet.port(), now);
            return;
        }
        LINKS.put(packet.link(), link.taken(taker));
        post(new Packet(Kind.TAKEN, packet.link(), client.programs(), client.program(), packet.port(),
                link.serverAddress(), client.port(), ""), now + link.ticks());
    }

    /* Sends word to whoever asked for the connection {@code id} that nobody took it on {@code port}. */
    private static void refuse(final Link link, final long id, final int port, final int now) {
        final End client = link.client();
        post(new Packet(Kind.REFUSED, id, client.programs(), client.program(), port, link.serverAddress(),
                client.port(), REFUSED.with(link.serverAddress(), port).english()), now + link.ticks());
    }

    /* Word that the far end took the connection arrives at the asker, who holds it from then on. */
    private static void taken(final Packet packet, final int now) {
        final Link link = LINKS.get(packet.link());
        final IMachineRuntime asker = packet.to().runningProgram(packet.program());
        if (link == null) {
            // The far end went again before the word arrived: the asker learns it was closed, not that it opened.
            opened(asker, packet, CLOSED_BY.with(packet.from(), packet.port()).english());
            return;
        }
        final boolean held = asker != null && asker.deliverOpened(packet.link(), link.serverAddress(),
                link.server().port(), link.client().port(), "");
        if (!held) {
            // Nobody waits for it any more: the far end is told it is over.
            close(packet.to(), packet.program(), packet.link(), link, now);
        }
    }

    /* Word that the connection asked for was refused, or could not go, arrives at the asker. */
    private static void refused(final Packet packet) {
        opened(packet.to().runningProgram(packet.program()), packet, packet.text());
    }

    /* Word that the other end closed the connection arrives. */
    private static void closed(final Packet packet) {
        final IMachineRuntime end = packet.to().runningProgram(packet.program());
        if (end != null) {
            end.deliverClosed(packet.link());
        }
    }

    /* A value arrives on a connection; a program gone from its end closes it, and the sender is told. */
    private static void data(final Packet packet, final int now, final long tick) {
        final IMachineRuntime end = packet.to().gone() ? null : packet.to().runningProgram(packet.program());
        if (end != null) {
            end.deliverReceived(packet.link(), packet.text(), tick);
            return;
        }
        final Link link = LINKS.get(packet.link());
        if (link != null) {
            close(packet.to(), packet.program(), packet.link(), link, now);
        }
    }

    /* Tells {@code asker}, if it still runs, that its connection did not open, for {@code why}. */
    private static void opened(@Nullable final IMachineRuntime asker, final Packet packet, final String why) {
        if (asker != null) {
            asker.deliverOpened(packet.link(), packet.from(), packet.port(), packet.fromPort(), why);
        }
    }

    /* Closes the connection from its end at {@code at}: the other end, once it took it, is told when word arrives. */
    private static void close(final MachinePrograms at, final int program, final long id, final Link link,
                              final int now) {
        LINKS.remove(id);
        final End other = link.other(at, program);
        if (other.program() != 0) {
            post(new Packet(Kind.CLOSED, id, other.programs(), other.program(), other.port(), "", 0, ""),
                    now == NEXT_TICK ? NEXT_TICK : now + link.ticks());
        }
    }

    private static void post(final Packet packet, final int due) {
        POSTS.add(packet, due);
    }
}
