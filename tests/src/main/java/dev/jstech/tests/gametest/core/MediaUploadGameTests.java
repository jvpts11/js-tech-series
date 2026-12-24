/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaOfferPayload;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.audio.media.MediaUploadPiecePayload;
import dev.jstech.core.audio.media.MediaUploads;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestMedia;
import java.util.Arrays;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The recordings players bring, on the server's side: no more of one is taken a second than its owner lets a player
 * send, however fast it comes, and one nobody could put to use is neither kept nor counted against who brought it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MediaUploadGameTests {

    private static final String ARENA = "empty";
    private static final int TOKEN = 1;
    private static final String CONTEXT = "the server's side";
    /*
     * About a megabyte and a half at the two bytes a sample of the test's recordings: over what two seconds of the pace
     * a server starts with let in at once, by about one second more of it.
     */
    private static final int LONG_MILLIS = 100_000;

    private MediaUploadGameTests() {
    }

    /* The pace goes by the clock, and the test's server runs its ticks as fast as it can: hence so many of them. */
    @GameTest(template = ARENA, timeoutTicks = 100_000)
    public static void piece_sentFasterThanTheOwnerLetsWaitsItsTurn(final GameTestHelper helper) {
        TestMedia.register();
        final ServerPlayer player = GameTestPlayers.connected(helper, "media-hasty");
        final byte[] wav = TestMedia.wav(LONG_MILLIS, "hasty " + System.nanoTime());
        final MediaId id = MediaId.of(wav, "wav");
        send(player, wav, id, CONTEXT);
        helper.assertFalse(store().has(id), "all of it came at once, and the last of it still waits its turn");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(store().has(id), "it is kept once the pace let the rest in"))
                .thenExecute(() -> {
                    helper.assertTrue(store().broughtBytes(player.getUUID()) == wav.length,
                            "and counted as that player's");
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void recording_nobodyCouldPutToUseIsNeitherKeptNorCounted(final GameTestHelper helper) {
        TestMedia.register();
        final ServerPlayer player = GameTestPlayers.connected(helper, "media-refused");
        try {
            final byte[] refused = TestMedia.wav(500, "refused " + System.nanoTime());
            final MediaId refusedId = MediaId.of(refused, "wav");
            send(player, refused, refusedId, TestMedia.REFUSE_ON_ARRIVAL);
            helper.assertFalse(store().has(refusedId), "refused once it had come, it does not stay");
            helper.assertTrue(store().broughtBytes(player.getUUID()) == 0L, "nor take any of the player's share");
            final byte[] taken = TestMedia.wav(500, "taken " + System.nanoTime());
            final MediaId takenId = MediaId.of(taken, "wav");
            send(player, taken, takenId, CONTEXT);
            helper.assertTrue(store().has(takenId) && store().broughtBytes(player.getUUID()) == taken.length,
                    "one that was put to use is kept and counted");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /* Offers the recording and sends every piece of it at once, as no player's game would. */
    private static void send(final ServerPlayer player, final byte[] content, final MediaId id, final String context) {
        MediaUploads.offer(player, new MediaOfferPayload(TOKEN, id, "brought.wav", TestMedia.PURPOSE, context));
        final int size = MediaUploadPiecePayload.PIECE_BYTES;
        for (int index = 0; index < MediaUploadPiecePayload.piecesFor(content.length); index++) {
            MediaUploads.piece(player, new MediaUploadPiecePayload(TOKEN, index, Arrays.copyOfRange(content,
                    index * size, Math.min(content.length, (index + 1) * size))));
        }
    }

    private static MediaStore store() {
        return MediaStore.current().orElseThrow(() -> new IllegalStateException("the server keeps no recordings"));
    }
}
