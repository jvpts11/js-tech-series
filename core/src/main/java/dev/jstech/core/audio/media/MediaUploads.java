/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.text.Text;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The recordings players bring from their own computers. A player offers one first, saying what it is; the server
 * refuses it there if it would not keep it, takes it at once if it already keeps one by that name, and otherwise says
 * to send it. The pieces are written to a file of the store's incoming folder, and when the last has come and they are
 * the recording they were offered as, the store keeps it and whoever takes recordings for that purpose is handed it.
 *
 * <p>What a recording is brought for is named by a purpose, and a mod says who takes each one. The server's owner sets
 * how big a recording may be; a player sends the rest of theirs only when the last has finished.
 */
public final class MediaUploads {

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    /** The recordings one player may have on their way at once. */
    private static final int MOST_AT_ONCE = 2;
    private static final int TICKS_PER_SECOND = 20;
    /*
     * How much of what a player sent may wait for the pace to let it in: this many bytes, or a minute of the pace when
     * that is more. A game that keeps to the pace is only ever ahead by as long as the server stood still, so one that
     * goes past this is not keeping to it, and its pieces are not held in memory for it.
     */
    private static final long MOST_WAITING_BYTES = 32L * 1024 * 1024;
    private static final long MOST_WAITING_SECONDS = 60L;

    private static final Map<String, IMediaUploadHandler> HANDLERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Sender> SENDERS = new HashMap<>();

    private MediaUploads() {
    }

    /** Says who takes the recordings players bring for {@code purpose}. */
    public static void handle(final String purpose, final IMediaUploadHandler handler) {
        if (HANDLERS.putIfAbsent(purpose, handler) != null) {
            throw new IllegalStateException("recordings brought for " + purpose + " are already taken by another");
        }
    }

    /** A player offers a recording. */
    public static synchronized void offer(final ServerPlayer player, final MediaOfferPayload offer) {
        final Text refused = refusal(player, offer);
        if (refused != null) {
            reply(player, offer.token(), MediaOfferReplyPayload.REFUSED, refused);
            return;
        }
        final MediaStore store = MediaStore.current().orElseThrow();
        final IMediaUploadHandler handler = HANDLERS.get(offer.purpose());
        if (store.has(offer.media())) {
            // Somebody brought this very recording before: it is taken without a byte of it being sent again, and
            // charged to nobody, as the quota let it in without counting it.
            try {
                store.used(offer.media());
                final MediaReceipt done = handler.received(player, offer.context(), offer.name(), offer.media(),
                        store.info(offer.media()));
                reply(player, offer.token(),
                        done.accepted() ? MediaOfferReplyPayload.TAKEN : MediaOfferReplyPayload.REFUSED,
                        done.message());
            } catch (final IOException unreadable) {
                reply(player, offer.token(), MediaOfferReplyPayload.REFUSED, MediaTexts.UNREADABLE.text());
            }
            return;
        }
        try {
            final Path file = store.newIncoming(offer.media());
            final OutputStream out = Files.newOutputStream(file);
            final int pieces = MediaUploadPiecePayload.piecesFor(offer.media().bytes());
            SENDERS.computeIfAbsent(player.getUUID(), uuid -> new Sender()).uploads.put(offer.token(),
                    new Incoming(offer, file, new MediaReceiver(offer.media(), pieces, out), out));
            reply(player, offer.token(), MediaOfferReplyPayload.SEND, Text.EMPTY);
        } catch (final IOException cannotWrite) {
            LOGGER.warn("Could not make room for a recording from {}: {}", player.getGameProfile().getName(),
                    cannotWrite.getMessage());
            reply(player, offer.token(), MediaOfferReplyPayload.REFUSED, MediaTexts.STORE_CLOSED.text());
        }
    }

    /**
     * A piece of a recording a player was told to send. It is taken now, or waits its turn when the player is sending
     * faster than the server's owner lets them.
     */
    public static synchronized void piece(final ServerPlayer player, final MediaUploadPiecePayload piece) {
        final Sender sender = SENDERS.get(player.getUUID());
        final Incoming incoming = sender == null ? null : sender.uploads.get(piece.token());
        if (incoming == null) {
            return;
        }
        if (sender.waitingBytes + piece.data().length > mostWaiting()) {
            end(player, sender, incoming, false, MediaTexts.BROKEN.text());
            return;
        }
        sender.waiting.addLast(piece);
        sender.waitingBytes += piece.data().length;
        takeWaiting(player, sender);
    }

