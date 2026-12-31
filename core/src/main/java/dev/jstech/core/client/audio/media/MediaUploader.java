/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio.media;

import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaNetwork;
import dev.jstech.core.audio.media.MediaOfferPayload;
import dev.jstech.core.audio.media.MediaOfferReplyPayload;
import dev.jstech.core.audio.media.MediaTexts;
import dev.jstech.core.audio.media.MediaUploadDonePayload;
import dev.jstech.core.audio.media.MediaUploadPiecePayload;
import dev.jstech.core.audio.media.MediaUploadTakenPayload;
import dev.jstech.core.network.transfer.Pieces;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Brings a recording from the player's own computer to the server, or a picture their game made (a camera's): a file
 * is read off the game's thread; then it is named by its hash and offered, and once the server says to send it, it
 * goes a few pieces a tick at the pace the server asked for, never more of them on their way than the server has yet
 * to answer for ({@link MediaNetwork#ON_THE_WAY}): a connection slower than the pace would otherwise have everything
 * the player does wait behind the file. Whoever brought it is told how far it has got and how it ended.
 */
public final class MediaUploader {

    /** The largest file the server's own setting can ever allow, so nothing bigger is worth reading into memory. */
    private static final int MOST_FILE_MEGABYTES = 1024;
    private static final long BYTES_PER_MEGABYTE = 1024L * 1024L;

    private static final Map<Integer, Outgoing> OUTGOING = new HashMap<>();

    private static int nextToken;
    private static int generation;

    private MediaUploader() {
    }

    /** Hears how an upload goes. Every call comes on the game's own thread. */
    public interface IListener {

        /** So many of its bytes have arrived. */
        void progress(long sent, long total);

        /**
         * It ended: kept and taken, or not.
         *
         * @param message what taking it did, or why it was not kept
         */
        void finished(boolean ok, Text message);
    }

    /**
     * Brings the file at {@code file} to the server for {@code purpose}.
     *
     * @param context what the server's side needs to know to do with it
     */
    public static void upload(final Path file, final String purpose, final String context, final IListener listener) {
        final String name = file.getFileName().toString();
        final int dot = name.lastIndexOf('.');
        final String format = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        final int started = generation;
        CompletableFuture.supplyAsync(() -> read(file, format), Util.ioPool()).handleAsync((loaded, failure) -> {
            if (failure != null || loaded == null) {
                // Anything that went wrong while reading, an out-of-memory error included, still ends the upload
                // for whoever waits on it.
                listener.finished(false, Text.literal(name));
                return null;
            }
            if (loaded.tooBig()) {
                listener.finished(false, MediaTexts.TOO_BIG.with(MOST_FILE_MEGABYTES));
                return null;
            }
            if (started != generation || Minecraft.getInstance().getConnection() == null) {
                // The player left the server while the file was being read: it is not offered to the next one.
                listener.finished(false, Text.literal(name));
                return null;
            }
            offer(loaded.bytes(), loaded.media(), name, purpose, context, listener);
            return null;
        }, Minecraft.getInstance());
    }

    /**
     * Brings {@code bytes}, a file called {@code name} the player's game made itself (a picture its camera took), to
     * the server for {@code purpose}. Called on the game's own thread.
     *
     * @param context what the server's side needs to know to do with it
     */
    public static void upload(final byte[] bytes, final String name, final String purpose, final String context,
                              final IListener listener) {
        final int dot = name.lastIndexOf('.');
        offer(bytes, idOf(bytes, dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT)), name, purpose,
                context, listener);
    }

    /** The server answered an offer. */
    public static void onReply(final MediaOfferReplyPayload reply) {
        final Outgoing outgoing = OUTGOING.get(reply.token());
        if (outgoing == null) {
            return;
        }
        if (reply.verdict() == MediaOfferReplyPayload.SEND) {
            outgoing.bytesPerTick = Math.max(1, reply.bytesPerTick());
            outgoing.sending = true;
            return;
        }
        OUTGOING.remove(reply.token());
        outgoing.listener.finished(reply.verdict() == MediaOfferReplyPayload.TAKEN, reply.reason());
    }

    /** The server has the last piece and says how it went. */
    public static void onDone(final MediaUploadDonePayload done) {
        final Outgoing outgoing = OUTGOING.remove(done.token());
        if (outgoing != null) {
            outgoing.listener.finished(done.ok(), done.message());
        }
    }

    /**
     * Sends this tick's share of every upload the server said to send. The pace is what the server lets the player
     * send in all, so the uploads under way share it, and a piece that goes over it is paid back in the ticks after.
     */
    public static void tick() {
        int sharing = 0;
        for (final Outgoing outgoing : OUTGOING.values()) {
            if (outgoing.underWay()) {
                sharing++;
            }
        }
        for (final Map.Entry<Integer, Outgoing> entry : OUTGOING.entrySet()) {
            final Outgoing outgoing = entry.getValue();
            if (!outgoing.underWay()) {
                continue;
            }
            // What it may send does not build up while it waits for the server, or it would all go at once after.
            final int share = Math.max(1, outgoing.bytesPerTick / sharing);
            outgoing.budget = Math.min(outgoing.budget + share, 2 * Math.max(share, MediaUploadPiecePayload.PIECE_BYTES));
            while (outgoing.budget > 0 && outgoing.index < outgoing.pieces
                    && outgoing.index - outgoing.taken < MediaNetwork.ON_THE_WAY) {
                final int start = (int) Pieces.start(outgoing.index, MediaUploadPiecePayload.PIECE_BYTES);
                final int length = Pieces.length(outgoing.index, outgoing.bytes.length,
                        MediaUploadPiecePayload.PIECE_BYTES);
                final byte[] piece = new byte[length];
                System.arraycopy(outgoing.bytes, start, piece, 0, piece.length);
                PacketDistributor.sendToServer(new MediaUploadPiecePayload(entry.getKey(), outgoing.index, piece));
                outgoing.index++;
                outgoing.budget -= Math.max(1, piece.length);
            }
        }
    }

    /** The server took a piece: there is room for another on its way, and that much of it has really arrived. */
    public static void onTaken(final MediaUploadTakenPayload payload) {
        final Outgoing outgoing = OUTGOING.get(payload.token());
        if (outgoing != null && payload.taken() > outgoing.taken) {
            outgoing.taken = Math.min(payload.taken(), outgoing.index);
            outgoing.listener.progress(Math.min((long) outgoing.taken * MediaUploadPiecePayload.PIECE_BYTES,
                    outgoing.bytes.length), outgoing.bytes.length);
        }
    }

    /** Whether any upload is under way, for a test. */
    public static boolean busy() {
        return !OUTGOING.isEmpty();
    }

    /** The player left the server: nothing more is sent. */
    public static void clear() {
        OUTGOING.clear();
        // A file still being read finds the number changed and is dropped instead of offered to the next server.
        generation++;
    }

    /* What {@code bytes} are named, by their hash; null when no kind of file is named so. */
    @Nullable
    private static MediaId idOf(final byte[] bytes, final String format) {
        try {
            return MediaId.of(bytes, format);
        } catch (final IllegalArgumentException notAKind) {
            return null;
        }
    }

    /* Offers {@code bytes} to the server under their name, which says whether to send them. */
    private static void offer(final byte[] bytes, @Nullable final MediaId media, final String name,
                              final String purpose, final String context, final IListener listener) {
        if (media == null) {
            listener.finished(false, Text.literal(name));
            return;
        }
        final int token = ++nextToken;
        OUTGOING.put(token, new Outgoing(bytes, listener));
        PacketDistributor.sendToServer(new MediaOfferPayload(token, media,
                TextBounds.clip(name, MediaOfferPayload.MAX_NAME), purpose,
                TextBounds.clip(context, MediaOfferPayload.MAX_CONTEXT)));
    }

    /*
     * Reads the file and names it, or says it is too big to; null when it cannot be read. Naming it takes as long as
     * the file is large, so it is done here, off the game's thread.
     */
    private static Loaded read(final Path file, final String format) {
        try {
            if (Files.size(file) > MOST_FILE_MEGABYTES * BYTES_PER_MEGABYTE) {
                return new Loaded(null, null, true);
            }
            final byte[] bytes = Files.readAllBytes(file);
            return new Loaded(bytes, idOf(bytes, format), false);
        } catch (final IOException unreadable) {
            return null;
        }
    }

    /**
     * What reading a file came to: its bytes and their name, which is null for a kind of file none is, or that it is
     * larger than any server can be set to take.
     */
    private record Loaded(byte[] bytes, @Nullable MediaId media, boolean tooBig) {
    }

    /** One recording on its way to the server. */
    private static final class Outgoing {

        private final byte[] bytes;
        private final IListener listener;
        private final int pieces;
        private int index;
        /* How many of its pieces the server said it took. */
        private int taken;
        private int bytesPerTick;
        /* What it may still send now; below nothing while the last piece is being paid back. */
        private int budget;
        private boolean sending;

        Outgoing(final byte[] bytes, final IListener listener) {
            this.bytes = bytes;
            this.listener = listener;
            this.pieces = MediaUploadPiecePayload.piecesFor(bytes.length);
        }

        /* Whether the server said to send it and some of it is still to go. */
        boolean underWay() {
            return sending && index < pieces;
        }
    }
}
