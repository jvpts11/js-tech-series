/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.network.transfer.Pieces;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

/**
 * The recordings on their way from the server to its players, a queue for each player, sent in pieces a tick at a
 * time and no faster than the server's owner lets them: a player who walks into a room of music is not handed a
 * hundred megabytes at once, and the other players on the server do not feel it. Only so many pieces are ever on their
 * way to a player ({@link MediaNetwork#ON_THE_WAY}), so one whose connection carries less than the pace is not buried
 * under them either.
 */
public final class MediaDownloads {

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();

    private static final Map<UUID, Line> QUEUES = new HashMap<>();

    private MediaDownloads() {
    }

    /** A player asked for a recording: it goes on the end of their queue, unless it is already on it. */
    public static synchronized void request(final ServerPlayer player, final MediaId media) {
        final Optional<MediaStore> store = MediaStore.current();
        if (store.isEmpty() || !store.get().has(media)) {
            PacketDistributor.sendToPlayer(player, new MediaMissingPayload(media.hash()));
            return;
        }
        store.get().used(media);
        final Deque<Outgoing> queue = QUEUES.computeIfAbsent(player.getUUID(), uuid -> new Line()).waiting;
        for (final Outgoing waiting : queue) {
            if (waiting.media.equals(media)) {
                return;
            }
        }
        queue.addLast(new Outgoing(media));
    }

    /** Sends each player this tick's share of what they are waiting for. */
    public static synchronized void tick(final MinecraftServer server) {
        if (QUEUES.isEmpty()) {
            return;
        }
        final Optional<MediaStore> store = MediaStore.current();
        QUEUES.entrySet().removeIf(entry -> {
            final ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || store.isEmpty()) {
                return true;
            }
            send(player, store.get(), entry.getValue());
            return entry.getValue().waiting.isEmpty() && entry.getValue().onTheWay == 0;
        });
    }

    /** The player's game got a piece: there is room for another on its way to them. */
    public static synchronized void taken(final UUID player) {
        final Line line = QUEUES.get(player);
        if (line != null) {
            line.onTheWay = Math.max(0, line.onTheWay - 1);
        }
    }

    /** The player left: nothing more is sent them. */
    public static synchronized void forget(final UUID player) {
        QUEUES.remove(player);
    }

    /** Whether anything is on its way to that player, for a test. */
    public static synchronized boolean sending(final UUID player) {
        final Line line = QUEUES.get(player);
        return line != null && !line.waiting.isEmpty();
    }

    private static void send(final ServerPlayer player, final MediaStore store, final Line line) {
        final Deque<Outgoing> queue = line.waiting;
        int budget = MediaBalance.downloadBytesPerTick();
        while (budget > 0 && !queue.isEmpty() && line.onTheWay < MediaNetwork.ON_THE_WAY) {
            final Outgoing next = queue.peekFirst();
            try {
                final byte[] piece = next.read(store);
                PacketDistributor.sendToPlayer(player,
                        new MediaPiecePayload(next.media.hash(), next.index, next.count, piece));
                line.onTheWay++;
                budget -= Math.max(1, piece.length);
                next.index++;
            } catch (final IOException unreadable) {
                LOGGER.warn("Could not read recording {} for {}: {}", next.media.fileName(),
                        player.getGameProfile().getName(), unreadable.getMessage());
                PacketDistributor.sendToPlayer(player, new MediaMissingPayload(next.media.hash()));
                next.index = next.count;
            }
            if (next.index >= next.count) {
                queue.removeFirst();
            }
        }
    }

    /** What one player waits for, in the order they asked, and how many pieces are on their way to them. */
    private static final class Line {

        private final Deque<Outgoing> waiting = new ArrayDeque<>();
        private int onTheWay;
    }

    /** One recording on its way to one player, and the next piece of it to send. */
    private static final class Outgoing {

        private final MediaId media;
        private final int count;
        private int index;

        Outgoing(final MediaId media) {
            this.media = media;
            this.count = MediaPiecePayload.piecesFor(media.bytes());
        }

        /* The next piece, read from the recording's file where it starts. */
        byte[] read(final MediaStore store) throws IOException {
            final long start = Pieces.start(index, MediaPiecePayload.PIECE_BYTES);
            final int length = Pieces.length(index, media.bytes(), MediaPiecePayload.PIECE_BYTES);
            final byte[] piece = new byte[length];
            try (RandomAccessFile file = new RandomAccessFile(store.path(media).toFile(), "r")) {
                file.seek(start);
                file.readFully(piece);
            }
            return piece;
        }
    }
}