    /** Takes the pieces that waited for the pace, as far as it lets them in now; once a tick. */
    static synchronized void tick(final MinecraftServer server) {
        for (final Map.Entry<UUID, Sender> entry : SENDERS.entrySet()) {
            if (entry.getValue().waiting.isEmpty()) {
                continue;
            }
            final ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) {
                takeWaiting(player, entry.getValue());
            }
        }
    }

    /**
     * How large a file of kind {@code format} {@code player} may bring now, in bytes: what the server takes at most,
     * and no more than is left of their share of its store. 0 when they may bring none.
     */
    public static long room(final ServerPlayer player, final String format) {
        final MediaStore store = MediaStore.current().orElse(null);
        if (store == null) {
            return 0L;
        }
        final long quota = MediaBalance.playerQuotaBytes();
        final long most = MediaBalance.maxBytes(format);
        return quota <= 0 ? most : Math.max(0L, Math.min(most, quota - store.broughtBytes(player.getUUID())));
    }

    /** The player left: whatever they were sending is dropped. */
    public static synchronized void forget(final UUID player) {
        final Sender sender = SENDERS.remove(player);
        if (sender != null) {
            sender.uploads.values().forEach(Incoming::drop);
        }
    }

    /* The most of what a player sent that may wait to be taken, in bytes. */
    private static long mostWaiting() {
        return Math.max(MOST_WAITING_BYTES, MOST_WAITING_SECONDS * bytesPerSecond());
    }

    private static long bytesPerSecond() {
        return (long) MediaBalance.uploadBytesPerTick() * TICKS_PER_SECOND;
    }

    /* Takes what waits, in the order it came, until nothing does or the pace lets no more in. */
    private static void takeWaiting(final ServerPlayer player, final Sender sender) {
        while (!sender.waiting.isEmpty() && sender.pace.open(System.nanoTime(), bytesPerSecond())) {
            final MediaUploadPiecePayload piece = sender.waiting.removeFirst();
            sender.waitingBytes -= piece.data().length;
            sender.pace.took(piece.data().length);
            final Incoming incoming = sender.uploads.get(piece.token());
            if (incoming != null) {
                take(player, sender, incoming, piece);
            }
        }
    }

    /* Writes a piece down, and keeps the recording and hands it over when that was its last. */
    private static void take(final ServerPlayer player, final Sender sender, final Incoming incoming,
                             final MediaUploadPiecePayload piece) {
        try {
            incoming.receiver.accept(piece.index(), piece.data());
        } catch (final IOException broken) {
            end(player, sender, incoming, false, MediaTexts.BROKEN.text());
            return;
        }
        if (!incoming.receiver.complete()) {
            PacketDistributor.sendToPlayer(player, new MediaUploadTakenPayload(piece.token(), piece.index() + 1));
            return;
        }
        if (!incoming.receiver.verified()) {
            end(player, sender, incoming, false, MediaTexts.BROKEN.text());
            return;
        }
        final Optional<MediaStore> store = MediaStore.current();
        if (store.isEmpty()) {
            end(player, sender, incoming, false, MediaTexts.STORE_CLOSED.text());
            return;
        }
        final MediaOfferPayload offer = incoming.offer;
        final boolean held = store.get().has(offer.media());
        // Counted again as it is kept: two offers sent at once each passed the quota without the other.
        final long quota = MediaBalance.playerQuotaBytes();
        if (quota > 0 && !held && store.get().broughtBytes(player.getUUID()) + offer.media().bytes() > quota) {
            end(player, sender, incoming, false, MediaTexts.QUOTA_FULL.with(
                    megabytes(store.get().broughtBytes(player.getUUID())), MediaBalance.playerQuotaMegabytes()));
            return;
        }
        final MediaReceipt done = keep(player, store.get(), incoming);
        if (!done.accepted() && !held) {
            // Put to no use, it is nobody's: left in the store it would go on taking the player's share for nothing.
            try {
                store.get().discard(offer.media());
            } catch (final IOException cannotRemove) {
                LOGGER.warn("Could not take out recording {} that nothing took: {}", offer.media().fileName(),
                        cannotRemove.getMessage());
            }
        }
        end(player, sender, incoming, done.accepted(), done.message());
    }

    /* Keeps a recording that came whole, and hands it to whoever it was brought for. */
    private static MediaReceipt keep(final ServerPlayer player, final MediaStore store, final Incoming incoming) {
        final MediaOfferPayload offer = incoming.offer;
        try {
            final MediaId kept = store.adopt(incoming.file, offer.media());
            store.broughtBy(kept, player.getUUID());
            return HANDLERS.get(offer.purpose()).received(player, offer.context(), offer.name(), kept,
                    store.info(kept));
        } catch (final IOException | RuntimeException unreadable) {
            return MediaReceipt.refused(MediaTexts.UNREADABLE.text());
        }
    }

    /** Why this offer is refused before a byte of it is sent, or null when it is not. */
    @Nullable
    private static Text refusal(final ServerPlayer player, final MediaOfferPayload offer) {
        final IMediaUploadHandler handler = HANDLERS.get(offer.purpose());
        if (handler == null) {
            return MediaTexts.NO_TAKER.text();
        }
        if (MediaStore.current().isEmpty()) {
            return MediaTexts.STORE_CLOSED.text();
        }
        final long most = MediaBalance.maxBytes(offer.media().format());
        if (most <= 0) {
            return MediaTexts.UPLOADS_CLOSED.text();
        }
        if (offer.media().bytes() > most) {
            return MediaTexts.TOO_BIG.with(MediaBalance.maxMegabytes(offer.media().format()));
        }
        // A recording the server already keeps costs nobody anything more, so only a new one counts.
        final MediaStore store = MediaStore.current().orElseThrow();
        final long quota = MediaBalance.playerQuotaBytes();
        if (quota > 0 && !store.has(offer.media())
                && store.broughtBytes(player.getUUID()) + offer.media().bytes() > quota) {
            return MediaTexts.QUOTA_FULL.with(megabytes(store.broughtBytes(player.getUUID())),
                    MediaBalance.playerQuotaMegabytes());
        }
        // A token already on its way is that upload's: taking a second offer under it would leave the first one's file
        // open on the server, and a client could repeat that without ever filling its count.
        final Sender sender = SENDERS.get(player.getUUID());
        if (sender != null && (sender.uploads.size() >= MOST_AT_ONCE || sender.uploads.containsKey(offer.token()))) {
            return MediaTexts.BUSY.text();
        }
        return handler.refuse(player, offer.context(), offer.name(), offer.media());
    }

    /* Bytes as megabytes to a tenth, the way a player reads a share of the store. */
    private static String megabytes(final long bytes) {
        return String.format(Locale.ROOT, "%.1f", bytes / (1024.0 * 1024.0));
    }

    private static void reply(final ServerPlayer player, final int token, final int verdict, final Text reason) {
        PacketDistributor.sendToPlayer(player,
                new MediaOfferReplyPayload(token, verdict, MediaBalance.uploadBytesPerTick(), reason));
    }

    private static void end(final ServerPlayer player, final Sender sender, final Incoming incoming,
                            final boolean ok, final Text message) {
        final int token = incoming.offer.token();
        sender.uploads.remove(token);
        sender.forgetWaiting(token);
        if (!ok) {
            incoming.drop();
        }
        PacketDistributor.sendToPlayer(player, new MediaUploadDonePayload(token, ok, message));
    }

    /** What one player is sending: each recording on its way, and the pieces that came faster than the pace. */
    private static final class Sender {

        private final Map<Integer, Incoming> uploads = new HashMap<>();
        private final Deque<MediaUploadPiecePayload> waiting = new ArrayDeque<>();
        private final UploadPace pace = new UploadPace();
        private long waitingBytes;

        /* The upload under {@code token} ended: what waited of it is wanted by nobody. */
        void forgetWaiting(final int token) {
            waiting.removeIf(piece -> {
                if (piece.token() != token) {
                    return false;
                }
                waitingBytes -= piece.data().length;
                return true;
            });
        }
    }

    /** One recording on its way in, the file it is written to and what has come of it. */
    private record Incoming(MediaOfferPayload offer, Path file, MediaReceiver receiver, OutputStream out) {

        /* Given up on: the half of it that came is thrown away. */
        void drop() {
            try {
                out.close();
                Files.deleteIfExists(file);
            } catch (final IOException ignored) {
                // A file the server cannot remove now is swept out of the incoming folder on its next start.
            }
        }
    }
}
