/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TokensPerTickTest {

    @Test
    void cardAiPower_isPowerTimesSlotCutTimesMatrixFactor() {
        assertEquals(12_000L, TokensPerTick.cardAiPower(1_000L, 1_000, 12), "an A100's full rate on a baseboard");
        assertEquals(6_000L, TokensPerTick.cardAiPower(1_000L, 500, 12), "an older slot halves it");
        assertEquals(0L, TokensPerTick.cardAiPower(1_000L, 1_000, 0), "no general compute: none");
    }

    @Test
    void busyMilli_worksACardHarderThanItsFirstConversationsShare() {
        assertEquals(0, TokensPerTick.busyMilli(0L, 1_000L));
        assertEquals(500, TokensPerTick.busyMilli(250L, 1_000L), "a quarter of it keeps half of it busy");
        assertEquals(1_000, TokensPerTick.busyMilli(1_000L, 1_000L));
        assertEquals(1_000, TokensPerTick.busyMilli(5L, 0L), "one that can make none is at all it has");
        assertEquals(10, TokensPerTick.busyMilli(1L, 1_000_000L), "one that works is never seen doing nothing");
    }

    @Test
    void infer_addsTheProcessorsTenthTheCardsAndTheNeuralProcessors() {
        assertEquals(100L + 2_000L + 250L * 40L, TokensPerTick.infer(1_000L, 2_000L, 40L, 1_000));
    }

    @Test
    void train_leavesTheNeuralProcessorsOut() {
        assertEquals(100L + 2_000L, TokensPerTick.train(1_000L, 2_000L, 1_000));
    }

    @Test
    void infer_isCutByTheHeat() {
        assertEquals(525L, TokensPerTick.infer(0L, 2_100L, 0L, 250), "the 25% floor of throttling");
    }

    @Test
    void forModel_runsAModelHalfInSystemMemoryAtOneInFiveAndAHalf() {
        assertEquals(2_000L, TokensPerTick.forModel(11_000L, 5_000));
        assertEquals(11_000L, TokensPerTick.forModel(11_000L, 0), "all in video memory: the whole");
        assertEquals(1_100L, TokensPerTick.forModel(11_000L, 10_000), "all in system memory: a tenth");
    }
}
